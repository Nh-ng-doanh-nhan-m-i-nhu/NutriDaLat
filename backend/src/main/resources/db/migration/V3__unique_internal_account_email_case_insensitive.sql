-- Email tài khoản nội bộ được chuẩn hóa chữ thường ở API.
-- Ràng buộc này cũng bảo vệ tính duy nhất khi có yêu cầu đồng thời hoặc ghi dữ liệu ngoài API.
CREATE UNIQUE INDEX uq_tai_khoan_email_lower
    ON tai_khoan_noi_bo (LOWER(email))
    WHERE email IS NOT NULL;
