package controller;

import database.Database;
import model.Admin;
import model.Movie;
import model.Schedule;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Menyediakan operasi administrasi dan akses data melalui database. */
public class AdminController {
    /** Menambahkan kolom tanggal pemesanan untuk mendukung database versi lama. */
    private void ensureBookingDateColumn(Connection connection) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, "bookings", "booking_date")) {
            if (!columns.next()) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "ALTER TABLE bookings ADD COLUMN booking_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP")) {
                    statement.executeUpdate();
                }
            }
        }
    }

    public Admin authenticate(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password FROM admins WHERE username = ? AND password = ?";
        try (Connection connection = Database.getConnection()) {
            ensureBookingDateColumn(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Admin(result.getInt("id"), result.getString("username"),
                            result.getString("password"));
                }
            }
            }
        }
        return null;
    }

    public List<Movie> getMovies() throws SQLException {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT id, title, genre, rating, duration, director, description, price, poster_color " +
                "FROM movies ORDER BY title";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                movies.add(new Movie(result.getInt("id"), result.getString("title"),
                        result.getString("genre"), result.getString("rating"),
                        result.getString("duration"), result.getString("director"),
                        result.getString("description"), result.getDouble("price"),
                        result.getString("poster_color")));
            }
        }
        return movies;
    }

    public void addMovie(Movie movie) throws SQLException {
        String sql = "INSERT INTO movies (title, genre, rating, duration, director, description, price, poster_color) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindMovie(statement, movie, false);
            statement.executeUpdate();
        }
    }

    public void updateMovie(Movie movie) throws SQLException {
        String sql = "UPDATE movies SET title = ?, genre = ?, rating = ?, duration = ?, director = ?, " +
                "description = ?, price = ?, poster_color = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindMovie(statement, movie, true);
            statement.executeUpdate();
        }
    }

    /** Mengikat kolom film dengan urutan parameter yang dipakai query INSERT/UPDATE. */
    private void bindMovie(PreparedStatement statement, Movie movie, boolean includeId) throws SQLException {
        statement.setString(1, movie.getTitle());
        statement.setString(2, movie.getGenre());
        statement.setString(3, movie.getRating());
        statement.setString(4, movie.getDuration());
        statement.setString(5, movie.getDirector());
        statement.setString(6, movie.getDescription());
        statement.setDouble(7, movie.getPrice());
        statement.setString(8, movie.getPosterColor());
        if (includeId) {
            statement.setInt(9, movie.getId());
        }
    }

    public void deleteMovie(int movieId) throws SQLException {
        String sql = "DELETE FROM movies WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, movieId);
            statement.executeUpdate();
        }
    }

    public List<AdminSchedule> getSchedules() throws SQLException {
        Database.deleteExpiredSchedules();
        List<AdminSchedule> schedules = new ArrayList<>();
        String sql = "SELECT s.id, s.movie_id, s.show_time, m.title FROM schedules s " +
                "LEFT JOIN movies m ON m.id = s.movie_id ORDER BY s.show_time";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Schedule schedule = new Schedule(result.getInt("id"), result.getInt("movie_id"),
                        result.getString("show_time"));
                schedules.add(new AdminSchedule(schedule, result.getString("title")));
            }
        }
        return schedules;
    }

    public void addSchedule(int movieId, LocalDateTime showTime) throws SQLException {
        if (showTime == null || !Schedule.STUDIO_SLOTS.contains(showTime.toLocalTime())) {
            throw new IllegalArgumentException("Jam tayang harus 10.00, 13.30, 17.00, atau 20.30.");
        }

        LocalDateTime slotEnd = showTime.plusMinutes(1);
        String checkSql = "SELECT id FROM schedules WHERE show_time >= ? AND show_time < ? LIMIT 1 FOR UPDATE";
        String sql = "INSERT INTO schedules (movie_id, show_time) VALUES (?, ?)";
        try (Connection connection = Database.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (PreparedStatement check = connection.prepareStatement(checkSql)) {
                check.setTimestamp(1, Timestamp.valueOf(showTime));
                check.setTimestamp(2, Timestamp.valueOf(slotEnd));
                try (ResultSet result = check.executeQuery()) {
                    if (result.next()) {
                        throw new IllegalArgumentException("Slot pukul " +
                                showTime.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH.mm")) +
                                " pada tanggal " + showTime.toLocalDate() + " sudah terisi.");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, movieId);
                    statement.setTimestamp(2, Timestamp.valueOf(showTime));
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        }
    }

    public void deleteSchedule(int scheduleId) throws SQLException {
        String sql = "DELETE FROM schedules WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, scheduleId);
            statement.executeUpdate();
        }
    }

    public List<Integer> getBookedSeats(int scheduleId) throws SQLException {
        List<Integer> seats = new ArrayList<>();
        String sql = "SELECT bs.seat_number FROM booking_seats bs " +
                "INNER JOIN bookings b ON b.id = bs.booking_id WHERE b.schedule_id = ? ORDER BY bs.seat_number";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, scheduleId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    seats.add(result.getInt("seat_number"));
                }
            }
        }
        return seats;
    }

    public List<BookingInfo> getBookings() throws SQLException {
        List<BookingInfo> bookings = new ArrayList<>();
        String sql = "SELECT b.id, b.booking_code, b.customer_name, b.customer_email, b.customer_phone, " +
                "m.title, s.show_time, b.total_price, b.booking_date " +
                "FROM bookings b LEFT JOIN schedules s ON s.id = b.schedule_id " +
                "LEFT JOIN movies m ON m.id = s.movie_id ORDER BY b.booking_date DESC";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                bookings.add(new BookingInfo(result.getInt("id"), result.getString("booking_code"),
                        result.getString("customer_name"), result.getString("customer_email"),
                        result.getString("customer_phone"), result.getString("title"),
                        result.getString("show_time"), result.getDouble("total_price"),
                        result.getString("booking_date")));
            }
        }
        return bookings;
    }

    public void deleteBooking(int bookingId) throws SQLException {
        String deleteSeats = "DELETE FROM booking_seats WHERE booking_id = ?";
        String deleteBooking = "DELETE FROM bookings WHERE id = ?";
        try (Connection connection = Database.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (PreparedStatement seatsStatement = connection.prepareStatement(deleteSeats);
                 PreparedStatement bookingStatement = connection.prepareStatement(deleteBooking)) {
                // Hapus rincian kursi dan pemesanan dalam satu transaksi agar konsisten.
                seatsStatement.setInt(1, bookingId);
                seatsStatement.executeUpdate();
                bookingStatement.setInt(1, bookingId);
                bookingStatement.executeUpdate();
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        }
    }

    public static final class AdminSchedule {
        /** Jadwal beserta judul film untuk ditampilkan di daftar administrasi. */
        private final Schedule schedule;
        private final String movieTitle;

        public AdminSchedule(Schedule schedule, String movieTitle) {
            this.schedule = schedule;
            this.movieTitle = movieTitle == null ? "(film dihapus)" : movieTitle;
        }

        public Schedule getSchedule() {
            return schedule;
        }

        public String getMovieTitle() {
            return movieTitle;
        }

        @Override
        public String toString() {
            return movieTitle + " — " + schedule.getFormattedDate() + " " + schedule.getFormattedTime();
        }
    }

    public static final class BookingInfo {
        /** Salinan data pemesanan yang dibutuhkan tabel admin, bukan entitas database aktif. */
        private final int id;
        private final String bookingCode;
        private final String customerName;
        private final String email;
        private final String phone;
        private final String movieTitle;
        private final String showTime;
        private final double totalPrice;
        private final String bookingDate;

        public BookingInfo(int id, String bookingCode, String customerName, String email, String phone,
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

        public int getId() { return id; }
        public String getBookingCode() { return bookingCode; }
        public String getCustomerName() { return customerName; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getMovieTitle() { return movieTitle; }
        public String getShowTime() { return showTime; }
        public double getTotalPrice() { return totalPrice; }
        public String getBookingDate() { return bookingDate; }
    }
}
