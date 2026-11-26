package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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
}
