<?php
// Fungsi bersama untuk semua endpoint: koneksi DB, JSON response, autentikasi token.

$config = require __DIR__ . '/config.php';
date_default_timezone_set($config['timezone']);

header('Content-Type: application/json; charset=utf-8');

function respond(int $code, array $body): void
{
    http_response_code($code);
    echo json_encode($body, JSON_UNESCAPED_UNICODE);
    exit;
}

function db(): PDO
{
    global $config;
    static $pdo = null;
    if ($pdo === null) {
        $dsn = sprintf(
            'mysql:host=%s;port=%s;dbname=%s;charset=utf8mb4',
            $config['db_host'], $config['db_port'], $config['db_name']
        );
        try {
            $pdo = new PDO($dsn, $config['db_user'], $config['db_pass'], [
                PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
                PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
                PDO::ATTR_EMULATE_PREPARES   => false,
            ]);
        } catch (PDOException $e) {
            respond(500, ['success' => false, 'message' => 'Koneksi database gagal']);
        }
    }
    return $pdo;
}

function requireMethod(string $method): void
{
    if ($_SERVER['REQUEST_METHOD'] !== $method) {
        respond(405, ['success' => false, 'message' => "Gunakan method $method"]);
    }
}

function jsonInput(): array
{
    $data = json_decode(file_get_contents('php://input'), true);
    return is_array($data) ? $data : [];
}

/** Mengambil karyawan dari header Authorization: Bearer <token>. */
function authEmployee(): array
{
    $header = $_SERVER['HTTP_AUTHORIZATION']
        ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION']
        ?? (function_exists('getallheaders') ? (getallheaders()['Authorization'] ?? '') : '');

    if (!preg_match('/^Bearer\s+([a-f0-9]{64})$/i', $header, $m)) {
        respond(401, ['success' => false, 'message' => 'Sesi tidak valid, silakan login ulang']);
    }
    $stmt = db()->prepare(
        'SELECT id, nik, name, position FROM employees WHERE api_token = :t LIMIT 1'
    );
    $stmt->execute([':t' => $m[1]]);
    $employee = $stmt->fetch();
    if (!$employee) {
        respond(401, ['success' => false, 'message' => 'Sesi tidak valid, silakan login ulang']);
    }
    return $employee;
}

function validDate(string $d): bool
{
    $dt = DateTime::createFromFormat('Y-m-d', $d);
    return $dt && $dt->format('Y-m-d') === $d;
}
