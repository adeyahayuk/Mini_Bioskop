==========================================
SISTEM PEMESANAN TIKET BIOSKOP MINI
==========================================

Struktur Folder & Arsitektur MVC / Layered Project:
- src/
  ├── database/           : Koneksi dan inisialisasi skema/data demo
  ├── dao/                : Query SQL dan pemetaan ResultSet
  ├── model/              : Entitas data murni
  ├── controller/         : Aturan bisnis per domain
  ├── service/            : Operasi aplikasi seperti pembuatan file e-ticket
  ├── view/util/          : Format jadwal dan konversi warna untuk Swing
  ├── view/               : Antarmuka pengguna (GUI) terpisah per layar
  │   ├── BaseView.java           (Template kerangka layar dengan Template Method)
  │   ├── ViewNavigator.java      (Interface navigasi / Loose Coupling)
  │   ├── UIComponents.java       (Komponen visual & tema modern)
  │   ├── SeatButton.java         (Komponen kursi studio interaktif)
  │   ├── QRISPanel.java          (Gambar QRIS lampiran & countdown timer 10 menit)
  │   ├── StackedTicketPanel.java (Komponen satu e-ticket dengan barcode)
  │   ├── DashboardView.java      (Jadwal hari ini, besok, dan tab lusa tanpa jadwal)
  │   ├── MovieDetailView.java    (Layar rincian film, sinopsis, & cast)
  │   ├── ChooseSeatsView.java    (Layar pilih 30 kursi bioskop & layar lengkung)
  │   ├── CheckoutView.java       (Layar input identitas pemesan)
  │   ├── QRISPaymentView.java    (Layar pembayaran QRIS dengan auto-cancel 10 menit)
  │   └── ETicketView.java        (Layar konfirmasi e-ticket & unduh bukti transaksi)
  └── MainApp.java        : Entry point aplikasi & koordinator perpindahan view
- bioskop_mini.sql       : Script SQL untuk membuat tabel dan data dummy awal
- mysql-connector-j-*.jar: Driver JDBC MySQL
- assets/qris-payment.png: Gambar QRIS lengkap yang ditampilkan pada layar pembayaran

Persyaratan Sistem:
1. Java Development Kit (JDK) 8 atau lebih tinggi (Kompatibel hingga JDK 26+).
2. MySQL Server (XAMPP / Standalone).
3. MySQL Connector/J driver.
4. Jalankan aplikasi dari direktori project agar aset QRIS di `assets/qris-payment.png` dapat dimuat.

Cara Setup Database:
1. Jalankan service MySQL di XAMPP / sistem Anda.
2. Buka phpMyAdmin atau MySQL client, lalu import berkas `bioskop_mini.sql`.
   Aplikasi akan menyiapkan daftar film demo, empat slot per hari untuk satu studio,
   jadwal hari ini dan besok, serta mengosongkan jadwal lusa.
   Script SQL tidak diubah oleh refactor. Saat aplikasi berjalan, DatabaseInitializer
   hanya menambahkan kolom kompatibilitas yang belum ada; aplikasi pelanggan juga
   mengisi data demo yang belum ada tanpa menimpa perubahan katalog admin.

Cara Menjalankan Program via Terminal / Command Prompt:
1. Buka Terminal / CMD di root direktori project.
2. Compile seluruh package:
   > javac -d bin -cp ".;mysql-connector-j-26.10.0.jar" src/*.java src/database/*.java src/dao/*.java src/model/*.java src/controller/*.java src/service/*.java src/view/*.java src/view/util/*.java src/view/admin/*.java
   (Ganti titik koma ";" dengan titik dua ":" jika menggunakan Mac/Linux).
3. Jalankan aplikasi:
   > java -cp "bin;mysql-connector-j-26.10.0.jar" MainApp

Menjalankan aplikasi Admin Desktop:
1. Import `admin_setup.sql` setelah database `bioskop_mini_db` tersedia.
   Akun awal: username `admin`, password `admin123`.
2. Compile seluruh package, termasuk subpackage admin:
   > javac -d bin -cp ".;mysql-connector-j-26.10.0.jar" src/*.java src/database/*.java src/dao/*.java src/model/*.java src/controller/*.java src/service/*.java src/view/*.java src/view/util/*.java src/view/admin/*.java
3. Jalankan entry point admin:
   > java -cp "bin;mysql-connector-j-26.10.0.jar" AdminMain

Aplikasi admin menyediakan pengelolaan film (tambah, ubah, hapus), jadwal
(tambah dan hapus), status kursi, serta daftar dan penghapusan pemesanan.
Jadwal hanya dapat dibuat pada pukul 10.00, 13.30, 17.00, atau 20.30, dan
setiap slot hanya dapat digunakan sekali pada tanggal yang sama. Saat aplikasi
pelanggan dimulai atau daftar jadwal admin dimuat, jadwal yang sudah lewat lebih
dari 48 jam beserta data pemesanannya dihapus dari database.
Kolom kompatibilitas seperti `bookings.booking_date` akan ditambahkan otomatis
saat aplikasi dimulai jika database lama belum memilikinya.
Dashboard pelanggan membaca film dan jadwal dari database, tetapi hanya
menampilkan jadwal hari ini, besok, dan lusa.
