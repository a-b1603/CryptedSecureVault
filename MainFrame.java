package storage;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;
public class MainFrame extends JFrame {
   private final VaultController controller;
   private JList<String> fileJList;
   private DefaultListModel<String> listModel;
   private JRadioButton radioHigh;
   private JRadioButton radioLow;
   public MainFrame(VaultController controller) {
       this.controller = controller;
       initUI();
       refreshFileList();
   }
   private void initUI() {
       setTitle("파일 암호화 보관소");
       setSize(550, 520);
       setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       setLocationRelativeTo(null);
       setLayout(new BorderLayout());
       JPanel northPanel = new JPanel(new GridLayout(2, 1));
       northPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
      
       JLabel lblInfo = new JLabel(" 안전하게 보관할 파일을 추가하거나 원본으로 반출할 수 있습니다.");
       lblInfo.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
       northPanel.add(lblInfo);
       JPanel cryptoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
       cryptoPanel.add(new JLabel("파일 암호화 등급을 선택: "));
       radioHigh = new JRadioButton("High (AES 암호화)", true);
       radioLow = new JRadioButton("Low (XOR 암호화)");
      
       ButtonGroup group = new ButtonGroup();
       group.add(radioHigh);
       group.add(radioLow);
       cryptoPanel.add(radioHigh);
       cryptoPanel.add(radioLow);
       northPanel.add(cryptoPanel);
      
       add(northPanel, BorderLayout.NORTH);
       listModel = new DefaultListModel<>();
       fileJList = new JList<>(listModel);
       fileJList.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
       add(new JScrollPane(fileJList), BorderLayout.CENTER);
       JPanel bottomControlPanel = new JPanel();
       bottomControlPanel.setLayout(new BoxLayout(bottomControlPanel, BoxLayout.Y_AXIS));
       bottomControlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
       JPanel fileActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
       JButton btnAddFile = new JButton("파일 추가 (암호화)");
       JButton btnExtractFile = new JButton("파일 반출 (복호화 위치 지정)");
       fileActionPanel.add(btnAddFile);
       fileActionPanel.add(btnExtractFile);
       JPanel vaultDestroyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
       JButton btnDestroyVault = new JButton("보관소 파기 (전체 삭제)");
       btnDestroyVault.setFont(new Font("맑은 고딕", Font.BOLD, 12));
       btnDestroyVault.setForeground(Color.RED);
       vaultDestroyPanel.add(btnDestroyVault);
       bottomControlPanel.add(fileActionPanel);
       bottomControlPanel.add(new JSeparator());
       bottomControlPanel.add(vaultDestroyPanel);
       add(bottomControlPanel, BorderLayout.SOUTH);
       btnDestroyVault.addActionListener(new ActionListener() {
           @Override
           public void actionPerformed(ActionEvent e) {
               int confirm = JOptionPane.showConfirmDialog(
                   MainFrame.this,
                   "경고: 보관소를 파기하면 모든 암호화 파일 및 발급된 RSA 키 파일이 '영구 파기'됩니다.\n정말로 진행하시겠습니까?",
                   "보관소 파기 확인",
                   JOptionPane.YES_NO_OPTION,
                   JOptionPane.WARNING_MESSAGE
               );
              
               if (confirm == JOptionPane.YES_OPTION) {
                   boolean success = controller.deleteCurrentVault();
                   if (success) {
                       JOptionPane.showMessageDialog(MainFrame.this, "보안 보관소와 RSA 키가 파기되었습니다.\n프로그램을 완전히 종료합니다.", "파기 완료", JOptionPane.INFORMATION_MESSAGE);
                       System.exit(0);
                   } else {
                       JOptionPane.showMessageDialog(MainFrame.this, "파기 도중 오류가 발생했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
                   }
               }
           }
       });
       btnAddFile.addActionListener(new ActionListener() {
           @Override
           public void actionPerformed(ActionEvent e) {
               JFileChooser fileChooser = new JFileChooser();
               int result = fileChooser.showOpenDialog(MainFrame.this);
               if (result == JFileChooser.APPROVE_OPTION) {
                   File selectedFile = fileChooser.getSelectedFile();
                   String securityLevel = radioHigh.isSelected() ? "HIGH" : "LOW";
                   boolean success = controller.encryptAndStoreFile(selectedFile, securityLevel);
                   if (success) {
                       JOptionPane.showMessageDialog(MainFrame.this, "파일이 암호화되어 안전하게 보관되었습니다.", "성공", JOptionPane.INFORMATION_MESSAGE);
                       refreshFileList();
                   } else {
                       JOptionPane.showMessageDialog(MainFrame.this, "파일 암호화 저장에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
                   }
               }
           }
       });
       // 파일 반출 시 저장창 활용 개조 영역
       btnExtractFile.addActionListener(new ActionListener() {
           @Override
           public void actionPerformed(ActionEvent e) {
               String selectedFileName = fileJList.getSelectedValue();
               if (selectedFileName == null || selectedFileName.startsWith("[") || selectedFileName.trim().isEmpty()) {
                   JOptionPane.showMessageDialog(MainFrame.this, "반출할 파일을 목록에서 선택해주세요.", "경고", JOptionPane.WARNING_MESSAGE);
                   return;
               }
               // 폴더 선택이 아니라, 실제 사용자가 파일 경로 및 이름까지 적어 내는 showSaveDialog 가동
               JFileChooser fileChooser = new JFileChooser();
               fileChooser.setDialogTitle("복호화된 원본 파일을 저장할 위치와 이름을 지정하세요");
               fileChooser.setSelectedFile(new File(selectedFileName)); // 기본값으로 원래 파일명 세팅
              
               int result = fileChooser.showSaveDialog(MainFrame.this);
               if (result == JFileChooser.APPROVE_OPTION) {
                   File destinationFile = fileChooser.getSelectedFile();
                   if (destinationFile == null) return;
                   boolean success = controller.decryptAndExtractFile(selectedFileName, destinationFile);
                   if (success) {
                       JOptionPane.showMessageDialog(MainFrame.this,
                           "파일이 성공적으로 복호화되어 지정하신 위치에 저장되었습니다!\n▶ 저장 경로: " + destinationFile.getAbsolutePath(),
                           "반출 성공", JOptionPane.INFORMATION_MESSAGE);
                       refreshFileList();
                   } else {
                       JOptionPane.showMessageDialog(MainFrame.this, "파일 복호화 반출에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
                   }
               }
           }
       });
   }
   private void refreshFileList() {
       listModel.clear();
       List<String> files = controller.getStoredFileNames();
       if (files == null || files.isEmpty()) {
           listModel.addElement("[보관소에 안전하게 보관된 파일이 없습니다]");
       } else {
           for (String fileName : files) {
               listModel.addElement(fileName);
           }
       }
   }
}
