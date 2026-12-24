<?php
require __DIR__ . '/bootstrap.php';
requireMethod('POST');

$emp = authEmployee();
$in = jsonInput();

$type   = (string)($in['type'] ?? '');
$start  = (string)($in['start_date'] ?? '');
$end    = (string)($in['end_date'] ?? '');
$reason = trim((string)($in['reason'] ?? ''));

if (!in_array($type, ['izin', 'sakit', 'cuti'], true)) {
    respond(422, ['success' => false, 'message' => 'Jenis pengajuan tidak valid']);
}
if (!validDate($start) || !validDate($end)) {
    respond(422, ['success' => false, 'message' => 'Format tanggal harus yyyy-MM-dd']);
}
if ($end < $start) {
    respond(422, ['success' => false, 'message' => 'Tanggal selesai tidak boleh sebelum tanggal mulai']);
}
if ($reason === '' || mb_strlen($reason) > 255) {
    respond(422, ['success' => false, 'message' => 'Alasan wajib diisi (maksimal 255 karakter)']);
}

db()->prepare(
    'INSERT INTO leave_requests (employee_id, type, start_date, end_date, reason)
     VALUES (:id, :t, :s, :e, :r)'
)->execute([':id' => $emp['id'], ':t' => $type, ':s' => $start, ':e' => $end, ':r' => $reason]);

respond(201, ['success' => true, 'message' => 'Pengajuan berhasil dikirim']);
