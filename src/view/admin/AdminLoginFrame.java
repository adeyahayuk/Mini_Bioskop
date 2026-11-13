package view.admin;

import controller.AdminController;
import model.Admin;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Form login admin; autentikasi dilakukan controller sebelum dashboard dibuka. */
public class AdminLoginFrame extends JFrame {
    // Controller dan field dipertahankan selama jendela login masih aktif.
    private final AdminController controller = new AdminController();
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private JButton loginButton;

    public AdminLoginFrame() {
        setTitle("Mini Bioskop - Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 300);
        setMinimumSize(new Dimension(380, 260));
        setLocationRelativeTo(null);
        setContentPane(createContent());
        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(new Color(246, 248, 251));
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 228, 235)),
                BorderFactory.createEmptyBorder(22, 26, 22, 26)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 8, 0);

        JLabel title = new JLabel("Admin Bioskop Mini");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        card.add(title, gbc);

        gbc.gridy++;
        JLabel subtitle = new JLabel("Masuk untuk mengelola film, jadwal, dan pemesanan.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(105, 112, 124));
        card.add(subtitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.insets = new Insets(18, 0, 5, 10);
        card.add(new JLabel("Username"), gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(18, 0, 5, 0);
        card.add(new JLabel("Password"), gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 14, 10);
        card.add(usernameField, gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        loginButton = createLoginButton();
        card.add(loginButton, gbc);

        content.add(card);
        return content;
    }

    private JButton createLoginButton() {
        JButton button = new JButton("Masuk");
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(100, 38));
        button.addActionListener(event -> login());
        return button;
    }

    private void login() {
        // Trim hanya nama pengguna; kata sandi dipertahankan persis seperti yang diketik.
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.",
                    "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Admin admin = controller.authenticate(username, password);
            if (admin == null) {
                // Kredensial salah: bersihkan kata sandi agar tidak tertinggal di formulir.
                JOptionPane.showMessageDialog(this, "Username atau password tidak sesuai.",
                        "Login gagal", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                return;
            }
            AdminDashboardFrame dashboard = new AdminDashboardFrame(admin, controller);
            dashboard.setVisible(true);
            dispose();
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat mengakses database. Pastikan MySQL aktif dan jalankan admin_setup.sql.\n\n" +
                            exception.getMessage(),
                    "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
