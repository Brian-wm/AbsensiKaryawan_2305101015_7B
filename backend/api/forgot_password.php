<?php
// Langkah 1 lupa password: karyawan mengirim NIK + email terdaftar, server membuat kode 6 digit.
require __DIR__ . '/bootstrap.php';
requireMethod('POST');

$in = jsonInput();
$nik   = strtoupper(trim((string)($in['nik'] ?? '')));
$email = strtolower(trim((string)($in['email'] ?? '')));

if ($nik === '' || $email === '') {
    respond(422, ['success' => false, 'message' => 'NIK dan email wajib diisi']);
}
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    respond(422, ['success' => false, 'message' => 'Format email tidak valid']);
}

// Pesan yang sama untuk data cocok maupun tidak, agar NIK/email tidak bisa ditebak.
$genericMessage = 'Jika NIK dan email cocok, kode reset telah dikirim ke email Anda';

$stmt = db()->prepare('SELECT id, name, reset_requested_at FROM employees WHERE nik = :n AND LOWER(email) = :e LIMIT 1');
$stmt->execute([':n' => $nik, ':e' => $email]);
$emp = $stmt->fetch();

if (!$emp) {
    respond(200, ['success' => true, 'message' => $genericMessage]);
}

// Batasi permintaan berulang
if ($emp['reset_requested_at'] !== null) {
    $elapsed = time() - strtotime($emp['reset_requested_at']);
    if ($elapsed < $config['reset_request_cooldown_seconds']) {
        $wait = $config['reset_request_cooldown_seconds'] - $elapsed;
        respond(429, ['success' => false, 'message' => "Tunggu $wait detik sebelum meminta kode lagi"]);
    }
}

$code = str_pad((string)random_int(0, 999999), 6, '0', STR_PAD_LEFT);
$expires = date('Y-m-d H:i:s', time() + $config['reset_code_ttl_minutes'] * 60);

db()->prepare(
    'UPDATE employees
     SET reset_code_hash = :h, reset_expires_at = :x, reset_requested_at = :r, reset_attempts = 0
     WHERE id = :id'
)->execute([
    ':h' => password_hash($code, PASSWORD_DEFAULT),
    ':x' => $expires,
    ':r' => date('Y-m-d H:i:s'),
    ':id' => $emp['id'],
]);

// Kirim email (diabaikan jika server email belum dikonfigurasi)
@mail(
    $email,
    'Kode reset password Absensi Karyawan',
    "Halo {$emp['name']},\n\nKode reset password Anda: $code\n" .
    "Berlaku {$config['reset_code_ttl_minutes']} menit. Abaikan email ini jika Anda tidak memintanya.",
    'From: no-reply@absensi.local'
);

$response = ['success' => true, 'message' => $genericMessage];
if ($config['reset_debug_show_code']) {
    $response['debug_code'] = $code; // HANYA UNTUK DEMO
}
respond(200, $response);
