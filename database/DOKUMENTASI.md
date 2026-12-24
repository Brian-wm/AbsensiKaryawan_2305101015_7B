# Dokumentasi Database `absensi_karyawan`

DBMS: MySQL / MariaDB (InnoDB, utf8mb4). File: [`database.sql`](database.sql).

## Relasi antar tabel

```
employees (1) ──< attendance      (employee_id -> employees.id)
employees (1) ──< leave_requests  (employee_id -> employees.id)
```

## Tabel `employees`
| Kolom | Tipe | Keterangan |
|---|---|---|
| id | INT, PK, auto increment | |
| nik | VARCHAR(20), unik | Dipakai untuk login |
| name | VARCHAR(100) | Nama lengkap |
| email | VARCHAR(100), unik | Tujuan kode reset password |
| password_hash | VARCHAR(255) | Hash bcrypt |
| position | VARCHAR(100) | Jabatan |
| api_token | VARCHAR(64), unik, null | Token sesi, kosong saat logout |
| reset_code_hash | VARCHAR(255), null | Hash kode reset 6 digit (kode asli tidak disimpan) |
| reset_expires_at | DATETIME, null | Batas waktu kode |
| reset_requested_at | DATETIME, null | Waktu permintaan kode terakhir (pembatas frekuensi) |
| reset_attempts | TINYINT | Jumlah percobaan kode salah |
| created_at | TIMESTAMP | |

## Tabel `attendance`
| Kolom | Tipe | Keterangan |
|---|---|---|
| id | INT, PK | |
| employee_id | INT, FK | Karyawan |
| date | DATE | Unik bersama `employee_id` (satu absensi per hari) |
| check_in | DATETIME | Jam masuk (waktu server) |
| check_out | DATETIME, null | Jam pulang |
| status | ENUM(`tepat_waktu`,`terlambat`) | Terlambat jika masuk setelah 08:00 |

## Tabel `leave_requests`
| Kolom | Tipe | Keterangan |
|---|---|---|
| id | INT, PK | |
| employee_id | INT, FK | Pengaju |
| type | ENUM(`izin`,`sakit`,`cuti`) | Jenis |
| start_date, end_date | DATE | Rentang tanggal |
| reason | VARCHAR(255) | Alasan |
| status | ENUM(`menunggu`,`disetujui`,`ditolak`) | Bawaan `menunggu` |
| created_at | TIMESTAMP | |

## Screenshot yang perlu ditambahkan

Simpan di folder `database/screenshots/` (diambil dari phpMyAdmin):
- `struktur-tabel.png`: tab **Structure** tiap tabel (atau tab **Designer** untuk relasi).
- `isi-tabel.png`: tab **Browse** tiap tabel setelah aplikasi dicoba.
