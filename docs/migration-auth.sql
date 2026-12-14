-- Chạy MỘT LẦN sau khi đã đăng ký tài khoản demo trong ứng dụng.
-- Gán các lần phân tích cũ (tạo trước khi có chức năng đăng nhập) cho tài khoản đó.
-- Đổi 'dung' thành tên đăng nhập bạn đã đăng ký (viết thường).
USE seo_analyzer;

UPDATE analyses
SET user_id = (SELECT id FROM users WHERE username = 'dung')
WHERE user_id IS NULL;

-- Kiểm tra: kết quả phải là 0
SELECT COUNT(*) AS chua_co_chu FROM analyses WHERE user_id IS NULL;
