package database;

/**
 * Menyampaikan kegagalan penyimpanan tanpa membocorkan detail JDBC ke view.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
