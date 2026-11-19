-- =============================================================================
-- NUTRIDALAT - DATABASE SCHEMA MIGRATION V1
-- File: V1__initial_schema.sql
-- Hệ quản trị CSDL: PostgreSQL 16+ (Supabase)
-- Tiêu chuẩn: Chuẩn hóa 28 bảng nghiệp vụ DB-01 V1.3
-- Căn cứ: SRS V2.1 REV2, ERD V1.3, Từ điển dữ liệu V1.3, Quyết định thiết kế V1.3
-- Tích hợp: Hybrid Geoapify (DB-D13, DB-D14, DB-D15, D-13/M-04)
-- =============================================================================

-- =============================================================================
-- 0. PHẦN MỞ RỘNG (EXTENSIONS)
-- =============================================================================
CREATE EXTENSION IF NOT EXISTS "btree_gist";

-- =============================================================================
-- 1. PHÂN HỆ 1: DANH MỤC & SẢN PHẨM (BẢNG 1 - 4)
-- =============================================================================

-- 1.1. Bảng danh_muc: Quản lý 5 nhóm danh mục đặc sản chính (Không có parent_id)
CREATE TABLE IF NOT EXISTS danh_muc (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ten VARCHAR(150) NOT NULL,
    slug VARCHAR(180) NOT NULL,
    mo_ta TEXT NULL,
    thu_tu INTEGER NOT NULL DEFAULT 0,
    dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_danh_muc_slug UNIQUE (slug),
    CONSTRAINT chk_danh_muc_thu_tu CHECK (thu_tu >= 0)
);

CREATE INDEX IF NOT EXISTS idx_danh_muc_slug ON danh_muc(slug);
CREATE INDEX IF NOT EXISTS idx_danh_muc_hien_thi ON danh_muc(dang_hoat_dong, thu_tu) WHERE deleted_at IS NULL;

-- 1.2. Bảng san_pham: Quản lý thông tin chung của sản phẩm đặc sản Đà Lạt
CREATE TABLE IF NOT EXISTS san_pham (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    danh_muc_id BIGINT NOT NULL,
    ten VARCHAR(250) NOT NULL,
    slug VARCHAR(280) NOT NULL,
    mo_ta_ngan VARCHAR(500) NULL,
    mo_ta TEXT NULL,
    trang_thai VARCHAR(24) NOT NULL,
    deleted_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_san_pham_slug UNIQUE (slug),
    CONSTRAINT fk_san_pham_danh_muc FOREIGN KEY (danh_muc_id) REFERENCES danh_muc(id) ON DELETE RESTRICT,
    CONSTRAINT chk_san_pham_trang_thai CHECK (trang_thai IN ('CONG_KHAI', 'AN_NOI_BO'))
);

CREATE INDEX IF NOT EXISTS idx_san_pham_slug ON san_pham(slug);
CREATE INDEX IF NOT EXISTS idx_san_pham_danh_muc_trang_thai ON san_pham(danh_muc_id, trang_thai) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_san_pham_search ON san_pham(ten);

-- 1.3. Bảng anh_san_pham: Quản lý bộ sưu tập hình ảnh thực tế của từng sản phẩm
CREATE TABLE IF NOT EXISTS anh_san_pham (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    san_pham_id BIGINT NOT NULL,
    object_key TEXT NOT NULL,
    alt_text VARCHAR(250) NULL,
    thu_tu INTEGER NOT NULL DEFAULT 0,
    la_anh_dai_dien BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_anh_san_pham_sp FOREIGN KEY (san_pham_id) REFERENCES san_pham(id) ON DELETE CASCADE,
    CONSTRAINT chk_anh_san_pham_thu_tu CHECK (thu_tu >= 0)
);

CREATE INDEX IF NOT EXISTS idx_anh_san_pham_sp_order ON anh_san_pham(san_pham_id, thu_tu);

-- 1.4. Bảng bien_the_san_pham: Quản lý các quy cách đóng gói và tồn kho theo biến thể
CREATE TABLE IF NOT EXISTS bien_the_san_pham (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    san_pham_id BIGINT NOT NULL,
    sku VARCHAR(80) NOT NULL,
    ten_bien_the VARCHAR(180) NOT NULL,
    quy_cach VARCHAR(180) NULL,
    gia_ban NUMERIC(14,0) NOT NULL,
    so_luong_ton INTEGER NOT NULL DEFAULT 0,
    dang_kinh_doanh BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_bien_the_san_pham_sku UNIQUE (sku),
    CONSTRAINT fk_bien_the_san_pham_sp FOREIGN KEY (san_pham_id) REFERENCES san_pham(id) ON DELETE RESTRICT,
    CONSTRAINT chk_bien_the_gia_ban CHECK (gia_ban >= 0),
    CONSTRAINT chk_bien_the_so_luong_ton CHECK (so_luong_ton >= 0)
);

CREATE INDEX IF NOT EXISTS idx_bien_the_sku ON bien_the_san_pham(sku);
CREATE INDEX IF NOT EXISTS idx_bien_the_san_pham ON bien_the_san_pham(san_pham_id) WHERE deleted_at IS NULL;

-- =============================================================================
-- 2. PHÂN HỆ 5 (TẠO TRƯỚC): QUẢN TRỊ NỘI BỘ, RBAC & AUDIT (BẢNG 5 - 10)
-- Tạo trước để các bảng phân hệ khác tham chiếu actor_tai_khoan_id
-- =============================================================================

-- 2.1. Bảng tai_khoan_noi_bo: Quản lý tài khoản đăng nhập của nhân viên và quản trị viên
CREATE TABLE IF NOT EXISTS tai_khoan_noi_bo (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ten_dang_nhap VARCHAR(120) NOT NULL,
    mat_khau_hash TEXT NOT NULL,
    ho_ten VARCHAR(180) NOT NULL,
    email VARCHAR(254) NULL,
    so_dien_thoai VARCHAR(30) NULL,
    dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE,
    doi_mat_khau_lan_dau BOOLEAN NOT NULL DEFAULT FALSE,
    lan_dang_nhap_cuoi TIMESTAMPTZ NULL,
    disabled_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_tai_khoan_ten_dang_nhap UNIQUE (ten_dang_nhap),
    CONSTRAINT uq_tai_khoan_email UNIQUE (email)
);

CREATE INDEX IF NOT EXISTS idx_tai_khoan_ten_dang_nhap ON tai_khoan_noi_bo(ten_dang_nhap);
CREATE INDEX IF NOT EXISTS idx_tai_khoan_dang_hoat_dong ON tai_khoan_noi_bo(dang_hoat_dong);

-- 2.2. Bảng vai_tro: Định nghĩa các vai trò trong hệ thống (RBAC)
CREATE TABLE IF NOT EXISTS vai_tro (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ma VARCHAR(60) NOT NULL,
    ten VARCHAR(120) NOT NULL,
    mo_ta TEXT NULL,
    dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_vai_tro_ma UNIQUE (ma)
);

CREATE INDEX IF NOT EXISTS idx_vai_tro_ma ON vai_tro(ma);

-- 2.3. Bảng quyen: Danh mục các quyền nghiệp vụ chi tiết
CREATE TABLE IF NOT EXISTS quyen (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ma VARCHAR(100) NOT NULL,
    ten VARCHAR(150) NOT NULL,
    mo_ta TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_quyen_ma UNIQUE (ma)
);

CREATE INDEX IF NOT EXISTS idx_quyen_ma ON quyen(ma);

-- 2.4. Bảng tai_khoan_vai_tro: Quan hệ N-N giữa tài khoản và vai trò (Composite PK)
CREATE TABLE IF NOT EXISTS tai_khoan_vai_tro (
    tai_khoan_id BIGINT NOT NULL,
    vai_tro_id BIGINT NOT NULL,
    assigned_by BIGINT NULL,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (tai_khoan_id, vai_tro_id),
    CONSTRAINT fk_tk_vt_tai_khoan FOREIGN KEY (tai_khoan_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE CASCADE,
    CONSTRAINT fk_tk_vt_vai_tro FOREIGN KEY (vai_tro_id) REFERENCES vai_tro(id) ON DELETE RESTRICT,
    CONSTRAINT fk_tk_vt_assigned_by FOREIGN KEY (assigned_by) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL
);

-- 2.5. Bảng vai_tro_quyen: Quan hệ N-N giữa vai trò và quyền (Composite PK)
CREATE TABLE IF NOT EXISTS vai_tro_quyen (
    vai_tro_id BIGINT NOT NULL,
    quyen_id BIGINT NOT NULL,
    assigned_by BIGINT NULL,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (vai_tro_id, quyen_id),
    CONSTRAINT fk_vt_q_vai_tro FOREIGN KEY (vai_tro_id) REFERENCES vai_tro(id) ON DELETE CASCADE,
    CONSTRAINT fk_vt_q_quyen FOREIGN KEY (quyen_id) REFERENCES quyen(id) ON DELETE RESTRICT,
    CONSTRAINT fk_vt_q_assigned_by FOREIGN KEY (assigned_by) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL
);

-- 2.6. Bảng nhat_ky_hoat_dong: Audit log bảo vệ dữ liệu PII và kiểm soát thay đổi
CREATE TABLE IF NOT EXISTS nhat_ky_hoat_dong (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    actor_tai_khoan_id BIGINT NULL,
    loai_su_kien VARCHAR(80) NOT NULL,
    doi_tuong VARCHAR(80) NOT NULL,
    doi_tuong_id VARCHAR(100) NULL,
    request_id VARCHAR(100) NULL,
    ket_qua VARCHAR(24) NOT NULL,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_tai_khoan_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_audit_ket_qua CHECK (ket_qua IN ('THANH_CONG', 'THAT_BAI', 'BI_TU_CHOI'))
);

CREATE INDEX IF NOT EXISTS idx_audit_loai_created ON nhat_ky_hoat_dong(loai_su_kien, created_at DESC);

-- =============================================================================
-- 3. PHÂN HỆ 2: ĐỊA GIỚI HÀNH CHÍNH & VẬN CHUYỂN (BẢNG 11 - 14)
-- =============================================================================

-- 3.1. Bảng khu_vuc_van_chuyen: Danh mục phân vùng vận chuyển cơ sở
CREATE TABLE IF NOT EXISTS khu_vuc_van_chuyen (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ma_vung VARCHAR(32) NOT NULL,
    ten_vung VARCHAR(120) NOT NULL,
    mo_ta VARCHAR(255) NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_khu_vuc_ma_vung UNIQUE (ma_vung)
);

CREATE INDEX IF NOT EXISTS idx_khu_vuc_ma_vung ON khu_vuc_van_chuyen(ma_vung);

-- 3.2. Bảng tinh_thanh: Danh mục tỉnh/thành phố trực thuộc Trung ương
CREATE TABLE IF NOT EXISTS tinh_thanh (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ma VARCHAR(30) NOT NULL,
    ten VARCHAR(150) NOT NULL,
    dang_hieu_luc BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_tinh_thanh_ma UNIQUE (ma)
);

CREATE INDEX IF NOT EXISTS idx_tinh_thanh_ma ON tinh_thanh(ma);

-- 3.3. Bảng phuong_xa: Danh mục phường/xã liên kết với tỉnh/thành và phân vùng
CREATE TABLE IF NOT EXISTS phuong_xa (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tinh_thanh_id BIGINT NOT NULL,
    khu_vuc_van_chuyen_id BIGINT NOT NULL,
    ma VARCHAR(30) NOT NULL,
    ten VARCHAR(180) NOT NULL,
    dang_hieu_luc BOOLEAN NOT NULL DEFAULT TRUE,
    hieu_luc_tu DATE NULL,
    hieu_luc_den DATE NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_phuong_xa_ma UNIQUE (ma),
    CONSTRAINT uq_phuong_xa_id_tinh UNIQUE (id, tinh_thanh_id), -- Ràng buộc INT-01 phục vụ Composite FK
    CONSTRAINT fk_phuong_xa_tinh FOREIGN KEY (tinh_thanh_id) REFERENCES tinh_thanh(id) ON DELETE RESTRICT,
    CONSTRAINT fk_phuong_xa_khu_vuc FOREIGN KEY (khu_vuc_van_chuyen_id) REFERENCES khu_vuc_van_chuyen(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_phuong_xa_ma ON phuong_xa(ma);
CREATE INDEX IF NOT EXISTS idx_phuong_xa_tinh ON phuong_xa(tinh_thanh_id);

-- 3.4. Bảng bang_phi_van_chuyen: Cấu hình cước bước km và cước phân vùng dự phòng 3 cấp
CREATE TABLE IF NOT EXISTS bang_phi_van_chuyen (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    loai_quy_tac VARCHAR(16) NOT NULL,
    pham_vi VARCHAR(16) NULL,
    khu_vuc_van_chuyen_id BIGINT NULL,
    tinh_thanh_id BIGINT NULL,
    phuong_xa_id BIGINT NULL,
    phi NUMERIC(14,0) NULL,
    cuc_ly_co_so_km NUMERIC(8,3) NULL,
    buoc_nhay_km NUMERIC(8,3) NULL,
    phi_co_so NUMERIC(14,0) NULL,
    phi_buoc_nhay NUMERIC(14,0) NULL,
    phi_tran NUMERIC(14,0) NULL,
    so_ngay_min SMALLINT NOT NULL,
    so_ngay_max SMALLINT NOT NULL,
    hieu_luc_tu TIMESTAMPTZ NOT NULL,
    hieu_luc_den TIMESTAMPTZ NULL,
    dang_ap_dung BOOLEAN NOT NULL DEFAULT TRUE,
    actor_cap_nhat_id BIGINT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_bang_phi_id_loai UNIQUE (id, loai_quy_tac), -- Khóa duy nhất ghép phục vụ Composite FK (DB-D15)
    CONSTRAINT fk_bang_phi_actor FOREIGN KEY (actor_cap_nhat_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT fk_bang_phi_khu_vuc FOREIGN KEY (khu_vuc_van_chuyen_id) REFERENCES khu_vuc_van_chuyen(id) ON DELETE RESTRICT,
    CONSTRAINT fk_bang_phi_tinh FOREIGN KEY (tinh_thanh_id) REFERENCES tinh_thanh(id) ON DELETE RESTRICT,
    CONSTRAINT fk_bang_phi_phuong_xa FOREIGN KEY (phuong_xa_id) REFERENCES phuong_xa(id) ON DELETE RESTRICT,
    CONSTRAINT chk_bang_phi_so_ngay CHECK (so_ngay_max >= so_ngay_min AND so_ngay_min >= 0),
    CONSTRAINT chk_bang_phi_thoi_gian_hieu_luc CHECK (hieu_luc_den IS NULL OR hieu_luc_den > hieu_luc_tu),
    CONSTRAINT chk_loai_quy_tac_toan_ven CHECK (
        (
            -- Nhánh 1: KM_STEP (Tính cước theo cự ly km phân bậc)
            loai_quy_tac = 'KM_STEP'
            AND cuc_ly_co_so_km IS NOT NULL AND cuc_ly_co_so_km >= 0
            AND buoc_nhay_km IS NOT NULL AND buoc_nhay_km > 0
            AND phi_co_so IS NOT NULL AND phi_co_so >= 0
            AND phi_buoc_nhay IS NOT NULL AND phi_buoc_nhay >= 0
            AND phi_tran IS NOT NULL AND phi_tran >= phi_co_so
            AND (phi_tran % 1000 = 0)
            AND phi IS NULL
            AND pham_vi IS NULL
            AND khu_vuc_van_chuyen_id IS NULL
            AND tinh_thanh_id IS NULL
            AND phuong_xa_id IS NULL
        )
        OR
        (
            -- Nhánh 2: FALLBACK_ZONE (Biểu phí phân vùng dự phòng 3 cấp)
            loai_quy_tac = 'FALLBACK_ZONE'
            AND phi IS NOT NULL AND phi >= 0
            AND pham_vi IS NOT NULL AND pham_vi IN ('VUNG', 'TINH', 'PHUONG_XA')
            AND cuc_ly_co_so_km IS NULL
            AND buoc_nhay_km IS NULL
            AND phi_co_so IS NULL
            AND phi_buoc_nhay IS NULL
            AND phi_tran IS NULL
            AND (
                (pham_vi = 'PHUONG_XA' AND phuong_xa_id IS NOT NULL AND tinh_thanh_id IS NULL AND khu_vuc_van_chuyen_id IS NULL) OR
                (pham_vi = 'TINH' AND tinh_thanh_id IS NOT NULL AND phuong_xa_id IS NULL AND khu_vuc_van_chuyen_id IS NULL) OR
                (pham_vi = 'VUNG' AND khu_vuc_van_chuyen_id IS NOT NULL AND tinh_thanh_id IS NULL AND phuong_xa_id IS NULL)
            )
        )
    )
);

-- 4 Exclusion Constraints qua btree_gist chống chồng lấn thời gian hiệu lực
ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_phuong_xa
EXCLUDE USING gist (phuong_xa_id WITH =, tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
WHERE (loai_quy_tac = 'FALLBACK_ZONE' AND pham_vi = 'PHUONG_XA' AND dang_ap_dung = true);

ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_tinh
EXCLUDE USING gist (tinh_thanh_id WITH =, tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
WHERE (loai_quy_tac = 'FALLBACK_ZONE' AND pham_vi = 'TINH' AND dang_ap_dung = true);

ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_vung
EXCLUDE USING gist (khu_vuc_van_chuyen_id WITH =, tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
WHERE (loai_quy_tac = 'FALLBACK_ZONE' AND pham_vi = 'VUNG' AND dang_ap_dung = true);

ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_km_step
EXCLUDE USING gist (tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
WHERE (loai_quy_tac = 'KM_STEP' AND dang_ap_dung = true);

-- =============================================================================
-- 4. PHÂN HỆ 3: ĐƠN HÀNG, TỒN KHO & HOÀN HÀNG (BẢNG 15 - 21)
-- =============================================================================

-- 4.1. Bảng don_hang: Quản lý đơn hàng COD, snapshot thông tin người nhận, snapshot vận chuyển Hybrid
CREATE TABLE IF NOT EXISTS don_hang (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ma_don_hang VARCHAR(32) NOT NULL,
    khoa_idempotency VARCHAR(128) NOT NULL,
    hash_yeu_cau VARCHAR(128) NOT NULL,
    trang_thai VARCHAR(32) NOT NULL,
    ho_ten_nguoi_nhan VARCHAR(180) NOT NULL,
    so_dien_thoai VARCHAR(30) NOT NULL,
    tinh_thanh_id BIGINT NOT NULL,
    phuong_xa_id BIGINT NOT NULL,
    ma_tinh_snapshot VARCHAR(30) NULL,
    ten_tinh_snapshot VARCHAR(180) NOT NULL,
    ma_phuong_xa_snapshot VARCHAR(30) NULL,
    ten_phuong_xa_snapshot VARCHAR(180) NOT NULL,
    dia_chi_chi_tiet VARCHAR(500) NOT NULL,
    ghi_chu_giao_hang VARCHAR(1000) NULL,
    bang_phi_van_chuyen_id BIGINT NOT NULL,
    loai_quy_tac_phi VARCHAR(16) NOT NULL,
    khoang_cach_km NUMERIC(8,3) NULL,
    nguon_khoang_cach VARCHAR(30) NOT NULL,
    phuong_thuc_tinh_phi VARCHAR(30) NOT NULL,
    khu_vuc_van_chuyen_snapshot VARCHAR(40) NOT NULL,
    tien_hang NUMERIC(14,0) NOT NULL,
    phi_van_chuyen NUMERIC(14,0) NOT NULL,
    tong_cod NUMERIC(14,0) NOT NULL,
    phuong_thuc_thanh_toan VARCHAR(16) NOT NULL DEFAULT 'COD',
    so_ngay_giao_min SMALLINT NOT NULL,
    so_ngay_giao_max SMALLINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    confirmed_at TIMESTAMPTZ NULL,
    handed_to_carrier_at TIMESTAMPTZ NULL,
    delivered_at TIMESTAMPTZ NULL,
    cancelled_at TIMESTAMPTZ NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_don_hang_ma UNIQUE (ma_don_hang),
    CONSTRAINT uq_don_hang_idempotency UNIQUE (khoa_idempotency),
    CONSTRAINT chk_don_hang_trang_thai CHECK (trang_thai IN ('CHO_XAC_NHAN', 'DANG_CHUAN_BI', 'DANG_GIAO', 'GIAO_THANH_CONG', 'GIAO_THAT_BAI', 'CHO_HOAN_HANG', 'DA_HOAN_HANG', 'DA_HUY')),
    CONSTRAINT chk_don_hang_tien_hang CHECK (tien_hang >= 0),
    CONSTRAINT chk_don_hang_phi_van_chuyen CHECK (phi_van_chuyen >= 0),
    CONSTRAINT chk_don_hang_tong_cod CHECK (tong_cod >= 0 AND tong_cod = tien_hang + phi_van_chuyen),
    CONSTRAINT chk_don_hang_pttt CHECK (phuong_thuc_thanh_toan = 'COD'),
    CONSTRAINT chk_don_hang_so_ngay CHECK (so_ngay_giao_max >= so_ngay_giao_min AND so_ngay_giao_min >= 0),
    CONSTRAINT chk_don_hang_khoang_cach CHECK (khoang_cach_km IS NULL OR khoang_cach_km >= 0),
    CONSTRAINT chk_don_hang_nguon_kc CHECK (nguon_khoang_cach IN ('GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID', 'FALLBACK')),
    CONSTRAINT chk_don_hang_pt_tinh_phi CHECK (phuong_thuc_tinh_phi IN ('GEOAPIFY_KM', 'FALLBACK_ZONE')),
    CONSTRAINT chk_don_hang_loai_quy_tac_phi CHECK (loai_quy_tac_phi IN ('KM_STEP', 'FALLBACK_ZONE')),
    -- Khóa ngoại kết hợp bảo đảm cặp xã-tỉnh hợp lệ (Ràng buộc INT-01)
    CONSTRAINT fk_don_hang_phuong_xa_tinh FOREIGN KEY (phuong_xa_id, tinh_thanh_id) REFERENCES phuong_xa(id, tinh_thanh_id) ON DELETE RESTRICT,
    -- Khóa ngoại ghép bảo đảm trỏ đúng quy tắc phí cùng loại (DB-D15)
    CONSTRAINT fk_don_hang_bang_phi_composite FOREIGN KEY (bang_phi_van_chuyen_id, loai_quy_tac_phi) REFERENCES bang_phi_van_chuyen(id, loai_quy_tac) ON DELETE RESTRICT,
    -- Ràng buộc toàn vẹn vận chuyển đồng bộ phương thức tính cước và cự ly (BLOCK-V13-01)
    CONSTRAINT chk_don_hang_van_chuyen_toan_ven CHECK (
        (
            phuong_thuc_tinh_phi = 'GEOAPIFY_KM'
            AND loai_quy_tac_phi = 'KM_STEP'
            AND khoang_cach_km IS NOT NULL AND khoang_cach_km >= 0
            AND nguon_khoang_cach IN ('GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID')
        )
        OR
        (
            phuong_thuc_tinh_phi = 'FALLBACK_ZONE'
            AND loai_quy_tac_phi = 'FALLBACK_ZONE'
            AND khoang_cach_km IS NULL
            AND nguon_khoang_cach = 'FALLBACK'
        )
    )
);

CREATE INDEX IF NOT EXISTS idx_don_hang_ma ON don_hang(ma_don_hang);
CREATE INDEX IF NOT EXISTS idx_don_hang_trang_thai ON don_hang(trang_thai);
CREATE INDEX IF NOT EXISTS idx_don_hang_sdt ON don_hang(so_dien_thoai);
CREATE INDEX IF NOT EXISTS idx_don_hang_created ON don_hang(created_at DESC);

-- 4.2. Bảng chi_tiet_don_hang: Danh sách biến thể trong đơn và snapshot thông tin sản phẩm
CREATE TABLE IF NOT EXISTS chi_tiet_don_hang (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    don_hang_id BIGINT NOT NULL,
    bien_the_san_pham_id BIGINT NOT NULL,
    ten_san_pham_snapshot VARCHAR(250) NOT NULL,
    ten_bien_the_snapshot VARCHAR(180) NOT NULL,
    sku_snapshot VARCHAR(80) NOT NULL,
    quy_cach_snapshot VARCHAR(180) NULL,
    so_luong INTEGER NOT NULL,
    don_gia NUMERIC(14,0) NOT NULL,
    thanh_tien NUMERIC(14,0) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ctdh_don_hang FOREIGN KEY (don_hang_id) REFERENCES don_hang(id) ON DELETE CASCADE,
    CONSTRAINT fk_ctdh_bien_the FOREIGN KEY (bien_the_san_pham_id) REFERENCES bien_the_san_pham(id) ON DELETE RESTRICT,
    CONSTRAINT chk_ctdh_so_luong CHECK (so_luong > 0),
    CONSTRAINT chk_ctdh_don_gia CHECK (don_gia >= 0),
    CONSTRAINT chk_ctdh_thanh_tien CHECK (thanh_tien = so_luong * don_gia),
    CONSTRAINT uq_chi_tiet_don_hang_don_bien_the UNIQUE (don_hang_id, bien_the_san_pham_id),
    CONSTRAINT uq_chi_tiet_don_hang_id_bien_the UNIQUE (id, bien_the_san_pham_id), -- Đích tham chiếu INT-02
    CONSTRAINT uq_chi_tiet_don_hang_id_don_hang UNIQUE (id, don_hang_id)          -- Đích tham chiếu INT-04, BLOCK-01, BLOCK-02
);

CREATE INDEX IF NOT EXISTS idx_ctdh_don_hang ON chi_tiet_don_hang(don_hang_id);
CREATE INDEX IF NOT EXISTS idx_ctdh_bien_the ON chi_tiet_don_hang(bien_the_san_pham_id);

-- 4.3. Bảng lich_su_don_hang: Nhật ký chuyển trạng thái phục vụ kiểm toán vận hành
CREATE TABLE IF NOT EXISTS lich_su_don_hang (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    don_hang_id BIGINT NOT NULL,
    trang_thai_cu VARCHAR(32) NULL,
    trang_thai_moi VARCHAR(32) NOT NULL,
    hanh_dong VARCHAR(40) NOT NULL,
    ly_do TEXT NULL,
    actor_tai_khoan_id BIGINT NULL,
    nguon_thao_tac VARCHAR(24) NOT NULL,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lsdh_don_hang FOREIGN KEY (don_hang_id) REFERENCES don_hang(id) ON DELETE CASCADE,
    CONSTRAINT fk_lsdh_actor FOREIGN KEY (actor_tai_khoan_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_lsdh_nguon CHECK (nguon_thao_tac IN ('KHACH_HANG', 'NHAN_VIEN', 'ADMIN', 'HE_THONG'))
);

CREATE INDEX IF NOT EXISTS idx_lsdh_don_hang ON lich_su_don_hang(don_hang_id, created_at DESC);

-- 4.4. Bảng lan_giao_hang: Theo dõi tiến trình từng lần bàn giao và giao hàng thực tế
CREATE TABLE IF NOT EXISTS lan_giao_hang (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    don_hang_id BIGINT NOT NULL,
    lan_thu SMALLINT NOT NULL,
    ket_qua VARCHAR(24) NOT NULL,
    thoi_diem_ban_giao TIMESTAMPTZ NULL,
    thoi_diem_ket_thuc TIMESTAMPTZ NULL,
    ly_do_that_bai TEXT NULL,
    actor_tai_khoan_id BIGINT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_lan_giao_hang_don_lan UNIQUE (don_hang_id, lan_thu),
    CONSTRAINT uq_lan_giao_hang_id_don UNIQUE (id, don_hang_id),
    CONSTRAINT fk_lan_giao_don_hang FOREIGN KEY (don_hang_id) REFERENCES don_hang(id) ON DELETE CASCADE,
    CONSTRAINT fk_lan_giao_actor FOREIGN KEY (actor_tai_khoan_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_lan_giao_lan_thu CHECK (lan_thu > 0),
    CONSTRAINT chk_lan_giao_ket_qua CHECK (ket_qua IN ('DANG_XU_LY', 'THANH_CONG', 'THAT_BAI'))
);

CREATE INDEX IF NOT EXISTS idx_lan_giao_hang_don ON lan_giao_hang(don_hang_id);

-- 4.5. Bảng phieu_hoan_hang: Hồ sơ hoàn hàng tổng hợp của đơn theo quyết định D-06
CREATE TABLE IF NOT EXISTS phieu_hoan_hang (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    don_hang_id BIGINT NOT NULL,
    lan_giao_hang_id BIGINT NULL,
    trang_thai VARCHAR(24) NOT NULL,
    ly_do TEXT NULL,
    thoi_diem_xac_nhan_nhan TIMESTAMPTZ NULL,
    actor_tiep_nhan_id BIGINT NULL,
    ghi_chu_kiem_tra TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_phieu_hoan_hang_don UNIQUE (don_hang_id), -- D-06: mỗi đơn tối đa 1 phiếu hoàn tổng hợp
    CONSTRAINT uq_phieu_hoan_hang_lan_giao UNIQUE (lan_giao_hang_id),
    CONSTRAINT uq_phieu_hoan_hang_id_don UNIQUE (id, don_hang_id), -- Đích tham chiếu cho Composite FK BLOCK-01
    CONSTRAINT fk_phieu_hoan_don_hang FOREIGN KEY (don_hang_id) REFERENCES don_hang(id) ON DELETE RESTRICT,
    CONSTRAINT fk_phieu_hoan_lan_giao FOREIGN KEY (lan_giao_hang_id) REFERENCES lan_giao_hang(id) ON DELETE SET NULL,
    CONSTRAINT fk_phieu_hoan_actor FOREIGN KEY (actor_tiep_nhan_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_phieu_hoan_trang_thai CHECK (trang_thai IN ('CHO_TIEP_NHAN', 'DA_TIEP_NHAN_KIEM_TRA', 'HOAN_TAT'))
);

CREATE INDEX IF NOT EXISTS idx_phieu_hoan_hang_don ON phieu_hoan_hang(don_hang_id);

-- 4.6. Bảng chi_tiet_hang_hoan: Chi tiết số lượng thực nhận và phân loại chất lượng
-- Tuân thủ Phương án A (Composite FK ở CSDL) được duyệt chính thức tại BLOCK-01
CREATE TABLE IF NOT EXISTS chi_tiet_hang_hoan (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    phieu_hoan_hang_id BIGINT NOT NULL,
    chi_tiet_don_hang_id BIGINT NOT NULL,
    bien_the_san_pham_id BIGINT NOT NULL,
    don_hang_id BIGINT NOT NULL, -- BLOCK-01 Option A: bắt buộc NOT NULL phục vụ Composite FK
    so_luong_thuc_nhan INTEGER NOT NULL,
    so_luong_dat_chuan INTEGER NOT NULL,
    so_luong_khong_dat INTEGER NOT NULL,
    ly_do_phan_loai TEXT NULL,
    CONSTRAINT uq_cthh_phieu_chi_tiet UNIQUE (phieu_hoan_hang_id, chi_tiet_don_hang_id),
    CONSTRAINT uq_cthh_id_bien_the UNIQUE (id, bien_the_san_pham_id), -- Đích tham chiếu INT-03
    CONSTRAINT chk_cthh_so_luong_am CHECK (so_luong_thuc_nhan >= 0 AND so_luong_dat_chuan >= 0 AND so_luong_khong_dat >= 0),
    CONSTRAINT chk_cthh_so_luong_toan_ven CHECK (so_luong_thuc_nhan = so_luong_dat_chuan + so_luong_khong_dat),
    CONSTRAINT fk_cthh_bien_the FOREIGN KEY (bien_the_san_pham_id) REFERENCES bien_the_san_pham(id) ON DELETE RESTRICT,
    -- Composite FK 1: Cưỡng chế dòng hoàn thuộc đúng đơn của phiếu hoàn
    CONSTRAINT fk_cthh_phieu_hoan_composite FOREIGN KEY (phieu_hoan_hang_id, don_hang_id) REFERENCES phieu_hoan_hang(id, don_hang_id) ON DELETE CASCADE,
    -- Composite FK 2: Cưỡng chế dòng chi tiết đơn gốc thuộc đúng đơn hàng đó
    CONSTRAINT fk_cthh_chi_tiet_don_composite FOREIGN KEY (chi_tiet_don_hang_id, don_hang_id) REFERENCES chi_tiet_don_hang(id, don_hang_id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_cthh_phieu_hoan ON chi_tiet_hang_hoan(phieu_hoan_hang_id);
CREATE INDEX IF NOT EXISTS idx_cthh_chi_tiet_don ON chi_tiet_hang_hoan(chi_tiet_don_hang_id);

-- 4.7. Bảng bien_dong_ton_kho: Sổ cái ghi nhận mọi giao dịch tăng/giảm số dư kho (Ledger)
CREATE TABLE IF NOT EXISTS bien_dong_ton_kho (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bien_the_san_pham_id BIGINT NOT NULL,
    chi_tiet_don_hang_id BIGINT NULL,
    chi_tiet_hang_hoan_id BIGINT NULL,
    loai_bien_dong VARCHAR(32) NOT NULL,
    so_luong_thay_doi INTEGER NOT NULL,
    ton_truoc INTEGER NOT NULL,
    ton_sau INTEGER NOT NULL,
    khoa_idempotency VARCHAR(160) NOT NULL,
    ly_do TEXT NULL,
    actor_tai_khoan_id BIGINT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_bdtk_idempotency UNIQUE (khoa_idempotency),
    CONSTRAINT fk_bdtk_bien_the FOREIGN KEY (bien_the_san_pham_id) REFERENCES bien_the_san_pham(id) ON DELETE RESTRICT,
    CONSTRAINT fk_bdtk_actor FOREIGN KEY (actor_tai_khoan_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_bdtk_so_luong_khac_khong CHECK (so_luong_thay_doi <> 0),
    CONSTRAINT chk_bdtk_ton_truoc CHECK (ton_truoc >= 0),
    CONSTRAINT chk_bdtk_ton_sau_duong CHECK (ton_sau >= 0),
    CONSTRAINT chk_bdtk_ton_sau_toan_ven CHECK (ton_sau = ton_truoc + so_luong_thay_doi),
    -- Khóa ngoại ghép INT-02 & INT-03 bảo đảm tính khớp biến thể
    CONSTRAINT fk_bdtk_ctdh_bien_the FOREIGN KEY (chi_tiet_don_hang_id, bien_the_san_pham_id) REFERENCES chi_tiet_don_hang(id, bien_the_san_pham_id) ON DELETE RESTRICT,
    CONSTRAINT fk_bdtk_cthh_bien_the FOREIGN KEY (chi_tiet_hang_hoan_id, bien_the_san_pham_id) REFERENCES chi_tiet_hang_hoan(id, bien_the_san_pham_id) ON DELETE RESTRICT,
    CONSTRAINT chk_bdtk_toan_ven CHECK (
        (loai_bien_dong = 'XUAT_BAN_DON' AND so_luong_thay_doi < 0 AND chi_tiet_don_hang_id IS NOT NULL AND chi_tiet_hang_hoan_id IS NULL) OR
        (loai_bien_dong = 'HOAN_TRA_DON_HUY' AND so_luong_thay_doi > 0 AND chi_tiet_don_hang_id IS NOT NULL AND chi_tiet_hang_hoan_id IS NULL) OR
        (loai_bien_dong = 'NHAP_HANG_HOAN_DAT_CHUAN' AND so_luong_thay_doi > 0 AND chi_tiet_hang_hoan_id IS NOT NULL AND chi_tiet_don_hang_id IS NULL) OR
        (loai_bien_dong = 'NHAP_KHO_MOI' AND so_luong_thay_doi > 0 AND chi_tiet_don_hang_id IS NULL AND chi_tiet_hang_hoan_id IS NULL) OR
        (loai_bien_dong = 'XUAT_HU_HONG' AND so_luong_thay_doi < 0 AND chi_tiet_don_hang_id IS NULL AND chi_tiet_hang_hoan_id IS NULL AND ly_do IS NOT NULL) OR
        (loai_bien_dong = 'DIEU_CHINH_KIEM_KE' AND chi_tiet_don_hang_id IS NULL AND chi_tiet_hang_hoan_id IS NULL AND actor_tai_khoan_id IS NOT NULL AND ly_do IS NOT NULL)
    )
);

CREATE INDEX IF NOT EXISTS idx_bdtk_bien_the ON bien_dong_ton_kho(bien_the_san_pham_id);
CREATE INDEX IF NOT EXISTS idx_bdtk_created ON bien_dong_ton_kho(created_at DESC);

-- =============================================================================
-- 5. PHÂN HỆ 4: BẢO MẬT TRUY CẬP ĐƠN & ĐÁNH GIÁ (BẢNG 22 - 24)
-- =============================================================================

-- 5.1. Bảng quyen_truy_cap_don_hang: Quản lý View Grant (Xem Bill) và Review Grant (Đánh giá)
CREATE TABLE IF NOT EXISTS quyen_truy_cap_don_hang (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    don_hang_id BIGINT NOT NULL,
    chi_tiet_don_hang_id BIGINT NULL,
    muc_dich VARCHAR(24) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    issued_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ NULL,
    revoked_at TIMESTAMPTZ NULL,
    consumed_at TIMESTAMPTZ NULL,
    ly_do_thu_hoi TEXT NULL,
    actor_cap_id BIGINT NULL,
    actor_thu_hoi_id BIGINT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_qtcdh_token_hash UNIQUE (token_hash),
    CONSTRAINT uq_qtcdh_id_ctdh UNIQUE (id, chi_tiet_don_hang_id), -- Đích tham chiếu cho Composite FK BLOCK-02
    CONSTRAINT fk_qtcdh_don_hang FOREIGN KEY (don_hang_id) REFERENCES don_hang(id) ON DELETE CASCADE,
    CONSTRAINT fk_qtcdh_actor_cap FOREIGN KEY (actor_cap_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT fk_qtcdh_actor_thu_hoi FOREIGN KEY (actor_thu_hoi_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_qtcdh_muc_dich CHECK ((muc_dich = 'GUI_NHAN_XET' AND chi_tiet_don_hang_id IS NOT NULL) OR (muc_dich = 'XEM_DON')),
    -- Khóa ngoại ghép bảo đảm grant nhận xét thuộc đúng dòng đơn của đúng đơn hàng (INT-04 / BLOCK-02)
    CONSTRAINT fk_qtcdh_ctdh_don_hang FOREIGN KEY (chi_tiet_don_hang_id, don_hang_id) REFERENCES chi_tiet_don_hang(id, don_hang_id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_qtcdh_token_hash ON quyen_truy_cap_don_hang(token_hash);
CREATE INDEX IF NOT EXISTS idx_qtcdh_don_hang ON quyen_truy_cap_don_hang(don_hang_id);

-- 5.2. Bảng nhan_xet_san_pham: Quản lý nhận xét bằng văn bản từ người mua hợp lệ (BR-023)
CREATE TABLE IF NOT EXISTS nhan_xet_san_pham (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    chi_tiet_don_hang_id BIGINT NOT NULL,
    quyen_truy_cap_don_hang_id BIGINT NOT NULL,
    noi_dung TEXT NOT NULL,
    trang_thai VARCHAR(20) NOT NULL DEFAULT 'CHO_DUYET',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMPTZ NULL,
    reviewer_tai_khoan_id BIGINT NULL,
    ly_do_tu_choi TEXT NULL,
    CONSTRAINT uq_nxsp_chi_tiet_don UNIQUE (chi_tiet_don_hang_id), -- Tối đa 1 nhận xét/dòng đơn
    CONSTRAINT uq_nxsp_grant UNIQUE (quyen_truy_cap_don_hang_id),  -- 1 grant chỉ tiêu thụ 1 lần
    CONSTRAINT fk_nxsp_ctdh FOREIGN KEY (chi_tiet_don_hang_id) REFERENCES chi_tiet_don_hang(id) ON DELETE RESTRICT,
    CONSTRAINT fk_nxsp_reviewer FOREIGN KEY (reviewer_tai_khoan_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_nxsp_trang_thai CHECK (trang_thai IN ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI')),
    -- Composite FK BLOCK-02: Cưỡng chế cặp ID grant và dòng đơn khớp hoàn toàn với bản ghi cấp quyền
    CONSTRAINT fk_nxsp_grant_ctdh FOREIGN KEY (quyen_truy_cap_don_hang_id, chi_tiet_don_hang_id) REFERENCES quyen_truy_cap_don_hang(id, chi_tiet_don_hang_id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_nxsp_chi_tiet_don ON nhan_xet_san_pham(chi_tiet_don_hang_id);
CREATE INDEX IF NOT EXISTS idx_nxsp_trang_thai ON nhan_xet_san_pham(trang_thai);

-- 5.3. Bảng anh_nhan_xet: Tối đa 3 hình ảnh thực tế đính kèm theo mỗi nhận xét (BR-023)
CREATE TABLE IF NOT EXISTS anh_nhan_xet (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nhan_xet_id BIGINT NOT NULL,
    object_key TEXT NOT NULL,
    thu_tu SMALLINT NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    kich_thuoc_bytes BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_anh_nhan_xet_order UNIQUE (nhan_xet_id, thu_tu),
    CONSTRAINT fk_anh_nhan_xet_nx FOREIGN KEY (nhan_xet_id) REFERENCES nhan_xet_san_pham(id) ON DELETE CASCADE,
    CONSTRAINT chk_anh_nhan_xet_thu_tu CHECK (thu_tu BETWEEN 1 AND 3),
    CONSTRAINT chk_anh_nhan_xet_kich_thuoc CHECK (kich_thuoc_bytes > 0)
);

CREATE INDEX IF NOT EXISTS idx_anh_nhan_xet_nx ON anh_nhan_xet(nhan_xet_id);

-- =============================================================================
-- 6. PHÂN HỆ 6: CSKH & CMS NỘI DUNG (BẢNG 25 - 28)
-- =============================================================================

-- 6.1. Bảng lien_he: Quản lý các yêu cầu liên hệ, thắc mắc từ khách hàng
CREATE TABLE IF NOT EXISTS lien_he (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ho_ten VARCHAR(180) NOT NULL,
    thong_tin_lien_he VARCHAR(254) NOT NULL,
    chu_de VARCHAR(200) NOT NULL,
    noi_dung TEXT NOT NULL,
    trang_thai VARCHAR(24) NOT NULL DEFAULT 'CHO_XU_LY',
    assigned_to BIGINT NULL,
    ghi_chu_xu_ly TEXT NULL,
    resolved_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lien_he_assigned FOREIGN KEY (assigned_to) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_lien_he_trang_thai CHECK (trang_thai IN ('CHO_XU_LY', 'DANG_XU_LY', 'DA_XU_LY'))
);

CREATE INDEX IF NOT EXISTS idx_lien_he_trang_thai ON lien_he(trang_thai);

-- 6.2. Bảng bai_viet: Quản lý bài viết tin tức, cẩm nang đặc sản Đà Lạt
CREATE TABLE IF NOT EXISTS bai_viet (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tieu_de VARCHAR(250) NOT NULL,
    slug VARCHAR(280) NOT NULL,
    mo_ta_ngan VARCHAR(500) NULL,
    noi_dung TEXT NOT NULL,
    anh_dai_dien_key TEXT NULL,
    trang_thai VARCHAR(24) NOT NULL,
    published_at TIMESTAMPTZ NULL,
    tac_gia_id BIGINT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_bai_viet_slug UNIQUE (slug),
    CONSTRAINT fk_bai_viet_tac_gia FOREIGN KEY (tac_gia_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_bai_viet_trang_thai CHECK (trang_thai IN ('BAN_NHAP', 'XUAT_BAN', 'AN'))
);

CREATE INDEX IF NOT EXISTS idx_bai_viet_slug ON bai_viet(slug);
CREATE INDEX IF NOT EXISTS idx_bai_viet_trang_thai ON bai_viet(trang_thai, published_at DESC);

-- 6.3. Bảng banner: Quản lý banner quảng bá hình ảnh
CREATE TABLE IF NOT EXISTS banner (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ten VARCHAR(180) NOT NULL,
    image_key TEXT NOT NULL,
    alt_text VARCHAR(250) NULL,
    link_url TEXT NULL,
    thu_tu INTEGER NOT NULL DEFAULT 0,
    hien_tu TIMESTAMPTZ NULL,
    hien_den TIMESTAMPTZ NULL,
    dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE,
    updated_by BIGINT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_banner_updater FOREIGN KEY (updated_by) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_banner_thu_tu CHECK (thu_tu >= 0)
);

CREATE INDEX IF NOT EXISTS idx_banner_hien_thi ON banner(dang_hoat_dong, thu_tu);

-- 6.4. Bảng cau_hinh_trang_chu: Quản lý cấu hình động các khối nội dung trang chủ
CREATE TABLE IF NOT EXISTS cau_hinh_trang_chu (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ma_cau_hinh VARCHAR(80) NOT NULL,
    du_lieu JSONB NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    updated_by BIGINT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_cau_hinh_ma UNIQUE (ma_cau_hinh),
    CONSTRAINT fk_cau_hinh_updater FOREIGN KEY (updated_by) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_cau_hinh_version CHECK (version > 0)
);

CREATE INDEX IF NOT EXISTS idx_cau_hinh_ma ON cau_hinh_trang_chu(ma_cau_hinh);
