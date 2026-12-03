ALTER TABLE don_hang
    DROP CONSTRAINT chk_don_hang_pttt,
    DROP CONSTRAINT chk_don_hang_vnpay;

ALTER TABLE don_hang
    ADD CONSTRAINT chk_don_hang_pttt CHECK (phuong_thuc_thanh_toan IN ('COD', 'VNPAY', 'VIETQR')),
    ADD CONSTRAINT chk_don_hang_vnpay CHECK (
        (phuong_thuc_thanh_toan <> 'VNPAY' AND trang_thai_vnpay IS NULL AND ma_giao_dich_vnpay IS NULL)
        OR (phuong_thuc_thanh_toan = 'VNPAY' AND trang_thai_vnpay IS NOT NULL
            AND ((trang_thai_vnpay IN ('CHO_THANH_TOAN', 'THAT_BAI') AND ma_giao_dich_vnpay IS NULL)
                OR (trang_thai_vnpay = 'DA_THANH_TOAN' AND ma_giao_dich_vnpay IS NOT NULL)))
    ),
    ADD COLUMN vietqr_so_tai_khoan VARCHAR(19),
    ADD COLUMN vietqr_ten_tai_khoan VARCHAR(180),
    ADD COLUMN vietqr_ma_giao_dich VARCHAR(64),
    ADD COLUMN vietqr_xac_nhan_at TIMESTAMPTZ,
    ADD CONSTRAINT uq_don_hang_giao_dich_vietqr UNIQUE (vietqr_so_tai_khoan, vietqr_ma_giao_dich),
    ADD CONSTRAINT chk_don_hang_vietqr CHECK (
        (phuong_thuc_thanh_toan <> 'VIETQR' AND vietqr_so_tai_khoan IS NULL AND vietqr_ten_tai_khoan IS NULL
            AND vietqr_ma_giao_dich IS NULL AND vietqr_xac_nhan_at IS NULL)
        OR (phuong_thuc_thanh_toan = 'VIETQR' AND vietqr_so_tai_khoan IS NOT NULL AND vietqr_ten_tai_khoan IS NOT NULL
            AND ((vietqr_ma_giao_dich IS NULL AND vietqr_xac_nhan_at IS NULL)
                OR (vietqr_ma_giao_dich IS NOT NULL AND vietqr_xac_nhan_at IS NOT NULL)))
    );
