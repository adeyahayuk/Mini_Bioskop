package controller;

import dao.BookingDAO;
import database.DataConflictException;
import model.BookingSummary;
import model.Booking;
import model.Customer;
import model.Movie;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Validasi dan aturan bisnis pemesanan.
 */
public class BookingController {
    public static final int SEAT_COUNT = 30;
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{8,15}$");
    private final BookingDAO bookingDAO;

    public BookingController() {
        this(new BookingDAO());
    }

    public BookingController(BookingDAO bookingDAO) {
        this.bookingDAO = bookingDAO;
    }

    public List<Integer> getBookedSeats(int scheduleId) {
        return bookingDAO.findBookedSeats(scheduleId);
    }

    public double calculateTotal(Movie movie, List<Integer> seats) {
        if (movie == null || seats == null || seats.isEmpty())
            throw new IllegalArgumentException("Pilih film dan minimal satu kursi.");
        return movie.getPrice() * seats.size();
    }

    public void validateCustomer(Customer customer) {
        if (customer == null || blank(customer.getName()) || blank(customer.getEmail()) || blank(customer.getPhone()))
            throw new IllegalArgumentException("Harap lengkapi semua data identitas terlebih dahulu.");
        if (!EMAIL.matcher(customer.getEmail().trim()).matches())
            throw new IllegalArgumentException("Format email tidak valid.");
        if (!PHONE.matcher(customer.getPhone().trim()).matches())
            throw new IllegalArgumentException("Nomor telepon harus terdiri dari 8-15 digit (opsional diawali +).");
    }

    public Booking processBooking(int scheduleId, Customer customer, List<Integer> seats, double total) {
        validateCustomer(customer);
        if (seats == null || seats.isEmpty()) throw new IllegalArgumentException("Pilih minimal satu kursi.");
        for (Integer seat : seats)
            if (seat == null || seat < 1 || seat > SEAT_COUNT)
                throw new IllegalArgumentException("Nomor kursi tidak valid.");
        try {
            return bookingDAO.create(scheduleId, customer, seats, total);
        } catch (DataConflictException exception) {
            throw new IllegalArgumentException(exception.getMessage(), exception);
        }
    }

    public List<BookingSummary> getBookings() {
        return bookingDAO.findAll();
    }

    public void deleteBooking(int id) {
        bookingDAO.delete(id);
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
