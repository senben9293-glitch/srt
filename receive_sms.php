<?php
// Yalnızca HTTPS üzerinden kullanın. Üretimde ayrıca bir API anahtarı doğrulayın.
header('Content-Type: application/json; charset=utf-8');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['ok' => false, 'error' => 'POST required']);
    exit;
}

$raw = file_get_contents('php://input');
$data = json_decode($raw, true);

if (!is_array($data) || !isset($data['body']) || !is_string($data['body'])) {
    http_response_code(400);
    echo json_encode(['ok' => false, 'error' => 'Invalid JSON']);
    exit;
}

$record = [
    'sender' => isset($data['sender']) ? (string)$data['sender'] : '',
    'body' => $data['body'],
    'timestamp' => isset($data['timestamp']) ? (int)$data['timestamp'] : (int)(microtime(true) * 1000),
    'received_at' => gmdate('c')
];

$file = __DIR__ . '/sms_log.jsonl';
if (file_put_contents($file, json_encode($record, JSON_UNESCAPED_UNICODE) . PHP_EOL, FILE_APPEND | LOCK_EX) === false) {
    http_response_code(500);
    echo json_encode(['ok' => false, 'error' => 'Write failed']);
    exit;
}

http_response_code(200);
echo json_encode(['ok' => true]);
