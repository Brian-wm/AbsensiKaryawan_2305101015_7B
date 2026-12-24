<?php
require __DIR__ . '/bootstrap.php';
requireMethod('GET');

$emp = authEmployee();
$stmt = db()->prepare(
    'SELECT id, date, check_in, check_out, status FROM attendance
     WHERE employee_id = :id ORDER BY date DESC LIMIT 100'
);
$stmt->execute([':id' => $emp['id']]);

respond(200, ['success' => true, 'data' => $stmt->fetchAll()]);
