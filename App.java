package storage;

import javax.swing.SwingUtilities;
public class App {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				VaultController controller = new VaultController();
				LoginFrame loginFrame = new LoginFrame(controller);
				loginFrame.setVisible(true);
			}
		});
	}
}
