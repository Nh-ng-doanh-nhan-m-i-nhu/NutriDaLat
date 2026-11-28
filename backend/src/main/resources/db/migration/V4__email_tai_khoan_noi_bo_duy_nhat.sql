-- Bảo đảm email tài khoản nội bộ duy nhất khi có giá trị.
CREATE UNIQUE INDEX uq_tai_khoan_email_lower
    ON tai_khoan_noi_bo (LOWER(BTRIM(email)))
    WHERE email IS NOT NULL AND BTRIM(email) <> '';
