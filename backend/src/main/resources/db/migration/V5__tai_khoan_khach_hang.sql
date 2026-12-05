-- Tài khoản khách độc lập với tài khoản nhân viên/quản trị.
-- Email hoặc số điện thoại có thể dùng làm định danh; dữ liệu khách vãng lai không cần bản ghi này.
CREATE TABLE tai_khoan_khach_hang (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email VARCHAR(254) NULL,
    so_dien_thoai VARCHAR(30) NULL,
    mat_khau_hash TEXT NOT NULL,
    ho_ten VARCHAR(180) NOT NULL,
    email_da_xac_minh_at TIMESTAMPTZ NULL,
    so_dien_thoai_da_xac_minh_at TIMESTAMPTZ NULL,
    dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_tkkh_co_dinh_danh CHECK (
        NULLIF(BTRIM(email), '') IS NOT NULL
        OR NULLIF(BTRIM(so_dien_thoai), '') IS NOT NULL
    ),
    CONSTRAINT chk_tkkh_email_khong_rong CHECK (
        email IS NULL OR BTRIM(email) <> ''
    ),
    CONSTRAINT chk_tkkh_sdt_khong_rong CHECK (
        so_dien_thoai IS NULL OR BTRIM(so_dien_thoai) <> ''
    ),
    CONSTRAINT chk_tkkh_sdt_co_chu_so CHECK (
        so_dien_thoai IS NULL OR REGEXP_REPLACE(so_dien_thoai, '[^0-9]', '', 'g') <> ''
    )
);

CREATE UNIQUE INDEX uq_tkkh_email_lower
    ON tai_khoan_khach_hang (LOWER(BTRIM(email)))
    WHERE email IS NOT NULL AND BTRIM(email) <> '';

CREATE UNIQUE INDEX uq_tkkh_sdt_chuan_hoa
    ON tai_khoan_khach_hang ((CASE
        WHEN REGEXP_REPLACE(so_dien_thoai, '[^0-9]', '', 'g') ~ '^84[0-9]{9}$'
            THEN '0' || SUBSTRING(REGEXP_REPLACE(so_dien_thoai, '[^0-9]', '', 'g') FROM 3)
        ELSE REGEXP_REPLACE(so_dien_thoai, '[^0-9]', '', 'g')
    END))
    WHERE so_dien_thoai IS NOT NULL AND BTRIM(so_dien_thoai) <> '';

-- NULL giữ nguyên đơn vãng lai và toàn bộ đơn đã có trước migration.
-- RESTRICT ngăn xóa cứng tài khoản làm mất quan hệ sở hữu đơn; dùng khóa tài khoản thay thế.
ALTER TABLE don_hang
    ADD COLUMN tai_khoan_khach_hang_id BIGINT NULL,
    ADD CONSTRAINT fk_don_hang_tai_khoan_khach_hang
        FOREIGN KEY (tai_khoan_khach_hang_id)
        REFERENCES tai_khoan_khach_hang(id)
        ON DELETE RESTRICT;

CREATE INDEX idx_don_hang_tai_khoan_khach_hang_created_at
    ON don_hang (tai_khoan_khach_hang_id, created_at DESC)
    WHERE tai_khoan_khach_hang_id IS NOT NULL;
