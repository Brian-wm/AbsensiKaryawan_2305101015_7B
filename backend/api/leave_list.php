<?php
require __DIR__ . '/bootstrap.php';
requireMethod('GET');

$emp = authEmployee();
$stmt = db()->prepare(
    'SELECT id, type, start_date, end_date, reason, status FROM leave_requests
     WHERE employee_id = :id ORDER BY id DESC LIMIT 100'
);
$stmt->execute([':id' => $emp['id']]);

respond(200, ['success' => true, 'data' => $stmt->fetchAll()]);
