-- Lưu ngân hàng cùng số tài khoản trên từng đơn để đổi cấu hình không đổi QR của đơn cũ.
ALTER TABLE don_hang ADD COLUMN vietqr_ngan_hang VARCHAR(8);

UPDATE don_hang
SET vietqr_ngan_hang = 'TCB'
WHERE phuong_thuc_thanh_toan = 'VIETQR'
  AND vietqr_so_tai_khoan IS NOT NULL
  AND NOT (vietqr_so_tai_khoan = '000000' AND vietqr_ten_tai_khoan = 'NUTRIDALAT DEMO');

ALTER TABLE don_hang ADD CONSTRAINT chk_don_hang_vietqr_ngan_hang
    CHECK (vietqr_ngan_hang IS NULL OR (phuong_thuc_thanh_toan = 'VIETQR' AND vietqr_ngan_hang IN ('TCB', 'MB', 'ACB')));
