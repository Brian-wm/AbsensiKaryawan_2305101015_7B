<?php
require __DIR__ . '/bootstrap.php';
requireMethod('POST');

$emp = authEmployee();

$stmt = db()->prepare(
    'SELECT id, check_out FROM attendance WHERE employee_id = :id AND date = :d LIMIT 1'
);
$stmt->execute([':id' => $emp['id'], ':d' => date('Y-m-d')]);
$row = $stmt->fetch();

if (!$row) {
    respond(409, ['success' => false, 'message' => 'Anda belum absen masuk hari ini']);
}
if ($row['check_out'] !== null) {
    respond(409, ['success' => false, 'message' => 'Anda sudah absen pulang hari ini']);
}

db()->prepare('UPDATE attendance SET check_out = :co WHERE id = :id')
    ->execute([':co' => date('Y-m-d H:i:s'), ':id' => $row['id']]);

respond(200, ['success' => true, 'message' => 'Absen pulang berhasil']);
