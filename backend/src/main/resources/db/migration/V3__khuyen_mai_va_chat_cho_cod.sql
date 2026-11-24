CREATE TABLE khuyen_mai (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ma_khuyen_mai VARCHAR(50) NOT NULL UNIQUE,
    ten_khuyen_mai VARCHAR(180) NOT NULL,
    mo_ta VARCHAR(500),
    phan_tram_giam NUMERIC(5,2),
    so_tien_giam NUMERIC(14,0),
    don_toi_thieu NUMERIC(14,0) NOT NULL DEFAULT 0,
    giam_toi_da NUMERIC(14,0),
    ngay_bat_dau TIMESTAMPTZ NOT NULL,
    ngay_ket_thuc TIMESTAMPTZ NOT NULL,
    kich_hoat BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_km_ma_khong_trong CHECK (btrim(ma_khuyen_mai) <> ''),
    CONSTRAINT chk_km_ten_khong_trong CHECK (btrim(ten_khuyen_mai) <> ''),
    CONSTRAINT chk_km_hinh_thuc_giam CHECK (
        (phan_tram_giam IS NOT NULL AND phan_tram_giam > 0 AND phan_tram_giam <= 100 AND so_tien_giam IS NULL)
        OR (phan_tram_giam IS NULL AND so_tien_giam IS NOT NULL AND so_tien_giam > 0)
    ),
    CONSTRAINT chk_km_gioi_han CHECK (don_toi_thieu >= 0 AND (giam_toi_da IS NULL OR giam_toi_da > 0)),
    CONSTRAINT chk_km_hieu_luc CHECK (ngay_bat_dau < ngay_ket_thuc)
);

CREATE UNIQUE INDEX uq_khuyen_mai_ma_khong_phan_biet_hoa_thuong
    ON khuyen_mai (upper(ma_khuyen_mai));

CREATE TABLE tin_nhan_chat (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    phien_chat_id VARCHAR(64) NOT NULL,
    ten_nguoi_gui VARCHAR(100) NOT NULL,
    vai_tro_nguoi_gui VARCHAR(32) NOT NULL,
    noi_dung VARCHAR(2000) NOT NULL,
    da_doc BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_chat_vai_tro CHECK (vai_tro_nguoi_gui IN ('KHACH_HANG', 'TU_VAN_VIEN', 'TRO_LY_AI')),
    CONSTRAINT chk_chat_noi_dung CHECK (btrim(noi_dung) <> '')
);

CREATE INDEX idx_tin_nhan_chat_phien_thoi_gian
    ON tin_nhan_chat (phien_chat_id, created_at, id);

ALTER TABLE don_hang
    ADD COLUMN ma_khuyen_mai VARCHAR(50),
    ADD COLUMN tien_giam_gia NUMERIC(14,0) NOT NULL DEFAULT 0,
    DROP CONSTRAINT chk_don_hang_tong_cod,
    ADD CONSTRAINT chk_don_hang_tien_giam_gia CHECK (tien_giam_gia BETWEEN 0 AND tien_hang),
    ADD CONSTRAINT chk_don_hang_tong_cod CHECK (
        tong_cod >= 0 AND tong_cod = tien_hang - tien_giam_gia + phi_van_chuyen
    );
