package dao;

import database.DataAccessException;
import database.Database;
import model.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Query autentikasi administrator.
 */
public class AdminDAO {
    public Admin findByCredentials(String username, String password) {
        String sql = "SELECT id,username,password FROM admins WHERE username=? AND password=?";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, username);
            s.setString(2, password);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? new Admin(r.getInt("id"), r.getString("username"), r.getString("password")) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Autentikasi admin gagal.", e);
        }
    }
}
