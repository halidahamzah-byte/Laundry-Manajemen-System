Laundry Management System

Aplikasi desktop untuk membantu pengelolaan operasional usaha laundry menggunakan Java dan MySQL.

Deskripsi

Laundry Management System merupakan aplikasi manajemen laundry yang dibuat sebagai proyek akhir mata kuliah Pemrograman Berorientasi Objek (PBO). Aplikasi ini membantu admin dan kasir dalam mengelola data pelanggan, layanan, pesanan, dan pembayaran.

Fitur Aplikasi

- Login berdasarkan hak akses Admin dan Kasir.
- Manajemen data pelanggan (tambah, tampil, ubah, hapus).
- Manajemen data layanan laundry (khusus Admin).
- Manajemen pesanan laundry.
- Perhitungan total harga berdasarkan berat dan layanan.
- Pengelolaan status pesanan.
- Manajemen pembayaran.

Teknologi

- Java JDK 25
- Java Swing
- MySQL
- JDBC MySQL Connector/J
- IntelliJ IDEA

Struktur Project

src/
└── laundry/
    ├── gui/
    ├── interfaces/
    ├── model/
    ├── service/
    └── Main.java

Persiapan

1. Install JDK 25.
2. Install IntelliJ IDEA.
3. Install XAMPP dan jalankan Apache serta MySQL.
4. Buat atau impor database "laundry_db" melalui phpMyAdmin.
5. Pastikan MySQL Connector/J sudah ditambahkan ke project.

Cara Menjalankan

1. Clone atau download repository ini.
2. Buka project menggunakan IntelliJ IDEA.
3. Impor file database "laundry_db.sql" melalui phpMyAdmin.
4. Periksa konfigurasi koneksi database pada "DatabaseConnection.java".
5. Jalankan file "Main.java".

Database

Database yang digunakan bernama "laundry_db", dengan tabel:

- "users"
- "pelanggan"
- "layanan"
- "pesanan"
- "pembayaran"

Penerapan OOP

Project ini menerapkan konsep:

- Encapsulation
- Inheritance
- Abstraction
- Polymorphism
- Interface

Repository

"GitHub - Laundry Management System" (https://github.com/halidahamzah-byte/Laundry-Manajemen-System)

Proyek Akhir Mata Kuliah Pemrograman Berorientasi Objek (PBO).
## Akun Login Demo

| Role | Username | Password |
|---|---|---|
| Admin | admin | admin123 |
| Kasir | kasir | kasir123 |

Akun di atas digunakan untuk pengujian aplikasi.
