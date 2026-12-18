ALTER TABLE don_hang DROP CONSTRAINT chk_don_hang_pttt;
ALTER TABLE don_hang
    ADD CONSTRAINT chk_don_hang_pttt CHECK (
        phuong_thuc_thanh_toan IN ('COD', 'VIETQR', 'VNPAY', 'ZALOPAY')
    ),
    ADD COLUMN thanh_toan_ma_phien VARCHAR(48),
    ADD COLUMN thanh_toan_lien_ket VARCHAR(2048),
    ADD COLUMN thanh_toan_trang_thai VARCHAR(20),
    ADD COLUMN thanh_toan_ma_giao_dich VARCHAR(64),
    ADD COLUMN thanh_toan_xac_nhan_at TIMESTAMPTZ,
    ADD CONSTRAINT uq_thanh_toan_ma_phien UNIQUE (thanh_toan_ma_phien),
    ADD CONSTRAINT uq_thanh_toan_ma_giao_dich UNIQUE (phuong_thuc_thanh_toan, thanh_toan_ma_giao_dich),
    ADD CONSTRAINT chk_don_hang_cong_thanh_toan CHECK (
        (phuong_thuc_thanh_toan <> 'ZALOPAY' AND thanh_toan_ma_phien IS NULL
            AND thanh_toan_lien_ket IS NULL AND thanh_toan_trang_thai IS NULL
            AND thanh_toan_ma_giao_dich IS NULL AND thanh_toan_xac_nhan_at IS NULL)
        OR (phuong_thuc_thanh_toan = 'ZALOPAY' AND thanh_toan_ma_phien IS NOT NULL
            AND thanh_toan_trang_thai IS NOT NULL AND (
                (thanh_toan_trang_thai IN ('CHO_THANH_TOAN', 'THAT_BAI')
                    AND thanh_toan_ma_giao_dich IS NULL AND thanh_toan_xac_nhan_at IS NULL)
                OR (thanh_toan_trang_thai = 'DA_THANH_TOAN'
                    AND thanh_toan_ma_giao_dich IS NOT NULL AND thanh_toan_xac_nhan_at IS NOT NULL)))
    );
