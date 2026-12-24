<?php
require __DIR__ . '/bootstrap.php';
requireMethod('POST');

$emp = authEmployee();
$today = date('Y-m-d');
$now = date('Y-m-d H:i:s');
$status = date('H:i:s') > $config['late_after'] ? 'terlambat' : 'tepat_waktu';

$stmt = db()->prepare(
    'INSERT IGNORE INTO attendance (employee_id, date, check_in, status)
     VALUES (:id, :d, :ci, :s)'
);
$stmt->execute([':id' => $emp['id'], ':d' => $today, ':ci' => $now, ':s' => $status]);

if ($stmt->rowCount() === 0) {
    respond(409, ['success' => false, 'message' => 'Anda sudah absen masuk hari ini']);
}

respond(200, [
    'success' => true,
    'message' => $status === 'terlambat' ? 'Absen masuk tercatat (terlambat)' : 'Absen masuk berhasil',
]);
