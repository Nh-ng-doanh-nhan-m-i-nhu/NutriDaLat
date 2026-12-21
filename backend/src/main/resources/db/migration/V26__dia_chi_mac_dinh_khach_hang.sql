ALTER TABLE tai_khoan_khach_hang
    ADD COLUMN giao_tinh_thanh_id BIGINT REFERENCES tinh_thanh(id),
    ADD COLUMN giao_phuong_xa_id BIGINT REFERENCES phuong_xa(id),
    ADD COLUMN giao_dia_chi VARCHAR(300);

ALTER TABLE tai_khoan_khach_hang ADD CONSTRAINT ck_tkkh_dia_chi_mac_dinh CHECK (
    (giao_tinh_thanh_id IS NULL AND giao_phuong_xa_id IS NULL AND giao_dia_chi IS NULL)
    OR (giao_tinh_thanh_id IS NOT NULL AND giao_phuong_xa_id IS NOT NULL AND giao_dia_chi IS NOT NULL)
);
