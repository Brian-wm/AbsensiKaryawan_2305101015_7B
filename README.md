# Absensi Karyawan

## Identitas Mahasiswa

- Nama: Marchellino Brian W.
- NIM: 2305101015
- Kelas: 7B
- Program Studi: Teknik Informatika (TIF)
- Mata Kuliah: Pemrograman Mobile
- Tahun Akademik: 2026/2027 (Semester Ganjil)

## Deskripsi Proyek

**Absensi Karyawan** adalah aplikasi mobile Android untuk mencatat kehadiran karyawan
secara digital. Aplikasi ini merupakan pengembangan dari project UTS (yang sebelumnya
menyimpan data secara lokal) menjadi aplikasi yang terhubung ke **backend REST API** dan
**database MySQL**, sehingga data absensi tersimpan terpusat di server.

**Latar belakang / permasalahan:** pencatatan absensi manual (buku tanda tangan) mudah
salah, bisa dititipkan, dan sulit direkap. Perusahaan juga kesulitan memantau
keterlambatan serta pengajuan izin karyawan.

**Tujuan pengembangan:**
1. Mencatat jam masuk dan jam pulang karyawan secara otomatis memakai waktu server
   (tidak bisa dimanipulasi dari jam HP).
2. Menandai keterlambatan secara otomatis (masuk setelah pukul 08:00).
3. Menyediakan riwayat absensi dan pengajuan izin/sakit/cuti yang tersimpan di database.
4. Memungkinkan karyawan memulihkan akun sendiri lewat fitur lupa password.

## Fitur Aplikasi

1. **Login karyawan** dengan NIK dan password (password disimpan ter-hash bcrypt, sesi memakai token).
2. **Absen masuk dan absen pulang**, satu kali per hari, waktu dicatat oleh server.
3. **Riwayat absensi** per tanggal dengan status tepat waktu atau terlambat.
4. **Pengajuan izin, sakit, dan cuti** beserta status persetujuan (menunggu, disetujui, ditolak).
5. **Lupa password:** karyawan memverifikasi NIK dan email terdaftar, menerima kode 6 digit
   (berlaku 15 menit, maksimal 5 kali percobaan), lalu membuat password baru.

## Teknologi yang Digunakan

### Mobile
- Bahasa Pemrograman: Kotlin
- Framework: Android SDK, Jetpack Compose (Material 3), ViewModel + StateFlow, Retrofit + Gson
- Tools: Android Studio, Gradle (Kotlin DSL), smartphone Android

### Backend
- Bahasa Pemrograman: PHP 8 (native, PDO)
- Framework: tanpa framework
- API: REST API (JSON), autentikasi Bearer token

### Database
- DBMS: MySQL / MariaDB
- Nama Database: `absensi_karyawan`

## Arsitektur Aplikasi

```
 Aplikasi Android            Backend (PHP)              Database
 (Jetpack Compose)   HTTP    REST API (JSON)   PDO      MySQL
 ViewModel + Retrofit ----> backend/api/*.php ------>  absensi_karyawan
        ^                    login, absen, izin          employees
        |                                                attendance
        +------------- JSON response <----------------   leave_requests
```

1. Aplikasi mobile mengirim request HTTP (JSON) lewat Retrofit.
2. Setelah login, server mengembalikan token. Token dikirim di header `Authorization: Bearer <token>` pada request berikutnya.
3. Backend memvalidasi token, menjalankan query ke MySQL lewat PDO (prepared statement), lalu membalas dengan JSON.

Daftar endpoint ada di [`backend/API.md`](backend/API.md), dokumentasi tabel di [`database/DOKUMENTASI.md`](database/DOKUMENTASI.md).

## Struktur Repository

```
AbsensiKaryawan/
├── mobile/
│   └── AbsensiKaryawan_2305101015_7B/        Project Android Studio (Kotlin + Compose)
│       └── app/src/main/java/com/example/absensikaryawan/
│           ├── data/           Model JSON, Retrofit (ApiService), ApiConfig (alamat server)
│           ├── ui/             ViewModel dan layar Compose
│           └── MainActivity.kt
├── backend/
│   ├── api/                    Endpoint REST API (PHP) dan config.php (koneksi database)
│   └── API.md                  Dokumentasi endpoint
├── database/
│   ├── database.sql            Skema + data contoh (siap di-import)
│   ├── DOKUMENTASI.md          Penjelasan tabel
│   └── screenshots/            Screenshot struktur dan isi tabel
├── screenshots/                Screenshot hasil implementasi aplikasi
├── .gitignore               Daftar file yang tidak ikut diunggah
├── .gitattributes           Pengaturan akhir baris (dibuat otomatis oleh Git)
└── README.md

```

## Persyaratan Menjalankan Aplikasi

- Android Studio terbaru, JDK 17 (bawaan Android Studio, Gradle JDK jangan versi 23 ke atas)
- Android SDK Platform 35, smartphone Android 8.0 (API 26) ke atas atau emulator
- **XAMPP** (Apache + MySQL + PHP 8) atau PHP 8 + MySQL/MariaDB terpisah
- Laptop dan smartphone berada di **jaringan Wi-Fi yang sama** (jika memakai HP fisik)

## Cara Menjalankan Aplikasi

### 1. Siapkan database dan backend
1. Jalankan **Apache** dan **MySQL** di XAMPP Control Panel.
2. Import database (lihat bagian *Konfigurasi Database* di bawah).
3. Salin folder `backend/api` ke `C:\xampp\htdocs\` lalu ubah namanya menjadi `absensi_api`
   (hasil: `C:\xampp\htdocs\absensi_api\login.php`).
4. Cek di browser laptop: buka `http://localhost/absensi_api/attendance_today.php`.
   Jika muncul JSON `Sesi tidak valid...`, backend sudah berjalan.

   *Alternatif tanpa XAMPP Apache:* jalankan `php -S 0.0.0.0:8080 -t backend/api`
   dari folder repository (alamat server menjadi `http://<IP-LAPTOP>:8080/`).

### 2. Atur alamat server di aplikasi
Buka `mobile/AbsensiKaryawan/app/src/main/java/com/example/absensikaryawan/data/ApiConfig.kt`
dan ubah `BASE_URL`:

| Perangkat | BASE_URL |
|---|---|
| Emulator Android | `http://10.0.2.2/absensi_api/` |
| Smartphone (satu Wi-Fi) | `http://<IP-LAPTOP>/absensi_api/` contoh `http://192.168.1.5/absensi_api/` |

IP laptop dilihat dengan perintah `ipconfig` (IPv4 Address). Alamat harus diakhiri tanda `/`.
Jika HP tidak bisa terhubung, izinkan Apache di Windows Firewall (jaringan Private).

### 3. Jalankan aplikasi
1. Buka folder `mobile/AbsensiKaryawan` di Android Studio, tunggu Gradle Sync selesai.
2. Pilih perangkat, klik **Run**.
3. Login dengan akun contoh:

| NIK | Password | Nama |
|---|---|---|
| EMP001 | 123456 | Budi Santoso |
| EMP002 | 123456 | Siti Aminah |
| EMP003 | 123456 | Agus Pratama |

## Konfigurasi Database

1. Buat database baru dan import dalam satu langkah (file SQL sudah berisi `CREATE DATABASE`):
   - **phpMyAdmin:** buka `http://localhost/phpmyadmin` → tab **Import** → pilih `database/database.sql` → **Go**.
   - **Terminal:** `mysql -u root -p < database/database.sql`
2. Hasilnya adalah database `absensi_karyawan` dengan 3 tabel: `employees`, `attendance`, `leave_requests`.
3. Sesuaikan koneksi di `backend/api/config.php` (`db_host`, `db_name`, `db_user`, `db_pass`).
   Bawaan XAMPP: host `127.0.0.1`, user `root`, password kosong.
4. Jalankan backend/API (Apache XAMPP aktif), lalu jalankan aplikasi.

### Catatan fitur lupa password

Kode reset seharusnya dikirim lewat email. Karena XAMPP biasanya belum punya pengaturan
email (SMTP), backend memakai **mode demo**: kode ditampilkan langsung di aplikasi
(tulisan "Kode (mode demo)"). Untuk mematikannya, ubah `reset_debug_show_code` menjadi
`false` di `backend/api/config.php` dan atur `sendmail`/SMTP pada `php.ini`.
Email akun contoh: `budi@example.com`, `siti@example.com`, `agus@example.com`.

## Screenshot Hasil Implementasi

- Aplikasi: folder [`screenshots/`](screenshots/)
- Database (struktur dan isi tabel): folder [`database/screenshots/`](database/screenshots/)


## Referensi

- Android Developers: Jetpack Compose, https://developer.android.com/compose
- Retrofit, https://square.github.io/retrofit/
- PHP Manual: PDO, https://www.php.net/manual/en/book.pdo.php
- MySQL Reference Manual, https://dev.mysql.com/doc/
