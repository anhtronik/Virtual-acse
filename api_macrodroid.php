<?php
// Contoh endpoint sederhana untuk menerima POST dari APK Notif API Sender.
// Upload file ini ke public_html, lalu akses: https://domain-kamu.com/api/macrodroid/TOKEN
// Ganti nilai di bawah sesuai server kamu.

$validToken = 'GANTI_TOKEN_RAHASIA';
$validUser = 'GANTI_USERNAME';
$validPass = 'GANTI_PASSWORD';

header('Content-Type: application/json; charset=utf-8');

$token = $_GET['token'] ?? '';
if ($token !== $validToken) {
    http_response_code(401);
    echo json_encode(['status' => false, 'message' => 'Token salah']);
    exit;
}

if ($validUser !== '' || $validPass !== '') {
    $user = $_SERVER['PHP_AUTH_USER'] ?? '';
    $pass = $_SERVER['PHP_AUTH_PW'] ?? '';
    if ($user !== $validUser || $pass !== $validPass) {
        header('WWW-Authenticate: Basic realm="Notif API"');
        http_response_code(401);
        echo json_encode(['status' => false, 'message' => 'Basic Auth salah']);
        exit;
    }
}

$raw = file_get_contents('php://input');
$data = json_decode($raw, true);
if (!is_array($data)) {
    http_response_code(400);
    echo json_encode(['status' => false, 'message' => 'Body JSON tidak valid']);
    exit;
}

$dir = __DIR__ . '/notif_logs';
if (!is_dir($dir)) {
    mkdir($dir, 0755, true);
}

$log = [
    'received_at' => date('Y-m-d H:i:s'),
    'ip' => $_SERVER['REMOTE_ADDR'] ?? '',
    'data' => $data,
];
file_put_contents($dir . '/notif_' . date('Ymd') . '.log', json_encode($log, JSON_UNESCAPED_UNICODE) . PHP_EOL, FILE_APPEND);

echo json_encode([
    'status' => true,
    'message' => 'Notifikasi diterima',
    'data' => $data,
], JSON_UNESCAPED_UNICODE);
