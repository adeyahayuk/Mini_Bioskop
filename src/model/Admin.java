package model;

/** Data identitas admin yang berhasil diambil dari penyimpanan. */
public class Admin {
    // Nilai final merepresentasikan data admin yang tidak berubah selama sesi UI.
    private final int id;
    private final String username;
    private final String password;

    public Admin(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
