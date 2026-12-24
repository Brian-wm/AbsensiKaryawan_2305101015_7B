-- Database Absensi Karyawan (UAS Pemrograman Mobile)
-- Cara import: mysql -u root -p < database.sql
-- atau lewat phpMyAdmin: tab Import -> pilih file ini.

CREATE DATABASE IF NOT EXISTS absensi_karyawan
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE absensi_karyawan;

DROP TABLE IF EXISTS leave_requests;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS employees;

-- Data karyawan
CREATE TABLE employees (
  id            INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nik           VARCHAR(20)  NOT NULL,
  name          VARCHAR(100) NOT NULL,
  email         VARCHAR(100) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  position      VARCHAR(100) NOT NULL,
  api_token     VARCHAR(64)  DEFAULT NULL,
  -- Data reset password (kode 6 digit disimpan dalam bentuk hash)
  reset_code_hash    VARCHAR(255) DEFAULT NULL,
  reset_expires_at   DATETIME     DEFAULT NULL,
  reset_requested_at DATETIME     DEFAULT NULL,
  reset_attempts     TINYINT UNSIGNED NOT NULL DEFAULT 0,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_employees_nik (nik),
  UNIQUE KEY uq_employees_email (email),
  UNIQUE KEY uq_employees_token (api_token)
) ENGINE=InnoDB;

-- Data absensi harian (satu baris per karyawan per tanggal)
CREATE TABLE attendance (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
  employee_id INT UNSIGNED NOT NULL,
  date        DATE         NOT NULL,
  check_in    DATETIME     DEFAULT NULL,
  check_out   DATETIME     DEFAULT NULL,
  status      ENUM('tepat_waktu','terlambat') NOT NULL DEFAULT 'tepat_waktu',
  PRIMARY KEY (id),
  UNIQUE KEY uq_attendance_emp_date (employee_id, date),
  CONSTRAINT fk_attendance_employee FOREIGN KEY (employee_id)
    REFERENCES employees (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Pengajuan izin, sakit, dan cuti
CREATE TABLE leave_requests (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
  employee_id INT UNSIGNED NOT NULL,
  type        ENUM('izin','sakit','cuti') NOT NULL,
  start_date  DATE         NOT NULL,
  end_date    DATE         NOT NULL,
  reason      VARCHAR(255) NOT NULL,
  status      ENUM('menunggu','disetujui','ditolak') NOT NULL DEFAULT 'menunggu',
  created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_leave_employee (employee_id),
  CONSTRAINT fk_leave_employee FOREIGN KEY (employee_id)
    REFERENCES employees (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Data contoh (password semua akun: 123456)
INSERT INTO employees (nik, name, email, password_hash, position) VALUES
('EMP001', 'Budi Santoso', 'budi@example.com', '$2y$10$.HXv7I7pc806ovsoDqvqDuk/InnDkO8AqtNDmScAK1jLI/udZ0gSC', 'Staf Administrasi'),
('EMP002', 'Siti Aminah',  'siti@example.com', '$2y$10$.HXv7I7pc806ovsoDqvqDuk/InnDkO8AqtNDmScAK1jLI/udZ0gSC', 'Staf Keuangan'),
('EMP003', 'Agus Pratama', 'agus@example.com', '$2y$10$.HXv7I7pc806ovsoDqvqDuk/InnDkO8AqtNDmScAK1jLI/udZ0gSC', 'Staf IT');

INSERT INTO attendance (employee_id, date, check_in, check_out, status) VALUES
(1, '2026-12-14', '2026-12-14 07:52:10', '2026-12-14 17:03:41', 'tepat_waktu'),
(1, '2026-12-15', '2026-12-15 08:14:33', '2026-12-15 17:10:05', 'terlambat'),
(1, '2026-12-16', '2026-12-16 07:45:02', '2026-12-16 17:01:27', 'tepat_waktu'),
(2, '2026-12-15', '2026-12-15 07:58:19', '2026-12-15 16:59:50', 'tepat_waktu');

INSERT INTO leave_requests (employee_id, type, start_date, end_date, reason, status) VALUES
(1, 'sakit', '2026-12-10', '2026-12-11', 'Demam dan flu', 'disetujui'),
(2, 'cuti',  '2026-12-28', '2026-12-30', 'Liburan keluarga', 'menunggu');
