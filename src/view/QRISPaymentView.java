package view;

import controller.BookingController;
import model.Booking;
import model.Customer;
import database.DataAccessException;
import model.Movie;
import model.Schedule;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Layar pembayaran demo QRIS dan pengelola pembatalan atau kedaluwarsa pesanan.
 */
public class QRISPaymentView extends BaseView {
    // Data pesanan diteruskan sampai transaksi disimpan setelah tombol demo bayar ditekan.
    private Movie movie;
    private Schedule schedule;
    private List<Integer> selectedSeats;
    private Customer customer;
    private BookingController controller;
    private QRISPanel qrisPanel;

    public QRISPaymentView(Movie movie, Schedule schedule, List<Integer> selectedSeats,
                           Customer customer,
                           BookingController controller, ViewNavigator navigator) {
        super(navigator);
        this.movie = movie;
        this.schedule = schedule;
        this.selectedSeats = selectedSeats;
        this.customer = customer;
        this.controller = controller;
        init();
    }

    @Override
    protected String getTitle() {
        return "Pembayaran QRIS";
    }

    @Override
    protected Runnable getBackAction() {
        return () -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Batalkan proses pembayaran ini?\nKursi yang dipilih akan dibatalkan.",
                    "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                cleanup();
                selectedSeats.clear();
                navigator.showDashboardView();
            }
        };
    }

    @Override
    protected void buildContent(JPanel contentPanel) {
        double total = controller.calculateTotal(movie, selectedSeats);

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

        // 1. Schedule Card
        JPanel schedCard = UIComponents.createScheduleCard(movie, schedule);
        contentPanel.add(schedCard);
        contentPanel.add(Box.createVerticalStrut(8));

        // 2. Info Pemesan
        JTextArea lblOrderFor = new JTextArea("Pemesanan atas nama " + customer.getName() + " • " + customer.getPhone());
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
            // Data baru dipersistenkan pada langkah ini, setelah pengguna menyelesaikan demo bayar.
            try {
                Booking booking = controller.processBooking(schedule.getId(), customer, selectedSeats, total);
                if (qrisPanel != null) qrisPanel.stopTimer();
                navigator.showPaymentSuccessView(booking.getCode(), customer.getName(), movie, schedule, selectedSeats);
            } catch (DataAccessException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(), "Pemesanan gagal", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(), "Kursi tidak tersedia", JOptionPane.WARNING_MESSAGE);
            }
        });
        contentPanel.add(btnBayarSukses);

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
