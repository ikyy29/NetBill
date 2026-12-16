import gui.MainFrame;
import javax.swing.SwingUtilities;

/**
 * Titik masuk utama aplikasi NetBill.
 * Dikerjakan oleh: Anggota 1
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Pada Tahap 2/3, tampilkan LoginDialog terlebih dahulu sebelum membuka MainFrame
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
