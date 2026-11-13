package controller;

import database.Database;
import model.Movie;
import model.Schedule;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Mengelola katalog, jadwal, ketersediaan kursi, dan proses pemesanan pelanggan. */
public class CinemaController {

    // =====================================================================
    // Satu studio menggunakan slot berjarak 3,5 jam untuk mencegah jadwal bertabrakan.
    // =====================================================================
    private static final String[] STUDIO_SLOTS = {"10:00:00", "13:30:00", "17:00:00", "20:30:00"};

    public CinemaController() {
        // Menyiapkan kolom tambahan dan data demo saat controller dibuat.
        ensureDatabaseTablesAndSchedules();
    }

    /**
     * Memastikan struktur database memiliki kolom yang diperlukan
     * dan jadwal terisi otomatis (berdasarkan slot studio eksklusif).
     */
    public void ensureDatabaseTablesAndSchedules() {
        try {
            Database.deleteExpiredSchedules();
            try (Connection conn = Database.getConnection();
                 Statement stmt = conn.createStatement()) {

                DatabaseMetaData meta = conn.getMetaData();
                ensureColumn(meta, stmt, "movies", "genre", "VARCHAR(50) DEFAULT 'Drama'");
                ensureColumn(meta, stmt, "movies", "rating", "VARCHAR(20) DEFAULT 'Rating 4.0/10'");
                ensureColumn(meta, stmt, "movies", "duration", "VARCHAR(20) DEFAULT '2h 00m'");
                ensureColumn(meta, stmt, "movies", "director", "VARCHAR(100) DEFAULT 'Tim produksi'");
                ensureColumn(meta, stmt, "movies", "poster_color", "VARCHAR(20) DEFAULT '#3B4A6B'");
                ensureColumn(meta, stmt, "bookings", "customer_email", "VARCHAR(100) NULL");

                seedDemoMovies(conn);
                refreshDemoSchedules(conn, LocalDate.now());
            }
        } catch (SQLException e) {
            System.err.println("Database initialization warning: " + e.getMessage());
        }
    }

    private void ensureColumn(DatabaseMetaData meta, Statement stmt, String table, String column, String definition)
            throws SQLException {
        try (ResultSet columns = meta.getColumns("bioskop_mini", null, table, column)) {
            if (!columns.next()) {
                stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        }
    }

    private void seedDemoMovies(Connection conn) throws SQLException {
        String[][] movies = {
                {"1", "One for All", "Komedi, Keluarga", "Demo 4.2/10", "1h 45m", "Tim produksi",
                        "Sekelompok teman mencoba menyatukan lingkungan mereka lewat rencana sederhana yang berujung kacau.", "25000", "#E76F51"},
                {"2", "Rafathar", "Komedi, Petualangan", "Demo 4.0/10", "1h 30m", "Bounty Umbara",
                        "Pasangan yang mengadopsi seorang bayi mendapati bahwa anak itu memiliki kemampuan yang tidak biasa.", "25000", "#F4A261"},
                {"3", "Ashiap Man", "Komedi, Aksi", "Demo 3.8/10", "1h 30m", "Atta Halilintar",
                        "Seorang pemuda berusaha menjadi pahlawan bagi kampungnya sambil menghadapi masalah sehari-hari.", "25000", "#2A9D8F"},
                {"4", "Kuntilanak Perawan", "Horor, Komedi", "Demo 3.3/10", "1h 20m", "Nayato Fio Nuala",
                        "Teror misterius mengusik sekelompok anak muda yang berkunjung ke sebuah tempat terpencil.", "25000", "#6A4C93"},
                {"5", "Mr. Bean Kesurupan Depe", "Komedi, Horor", "Demo 2.8/10", "1h 25m", "Film Indonesia",
                        "Situasi kocak berubah menjadi kacau saat sebuah kejadian mistis mengganggu kehidupan seorang penyanyi.", "25000", "#457B9D"},
                {"6", "Pocong Mandi Goyang Pinggul", "Horor, Komedi", "Demo 2.5/10", "1h 20m", "Film Indonesia",
                        "Kisah horor komedi tentang pocong dan warga yang berusaha mengungkap gangguan di kampung mereka.", "25000", "#9B5DE5"}
        };
        String sql = "INSERT INTO movies (id, title, genre, rating, duration, director, description, price, poster_color) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE " +
                "title=VALUES(title), genre=VALUES(genre), rating=VALUES(rating), duration=VALUES(duration), " +
                "director=VALUES(director), description=VALUES(description), price=VALUES(price), poster_color=VALUES(poster_color)";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            for (String[] movie : movies) {
                pst.setInt(1, Integer.parseInt(movie[0]));
                pst.setString(2, movie[1]);
                pst.setString(3, movie[2]);
                pst.setString(4, movie[3]);
                pst.setString(5, movie[4]);
                pst.setString(6, movie[5]);
                pst.setString(7, movie[6]);
                pst.setDouble(8, Double.parseDouble(movie[7]));
                pst.setString(9, movie[8]);
                pst.addBatch();
            }
            pst.executeBatch();
        }
    }

    private void refreshDemoSchedules(Connection conn, LocalDate today) throws SQLException {
        // Jadwal hanya dibuat untuk hari ini dan besok jika tanggal tersebut masih kosong.
        for (int dayOffset = 0; dayOffset <= 1; dayOffset++) {
            LocalDate date = today.plusDays(dayOffset);
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT COUNT(*) FROM schedules WHERE DATE(show_time) = ?")) {
                check.setString(1, date.toString());
                try (ResultSet result = check.executeQuery()) {
                    if (result.next() && result.getInt(1) > 0) continue;
                }
            }
            seedDemoSchedulesForDate(conn, date, dayOffset);
        }
    }

    /** Isi jadwal demo hanya pada tanggal yang belum memiliki jadwal. */
    private void seedDemoSchedulesForDate(Connection conn, LocalDate date, int dayOffset) throws SQLException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String sql = "INSERT INTO schedules (movie_id, show_time) VALUES (?, ?)";

        List<Integer> movieIds = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id FROM movies WHERE id BETWEEN 1 AND 6 ORDER BY id")) {
            while (rs.next()) { movieIds.add(rs.getInt("id")); }
        }
        if (movieIds.isEmpty()) return;

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            String dateStr = date.format(fmt);
            for (int slotIdx = 0; slotIdx < STUDIO_SLOTS.length; slotIdx++) {
                int movieIdx = (slotIdx + dayOffset * 2) % movieIds.size();
                pst.setInt(1, movieIds.get(movieIdx));
                pst.setString(2, dateStr + " " + STUDIO_SLOTS[slotIdx]);
                pst.addBatch();
            }
            pst.executeBatch();
        }
    }

    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM movies ORDER BY id")) {
            ResultSetMetaData rsMeta = rs.getMetaData();
            // Fallback memungkinkan pembacaan tetap jalan pada skema yang belum diperbarui.
            boolean hasGenre = false, hasRating = false, hasDuration = false, hasDirector = false, hasPosterColor = false;
            for (int i = 1; i <= rsMeta.getColumnCount(); i++) {
                String col = rsMeta.getColumnName(i).toLowerCase();
                if (col.equals("genre")) hasGenre = true;
                if (col.equals("rating")) hasRating = true;
                if (col.equals("duration")) hasDuration = true;
                if (col.equals("director")) hasDirector = true;
                if (col.equals("poster_color")) hasPosterColor = true;
            }

            while (rs.next()) {
                int id = rs.getInt("id");
                String title = rs.getString("title");
                String desc = rs.getString("description");
                double price = rs.getDouble("price");
                String genre = hasGenre ? rs.getString("genre") : "Action, Sci-Fi";
                String rating = hasRating ? rs.getString("rating") : "IMDb 8.0";
                String duration = hasDuration ? rs.getString("duration") : "2h 15 min";
                String director = hasDirector ? rs.getString("director") : "Director";
                String posterColor = hasPosterColor ? rs.getString("poster_color") : "#3B4A6B";
                if (posterColor == null) posterColor = "#3B4A6B";

                movies.add(new Movie(id, title, genre, rating, duration, director, desc, price, posterColor));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return movies;
    }

    public Movie getMovieById(int movieId) {
        for (Movie m : getAllMovies()) {
            if (m.getId() == movieId) return m;
        }
        return null;
    }

    /** Mengambil seluruh jadwal mendatang untuk film, termasuk jadwal yang dibuat admin. */
    public List<Schedule> getSchedulesByMovie(int movieId) {
        List<Schedule> schedules = new ArrayList<>();
        String query = "SELECT * FROM schedules WHERE movie_id = ? AND show_time >= NOW() ORDER BY show_time ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, movieId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                schedules.add(new Schedule(rs.getInt("id"), rs.getInt("movie_id"), rs.getString("show_time")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return schedules;
    }

    /** Jadwal mendatang pada tanggal tertentu. */
    public List<Schedule> getSchedulesByDate(LocalDate date) {
        List<Schedule> schedules = new ArrayList<>();
        // Tanggal lampau tidak perlu dikirim sebagai kueri jadwal tayang.
        if (date.isBefore(LocalDate.now())) return schedules;

        String query = "SELECT * FROM schedules WHERE DATE(show_time) = ? AND show_time >= NOW() ORDER BY show_time ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, date.toString());
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                schedules.add(new Schedule(rs.getInt("id"), rs.getInt("movie_id"), rs.getString("show_time")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return schedules;
    }

    /**
     * Jadwal film tertentu pada tanggal tertentu.
     */
    public List<Schedule> getSchedulesByMovieAndDate(int movieId, LocalDate date) {
        List<Schedule> schedules = new ArrayList<>();
        // Tanggal lampau tidak memiliki jadwal yang dapat dipesan.
        if (date.isBefore(LocalDate.now())) return schedules;

        String query = "SELECT * FROM schedules WHERE movie_id = ? AND DATE(show_time) = ? " +
                "AND show_time >= NOW() ORDER BY show_time ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, movieId);
            pst.setString(2, date.toString());
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                schedules.add(new Schedule(rs.getInt("id"), rs.getInt("movie_id"), rs.getString("show_time")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return schedules;
    }

    public List<LocalDate> getUpcomingScheduleDates() {
        List<LocalDate> dates = new ArrayList<>();
        String query = "SELECT DISTINCT DATE(show_time) AS show_date FROM schedules " +
                "WHERE show_time >= NOW() ORDER BY show_date ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                dates.add(rs.getDate("show_date").toLocalDate());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dates;
    }

    public List<Integer> getBookedSeats(int scheduleId) {
        List<Integer> booked = new ArrayList<>();
        String query = "SELECT seat_number FROM booking_seats bs JOIN bookings b ON bs.booking_id = b.id WHERE b.schedule_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, scheduleId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) { booked.add(rs.getInt("seat_number")); }
        } catch (SQLException e) { e.printStackTrace(); }
        return booked;
    }

    public String processBooking(int scheduleId, String name, String phone, List<Integer> seats, double totalPrice) {
        return processBooking(scheduleId, name, "-", phone, seats, totalPrice);
    }

    public String processBooking(int scheduleId, String name, String email, String phone, List<Integer> seats, double totalPrice) {
        // Satu kode dipakai pada tiket dan catatan pesanan untuk pelacakan.
        String bookingCode = "TIX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String insertBooking = "INSERT INTO bookings (schedule_id, customer_name, customer_email, customer_phone, booking_code, total_price) VALUES (?, ?, ?, ?, ?, ?)";
        String insertSeat = "INSERT INTO booking_seats (booking_id, seat_number) VALUES (?, ?)";

        try (Connection conn = Database.getConnection()) {
            // Simpan pesanan dan semua kursinya sebagai satu kesatuan transaksi.
            conn.setAutoCommit(false);

            PreparedStatement pst1 = conn.prepareStatement(insertBooking, Statement.RETURN_GENERATED_KEYS);
            pst1.setInt(1, scheduleId);
            pst1.setString(2, name);
            pst1.setString(3, email);
            pst1.setString(4, phone);
            pst1.setString(5, bookingCode);
            pst1.setDouble(6, totalPrice);
            pst1.executeUpdate();

            ResultSet rs = pst1.getGeneratedKeys();
            if (rs.next()) {
                int bookingId = rs.getInt(1);
                PreparedStatement pst2 = conn.prepareStatement(insertSeat);
                // Setiap kursi mengacu ke ID pemesanan yang baru dibuat.
                for (int seat : seats) {
                    pst2.setInt(1, bookingId);
                    pst2.setInt(2, seat);
                    pst2.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookingCode;
    }
}
