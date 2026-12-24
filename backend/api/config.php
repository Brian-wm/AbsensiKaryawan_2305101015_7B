<?php
// Konfigurasi koneksi database. Sesuaikan dengan komputer Anda.
// Nilai bisa juga diatur lewat environment variable (DB_HOST, DB_NAME, DB_USER, DB_PASS).
return [
    'db_host' => getenv('DB_HOST') ?: '127.0.0.1',
    'db_port' => getenv('DB_PORT') ?: '3306',
    'db_name' => getenv('DB_NAME') ?: 'absensi_karyawan',
    'db_user' => getenv('DB_USER') ?: 'root',
    'db_pass' => getenv('DB_PASS') !== false ? getenv('DB_PASS') : '',

    // Reset password. Kode 6 digit dikirim ke email karyawan memakai fungsi mail() PHP.
    // Karena XAMPP biasanya belum punya pengaturan email, mode DEMO menampilkan kode
    // langsung di respons API (dan di aplikasi). Ubah menjadi false jika email sudah dikonfigurasi.
    'reset_debug_show_code' => true,
    'reset_code_ttl_minutes' => 15,
    'reset_max_attempts'     => 5,
    'reset_request_cooldown_seconds' => 60,

    // Zona waktu dan batas jam masuk (lewat dari ini dianggap terlambat)
    'timezone'  => 'Asia/Jakarta',
    'late_after' => '08:00:00',
];
