import gui.LoginDialog;
import gui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import model.Operator;

/**
 * Titik masuk utama aplikasi NetBill.
 * Dikerjakan oleh: Anggota 1
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan Look & Feel default jika gagal memuat tema sistem
            }

            LoginDialog loginDialog = new LoginDialog(null);
            loginDialog.setVisible(true);

            Operator operator = loginDialog.getAuthenticatedOperator();
            if (operator != null) {
                MainFrame frame = new MainFrame(operator);
                frame.setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}
