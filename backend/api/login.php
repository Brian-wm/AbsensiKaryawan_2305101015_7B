<?php
require __DIR__ . '/bootstrap.php';
requireMethod('POST');

$in = jsonInput();
$nik = strtoupper(trim($in['nik'] ?? ''));
$password = (string)($in['password'] ?? '');

if ($nik === '' || $password === '') {
    respond(422, ['success' => false, 'message' => 'NIK dan password wajib diisi']);
}

$stmt = db()->prepare('SELECT * FROM employees WHERE nik = :nik LIMIT 1');
$stmt->execute([':nik' => $nik]);
$emp = $stmt->fetch();

if (!$emp || !password_verify($password, $emp['password_hash'])) {
    respond(401, ['success' => false, 'message' => 'NIK atau password salah']);
}

$token = bin2hex(random_bytes(32));
db()->prepare('UPDATE employees SET api_token = :t WHERE id = :id')
    ->execute([':t' => $token, ':id' => $emp['id']]);

respond(200, [
    'success'  => true,
    'message'  => 'Login berhasil',
    'token'    => $token,
    'employee' => [
        'id'       => (int)$emp['id'],
        'nik'      => $emp['nik'],
        'name'     => $emp['name'],
        'position' => $emp['position'],
    ],
]);
