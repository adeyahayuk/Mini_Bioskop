package controller;

import dao.AdminDAO;
import model.Admin;

/**
 * Aturan autentikasi admin.
 */
public class AuthController {
    private final AdminDAO adminDAO;

    public AuthController() {
        this(new AdminDAO());
    }

    public AuthController(AdminDAO adminDAO) {
        this.adminDAO = adminDAO;
    }

    public Admin authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty())
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        return adminDAO.findByCredentials(username.trim(), password);
    }
}
