-- Menyiapkan akun admin awal untuk mengakses dashboard pengelolaan.
USE bioskop_mini_db;

-- Kredensial contoh hanya ditambahkan jika username belum tersedia.
CREATE TABLE IF NOT EXISTS admins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

INSERT IGNORE INTO admins (username, password) VALUES ('admin', 'admin123');
