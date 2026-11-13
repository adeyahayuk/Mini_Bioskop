import controller.CinemaController;
import model.Movie;
import model.Schedule;
import view.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * MainApp - Entry Point & Koordinator Navigasi Antarmuka (View Navigator).
 * Menghubungkan arsitektur GUI (View), Database (Database/Model), dan Logika Bisnis (Controller).
 */
public class MainApp extends JFrame implements ViewNavigator {
    // Controller digunakan bersama seluruh layar; QRIS aktif disimpan agar timer dapat dihentikan.
    private CinemaController controller;
    private JPanel mainCardPanel;
    private CardLayout cardLayout;
    private QRISPaymentView currentQRISView;

    public MainApp() {
        controller = new CinemaController();

        setTitle("Bioskop Mini - Pemesanan Tiket");
        setSize(480, 820);
        setMinimumSize(new Dimension(360, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIComponents.COLOR_APP_BG);

        cardLayout = new CardLayout();
        mainCardPanel = new JPanel(cardLayout);
        mainCardPanel.setBackground(UIComponents.COLOR_APP_BG);
        add(mainCardPanel);

        showDashboardView();
    }

    private JScrollPane wrapInScrollPane(JPanel panel) {
        JScrollPane scrollPane = new JScrollPane(new ResponsiveView(panel));
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBackground(UIComponents.COLOR_BG);
        return scrollPane;
    }

    private static class ResponsiveView extends JPanel implements Scrollable {
        ResponsiveView(JPanel content) {
            setLayout(new BorderLayout());
            content.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            add(content, BorderLayout.NORTH);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(400, 700);
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(visibleRect.height - 16, 16);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private void cleanupActiveViews() {
        // Hentikan timer layar lama sebelum navigasi agar callback tidak berjalan setelah layar ditutup.
        if (currentQRISView != null) {
            currentQRISView.cleanup();
            currentQRISView = null;
        }
    }

    private void showView(String name, JPanel view) {
        // Ganti isi CardLayout dan segarkan layout setelah layar baru dipasang.
        mainCardPanel.removeAll();
        mainCardPanel.add(wrapInScrollPane(view), name);
        cardLayout.show(mainCardPanel, name);
        mainCardPanel.revalidate();
        mainCardPanel.repaint();
    }

    // =========================================================================
    // IMPLEMENTASI VIEW NAVIGATOR (Perpindahan Antar Layar)
    // =========================================================================

    @Override
    public void showDashboardView() {
        cleanupActiveViews();
        DashboardView view = new DashboardView(controller, this);
        showView("DashboardView", view);
    }

    @Override
    public void showMovieDetailView(Movie movie, Schedule preselectedSchedule) {
        cleanupActiveViews();
        MovieDetailView view = new MovieDetailView(movie, preselectedSchedule, controller, this);
        showView("DetailView", view);
    }

    @Override
    public void showChooseSeatsView(Movie movie, Schedule schedule) {
        cleanupActiveViews();
        ChooseSeatsView view = new ChooseSeatsView(movie, schedule, controller, this);
        showView("SeatView", view);
    }

    @Override
    public void showCheckoutView(Movie movie, Schedule schedule, List<Integer> selectedSeats) {
        cleanupActiveViews();
        CheckoutView view = new CheckoutView(movie, schedule, selectedSeats, this);
        showView("CheckoutView", view);
    }

    @Override
    public void showQRISPaymentView(Movie movie, Schedule schedule, List<Integer> selectedSeats, String name, String email, String phone) {
        cleanupActiveViews();
        currentQRISView = new QRISPaymentView(movie, schedule, selectedSeats, name, email, phone, controller, this);
        showView("QRISView", currentQRISView);
    }

    @Override
    public void showPaymentSuccessView(String bookingCode, String customerName, Movie movie, Schedule schedule, List<Integer> seats) {
        cleanupActiveViews();
        PaymentSuccessView view = new PaymentSuccessView(bookingCode, customerName, movie, schedule, seats, this);
        showView("PaymentSuccessView", view);
    }

    @Override
    public void showETicketView(String bookingCode, String customerName, Movie movie, Schedule schedule, List<Integer> seats) {
        cleanupActiveViews();
        ETicketView view = new ETicketView(bookingCode, customerName, movie, schedule, seats, this);
        showView("TicketView", view);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new MainApp().setVisible(true);
        });
    }
}
