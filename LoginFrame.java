package storage;
import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
public class LoginFrame extends JFrame {
   private final VaultController controller;
   private JTextArea txtPrivateKeyInput;
   private JButton btnSubmit;
   private JLabel lblTitle;
   private JLabel lblStatus;
   private JScrollPane scrollPane;
   public LoginFrame(VaultController controller) {
       this.controller = controller;
       initUI();
   }
   private void initUI() {
       setTitle("저장소 로그인");
       setSize(500, 380);
       setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       setLocationRelativeTo(null);
       setLayout(new BorderLayout());
       JPanel northPanel = new JPanel(new GridLayout(2, 1, 5, 5));
       northPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
       lblTitle = new JLabel("RSA키 로그인", SwingConstants.CENTER);
       lblTitle.setFont(new Font("맑은 고딕", Font.BOLD, 18));
       northPanel.add(lblTitle);
       lblStatus = new JLabel("", SwingConstants.CENTER);
       lblStatus.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
       lblStatus.setForeground(Color.RED);
       northPanel.add(lblStatus);
       add(northPanel, BorderLayout.NORTH);
       txtPrivateKeyInput = new JTextArea();
       txtPrivateKeyInput.setLineWrap(true);
       txtPrivateKeyInput.setFont(new Font("Monospaced", Font.PLAIN, 12));
       scrollPane = new JScrollPane(txtPrivateKeyInput);
       scrollPane.setBorder(BorderFactory.createTitledBorder("여기에 발급받은 RSA 개인키(Private Key) 문자열을 입력하세요"));
      
       JPanel centerWrapper = new JPanel(new BorderLayout());
       centerWrapper.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
       centerWrapper.add(scrollPane, BorderLayout.CENTER);
       add(centerWrapper, BorderLayout.CENTER);
       btnSubmit = new JButton("");
       btnSubmit.setFont(new Font("맑은 고딕", Font.BOLD, 14));
       btnSubmit.setPreferredSize(new Dimension(0, 50));
       add(btnSubmit, BorderLayout.SOUTH);
       checkVaultState();
       btnSubmit.addActionListener(new ActionListener() {
           @Override
           public void actionPerformed(ActionEvent e) {
               handleSubmit();
           }
       });
   }
   private void checkVaultState() {
       if (controller.isVaultInitialized()) {
           lblStatus.setText("저장해 두신 텍스트 파일의 개인키를 복사해 입력하세요.");
           btnSubmit.setText("로그인");
           txtPrivateKeyInput.setEditable(true);
       } else {
           lblStatus.setText("생성된 보안 보관소가 없습니다. 고유 RSA 비대칭 키를 신규 발급하세요.");
           btnSubmit.setText("보관소 개설 및 키 발급하기");
           txtPrivateKeyInput.setText("[보관소를 생성하면 원하는 위치에 안전 백업 텍스트 파일이 생성됩니다.]");
           txtPrivateKeyInput.setEditable(false);
       }
   }
   private void handleSubmit() {
       if (controller.isVaultInitialized()) {
           String inputKey = txtPrivateKeyInput.getText();
          
           boolean isAuthenticated = controller.authenticateWithUserPrivateKey(inputKey);
           if (isAuthenticated) {
               JOptionPane.showMessageDialog(this, "RSA 개인키 증명에 성공했습니다.", "인증 성공", JOptionPane.INFORMATION_MESSAGE);
               MainFrame mainFrame = new MainFrame(controller);
               mainFrame.setVisible(true);
               this.dispose();
           } else {
               JOptionPane.showMessageDialog(this, "인증에 실패했습니다.\n입력하신 문자열이 올바른 RSA 개인키가 아닙니다.", "인증 실패", JOptionPane.ERROR_MESSAGE);
           }
       } else {
           // 개인키 텍스트 파일을 어디에 저장할지 JFileChooser Save 창 가동
           JFileChooser fileChooser = new JFileChooser();
           fileChooser.setDialogTitle("RSA 개인키 백업 텍스트 파일을 저장할 위치와 이름을 지정하세요");
           fileChooser.setSelectedFile(new File("vault_private_key_.txt")); // 기본 파일명 추천
          
           int userSelection = fileChooser.showSaveDialog(this);
           if (userSelection == JFileChooser.APPROVE_OPTION) {
               File fileToSave = fileChooser.getSelectedFile();
              
               // 사용자가 선택한 파일 위치를 전송하여 키 생성 및 파일 저장 
               String privateKeyGenerated = controller.setupNewVault(fileToSave);
               if (privateKeyGenerated != null) {
                   txtPrivateKeyInput.setText(privateKeyGenerated);
                   txtPrivateKeyInput.setEditable(true);
                   txtPrivateKeyInput.selectAll();
                  
                   try {
                       StringSelection stringSelection = new StringSelection(privateKeyGenerated);
                       Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
                   } catch(Exception e) {}
                   JOptionPane.showMessageDialog(this,
                       "[RSA 개인키 발급 및 지정 경로 저장 완료]\n\n" +
                       "1. 중앙 창에 키가 출력되었으며 클립보드에 자동 복사되었습니다.\n" +
                       "2. 직접 지정하신 경로에 파일이 생성되었습니다\n" +
                       "   ▶ 저장된 경로: " + fileToSave.getAbsolutePath() + "\n\n",
                       "키 발급 성공",
                       JOptionPane.INFORMATION_MESSAGE
                   );
                  
                   checkVaultState();
               } else {
                   JOptionPane.showMessageDialog(this, "RSA 키 생성 및 파일 저장에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
               }
           }
       }
   }
}
