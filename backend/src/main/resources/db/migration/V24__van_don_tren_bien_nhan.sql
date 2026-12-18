ALTER TABLE don_hang
    ADD COLUMN ten_hang_tren_bien_nhan VARCHAR(120),
    ADD COLUMN ma_van_don_tren_bien_nhan VARCHAR(80),
    ADD COLUMN ghi_nhan_van_don_at TIMESTAMPTZ;

ALTER TABLE don_hang ADD CONSTRAINT ck_don_hang_van_don_bien_nhan CHECK (
    (ten_hang_tren_bien_nhan IS NULL AND ma_van_don_tren_bien_nhan IS NULL AND ghi_nhan_van_don_at IS NULL)
    OR (ten_hang_tren_bien_nhan IS NOT NULL AND ma_van_don_tren_bien_nhan IS NOT NULL AND ghi_nhan_van_don_at IS NOT NULL)
);
