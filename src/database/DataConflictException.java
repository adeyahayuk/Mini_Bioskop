package database;

/** Menandai konflik data yang ditemukan saat transaksi, bukan kegagalan koneksi SQL. */
public class DataConflictException extends RuntimeException {
    public DataConflictException(String message) {
        super(message);
    }
}
