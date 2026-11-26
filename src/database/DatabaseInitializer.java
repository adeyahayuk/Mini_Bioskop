package database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyiapkan kompatibilitas skema dan data demo aplikasi.
 */
public class DatabaseInitializer {
    private static final String[] STUDIO_SLOTS = {"10:00:00", "13:30:00", "17:00:00", "20:30:00"};

    public void initialize() {
        initialize(true);
    }

    /** Menyiapkan kolom yang diperlukan tanpa mengubah katalog saat aplikasi admin dimulai. */
    public void initializeSchema() {
        initialize(false);
    }

    private void initialize(boolean seedDemoData) {
        try (Connection connection = Database.getConnection(); Statement statement = connection.createStatement()) {
            DatabaseMetaData metadata = connection.getMetaData();
            ensureColumn(metadata, statement, "movies", "genre", "VARCHAR(50) DEFAULT 'Drama'");
            ensureColumn(metadata, statement, "movies", "rating", "VARCHAR(20) DEFAULT 'Rating 4.0/10'");
            ensureColumn(metadata, statement, "movies", "duration", "VARCHAR(20) DEFAULT '2h 00m'");
            ensureColumn(metadata, statement, "movies", "director", "VARCHAR(100) DEFAULT 'Tim produksi'");
            ensureColumn(metadata, statement, "movies", "poster_color", "VARCHAR(20) DEFAULT '#3B4A6B'");
            ensureColumn(metadata, statement, "bookings", "customer_email", "VARCHAR(100) NULL");
            ensureColumn(metadata, statement, "bookings", "booking_date", "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP");
            if (seedDemoData) {
                seedDemoMovies(connection);
                seedDemoSchedules(connection, LocalDate.now());
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Inisialisasi database gagal.", exception);
        }
    }

    private void ensureColumn(DatabaseMetaData metadata, Statement statement, String table,
                              String column, String definition) throws SQLException {
        try (ResultSet columns = metadata.getColumns("bioskop_mini_db", null, table, column)) {
            if (!columns.next())
                statement.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    private void seedDemoMovies(Connection connection) throws SQLException {
        // Film contoh hanya dimasukkan jika ID belum ada; data yang sudah diedit admin tidak ditimpa.
        String[][] movies = {
                {"1", "One for All", "Komedi, Keluarga", "Demo 4.2/10", "1h 45m", "Tim produksi", "Sekelompok teman mencoba menyatukan lingkungan mereka lewat rencana sederhana yang berujung kacau.", "25000", "#E76F51"},
                {"2", "Rafathar", "Komedi, Petualangan", "Demo 4.0/10", "1h 30m", "Bounty Umbara", "Pasangan yang mengadopsi seorang bayi mendapati bahwa anak itu memiliki kemampuan yang tidak biasa.", "25000", "#F4A261"},
                {"3", "Ashiap Man", "Komedi, Aksi", "Demo 3.8/10", "1h 30m", "Atta Halilintar", "Seorang pemuda berusaha menjadi pahlawan bagi kampungnya sambil menghadapi masalah sehari-hari.", "25000", "#2A9D8F"},
                {"4", "Kuntilanak Perawan", "Horor, Komedi", "Demo 3.3/10", "1h 20m", "Nayato Fio Nuala", "Teror misterius mengusik sekelompok anak muda yang berkunjung ke sebuah tempat terpencil.", "25000", "#6A4C93"},
                {"5", "Mr. Bean Kesurupan Depe", "Komedi, Horor", "Demo 2.8/10", "1h 25m", "Film Indonesia", "Situasi kocak berubah menjadi kacau saat sebuah kejadian mistis mengganggu kehidupan seorang penyanyi.", "25000", "#457B9D"},
                {"6", "Pocong Mandi Goyang Pinggul", "Horor, Komedi", "Demo 2.5/10", "1h 20m", "Film Indonesia", "Kisah horor komedi tentang pocong dan warga yang berusaha mengungkap gangguan di kampung mereka.", "25000", "#9B5DE5"}
        };
        String sql = "INSERT INTO movies (id,title,genre,rating,duration,director,description,price,poster_color) VALUES (?,?,?,?,?,?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE id=id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String[] movie : movies) {
                for (int i = 0; i < movie.length; i++) statement.setString(i + 1, movie[i]);
                statement.setInt(1, Integer.parseInt(movie[0]));
                statement.setDouble(8, Double.parseDouble(movie[7]));
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void seedDemoSchedules(Connection connection, LocalDate today) throws SQLException {
        for (int offset = 0; offset <= 1; offset++) {
            LocalDate date = today.plusDays(offset);
            try (PreparedStatement check = connection.prepareStatement("SELECT COUNT(*) FROM schedules WHERE DATE(show_time)=?")) {
                check.setString(1, date.toString());
                try (ResultSet result = check.executeQuery()) {
                    if (result.next() && result.getInt(1) > 0) continue;
                }
            }
            List<Integer> movieIds = new ArrayList<>();
            try (Statement query = connection.createStatement();
                 ResultSet result = query.executeQuery("SELECT id FROM movies WHERE id BETWEEN 1 AND 6 ORDER BY id")) {
                while (result.next()) movieIds.add(result.getInt(1));
            }
            if (movieIds.isEmpty()) continue;
            try (PreparedStatement insert = connection.prepareStatement("INSERT INTO schedules (movie_id,show_time) VALUES (?,?)")) {
                String dateText = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
                for (int slot = 0; slot < STUDIO_SLOTS.length; slot++) {
                    insert.setInt(1, movieIds.get((slot + offset * 2) % movieIds.size()));
                    insert.setString(2, dateText + " " + STUDIO_SLOTS[slot]);
                    insert.addBatch();
                }
                insert.executeBatch();
            }
        }
    }

}
