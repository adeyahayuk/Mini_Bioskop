import view.admin.AdminLoginFrame;
import database.DatabaseInitializer;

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
            try {
                new DatabaseInitializer().initializeSchema();
                new AdminLoginFrame().setVisible(true);
            } catch (RuntimeException exception) {
                javax.swing.JOptionPane.showMessageDialog(null, exception.getMessage(), "Gagal memulai aplikasi", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
