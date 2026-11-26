-- =============================================================================
-- NUTRIDALAT - DATABASE SEED MIGRATION V2
-- File: V2__seed_rbac_and_initial_data.sql
-- Tiêu chuẩn: RBAC 3 vai trò, 33 quyền nguyên tử, 5 danh mục đặc sản,
-- địa giới hành chính, cước bước km KM_STEP và biểu phí fallback vùng.
-- =============================================================================

-- =============================================================================
-- 1. DANH MỤC QUYỀN NGUYÊN TỬ (33 QUYỀN - MA TRẬN CHỨC NĂNG V2.1 REV2)
-- =============================================================================
INSERT INTO quyen (ma, ten, mo_ta) VALUES
    -- Phân hệ Danh mục, Sản phẩm, Tồn kho (10 quyền)
    ('DANH_MUC_XEM', 'Xem danh mục', 'Xem danh sách và chi tiết danh mục sản phẩm'),
    ('DANH_MUC_TAO', 'Tạo danh mục', 'Tạo mới danh mục đặc sản'),
    ('DANH_MUC_SUA', 'Sửa danh mục', 'Cập nhật thông tin danh mục'),
    ('SAN_PHAM_XEM', 'Xem sản phẩm', 'Xem danh sách và chi tiết sản phẩm nội bộ'),
    ('SAN_PHAM_TAO', 'Tạo sản phẩm', 'Thêm mới sản phẩm đặc sản Đà Lạt'),
    ('SAN_PHAM_SUA', 'Sửa sản phẩm', 'Cập nhật thông tin chi tiết sản phẩm'),
    ('SAN_PHAM_XOA_MEM', 'Ngừng kinh doanh sản phẩm', 'Xóa mềm sản phẩm (BR-016)'),
    ('BIEN_THE_QUAN_LY', 'Quản lý biến thể', 'Thêm, sửa cấu hình biến thể, SKU và giá niêm yết'),
    ('TON_KHO_XEM', 'Xem tồn kho', 'Tra cứu số dư và lịch sử biến động sổ cái kho'),
    ('TON_KHO_DIEU_CHINH', 'Điều chỉnh tồn kho', 'Ghi sổ biến động kho thủ công (kiểm kê, xuất hư hỏng)'),

    -- Phân hệ Đơn hàng (10 quyền)
    ('DON_HANG_XEM', 'Xem danh sách đơn', 'Tra cứu danh sách đơn hàng COD'),
    ('DON_HANG_XEM_CHI_TIET', 'Xem chi tiết đơn', 'Xem đầy đủ chi tiết đơn hàng nội bộ'),
    ('DON_HANG_XAC_NHAN', 'Xác nhận đơn', 'Gọi điện xác nhận và thực hiện trừ tồn kho'),
    ('DON_HANG_CAP_NHAT_TRANG_THAI', 'Cập nhật trạng thái đơn', 'Chuyển tiến độ chuẩn bị, giao hàng'),
    ('DON_HANG_XAC_NHAN_GIAO', 'Xác nhận giao hàng', 'Ghi nhận kết quả giao thành công và mốc delivered_at'),
    ('DON_HANG_CHINH_SUA', 'Chỉnh sửa đơn trước bàn giao', 'Sửa địa chỉ, dòng hàng khi khách đồng ý (FR-047)'),
    ('DON_HANG_HUY', 'Hủy đơn hàng', 'Hủy đơn và hoàn tồn kho theo quy tắc BR-018'),
    ('DON_HANG_XU_LY_GIAO_THAT_BAI', 'Xử lý giao thất bại', 'Lập lần giao lại hoặc chuyển chờ hoàn hàng 72h'),
    ('DON_HANG_XU_LY_HOAN', 'Tiếp nhận hàng hoàn', 'Tiếp nhận, kiểm tra phân loại và nhập lại kho hàng đạt chuẩn (D-06)'),
    ('BILL_HO_TRO_TRUY_CAP', 'Hỗ trợ truy cập Bill', 'Cấp lại hoặc thu hồi liên kết xem Bill cho khách (FR-051)'),

    -- Phân hệ Vận chuyển (2 quyền)
    ('PHI_VAN_CHUYEN_XEM', 'Xem cấu hình cước phí', 'Tra cứu công thức cước km và biểu phí dự phòng'),
    ('PHI_VAN_CHUYEN_CAU_HINH', 'Cấu hình bảng phí vận chuyển', 'Chuyển đổi phiên bản nguyên tử công thức cước và biểu phí (AUTH-014)'),

    -- Phân hệ Nội dung, Nhận xét & CSKH (6 quyền)
    ('BAI_VIET_QUAN_LY', 'Quản lý bài viết', 'Tạo, sửa, xuất bản cẩm nang đặc sản Đà Lạt'),
    ('BANNER_QUAN_LY', 'Quản lý banner', 'Cấu hình banner trang chủ và chiến dịch tiếp thị'),
    ('TRANG_CHU_QUAN_LY', 'Quản lý nội dung trang chủ', 'Biên tập cấu hình layout trang chủ động theo version'),
    ('DANH_GIA_KIEM_DUYET', 'Kiểm duyệt nhận xét', 'Phê duyệt hoặc từ chối nhận xét văn bản của người mua'),
    ('LIEN_HE_XEM', 'Xem thông tin liên hệ', 'Tra cứu yêu cầu hỗ trợ từ khách hàng'),
    ('LIEN_HE_XU_LY', 'Xử lý yêu cầu liên hệ', 'Ghi nhận biên bản giải quyết phản hồi thắc mắc'),

    -- Phân hệ Quản trị hệ thống (5 quyền)
    ('TAI_KHOAN_QUAN_LY', 'Quản lý tài khoản', 'Tạo, cập nhật, khóa tài khoản nhân sự nội bộ'),
    ('VAI_TRO_QUAN_LY', 'Quản lý vai trò', 'Tạo và quản lý các chức danh trong hệ thống'),
    ('PHAN_QUYEN_QUAN_LY', 'Phân bổ quyền', 'Gán quyền nghiệp vụ cho vai trò và tài khoản'),
    ('BAO_CAO_XEM', 'Xem báo cáo doanh thu', 'Xem thống kê bán hàng và hiệu quả vận hành'),
    ('NHAT_KY_XEM', 'Xem nhật ký hoạt động', 'Tra cứu audit log an ninh và thao tác hệ thống');

-- =============================================================================
-- 2. VAI TRÒ NỘI BỘ (3 VAI TRÒ - RBAC)
-- =============================================================================
INSERT INTO vai_tro (ma, ten, mo_ta) VALUES
    ('ADMIN', 'Quản trị viên hệ thống', 'Toàn quyền cấu hình, quản trị người dùng, biểu phí và giám sát hệ thống'),
    ('NHAN_VIEN_BAN_HANG', 'Nhân viên bán hàng', 'Xác nhận đơn COD, tư vấn CSKH, xử lý liên hệ và nội dung sản phẩm'),
    ('NHAN_VIEN_KHO', 'Nhân viên kho vận', 'Đóng gói chuẩn bị đơn, xuất kho, điều phối giao hàng và xử lý hàng hoàn');

-- Gán toàn bộ 33 quyền cho ADMIN
INSERT INTO vai_tro_quyen (vai_tro_id, quyen_id)
SELECT v.id, q.id FROM vai_tro v CROSS JOIN quyen q WHERE v.ma = 'ADMIN';

-- Gán quyền cho NHAN_VIEN_BAN_HANG
INSERT INTO vai_tro_quyen (vai_tro_id, quyen_id)
SELECT v.id, q.id FROM vai_tro v JOIN quyen q ON q.ma IN (
    'DANH_MUC_XEM', 'SAN_PHAM_XEM', 'TON_KHO_XEM',
    'DON_HANG_XEM', 'DON_HANG_XEM_CHI_TIET', 'DON_HANG_XAC_NHAN',
    'DON_HANG_CAP_NHAT_TRANG_THAI', 'DON_HANG_CHINH_SUA', 'DON_HANG_HUY',
    'BILL_HO_TRO_TRUY_CAP', 'PHI_VAN_CHUYEN_XEM',
    'LIEN_HE_XEM', 'LIEN_HE_XU_LY', 'BAI_VIET_QUAN_LY', 'BANNER_QUAN_LY'
) WHERE v.ma = 'NHAN_VIEN_BAN_HANG';

-- Gán quyền cho NHAN_VIEN_KHO
INSERT INTO vai_tro_quyen (vai_tro_id, quyen_id)
SELECT v.id, q.id FROM vai_tro v JOIN quyen q ON q.ma IN (
    'SAN_PHAM_XEM', 'BIEN_THE_QUAN_LY', 'TON_KHO_XEM', 'TON_KHO_DIEU_CHINH',
    'DON_HANG_XEM', 'DON_HANG_XEM_CHI_TIET', 'DON_HANG_CAP_NHAT_TRANG_THAI',
    'DON_HANG_XAC_NHAN_GIAO', 'DON_HANG_XU_LY_GIAO_THAT_BAI', 'DON_HANG_XU_LY_HOAN',
    'PHI_VAN_CHUYEN_XEM'
) WHERE v.ma = 'NHAN_VIEN_KHO';

-- =============================================================================
-- 3. TÀI KHOẢN NỘI BỘ MẪU
-- Mật khẩu mặc định:
-- admin: Admin@123 -> $2a$12$wlv9hWrO4iqe2.B9CLECBe0sEh.zJH8agFn5FrBbsuWnkh30vCUK.
-- nhân viên: NhanVien@123 -> $2a$12$bKkxz4LYoL4lP6zBq1ljhe08ihjLZZ8YNwi0QBW2mpJONc.IM80Yi
-- =============================================================================
INSERT INTO tai_khoan_noi_bo (ten_dang_nhap, mat_khau_hash, ho_ten, email, so_dien_thoai, dang_hoat_dong) VALUES
    ('admin', '$2a$12$wlv9hWrO4iqe2.B9CLECBe0sEh.zJH8agFn5FrBbsuWnkh30vCUK.', 'Quản trị viên NutriDaLat', 'admin@nutridalat.vn', '0901234567', true),
    ('nv_banhang', '$2a$12$bKkxz4LYoL4lP6zBq1ljhe08ihjLZZ8YNwi0QBW2mpJONc.IM80Yi', 'Nguyễn Thị Thu Hà', 'thuha.sales@nutridalat.vn', '0902345678', true),
    ('nv_kho', '$2a$12$bKkxz4LYoL4lP6zBq1ljhe08ihjLZZ8YNwi0QBW2mpJONc.IM80Yi', 'Trần Văn Khoa', 'vankhoa.warehouse@nutridalat.vn', '0903456789', true);

-- Gán vai trò cho tài khoản
INSERT INTO tai_khoan_vai_tro (tai_khoan_id, vai_tro_id)
SELECT tk.id, vt.id FROM tai_khoan_noi_bo tk, vai_tro vt WHERE tk.ten_dang_nhap = 'admin' AND vt.ma = 'ADMIN';

INSERT INTO tai_khoan_vai_tro (tai_khoan_id, vai_tro_id)
SELECT tk.id, vt.id FROM tai_khoan_noi_bo tk, vai_tro vt WHERE tk.ten_dang_nhap = 'nv_banhang' AND vt.ma = 'NHAN_VIEN_BAN_HANG';

INSERT INTO tai_khoan_vai_tro (tai_khoan_id, vai_tro_id)
SELECT tk.id, vt.id FROM tai_khoan_noi_bo tk, vai_tro vt WHERE tk.ten_dang_nhap = 'nv_kho' AND vt.ma = 'NHAN_VIEN_KHO';

-- =============================================================================
-- 4. 5 NHÓM DANH MỤC ĐẶC SẢN CHÍNH (KHÔNG CÓ HỘP QUÀ)
-- =============================================================================
INSERT INTO danh_muc (ten, slug, mo_ta, thu_tu, dang_hoat_dong) VALUES
    ('Trà Đà Lạt', 'tra-da-lat', 'Các dòng trà Atiso, trà Oolong và thảo mộc cao nguyên thanh nhiệt', 1, true),
    ('Cà phê Cầu Đất', 'ca-phe-cau-dat', 'Cà phê Arabica Cầu Đất trứ danh và các dòng phối trộn hảo hạng', 2, true),
    ('Bột Matcha', 'bot-matcha', 'Bột trà xanh Matcha nguyên chất từ búp trà tươi Đà Lạt', 3, true),
    ('Trái cây sấy & Mứt', 'trai-cay-say-va-mut', 'Hồng treo gió công nghệ Nhật Bản, dâu tây sấy và mứt truyền thống', 4, true),
    ('Hạt dinh dưỡng', 'hat-dinh-duong', 'Mắc ca Lâm Đồng, hạt điều và các loại hạt nông sản giàu dinh dưỡng', 5, true);

-- =============================================================================
-- 5. ĐỊA GIỚI HÀNH CHÍNH & PHÂN VÙNG VẬN CHUYỂN
-- =============================================================================
INSERT INTO khu_vuc_van_chuyen (ma_vung, ten_vung, mo_ta) VALUES
    ('NOI_THANH_DALAT', 'Nội thành TP Đà Lạt', 'Các phường trung tâm thành phố Đà Lạt, Lâm Đồng'),
    ('LAM_DONG_NGOAI_THANH', 'Lâm Đồng - Ngoại thành', 'Các xã trực thuộc Đà Lạt và các huyện tỉnh Lâm Đồng'),
    ('MIEN_NAM', 'Khu vực Miền Nam', 'TP. Hồ Chí Minh, Cần Thơ, Đông Nam Bộ và Tây Nam Bộ'),
    ('MIEN_TRUNG_TAY_NGUYEN', 'Miền Trung & Tây Nguyên', 'Đà Nẵng, Khánh Hòa, Đắk Lắk và các tỉnh duyên hải'),
    ('MIEN_BAC', 'Khu vực Miền Bắc', 'Hà Nội, Hải Phòng và các tỉnh phía Bắc');

INSERT INTO tinh_thanh (ma, ten, dang_hieu_luc) VALUES
    ('LD', 'Tỉnh Lâm Đồng', true),
    ('HCM', 'Thành phố Hồ Chí Minh', true),
    ('HN', 'Thành phố Hà Nội', true),
    ('DN', 'Thành phố Đà Nẵng', true),
    ('CT', 'Thành phố Cần Thơ', true),
    ('HP', 'Thành phố Hải Phòng', true),
    ('KH', 'Tỉnh Khánh Hòa', true),
    ('DL', 'Tỉnh Đắk Lắk', true);

-- Phường xã TP Đà Lạt (Lâm Đồng)
INSERT INTO phuong_xa (tinh_thanh_id, khu_vuc_van_chuyen_id, ma, ten, dang_hieu_luc)
SELECT t.id, k.id, px.ma, px.ten, true
FROM tinh_thanh t, khu_vuc_van_chuyen k,
(VALUES
    ('LD_DL_P01', 'Phường 1', 'NOI_THANH_DALAT'),
    ('LD_DL_P02', 'Phường 2', 'NOI_THANH_DALAT'),
    ('LD_DL_P03', 'Phường 3', 'NOI_THANH_DALAT'),
    ('LD_DL_P04', 'Phường 4', 'NOI_THANH_DALAT'),
    ('LD_DL_P05', 'Phường 5', 'NOI_THANH_DALAT'),
    ('LD_DL_P06', 'Phường 6', 'NOI_THANH_DALAT'),
    ('LD_DL_P07', 'Phường 7', 'NOI_THANH_DALAT'),
    ('LD_DL_P08', 'Phường 8', 'NOI_THANH_DALAT'),
    ('LD_DL_P09', 'Phường 9', 'NOI_THANH_DALAT'),
    ('LD_DL_P10', 'Phường 10', 'NOI_THANH_DALAT'),
    ('LD_DL_P11', 'Phường 11', 'NOI_THANH_DALAT'),
    ('LD_DL_P12', 'Phường 12', 'NOI_THANH_DALAT'),
    ('LD_DL_XTN', 'Xã Tà Nung', 'LAM_DONG_NGOAI_THANH'),
    ('LD_DL_XTH', 'Xã Trạm Hành', 'LAM_DONG_NGOAI_THANH'),
    ('LD_DL_XST', 'Xã Xuân Thọ', 'LAM_DONG_NGOAI_THANH'),
    ('LD_DL_XTR', 'Xã Xuân Trường', 'LAM_DONG_NGOAI_THANH')
) AS px(ma, ten, vung)
WHERE t.ma = 'LD' AND k.ma_vung = px.vung;

-- Một số phường tiêu biểu TP. Hồ Chí Minh
INSERT INTO phuong_xa (tinh_thanh_id, khu_vuc_van_chuyen_id, ma, ten, dang_hieu_luc)
SELECT t.id, k.id, px.ma, px.ten, true
FROM tinh_thanh t, khu_vuc_van_chuyen k,
(VALUES
    ('HCM_BN', 'Phường Bến Nghé (Quận 1)', 'MIEN_NAM'),
    ('HCM_BT', 'Phường Bến Thành (Quận 1)', 'MIEN_NAM'),
    ('HCM_P01_TB', 'Phường 1 (Tân Bình)', 'MIEN_NAM'),
    ('HCM_TS', 'Phường Thảo Điền (TP Thủ Đức)', 'MIEN_NAM')
) AS px(ma, ten, vung)
WHERE t.ma = 'HCM' AND k.ma_vung = px.vung;

-- Một số phường tiêu biểu Hà Nội
INSERT INTO phuong_xa (tinh_thanh_id, khu_vuc_van_chuyen_id, ma, ten, dang_hieu_luc)
SELECT t.id, k.id, px.ma, px.ten, true
FROM tinh_thanh t, khu_vuc_van_chuyen k,
(VALUES
    ('HN_HG', 'Phường Hàng Gai (Hoàn Kiếm)', 'MIEN_BAC'),
    ('HN_TG', 'Phường Tràng Tiền (Hoàn Kiếm)', 'MIEN_BAC'),
    ('HN_DX', 'Phường Dịch Vọng (Cầu Giấy)', 'MIEN_BAC')
) AS px(ma, ten, vung)
WHERE t.ma = 'HN' AND k.ma_vung = px.vung;

-- =============================================================================
-- 6. BIỂU PHÍ VẬN CHUYỂN HYBRID (CÔNG THỨC KM_STEP VÀ FALLBACK VÙNG)
-- =============================================================================

-- 6.1. Công thức phân bậc theo bước km KM_STEP toàn quốc (D-13/M-04, DB-D13)
-- d_base = 5km, Delta d = 2km, P_base = 15.000đ, P_step = 5.000đ, P_cap = 80.000đ
INSERT INTO bang_phi_van_chuyen (
    loai_quy_tac, pham_vi, khu_vuc_van_chuyen_id, tinh_thanh_id, phuong_xa_id,
    phi, cuc_ly_co_so_km, buoc_nhay_km, phi_co_so, phi_buoc_nhay, phi_tran,
    so_ngay_min, so_ngay_max, hieu_luc_tu, hieu_luc_den, dang_ap_dung
) VALUES (
    'KM_STEP', NULL, NULL, NULL, NULL,
    NULL, 5.000, 2.000, 15000, 5000, 80000,
    1, 3, CURRENT_TIMESTAMP, NULL, true
);

-- 6.2. Biểu phí phân vùng dự phòng 3 cấp (FALLBACK_ZONE) cấp VÙNG
INSERT INTO bang_phi_van_chuyen (
    loai_quy_tac, pham_vi, khu_vuc_van_chuyen_id, tinh_thanh_id, phuong_xa_id,
    phi, cuc_ly_co_so_km, buoc_nhay_km, phi_co_so, phi_buoc_nhay, phi_tran,
    so_ngay_min, so_ngay_max, hieu_luc_tu, hieu_luc_den, dang_ap_dung
)
SELECT 'FALLBACK_ZONE', 'VUNG', k.id, NULL, NULL,
       fb.phi, NULL, NULL, NULL, NULL, NULL,
       fb.so_ngay_min, fb.so_ngay_max, CURRENT_TIMESTAMP, NULL, true
FROM khu_vuc_van_chuyen k
JOIN (VALUES
    ('NOI_THANH_DALAT', 15000, 1, 2),
    ('LAM_DONG_NGOAI_THANH', 25000, 2, 3),
    ('MIEN_NAM', 30000, 2, 4),
    ('MIEN_TRUNG_TAY_NGUYEN', 35000, 3, 5),
    ('MIEN_BAC', 40000, 4, 6)
) AS fb(ma_vung, phi, so_ngay_min, so_ngay_max) ON k.ma_vung = fb.ma_vung;

-- =============================================================================
-- 7. SẢN PHẨM & BIẾN THỂ MẪU
-- (Sử dụng bộ hình ảnh thực tế đã lưu trong frontend/public/images/)
-- =============================================================================

-- 7.1. Trà Atiso túi lọc Đà Lạt (Trà Đà Lạt)
INSERT INTO san_pham (danh_muc_id, ten, slug, mo_ta_ngan, mo_ta, trang_thai)
SELECT id, 'Trà Atiso Túi Lọc Đà Lạt', 'tra-atiso-tui-loc-da-lat',
       'Trà Atiso thanh nhiệt mát gan, hương vị ngọt dịu tự nhiên đặc trưng Đà Lạt',
       'Sản phẩm được chế biến 100% từ bông, thân và rễ Atiso tươi thu hoạch tại vùng đất mù sương Đà Lạt. Giúp giải độc gan, thanh nhiệt cơ thể và cải thiện giấc ngủ.',
       'CONG_KHAI'
FROM danh_muc WHERE slug = 'tra-da-lat';

INSERT INTO anh_san_pham (san_pham_id, object_key, alt_text, thu_tu, la_anh_dai_dien)
SELECT id, '/images/sp-tra-atiso-1.jpg', 'Hộp trà Atiso túi lọc Đà Lạt chính hãng', 1, true
FROM san_pham WHERE slug = 'tra-atiso-tui-loc-da-lat';

INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, quy_cach, gia_ban, so_luong_ton, dang_kinh_doanh)
SELECT id, 'TRA-ATISO-100T', 'Hộp 100 túi lọc (200g)', '200g', 85000, 50, true
FROM san_pham WHERE slug = 'tra-atiso-tui-loc-da-lat';

INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, quy_cach, gia_ban, so_luong_ton, dang_kinh_doanh)
SELECT id, 'TRA-ATISO-50T', 'Hộp 50 túi lọc (100g)', '100g', 48000, 35, true
FROM san_pham WHERE slug = 'tra-atiso-tui-loc-da-lat';

-- 7.2. Trà Oolong Cầu Đất Thượng Hạng (Trà Đà Lạt)
INSERT INTO san_pham (danh_muc_id, ten, slug, mo_ta_ngan, mo_ta, trang_thai)
SELECT id, 'Trà Oolong Cầu Đất Thượng Hạng', 'tra-oolong-cau-dat-thuong-hang',
       'Búp trà Oolong Cầu Đất viên tròn đều đặn, hậu vị ngọt sâu lắng',
       'Thu hái từ những đồi trà Cầu Đất ở độ cao trên 1.500m quanh năm sương mây bao phủ. Quy trình lên men bán phần truyền thống giữ trọn hương hoa tự nhiên và vị ngọt đậm.',
       'CONG_KHAI'
FROM danh_muc WHERE slug = 'tra-da-lat';

INSERT INTO anh_san_pham (san_pham_id, object_key, alt_text, thu_tu, la_anh_dai_dien)
SELECT id, '/images/sp-tra-oolong-1.jpg', 'Hộp thiếc Trà Oolong Cầu Đất', 1, true
FROM san_pham WHERE slug = 'tra-oolong-cau-dat-thuong-hang';

INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, quy_cach, gia_ban, so_luong_ton, dang_kinh_doanh)
SELECT id, 'TRA-OOLONG-250G', 'Hộp thiếc cao cấp 250g', '250g', 180000, 40, true
FROM san_pham WHERE slug = 'tra-oolong-cau-dat-thuong-hang';

-- 7.3. Cà phê Arabica Cầu Đất Rang Mộc (Cà phê Cầu Đất)
INSERT INTO san_pham (danh_muc_id, ten, slug, mo_ta_ngan, mo_ta, trang_thai)
SELECT id, 'Cà Phê Arabica Cầu Đất Rang Mộc', 'ca-phe-arabica-cau-dat-rang-moc',
       'Arabica Cầu Đất nguyên chất 100%, chua thanh tao nhã, hương thơm ngát',
       'Được mệnh danh là nữ hoàng cà phê Việt Nam, Arabica sinh trưởng tại Cầu Đất có vị chua thanh thanh, hậu ngọt quyến rũ, hương trái cây nhiệt đới lan tỏa.',
       'CONG_KHAI'
FROM danh_muc WHERE slug = 'ca-phe-cau-dat';

INSERT INTO anh_san_pham (san_pham_id, object_key, alt_text, thu_tu, la_anh_dai_dien)
SELECT id, '/images/sp-cafe-arabica-1.jpg', 'Gói cà phê Arabica Cầu Đất rang mộc', 1, true
FROM san_pham WHERE slug = 'ca-phe-arabica-cau-dat-rang-moc';

INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, quy_cach, gia_ban, so_luong_ton, dang_kinh_doanh)
SELECT id, 'CF-ARABICA-500G-BOT', 'Gói 500g xay pha phin', '500g', 165000, 60, true
FROM san_pham WHERE slug = 'ca-phe-arabica-cau-dat-rang-moc';

INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, quy_cach, gia_ban, so_luong_ton, dang_kinh_doanh)
SELECT id, 'CF-ARABICA-500G-HAT', 'Gói 500g nguyên hạt (Bean)', '500g', 165000, 25, true
FROM san_pham WHERE slug = 'ca-phe-arabica-cau-dat-rang-moc';

-- 7.4. Hồng Treo Gió Đà Lạt Công Nghệ Nhật (Trái cây sấy & Mứt)
INSERT INTO san_pham (danh_muc_id, ten, slug, mo_ta_ngan, mo_ta, trang_thai)
SELECT id, 'Hồng Treo Gió Đà Lạt Thượng Hạng', 'hong-treo-gio-da-lat-thuong-hang',
       'Hồng dẻo quánh, mật ngọt lịm tự nhiên, công nghệ treo gió Hoshigaki Nhật Bản',
       'Từng quả hồng trứng Đà Lạt chín mọng được gọt vỏ và treo hong trong gió lành cao nguyên suốt 30 ngày. Vỏ ngoài dai nhẹ, bên trong ứa mật ngọt thanh dịu.',
       'CONG_KHAI'
FROM danh_muc WHERE slug = 'trai-cay-say-va-mut';

INSERT INTO anh_san_pham (san_pham_id, object_key, alt_text, thu_tu, la_anh_dai_dien)
SELECT id, '/images/sp-hong-treo-1.jpg', 'Hộp hồng treo gió Đà Lạt', 1, true
FROM san_pham WHERE slug = 'hong-treo-gio-da-lat-thuong-hang';

INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, quy_cach, gia_ban, so_luong_ton, dang_kinh_doanh)
SELECT id, 'HONG-TREO-500G', 'Hộp hút chân không 500g', '500g', 220000, 30, true
FROM san_pham WHERE slug = 'hong-treo-gio-da-lat-thuong-hang';

-- Biến thể thử nghiệm số lượng tồn <= 10 (chuyển Tạm hết hàng theo BR-011)
INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, quy_cach, gia_ban, so_luong_ton, dang_kinh_doanh)
SELECT id, 'HONG-TREO-1KG-VIP', 'Hộp quà đặc biệt 1kg', '1kg', 420000, 5, true
FROM san_pham WHERE slug = 'hong-treo-gio-da-lat-thuong-hang';

-- 7.5. Bột Matcha Dalat Farm Nguyên Chất (Bột Matcha)
INSERT INTO san_pham (danh_muc_id, ten, slug, mo_ta_ngan, mo_ta, trang_thai)
SELECT id, 'Bột Matcha Dalat Farm Nguyên Chất', 'bot-matcha-dalat-farm-nguyen-chat',
       'Bột trà xanh Matcha mịn màng, màu ngọc bích tươi sáng, vị chát dịu ngọt hậu',
       'Được nghiền bằng cối đá granite từ những lá trà che râm (Tencha) trồng tại vùng chè Cầu Đất mát mẻ quanh năm. Dùng pha đồ uống, làm bánh hoặc chăm sóc da.',
       'CONG_KHAI'
FROM danh_muc WHERE slug = 'bot-matcha';

INSERT INTO anh_san_pham (san_pham_id, object_key, alt_text, thu_tu, la_anh_dai_dien)
SELECT id, '/images/sp-matcha-1.jpg', 'Hũ bột Matcha Dalat Farm', 1, true
FROM san_pham WHERE slug = 'bot-matcha-dalat-farm-nguyen-chat';

INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, quy_cach, gia_ban, so_luong_ton, dang_kinh_doanh)
SELECT id, 'MATCHA-100G', 'Hũ thủy tinh 100g', '100g', 120000, 45, true
FROM san_pham WHERE slug = 'bot-matcha-dalat-farm-nguyen-chat';

-- 7.6. Hạt Mắc Ca Lâm Đồng Sấy Nứt Vỏ (Hạt dinh dưỡng)
INSERT INTO san_pham (danh_muc_id, ten, slug, mo_ta_ngan, mo_ta, trang_thai)
SELECT id, 'Hạt Mắc Ca Lâm Đồng Sấy Nứt Vỏ', 'hat-mac-ca-lam-dong-say-nut-vo',
       'Mắc ca loại 1 hạt to tròn, bùi béo tự nhiên, kèm dụng cụ tách vỏ',
       'Thu hoạch từ các nông trại mắc ca thổ nhưỡng bazan màu mỡ tại Lâm Đồng. Sấy chín chậm giữ trọn tinh dầu omega-3, vitamin và khoáng chất thiết yếu.',
       'CONG_KHAI'
FROM danh_muc WHERE slug = 'hat-dinh-duong';

INSERT INTO anh_san_pham (san_pham_id, object_key, alt_text, thu_tu, la_anh_dai_dien)
SELECT id, '/images/sp-macca-1.jpg', 'Túi zip hạt Mắc ca Lâm Đồng', 1, true
FROM san_pham WHERE slug = 'hat-mac-ca-lam-dong-say-nut-vo';

INSERT INTO bien_the_san_pham (san_pham_id, sku, ten_bien_the, quy_cach, gia_ban, so_luong_ton, dang_kinh_doanh)
SELECT id, 'MACCA-500G', 'Hũ 500g kèm khuy nạy vỏ', '500g', 140000, 70, true
FROM san_pham WHERE slug = 'hat-mac-ca-lam-dong-say-nut-vo';

-- =============================================================================
-- 8. CẤU HÌNH BANNER VÀ TRANG CHỦ MẪU
-- =============================================================================
INSERT INTO banner (ten, image_key, alt_text, link_url, thu_tu, dang_hoat_dong) VALUES
    ('Khám Phá Hương Vị Đà Lạt Mù Sương', '/images/banner-dalat-tea.jpg', 'Đồi chè Cầu Đất Đà Lạt buổi sớm', '/san-pham', 1, true),
    ('Hồng Treo Gió Mật Ngọt Mùa Mới', '/images/banner-hong-treo.jpg', 'Hồng treo gió mùa thu hoạch cao nguyên', '/san-pham/hong-treo-gio-da-lat-thuong-hang', 2, true);

INSERT INTO cau_hinh_trang_chu (ma_cau_hinh, du_lieu, version) VALUES
    ('TRANG_CHU_CHINH', '{
        "hero": {
            "tieuDe": "Tinh Hoa Đà Lạt Trong Từng Món Quà",
            "tieuDePhu": "Đặc sản đóng gói thượng hạng thu hái từ các nông trại cao nguyên sương mây",
            "nutHanhDong": "Khám Phá Ngay",
            "duongDan": "/san-pham"
        },
        "khoiNoiBat": [
            {"ma": "CAM_KET_CHAT_LUONG", "tieuDe": "100% Tự Nhiên", "moTa": "Nông sản sạch chọn lọc từ Cầu Đất và thung lũng Đà Lạt"},
            {"ma": "GIAO_HANG_COD", "tieuDe": "Thanh Toán COD", "moTa": "Giao hàng toàn quốc, đồng kiểm khi nhận hàng"},
            {"ma": "HO_TRO_247", "tieuDe": "Chăm Sóc Chu Đáo", "moTa": "Đội ngũ bản địa am hiểu sâu sắc từng thức quà"}
        ]
    }'::jsonb, 1);
