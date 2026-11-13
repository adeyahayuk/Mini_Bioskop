-- Skrip inisialisasi skema dan data demo untuk alur pemesanan tiket.
CREATE DATABASE IF NOT EXISTS bioskop_mini_db;
USE bioskop_mini_db;

-- Katalog film beserta metadata yang ditampilkan pada halaman pelanggan.
-- Tabel Film
CREATE TABLE IF NOT EXISTS movies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    genre VARCHAR(50) DEFAULT 'Action',
    rating VARCHAR(20) DEFAULT 'IMDb 8.0',
    duration VARCHAR(20) DEFAULT '2h 15m',
    director VARCHAR(100) DEFAULT 'Director Name',
    description TEXT,
    poster_color VARCHAR(20) DEFAULT '#3B4A6B',
    price DECIMAL(10,2) NOT NULL
);

-- Slot tayang; penghapusan film turut menghapus jadwal terkait.
-- Tabel Jadwal Film
CREATE TABLE IF NOT EXISTS schedules (
    id INT AUTO_INCREMENT PRIMARY KEY,
    movie_id INT,
    show_time DATETIME,
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE
);

-- Identitas pelanggan dan total transaksi untuk setiap jadwal.
-- Tabel Pemesanan
CREATE TABLE IF NOT EXISTS bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    schedule_id INT,
    customer_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(100),
    customer_phone VARCHAR(20) NOT NULL,
    booking_code VARCHAR(20) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (schedule_id) REFERENCES schedules(id) ON DELETE CASCADE
);

-- Satu baris per kursi agar kursi terpesan dapat dicari berdasarkan pemesanan.
-- Tabel Kursi yang dipesan (1 Studio, Maks 30 Kursi)
CREATE TABLE IF NOT EXISTS booking_seats (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT,
    seat_number INT NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

-- Data contoh awal; ID yang sama diperbarui saat skrip dijalankan ulang.
-- --- Data Dummy Film ---
INSERT INTO movies (id, title, genre, rating, duration, director, description, price) VALUES
(1, 'One for All', 'Komedi, Keluarga', 'Demo 4.2/10', '1h 45m', 'Tim produksi', 'Sekelompok teman mencoba menyatukan lingkungan mereka lewat rencana sederhana yang berujung kacau.', 25000),
(2, 'Rafathar', 'Komedi, Petualangan', 'Demo 4.0/10', '1h 30m', 'Bounty Umbara', 'Pasangan yang mengadopsi seorang bayi mendapati bahwa anak itu memiliki kemampuan yang tidak biasa.', 25000),
(3, 'Ashiap Man', 'Komedi, Aksi', 'Demo 3.8/10', '1h 30m', 'Atta Halilintar', 'Seorang pemuda berusaha menjadi pahlawan bagi kampungnya sambil menghadapi masalah sehari-hari.', 25000),
(4, 'Kuntilanak Perawan', 'Horor, Komedi', 'Demo 3.3/10', '1h 20m', 'Nayato Fio Nuala', 'Teror misterius mengusik sekelompok anak muda yang berkunjung ke sebuah tempat terpencil.', 25000),
(5, 'Mr. Bean Kesurupan Depe', 'Komedi, Horor', 'Demo 2.8/10', '1h 25m', 'Film Indonesia', 'Situasi kocak berubah menjadi kacau saat sebuah kejadian mistis mengganggu kehidupan seorang penyanyi.', 25000),
(6, 'Pocong Mandi Goyang Pinggul', 'Horor, Komedi', 'Demo 2.5/10', '1h 20m', 'Film Indonesia', 'Kisah horor komedi tentang pocong dan warga yang berusaha mengungkap gangguan di kampung mereka.', 25000)
ON DUPLICATE KEY UPDATE 
    title=VALUES(title),
    genre=VALUES(genre),
    rating=VALUES(rating),
    duration=VALUES(duration),
    director=VALUES(director),
    description=VALUES(description),
    price=VALUES(price);

-- Contoh jadwal relatif terhadap tanggal eksekusi; jadwal lampau tidak tampil di dashboard.
-- --- Data Dummy Jadwal (Relatif Terhadap Tanggal Hari Ini) ---
-- Hari Kemarin (slot tetap mengikuti jam tayang studio)
INSERT INTO schedules (movie_id, show_time) VALUES
(1, CONCAT(DATE_SUB(CURDATE(), INTERVAL 1 DAY), ' 13:30:00')),
(2, CONCAT(DATE_SUB(CURDATE(), INTERVAL 1 DAY), ' 17:00:00'));

-- Hari Ini (4 jadwal berurutan untuk satu studio)
INSERT INTO schedules (movie_id, show_time) VALUES
(1, CONCAT(CURDATE(), ' 10:00:00')),
(2, CONCAT(CURDATE(), ' 13:30:00')),
(3, CONCAT(CURDATE(), ' 17:00:00')),
(4, CONCAT(CURDATE(), ' 20:30:00'));

-- Besok / Hari +1 (berjarak 3,5 jam untuk satu studio)
INSERT INTO schedules (movie_id, show_time) VALUES
(3, CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 10:00:00')),
(4, CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 13:30:00')),
(5, CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 17:00:00')),
(6, CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 20:30:00'));

-- Lusa sengaja tidak memiliki jadwal (libur).
