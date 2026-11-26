package view;

import model.Movie;
import model.Schedule;
import model.Customer;
import java.util.List;

/**
 * Interface navigasi untuk memisahkan logika perpindahan layar antar View
 * dari implementasi JFrame utama (Loose Coupling).
 */
public interface ViewNavigator {
    // Tiap metode membawa konteks yang dibutuhkan layar tujuan untuk melanjutkan pemesanan.
    void showDashboardView();
    void showMovieDetailView(Movie movie, Schedule preselectedSchedule);
    void showChooseSeatsView(Movie movie, Schedule schedule);
    void showCheckoutView(Movie movie, Schedule schedule, List<Integer> selectedSeats);
    void showQRISPaymentView(Movie movie, Schedule schedule, List<Integer> selectedSeats, Customer customer);
    void showPaymentSuccessView(String bookingCode, String customerName, Movie movie, Schedule schedule, List<Integer> seats);
    void showETicketView(String bookingCode, String customerName, Movie movie, Schedule schedule, List<Integer> seats);
}
