INSERT INTO quyen (ma, ten, mo_ta)
VALUES ('KHACH_HANG_QUAN_LY', 'Quản lý khách hàng', 'Tìm kiếm và quản lý trạng thái tài khoản khách hàng')
ON CONFLICT (ma) DO NOTHING;

INSERT INTO vai_tro_quyen (vai_tro_id, quyen_id)
SELECT vt.id, q.id FROM vai_tro vt CROSS JOIN quyen q
WHERE vt.ma = 'ADMIN' AND q.ma = 'KHACH_HANG_QUAN_LY'
ON CONFLICT DO NOTHING;
