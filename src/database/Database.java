package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Membuat koneksi JDBC ke database MySQL lokal aplikasi. */
public class Database {
    // Konfigurasi koneksi dipusatkan agar semua controller memakai sumber yang sama.
    private static final String URL = "jdbc:mysql://localhost:3306/bioskop_mini_db";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getConnection() throws SQLException {
        // Pemanggil bertanggung jawab menutup koneksi setelah transaksi/kueri selesai.
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /** Menghapus jadwal yang sudah lewat lebih dari dua hari beserta data pemesanannya. */
    public static void deleteExpiredSchedules() throws SQLException {
        String deleteSeats = "DELETE bs FROM booking_seats bs " +
                "INNER JOIN bookings b ON b.id = bs.booking_id " +
                "INNER JOIN schedules s ON s.id = b.schedule_id " +
                "WHERE s.show_time < DATE_SUB(NOW(), INTERVAL 2 DAY)";
        String deleteBookings = "DELETE b FROM bookings b " +
                "INNER JOIN schedules s ON s.id = b.schedule_id " +
                "WHERE s.show_time < DATE_SUB(NOW(), INTERVAL 2 DAY)";
        String deleteSchedules = "DELETE FROM schedules WHERE show_time < DATE_SUB(NOW(), INTERVAL 2 DAY)";

        try (Connection connection = getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(deleteSeats);
                statement.executeUpdate(deleteBookings);
                statement.executeUpdate(deleteSchedules);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        }
    }
}
