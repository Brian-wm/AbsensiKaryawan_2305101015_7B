<?php
// Langkah 2 lupa password: kirim NIK + kode 6 digit + password baru.
require __DIR__ . '/bootstrap.php';
requireMethod('POST');

$in = jsonInput();
$nik  = strtoupper(trim((string)($in['nik'] ?? '')));
$code = trim((string)($in['code'] ?? ''));
$new  = (string)($in['new_password'] ?? '');

if ($nik === '' || $code === '' || $new === '') {
    respond(422, ['success' => false, 'message' => 'NIK, kode, dan password baru wajib diisi']);
}
if (strlen($new) < 6) {
    respond(422, ['success' => false, 'message' => 'Password baru minimal 6 karakter']);
}

$invalid = ['success' => false, 'message' => 'Kode salah atau sudah kedaluwarsa'];

$stmt = db()->prepare(
    'SELECT id, reset_code_hash, reset_expires_at, reset_attempts FROM employees WHERE nik = :n LIMIT 1'
);
$stmt->execute([':n' => $nik]);
$emp = $stmt->fetch();

if (!$emp || $emp['reset_code_hash'] === null || strtotime($emp['reset_expires_at']) < time()) {
    respond(400, $invalid);
}
if ((int)$emp['reset_attempts'] >= $config['reset_max_attempts']) {
    respond(429, ['success' => false, 'message' => 'Terlalu banyak percobaan, minta kode baru']);
}

if (!password_verify($code, $emp['reset_code_hash'])) {
    db()->prepare('UPDATE employees SET reset_attempts = reset_attempts + 1 WHERE id = :id')
        ->execute([':id' => $emp['id']]);
    respond(400, $invalid);
}

// Kode benar: ganti password, hapus kode, dan cabut sesi login lama.
db()->prepare(
    'UPDATE employees
     SET password_hash = :p, reset_code_hash = NULL, reset_expires_at = NULL,
         reset_requested_at = NULL, reset_attempts = 0, api_token = NULL
     WHERE id = :id'
)->execute([':p' => password_hash($new, PASSWORD_DEFAULT), ':id' => $emp['id']]);

respond(200, ['success' => true, 'message' => 'Password berhasil diubah, silakan login']);
