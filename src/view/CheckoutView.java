package view;

import controller.BookingController;
import model.Customer;
import model.Movie;
import model.Schedule;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Layar untuk mengumpulkan identitas pemesan dan meninjau total kursi.
 */
public class CheckoutView extends BaseView {
    // Pilihan film, jadwal, dan kursi diteruskan ke tahap pembayaran.
    private Movie movie;
    private Schedule schedule;
    private List<Integer> selectedSeats;
    private BookingController bookingController;

    public CheckoutView(Movie movie, Schedule schedule, List<Integer> selectedSeats, BookingController bookingController, ViewNavigator navigator) {
        super(navigator);
        this.movie = movie;
        this.schedule = schedule;
        this.selectedSeats = selectedSeats;
        this.bookingController = bookingController;
        init();
    }

    @Override
    protected String getTitle() {
        return "Data Pemesan";
    }

    @Override
    protected Runnable getBackAction() {
        return () -> navigator.showChooseSeatsView(movie, schedule);
    }

    @Override
    protected void buildContent(JPanel contentPanel) {

        // 1. Schedule Card
        JPanel schedCard = UIComponents.createScheduleCard(movie, schedule);
        contentPanel.add(schedCard);
        contentPanel.add(Box.createVerticalStrut(12));

        // 2. Judul Section Checkout
        JLabel lblCheckout = new JLabel("Lengkapi Data Pemesan");
        lblCheckout.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblCheckout.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblCheckout.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblCheckout);
        contentPanel.add(Box.createVerticalStrut(10));

        // 3. Form Input Identitas Pemesan
        JLabel lblEmail = new JLabel("Email*");
        lblEmail.setFont(UIComponents.FONT_BOLD_MD);
        lblEmail.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField txtEmail = UIComponents.createModernTextField("nama@email.com");
        txtEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblName = new JLabel("Nama Pemesan*");
        lblName.setFont(UIComponents.FONT_BOLD_MD);
        lblName.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField txtName = UIComponents.createModernTextField("Nama lengkap");
        txtName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPhone = new JLabel("Nomor Telepon / WhatsApp*");
        lblPhone.setFont(UIComponents.FONT_BOLD_MD);
        lblPhone.setForeground(UIComponents.COLOR_TEXT_MAIN);
        lblPhone.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField txtPhone = UIComponents.createModernTextField("081234567890");
        txtPhone.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(lblEmail);
        contentPanel.add(Box.createVerticalStrut(4));
        contentPanel.add(txtEmail);
        contentPanel.add(Box.createVerticalStrut(10));

        contentPanel.add(lblName);
        contentPanel.add(Box.createVerticalStrut(4));
        contentPanel.add(txtName);
        contentPanel.add(Box.createVerticalStrut(10));

        contentPanel.add(lblPhone);
        contentPanel.add(Box.createVerticalStrut(4));
        contentPanel.add(txtPhone);
        contentPanel.add(Box.createVerticalStrut(14));

        // 4. Ringkasan Kursi & Tagihan
        JPanel summaryBox = new JPanel(new GridLayout(2, 2, 8, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 249, 250));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(UIComponents.COLOR_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        summaryBox.setOpaque(false);
        summaryBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        summaryBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        summaryBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        double total = bookingController.calculateTotal(movie, selectedSeats);

        JLabel lblSumSeats = new JLabel("Kursi Dipilih:");
        lblSumSeats.setFont(UIComponents.FONT_SMALL);
        lblSumSeats.setForeground(UIComponents.COLOR_TEXT_MUTED);

        JLabel lblSumSeatsVal = new JLabel(selectedSeats.size() + " kursi", SwingConstants.RIGHT);
        lblSumSeatsVal.setFont(UIComponents.FONT_BOLD_MD);

        JLabel lblSumTotal = new JLabel("Total Tagihan:");
        lblSumTotal.setFont(UIComponents.FONT_SMALL);
        lblSumTotal.setForeground(UIComponents.COLOR_TEXT_MUTED);

        JLabel lblSumTotalVal = new JLabel("Rp " + String.format("%,.0f", total), SwingConstants.RIGHT);
        lblSumTotalVal.setFont(UIComponents.FONT_SUBTITLE);
        lblSumTotalVal.setForeground(UIComponents.COLOR_SUCCESS);

        summaryBox.add(lblSumSeats);
        summaryBox.add(lblSumSeatsVal);
        summaryBox.add(lblSumTotal);
        summaryBox.add(lblSumTotalVal);

        contentPanel.add(summaryBox);
        contentPanel.add(Box.createVerticalStrut(16));

        // 5. Tombol Lanjut ke QRIS
        JButton btnLanjutQRIS = UIComponents.createBorderButton("Lanjut Bayar");
        btnLanjutQRIS.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLanjutQRIS.addActionListener(e -> {
            // Semua identitas wajib diisi sebelum berpindah ke layar pembayaran.
            String email = txtEmail.getText().trim();
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();

            try {
                bookingController.validateCustomer(new Customer(name, email, phone));
            } catch (IllegalArgumentException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            navigator.showQRISPaymentView(movie, schedule, selectedSeats, new Customer(name, email, phone));
        });
        contentPanel.add(btnLanjutQRIS);

    }
}
