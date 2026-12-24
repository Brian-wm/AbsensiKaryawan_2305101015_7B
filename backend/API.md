# Dokumentasi REST API

Base URL contoh: `http://localhost/absensi_api/`. Semua request dan response berformat JSON.
Endpoint selain `login.php`, `forgot_password.php`, dan `reset_password.php` wajib menyertakan header `Authorization: Bearer <token>`.

Format error: `{"success": false, "message": "..."}` dengan kode HTTP 401 (token tidak valid),
400 (kode reset salah/kedaluwarsa), 405 (method salah), 429 (terlalu sering), 409 (konflik, misalnya sudah absen), atau 422 (input tidak valid).

| Method | Endpoint | Body | Keterangan |
|---|---|---|---|
| POST | `login.php` | `{"nik","password"}` | Mengembalikan `token` dan data `employee` |
| POST | `forgot_password.php` | `{"nik","email"}` | Membuat kode reset 6 digit. Respons selalu sama baik data cocok maupun tidak. Mode demo menambah field `debug_code`. Jeda 60 detik antar permintaan |
| POST | `reset_password.php` | `{"nik","code","new_password"}` | Mengganti password (minimal 6 karakter). Kode berlaku 15 menit, maksimal 5 percobaan, sekali pakai. Semua sesi login lama dicabut |
| POST | `logout.php` | - | Mencabut token |
| GET | `attendance_today.php` | - | Absensi hari ini (`attendance` bernilai `null` jika belum absen) |
| POST | `check_in.php` | - | Absen masuk, status `terlambat` jika setelah 08:00 |
| POST | `check_out.php` | - | Absen pulang (harus sudah absen masuk) |
| GET | `attendance_history.php` | - | 100 absensi terakhir, terbaru di atas |
| POST | `leave_create.php` | `{"type","start_date","end_date","reason"}` | `type`: `izin`, `sakit`, `cuti`. Tanggal `yyyy-MM-dd` |
| GET | `leave_list.php` | - | Daftar pengajuan milik karyawan yang login |

Contoh login:

```bash
curl -X POST http://localhost/absensi_api/login.php \
  -H "Content-Type: application/json" \
  -d '{"nik":"EMP001","password":"123456"}'
```
