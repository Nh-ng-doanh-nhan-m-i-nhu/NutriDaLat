-- =============================================================================
-- NUTRIDALAT - MIGRATION V20: VAN CHUYEN DA HANG (ISSUE #43)
-- Đánh số V20 để tránh xung đột với các migration V5..V9 ở nhánh song song.
-- Bổ sung: cấu hình hãng vận chuyển, ánh xạ địa giới 2 cấp (VN2-), thông số kiện hàng
-- trên biến thể sản phẩm, thông tin vận đơn đối tác và nhật ký webhook chống trùng.
-- =============================================================================

-- 1. Thông số kiện hàng trên biến thể sản phẩm (phối hợp Hoàng)
ALTER TABLE bien_the_san_pham
    ADD COLUMN IF NOT EXISTS khoi_luong_gram INTEGER NOT NULL DEFAULT 250,
    ADD COLUMN IF NOT EXISTS chieu_dai_cm INTEGER NOT NULL DEFAULT 15,
    ADD COLUMN IF NOT EXISTS chieu_rong_cm INTEGER NOT NULL DEFAULT 12,
    ADD COLUMN IF NOT EXISTS chieu_cao_cm INTEGER NOT NULL DEFAULT 8,
    ADD CONSTRAINT chk_bien_the_khoi_luong CHECK (khoi_luong_gram > 0),
    ADD CONSTRAINT chk_bien_the_kich_thuoc CHECK (chieu_dai_cm > 0 AND chieu_rong_cm > 0 AND chieu_cao_cm > 0);

-- 2. Bảng cấu hình hãng vận chuyển trong DB (quản trị bật/tắt, chọn dịch vụ mặc định)
CREATE TABLE IF NOT EXISTS cau_hinh_hang_van_chuyen (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ma_hang VARCHAR(32) NOT NULL,
    ten_hang VARCHAR(120) NOT NULL,
    dang_bat BOOLEAN NOT NULL DEFAULT FALSE,
    mac_dinh BOOLEAN NOT NULL DEFAULT FALSE,
    che_do_sandbox BOOLEAN NOT NULL DEFAULT TRUE,
    ho_tro_cod BOOLEAN NOT NULL DEFAULT TRUE,
    ma_dich_vu_mac_dinh VARCHAR(64) NULL,
    ten_dich_vu_mac_dinh VARCHAR(120) NULL,
    thu_tu INTEGER NOT NULL DEFAULT 0,
    ghi_chu_cau_hinh TEXT NULL,
    actor_cap_nhat_id BIGINT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_chhvc_ma_hang UNIQUE (ma_hang),
    CONSTRAINT fk_chhvc_actor FOREIGN KEY (actor_cap_nhat_id) REFERENCES tai_khoan_noi_bo(id) ON DELETE SET NULL,
    CONSTRAINT chk_chhvc_ma_khong_trong CHECK (btrim(ma_hang) <> ''),
    CONSTRAINT chk_chhvc_thu_tu CHECK (thu_tu >= 0)
);

CREATE INDEX IF NOT EXISTS idx_chhvc_dang_bat_thu_tu ON cau_hinh_hang_van_chuyen (dang_bat, thu_tu);

INSERT INTO cau_hinh_hang_van_chuyen (
    ma_hang, ten_hang, dang_bat, mac_dinh, che_do_sandbox, ho_tro_cod,
    ma_dich_vu_mac_dinh, ten_dich_vu_mac_dinh, thu_tu, ghi_chu_cau_hinh
) VALUES
    ('NOI_BO', 'Giao hàng nội bộ NutriDaLat', TRUE, TRUE, FALSE, TRUE,
     'TIEU_CHUAN', 'Giao hàng tiêu chuẩn NutriDaLat', 1, 'Sử dụng công thức bước km Geoapify và biểu phí vùng dự phòng.'),
    ('GHN', 'Giao Hàng Nhanh (GHN)', FALSE, FALSE, TRUE, TRUE,
     '2', 'Hàng nhẹ (Chuẩn GHN)', 2, 'Hỗ trợ địa giới 2 cấp mới và Sandbox 5sao.ghn.dev.'),
    ('GHTK', 'Giao Hàng Tiết Kiệm (GHTK)', FALSE, FALSE, TRUE, TRUE,
     'ROAD', 'Giao chuẩn đường bộ GHTK', 3, 'Adapter sẵn sàng kết nối Staging/Production GHTK.')
ON CONFLICT (ma_hang) DO NOTHING;

-- 3. Bảng ánh xạ địa giới 2 cấp nội bộ (VN2-) sang mã địa bàn hãng vận chuyển
CREATE TABLE IF NOT EXISTS anh_xa_dia_gioi_van_chuyen (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    phuong_xa_id BIGINT NOT NULL,
    ma_hang VARCHAR(32) NOT NULL,
    ma_tinh_doi_tac VARCHAR(64) NULL,
    ten_tinh_doi_tac VARCHAR(180) NULL,
    ma_huyen_doi_tac VARCHAR(64) NULL,
    ten_huyen_doi_tac VARCHAR(180) NULL,
    ma_xa_doi_tac VARCHAR(64) NULL,
    ten_xa_doi_tac VARCHAR(180) NULL,
    che_do_2_cap BOOLEAN NOT NULL DEFAULT TRUE,
    du_lieu_goc JSONB NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_axdg_phuong_hang UNIQUE (phuong_xa_id, ma_hang),
    CONSTRAINT fk_axdg_phuong_xa FOREIGN KEY (phuong_xa_id) REFERENCES phuong_xa(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_axdg_ma_hang ON anh_xa_dia_gioi_van_chuyen (ma_hang, phuong_xa_id);

-- 4. Mở rộng bảng don_hang cho vận chuyển đa hãng (giữ tương thích đơn cũ & đơn VietQR)
ALTER TABLE don_hang
    ALTER COLUMN bang_phi_van_chuyen_id DROP NOT NULL,
    DROP CONSTRAINT IF EXISTS chk_don_hang_nguon_kc,
    DROP CONSTRAINT IF EXISTS chk_don_hang_pt_tinh_phi,
    DROP CONSTRAINT IF EXISTS chk_don_hang_loai_quy_tac_phi,
    DROP CONSTRAINT IF EXISTS chk_don_hang_van_chuyen_toan_ven,
    ADD COLUMN IF NOT EXISTS ma_hang_van_chuyen VARCHAR(32) NOT NULL DEFAULT 'NOI_BO',
    ADD COLUMN IF NOT EXISTS ten_hang_van_chuyen VARCHAR(120) NULL,
    ADD COLUMN IF NOT EXISTS ma_dich_vu_van_chuyen VARCHAR(64) NULL,
    ADD COLUMN IF NOT EXISTS ten_dich_vu_van_chuyen VARCHAR(120) NULL,
    ADD COLUMN IF NOT EXISTS ma_van_don_doi_tac VARCHAR(80) NULL,
    ADD COLUMN IF NOT EXISTS trang_thai_van_don_doi_tac VARCHAR(40) NULL,
    ADD COLUMN IF NOT EXISTS duong_dan_in_nhan TEXT NULL,
    ADD COLUMN IF NOT EXISTS khoi_luong_gram INTEGER NULL,
    ADD COLUMN IF NOT EXISTS thoi_gian_giao_du_kien TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS phi_van_chuyen_doi_tac NUMERIC(14,0) NULL;

ALTER TABLE don_hang
    ADD CONSTRAINT chk_don_hang_nguon_kc CHECK (
        nguon_khoang_cach IN ('GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID', 'FALLBACK', 'API_HANG')
    ),
    ADD CONSTRAINT chk_don_hang_pt_tinh_phi CHECK (
        phuong_thuc_tinh_phi IN ('GEOAPIFY_KM', 'FALLBACK_ZONE', 'HANG_VAN_CHUYEN')
    ),
    ADD CONSTRAINT chk_don_hang_loai_quy_tac_phi CHECK (
        loai_quy_tac_phi IN ('KM_STEP', 'FALLBACK_ZONE', 'HANG_VAN_CHUYEN')
    ),
    ADD CONSTRAINT chk_don_hang_van_chuyen_toan_ven CHECK (
        (
            phuong_thuc_tinh_phi = 'GEOAPIFY_KM'
            AND loai_quy_tac_phi = 'KM_STEP'
            AND bang_phi_van_chuyen_id IS NOT NULL
            AND khoang_cach_km IS NOT NULL AND khoang_cach_km >= 0
            AND nguon_khoang_cach IN ('GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID')
        )
        OR
        (
            phuong_thuc_tinh_phi = 'FALLBACK_ZONE'
            AND loai_quy_tac_phi = 'FALLBACK_ZONE'
            AND bang_phi_van_chuyen_id IS NOT NULL
            AND khoang_cach_km IS NULL
            AND nguon_khoang_cach = 'FALLBACK'
        )
        OR
        (
            phuong_thuc_tinh_phi = 'HANG_VAN_CHUYEN'
            AND loai_quy_tac_phi = 'HANG_VAN_CHUYEN'
            AND bang_phi_van_chuyen_id IS NULL
            AND khoang_cach_km IS NULL
            AND nguon_khoang_cach = 'API_HANG'
        )
    );

CREATE INDEX IF NOT EXISTS idx_don_hang_ma_van_don ON don_hang (ma_van_don_doi_tac)
    WHERE ma_van_don_doi_tac IS NOT NULL;

-- 5. Mở rộng bảng lan_giao_hang
ALTER TABLE lan_giao_hang
    ADD COLUMN IF NOT EXISTS ma_hang_van_chuyen VARCHAR(32) NOT NULL DEFAULT 'NOI_BO',
    ADD COLUMN IF NOT EXISTS ma_dich_vu_van_chuyen VARCHAR(64) NULL,
    ADD COLUMN IF NOT EXISTS ma_van_don_doi_tac VARCHAR(80) NULL,
    ADD COLUMN IF NOT EXISTS trang_thai_doi_tac VARCHAR(40) NULL,
    ADD COLUMN IF NOT EXISTS duong_dan_in_nhan TEXT NULL,
    ADD COLUMN IF NOT EXISTS du_lieu_doi_tac JSONB NULL;

-- 6. Nhật ký webhook vận chuyển chống xử lý trùng lặp
CREATE TABLE IF NOT EXISTS nhat_ky_webhook_van_chuyen (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ma_hang_van_chuyen VARCHAR(32) NOT NULL,
    ma_su_kien_ngoai VARCHAR(128) NULL,
    ma_van_don_doi_tac VARCHAR(80) NULL,
    don_hang_id BIGINT NULL,
    trang_thai_doi_tac VARCHAR(60) NULL,
    trang_thai_chuan VARCHAR(40) NULL,
    noi_dung_tho TEXT NOT NULL,
    ket_qua_xu_ly VARCHAR(32) NOT NULL DEFAULT 'DA_NHAN',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_nkwh_don_hang FOREIGN KEY (don_hang_id) REFERENCES don_hang(id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_nkwh_hang_vandon ON nhat_ky_webhook_van_chuyen (ma_hang_van_chuyen, ma_van_don_doi_tac);
CREATE UNIQUE INDEX IF NOT EXISTS uq_nkwh_su_kien ON nhat_ky_webhook_van_chuyen (ma_hang_van_chuyen, ma_su_kien_ngoai)
    WHERE ma_su_kien_ngoai IS NOT NULL;
