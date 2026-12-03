CREATE TABLE xac_thuc_tai_khoan_khach (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tai_khoan_khach_hang_id BIGINT NOT NULL,
    muc_dich VARCHAR(32) NOT NULL,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_xac_thuc_tkkh_tai_khoan FOREIGN KEY (tai_khoan_khach_hang_id)
        REFERENCES tai_khoan_khach_hang(id) ON DELETE CASCADE,
    CONSTRAINT chk_xac_thuc_tkkh_muc_dich CHECK (
        muc_dich IN ('XAC_MINH_EMAIL', 'XAC_MINH_SDT', 'KHOI_PHUC_MAT_KHAU')
    )
);

CREATE INDEX idx_xac_thuc_tkkh_tai_khoan_muc_dich
    ON xac_thuc_tai_khoan_khach (tai_khoan_khach_hang_id, muc_dich, created_at DESC);
