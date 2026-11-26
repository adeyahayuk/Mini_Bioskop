package model;

/**
 * Ringkasan pemesanan untuk tabel administrasi.
 */
public class BookingSummary {
    private final int id;
    private final String bookingCode, customerName, email, phone, movieTitle, showTime, bookingDate;
    private final double totalPrice;

    public BookingSummary(int id, String bookingCode, String customerName, String email, String phone,
                          String movieTitle, String showTime, double totalPrice, String bookingDate) {
        this.id = id;
        this.bookingCode = bookingCode;
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
        this.movieTitle = movieTitle;
        this.showTime = showTime;
        this.totalPrice = totalPrice;
        this.bookingDate = bookingDate;
    }

    public int getId() {
        return id;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getShowTime() {
        return showTime;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getBookingDate() {
        return bookingDate;
    }
}
