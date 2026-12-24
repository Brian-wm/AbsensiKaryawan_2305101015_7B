<?php
require __DIR__ . '/bootstrap.php';
requireMethod('POST');

$emp = authEmployee();
db()->prepare('UPDATE employees SET api_token = NULL WHERE id = :id')
    ->execute([':id' => $emp['id']]);

respond(200, ['success' => true, 'message' => 'Logout berhasil']);
