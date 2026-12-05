ALTER TABLE don_hang DROP CONSTRAINT chk_don_hang_pttt;
ALTER TABLE don_hang
    ADD CONSTRAINT chk_don_hang_pttt CHECK (phuong_thuc_thanh_toan IN ('COD', 'VNPAY')),
    ADD COLUMN trang_thai_vnpay VARCHAR(20),
    ADD COLUMN ma_giao_dich_vnpay VARCHAR(32),
    ADD CONSTRAINT uq_don_hang_giao_dich_vnpay UNIQUE (ma_giao_dich_vnpay),
    ADD CONSTRAINT chk_don_hang_vnpay CHECK (
        (phuong_thuc_thanh_toan = 'COD' AND trang_thai_vnpay IS NULL AND ma_giao_dich_vnpay IS NULL)
        OR (phuong_thuc_thanh_toan = 'VNPAY' AND trang_thai_vnpay IS NOT NULL
            AND ((trang_thai_vnpay IN ('CHO_THANH_TOAN', 'THAT_BAI') AND ma_giao_dich_vnpay IS NULL)
                OR (trang_thai_vnpay = 'DA_THANH_TOAN' AND ma_giao_dich_vnpay IS NOT NULL)))
    );
