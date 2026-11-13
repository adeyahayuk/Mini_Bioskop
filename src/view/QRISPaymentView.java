package view;

import controller.CinemaController;
import model.Movie;
import model.Schedule;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Layar pembayaran demo QRIS dan pengelola pembatalan atau kedaluwarsa pesanan. */
public class QRISPaymentView extends JPanel {
    // Data pesanan diteruskan sampai transaksi disimpan setelah tombol demo bayar ditekan.
    private Movie movie;
    private Schedule schedule;
    private List<Integer> selectedSeats;
    private String name;
    private String email;
    private String phone;
    private CinemaController controller;
    private ViewNavigator navigator;
    private QRISPanel qrisPanel;

    public QRISPaymentView(Movie movie, Schedule schedule, List<Integer> selectedSeats,
                            String name, String email, String phone,
                            CinemaController controller, ViewNavigator navigator) {
        this.movie = movie;
        this.schedule = schedule;
        this.selectedSeats = selectedSeats;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.controller = controller;
        this.navigator = navigator;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(UIComponents.COLOR_BG);
        setAlignmentX(Component.LEFT_ALIGNMENT);

        initUI();
    }

    private void initUI() {
        double total = movie.getPrice() * selectedSeats.size();

        // Callback ketika waktu 10 menit habis
        Runnable timeoutAction = () -> {
            // Callback timer kembali ke event loop Swing sebelum mengubah komponen.
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this,
                        "Waktu pembayaran telah habis (10 menit).\nPembayaran gagal, dan kursi yang Anda pilih telah dikosongkan kembali.",
                        "Pembayaran Kadaluarsa",
                        JOptionPane.ERROR_MESSAGE);
                selectedSeats.clear();
                navigator.showDashboardView();
            });
        };

        // Header dengan tombol Back (Konfirmasi pembatalan)
        JPanel headerPanel = UIComponents.createHeader("Pembayaran QRIS", () -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Batalkan proses pembayaran ini?\nKursi yang dipilih akan dibatalkan.",
                    "Konfirmasi Pembatalan",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (qrisPanel != null) {
                    qrisPanel.stopTimer();
                }
                selectedSeats.clear();
                navigator.showDashboardView();
            }
        });
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(headerPanel);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UIComponents.COLOR_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(4, 16, 20, 16));
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // 1. Schedule Card
        JPanel schedCard = UIComponents.createScheduleCard(movie, schedule);
        contentPanel.add(schedCard);
        contentPanel.add(Box.createVerticalStrut(8));

        // 2. Info Pemesan
        JTextArea lblOrderFor = new JTextArea("Pemesanan atas nama " + name + " • " + phone);
        lblOrderFor.setFont(UIComponents.FONT_SMALL);
        lblOrderFor.setForeground(UIComponents.COLOR_TEXT_MUTED);
        lblOrderFor.setLineWrap(true);
        lblOrderFor.setWrapStyleWord(true);
        lblOrderFor.setEditable(false);
        lblOrderFor.setOpaque(false);
        lblOrderFor.setBorder(null);
        lblOrderFor.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblOrderFor.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        contentPanel.add(lblOrderFor);
        contentPanel.add(Box.createVerticalStrut(6));

        // 3. QRIS Panel dengan Timer 10 Menit
        qrisPanel = new QRISPanel(total, timeoutAction);
        contentPanel.add(qrisPanel);
        contentPanel.add(Box.createVerticalStrut(12));

        // 4. Tombol pembatalan
        JButton btnCancel = UIComponents.createBorderButton("Batalkan Pesanan");
        btnCancel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCancel.addActionListener(e -> cancelOrder());
        contentPanel.add(btnCancel);
        contentPanel.add(Box.createVerticalStrut(8));

        // 5. Tombol demo pembayaran
        JButton btnBayarSukses = UIComponents.createBorderButton("Demo Bayar");
        btnBayarSukses.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBayarSukses.addActionListener(e -> {
            if (qrisPanel != null) {
                qrisPanel.stopTimer();
            }

            // Data baru dipersistenkan pada langkah ini, setelah pengguna menyelesaikan demo bayar.
            String bookingCode = controller.processBooking(schedule.getId(), name, email, phone, selectedSeats, total);
            navigator.showPaymentSuccessView(bookingCode, name, movie, schedule, selectedSeats);
        });
        contentPanel.add(btnBayarSukses);

        add(contentPanel);
    }

    public void cleanup() {
        // Dipanggil navigator saat layar diganti agar timer tidak hidup di layar tersembunyi.
        if (qrisPanel != null) {
            qrisPanel.stopTimer();
        }
    }

    private void cancelOrder() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Batalkan pesanan dan kembali ke dashboard? Kursi yang dipilih akan tersedia kembali.",
                "Batalkan Pesanan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            cleanup();
            selectedSeats.clear();
            navigator.showDashboardView();
        }
    }
}
