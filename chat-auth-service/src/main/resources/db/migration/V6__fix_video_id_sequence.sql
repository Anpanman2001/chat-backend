-- V3 用显式 ID 插入了 1-4 的示例视频，identity 序列仍停在 1，
-- 导致第一次上传视频时主键冲突。这里把序列推进到当前最大 ID。
SELECT setval(
    pg_get_serial_sequence('videos', 'id'),
    COALESCE((SELECT MAX(id) FROM videos), 1),
    true
);
