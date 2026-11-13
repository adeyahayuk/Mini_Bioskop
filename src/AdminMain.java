import view.admin.AdminLoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik masuk untuk membuka antarmuka login administrator. */
public class AdminMain {
    public static void main(String[] args) {
        // Pembuatan komponen Swing dijalankan pada Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                System.err.println("Tidak dapat menggunakan tampilan sistem: " + exception.getMessage());
            }
            new AdminLoginFrame().setVisible(true);
        });
    }
}
