<?php
require __DIR__ . '/bootstrap.php';
requireMethod('GET');

$emp = authEmployee();
$stmt = db()->prepare(
    'SELECT id, date, check_in, check_out, status FROM attendance
     WHERE employee_id = :id AND date = :d LIMIT 1'
);
$stmt->execute([':id' => $emp['id'], ':d' => date('Y-m-d')]);

respond(200, [
    'success'    => true,
    'today'      => date('Y-m-d'),
    'attendance' => $stmt->fetch() ?: null,
]);
