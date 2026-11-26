package dao;

import database.DataAccessException;
import database.DataConflictException;
import database.Database;
import model.BookingSummary;
import model.Booking;
import model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

/**
 * Query dan transaksi penyimpanan pesanan serta kursinya.
 */
public class BookingDAO {
    public List<Integer> findBookedSeats(int scheduleId) {
        List<Integer> seats = new ArrayList<>();
        String sql = "SELECT bs.seat_number FROM booking_seats bs JOIN bookings b ON b.id=bs.booking_id WHERE b.schedule_id=? ORDER BY bs.seat_number";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, scheduleId);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) seats.add(r.getInt("seat_number"));
            }
            return seats;
        } catch (SQLException e) {
            throw new DataAccessException("Status kursi tidak dapat dimuat.", e);
        }
    }

    public Booking create(int scheduleId, Customer customer, List<Integer> seats, double total) {
        String code = "TIX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        int bookingId = 0;
        try (Connection c = Database.getConnection()) {
            boolean previous = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                // Kunci jadwal yang sama agar dua transaksi tidak dapat memesan kursi yang sama bersamaan.
                try (PreparedStatement scheduleLock = c.prepareStatement("SELECT id FROM schedules WHERE id=? FOR UPDATE")) {
                    scheduleLock.setInt(1, scheduleId);
                    try (ResultSet schedule = scheduleLock.executeQuery()) {
                        if (!schedule.next()) throw new DataConflictException("Jadwal tidak lagi tersedia.");
                    }
                }
                try (PreparedStatement occupied = c.prepareStatement(
                        "SELECT bs.seat_number FROM booking_seats bs JOIN bookings b ON b.id=bs.booking_id WHERE b.schedule_id=?")) {
                    occupied.setInt(1, scheduleId);
                    try (ResultSet result = occupied.executeQuery()) {
                        while (result.next()) {
                            if (seats.contains(result.getInt("seat_number")))
                                throw new DataConflictException("Salah satu kursi baru saja dipesan. Kembali dan pilih kursi lain.");
                        }
                    }
                }
                try (PreparedStatement insert = c.prepareStatement("INSERT INTO bookings (schedule_id,customer_name,customer_email,customer_phone,booking_code,total_price) VALUES (?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    insert.setInt(1, scheduleId);
                    insert.setString(2, customer.getName());
                    insert.setString(3, customer.getEmail());
                    insert.setString(4, customer.getPhone());
                    insert.setString(5, code);
                    insert.setDouble(6, total);
                    insert.executeUpdate();
                    try (ResultSet keys = insert.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("ID pemesanan tidak dikembalikan database.");
                        bookingId = keys.getInt(1);
                        try (PreparedStatement seatInsert = c.prepareStatement("INSERT INTO booking_seats (booking_id,seat_number) VALUES (?,?)")) {
                            for (int seat : seats) {
                                seatInsert.setInt(1, bookingId);
                                seatInsert.setInt(2, seat);
                                seatInsert.addBatch();
                            }
                            seatInsert.executeBatch();
                        }
                    }
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(previous);
            }
            return new Booking(bookingId, code, scheduleId, customer, seats, total, LocalDateTime.now());
        } catch (SQLException e) {
            throw new DataAccessException("Pemesanan tidak dapat disimpan.", e);
        }
    }

    public List<BookingSummary> findAll() {
        List<BookingSummary> rows = new ArrayList<>();
        String sql = "SELECT b.id,b.booking_code,b.customer_name,b.customer_email,b.customer_phone,m.title,s.show_time,b.total_price,b.booking_date " +
                "FROM bookings b LEFT JOIN schedules s ON s.id=b.schedule_id LEFT JOIN movies m ON m.id=s.movie_id ORDER BY b.booking_date DESC";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql); ResultSet r = s.executeQuery()) {
            while (r.next())
                rows.add(new BookingSummary(r.getInt("id"), r.getString("booking_code"), r.getString("customer_name"),
                        r.getString("customer_email"), r.getString("customer_phone"), r.getString("title"), r.getString("show_time"),
                        r.getDouble("total_price"), r.getString("booking_date")));
            return rows;
        } catch (SQLException e) {
            throw new DataAccessException("Daftar pemesanan tidak dapat dimuat.", e);
        }
    }

    public void delete(int bookingId) {
        try (Connection c = Database.getConnection()) {
            boolean previous = c.getAutoCommit();
            c.setAutoCommit(false);
            try (PreparedStatement seats = c.prepareStatement("DELETE FROM booking_seats WHERE booking_id=?");
                 PreparedStatement booking = c.prepareStatement("DELETE FROM bookings WHERE id=?")) {
                seats.setInt(1, bookingId);
                seats.executeUpdate();
                booking.setInt(1, bookingId);
                booking.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(previous);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Pemesanan tidak dapat dihapus.", e);
        }
    }
}
