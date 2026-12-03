# NUTRIDALAT | THIẾT KẾ ERD V1.4 (ĐỀ XUẤT TÀI KHOẢN KHÁCH)

**Trạng thái tài liệu:** DRAFT – BỔ SUNG ĐỀ XUẤT ISSUE #41, CHỜ NHÓM NGHIỆM THU
**Phiên bản thiết kế:** DB-01-V1.4 (Đề xuất tài khoản khách và liên kết chủ đơn theo Issue #41; kế thừa V1.3)
**Ngày cập nhật:** 03/12/2026
**Căn cứ nghiệp vụ:** SRS V2.1 REV2 ([srs-nutridalat.md](../02-yeu-cau/srs-nutridalat.md)), Ma trận chức năng V2.1 REV2 ([ma-tran-chuc-nang.md](../02-yeu-cau/ma-tran-chuc-nang.md)), Quy trình bán hàng & tồn kho V2.1 REV2 ([quy-trinh-don-hang-va-ton-kho.md](../02-yeu-cau/quy-trinh-don-hang-va-ton-kho.md))  
**Tài liệu tham chiếu gốc:** `DB01_ERD_V1.0_28_bang_review.mmd`, `DB01_Tu_dien_du_lieu_V1.0_hop_nhat_review.md`  
**Nhánh Git làm việc:** tinh-nang/hieu-tai-khoan-khach

---

> [!IMPORTANT]
> **Ghi chú phạm vi biểu diễn sơ đồ (Logical ERD):**
> Sơ đồ Mermaid dưới đây là mô hình thực thể quan hệ mức logic (**Logical ERD**) sử dụng danh sách thuộc tính rút gọn. Đề xuất Issue #41 thêm `tai_khoan_khach_hang` và `xac_thuc_tai_khoan_khach`, đưa ERD dự thảo từ 28 lên 30 bảng. Đây là đề xuất DRAFT chờ nhóm nghiệm thu; bảng mã xác minh chỉ lưu hash và hết hạn sau thời gian ngắn. Chi tiết cột, kiểu dữ liệu và ràng buộc xem [tu-dien-du-lieu-v1.md](tu-dien-du-lieu-v1.md).

---

## 1. TỔNG QUAN VÀ NGUYÊN TẮC THIẾT KẾ

Hệ thống cơ sở dữ liệu NutriDaLat được thiết kế chuẩn hóa trên hệ quản trị cơ sở dữ liệu quan hệ **PostgreSQL 16+ (Supabase)**, phục vụ 51 yêu cầu chức năng, 23 quy tắc nghiệp vụ, 15 yêu cầu phi chức năng và 20 yêu cầu bảo mật.

### Các nguyên tắc cốt lõi đã chốt và điều chỉnh:
1. **Quy mô V1.3:** 28 bảng nghiệp vụ trên 6 phân hệ. Issue #41 đề xuất thêm tài khoản khách và mã xác minh/khôi phục; ERD V1.4 dự thảo có 30 bảng, chưa được nghiệm thu và cần nhóm xác nhận tác động tới giới hạn 28 bảng.
2. **Quyết định D-06 (ĐÃ CHỐT NGUYÊN TẮC):** Mỗi đơn hàng có tối đa một phiếu hoàn tổng hợp (`phieu_hoan_hang.don_hang_id UNIQUE`). Đồng thời, phiếu hoàn **không bắt buộc** phải gắn với một lần giao thất bại (`lan_giao_hang_id` là nullable unique, quan hệ 0..1 – 0..1), nhằm bao quát các trường hợp hoàn trả/thu hồi linh hoạt.
3. **Quyết định D-01 (CHƯA CHỐT):** Không mặc định bổ sung `phien_dang_nhap` vào danh sách 28 bảng nghiệp vụ. Cơ chế phiên và refresh token ủy quyền cho Spring Security / Session Store quản lý độc lập.
4. **Bổ sung quan hệ biến thể → chi tiết đơn:** Sơ đồ ERD thể hiện rõ đường quan hệ `BIEN_THE_SAN_PHAM ||--o{ CHI_TIET_DON_HANG`.
5. **Cơ chế phân quyền khóa chính:** 26 bảng dùng khóa chính đơn `bigint identity`, 2 bảng quan hệ N-N dùng khóa chính ghép (`tai_khoan_vai_tro`, `vai_tro_quyen`).
6. **Quyết định DB-D13, DB-D14, DB-D15 (ĐÃ PHÊ DUYỆT KIẾN TRÚC V1.3 & HIỆU CHỈNH 14/11/2026):**
   - **DB-D13:** Mở rộng bảng `bang_phi_van_chuyen` với cột `loai_quy_tac` (`KM_STEP`, `FALLBACK_ZONE`), giữ vững chuẩn xác **đúng 28 bảng nghiệp vụ**, không thêm bảng mới.
   - **DB-D14:** Quote Token có chữ ký HMAC-SHA256 tự kiểm chứng tại Backend (Stateless Signed Token), TTL 15 phút; ràng buộc tổng COD, hash giỏ hàng và hash địa chỉ; bảo vệ PII; Backend thẩm định lại toàn bộ và trả lỗi `HTTP 409 Conflict` nếu cấu hình giá mới làm tăng tổng COD; không tạo bảng quản lý báo giá và không thêm cột `quote_token_hash` vào `don_hang`.
   - **DB-D15:** Giữ `don_hang.bang_phi_van_chuyen_id NOT NULL`, sử dụng khóa ngoại ghép `(bang_phi_van_chuyen_id, loai_quy_tac_phi)` liên kết với `bang_phi_van_chuyen(id, loai_quy_tac)` kèm CHECK đồng bộ phương thức tính cước; cấu hình cước áp dụng nguyên tắc quản lý phiên bản và bất biến tham số giá đã sử dụng; phân biệt ranh giới giữa snapshot bảo vệ đơn cũ và quy trình sửa đơn hợp lệ trước bàn giao theo FR-047.

---

## 2. SƠ ĐỒ QUAN HỆ THỰC THỂ (MERMAID ERD 30 BẢNG - 43 ĐƯỜNG QUAN HỆ, DRAFT)

```mermaid
erDiagram
    %% ==========================================
    %% 1. PHÂN HỆ DANH MỤC & SẢN PHẨM (4 bảng)
    %% ==========================================
    DANH_MUC ||--o{ SAN_PHAM : "chua"
    SAN_PHAM ||--o{ ANH_SAN_PHAM : "co_anh"
    SAN_PHAM ||--o{ BIEN_THE_SAN_PHAM : "co_bien_the"

    %% ==========================================
    %% 2. PHÂN HỆ ĐỊA BÀN & VẬN CHUYỂN (4 bảng)
    %% ==========================================
    TINH_THANH ||--o{ PHUONG_XA : "gom"
    KHU_VUC_VAN_CHUYEN ||--o{ PHUONG_XA : "phan_vung_co_so"
    KHU_VUC_VAN_CHUYEN o|--o{ BANG_PHI_VAN_CHUYEN : "cau_hinh_phi_vung"
    TINH_THANH o|--o{ BANG_PHI_VAN_CHUYEN : "ngoai_le_tinh"
    PHUONG_XA o|--o{ BANG_PHI_VAN_CHUYEN : "ngoai_le_phuong"

    %% ==========================================
    %% 3. PHÂN HỆ ĐƠN HÀNG, TỒN KHO & HOÀN HÀNG (7 bảng)
    %% ==========================================
    DON_HANG ||--|{ CHI_TIET_DON_HANG : "gom_dong"
    BIEN_THE_SAN_PHAM ||--o{ CHI_TIET_DON_HANG : "duoc_dat"
    DON_HANG ||--o{ LICH_SU_DON_HANG : "ghi_lich_su"
    DON_HANG ||--o{ LAN_GIAO_HANG : "trai_qua"
    DON_HANG ||--o| PHIEU_HOAN_HANG : "co_ho_so_hoan"
    LAN_GIAO_HANG |o--o| PHIEU_HOAN_HANG : "kich_hoat_tu_giao_that_bai"
    PHIEU_HOAN_HANG ||--|{ CHI_TIET_HANG_HOAN : "gom_dong_hoan"
    CHI_TIET_DON_HANG ||--o{ CHI_TIET_HANG_HOAN : "doi_chieu_dong_goc"

    BANG_PHI_VAN_CHUYEN ||--o{ DON_HANG : "tham_chieu_rule_va_loai"
    TINH_THANH ||--o{ DON_HANG : "tinh_giao"
    PHUONG_XA ||--o{ DON_HANG : "phuong_giao"

    BIEN_THE_SAN_PHAM ||--o{ BIEN_DONG_TON_KHO : "ghi_bien_dong"
    CHI_TIET_DON_HANG o|--o{ BIEN_DONG_TON_KHO : "nguon_xuat_ban"
    CHI_TIET_HANG_HOAN o|--o{ BIEN_DONG_TON_KHO : "nguon_nhap_hoan"

    %% ==========================================
    %% 4. PHÂN HỆ BẢO MẬT, TÀI KHOẢN KHÁCH & ĐÁNH GIÁ (5 bảng)
    %% ==========================================
    TAI_KHOAN_KHACH_HANG o|--o{ DON_HANG : "so_huu_don_tao_khi_dang_nhap"
    TAI_KHOAN_KHACH_HANG ||--o{ XAC_THUC_TAI_KHOAN_KHACH : "co_ma_xac_minh_het_han"
    DON_HANG ||--o{ QUYEN_TRUY_CAP_DON_HANG : "cap_token_xem"
    CHI_TIET_DON_HANG o|--o{ QUYEN_TRUY_CAP_DON_HANG : "cap_grant_review"
    CHI_TIET_DON_HANG ||--o| NHAN_XET_SAN_PHAM : "duoc_nhan_xet"
    QUYEN_TRUY_CAP_DON_HANG ||--o| NHAN_XET_SAN_PHAM : "tieu_thu_grant"
    NHAN_XET_SAN_PHAM ||--o{ ANH_NHAN_XET : "dinh_kem_anh"

    %% ==========================================
    %% 5. PHÂN HỆ QUẢN TRỊ, RBAC & AUDIT (6 bảng)
    %% ==========================================
    TAI_KHOAN_NOI_BO ||--o{ TAI_KHOAN_VAI_TRO : "gan_vai_tro"
    VAI_TRO ||--o{ TAI_KHOAN_VAI_TRO : "duoc_trao"
    VAI_TRO ||--o{ VAI_TRO_QUYEN : "chua_quyen"
    QUYEN ||--o{ VAI_TRO_QUYEN : "duoc_gan"

    TAI_KHOAN_NOI_BO o|--o{ LICH_SU_DON_HANG : "nhan_vien_thao_tac"
    TAI_KHOAN_NOI_BO o|--o{ LAN_GIAO_HANG : "nhan_vien_dieu_phoi"
    TAI_KHOAN_NOI_BO o|--o{ PHIEU_HOAN_HANG : "nhan_vien_tiep_nhan"
    TAI_KHOAN_NOI_BO o|--o{ NHAT_KY_HOAT_DONG : "thuc_hien_audit"
    TAI_KHOAN_NOI_BO o|--o{ NHAN_XET_SAN_PHAM : "admin_kiem_duyet"

    %% ==========================================
    %% 6. PHÂN HỆ CSKH & CMS (4 bảng)
    %% ==========================================
    TAI_KHOAN_NOI_BO o|--o{ LIEN_HE : "xu_ly_lien_he"
    TAI_KHOAN_NOI_BO o|--o{ BAI_VIET : "tac_gia_bai_viet"
    TAI_KHOAN_NOI_BO o|--o{ BANNER : "nguoi_cap_nhat_banner"
    TAI_KHOAN_NOI_BO o|--o{ CAU_HINH_TRANG_CHU : "nguoi_cap_nhat_home"
    TAI_KHOAN_NOI_BO o|--o{ BANG_PHI_VAN_CHUYEN : "nguoi_cau_hinh_phi"

    %% ==========================================
    %% CÁC THỰC THỂ (THUỘC TÍNH RÚT GỌN LOGIC)
    %% ==========================================
    DANH_MUC {
        bigint id PK
        varchar ten
        varchar slug UK
        integer thu_tu
        boolean dang_hoat_dong
        timestamptz deleted_at
    }

    SAN_PHAM {
        bigint id PK
        bigint danh_muc_id FK
        varchar ten
        varchar slug UK
        varchar trang_thai
        timestamptz deleted_at
    }

    ANH_SAN_PHAM {
        bigint id PK
        bigint san_pham_id FK
        text object_key
        integer thu_tu
        boolean la_anh_dai_dien
    }

    BIEN_THE_SAN_PHAM {
        bigint id PK
        bigint san_pham_id FK
        varchar sku UK
        varchar ten_bien_the
        numeric gia_ban
        integer so_luong_ton
        boolean dang_kinh_doanh
        timestamptz deleted_at
    }

    DON_HANG {
        bigint id PK
        bigint tai_khoan_khach_hang_id FK
        varchar ma_don_hang UK
        varchar khoa_idempotency UK
        varchar hash_yeu_cau
        varchar trang_thai
        varchar ho_ten_nguoi_nhan
        varchar so_dien_thoai
        bigint tinh_thanh_id FK
        bigint phuong_xa_id FK
        varchar dia_chi_chi_tiet
        bigint bang_phi_van_chuyen_id FK
        varchar loai_quy_tac_phi
        numeric khoang_cach_km
        varchar nguon_khoang_cach
        varchar phuong_thuc_tinh_phi
        numeric tien_hang
        numeric phi_van_chuyen
        numeric tong_cod
        varchar phuong_thuc_thanh_toan
        smallint so_ngay_giao_min
        smallint so_ngay_giao_max
        timestamptz created_at
        timestamptz confirmed_at
        timestamptz delivered_at
        timestamptz cancelled_at
    }

    CHI_TIET_DON_HANG {
        bigint id PK
        bigint don_hang_id FK
        bigint bien_the_san_pham_id FK
        varchar sku_snapshot
        integer so_luong
        numeric don_gia
        numeric thanh_tien
    }

    LICH_SU_DON_HANG {
        bigint id PK
        bigint don_hang_id FK
        varchar trang_thai_cu
        varchar trang_thai_moi
        varchar hanh_dong
        text ly_do
        bigint actor_tai_khoan_id FK
        varchar nguon_thao_tac
        timestamptz created_at
    }

    BIEN_DONG_TON_KHO {
        bigint id PK
        bigint bien_the_san_pham_id FK
        bigint chi_tiet_don_hang_id FK
        bigint chi_tiet_hang_hoan_id FK
        varchar loai_bien_dong
        integer so_luong_thay_doi
        integer ton_truoc
        integer ton_sau
        varchar khoa_idempotency UK
        timestamptz created_at
    }

    LAN_GIAO_HANG {
        bigint id PK
        bigint don_hang_id FK
        smallint lan_thu
        varchar ket_qua
        timestamptz thoi_diem_ban_giao
        timestamptz thoi_diem_ket_thuc
        text ly_do_that_bai
    }

    PHIEU_HOAN_HANG {
        bigint id PK
        bigint don_hang_id FK,UK
        bigint lan_giao_hang_id FK,UK
        varchar trang_thai
        timestamptz thoi_diem_xac_nhan_nhan
        bigint actor_tiep_nhan_id FK
    }

    CHI_TIET_HANG_HOAN {
        bigint id PK
        bigint phieu_hoan_hang_id FK
        bigint chi_tiet_don_hang_id FK
        bigint bien_the_san_pham_id FK
        integer so_luong_thuc_nhan
        integer so_luong_dat_chuan
        integer so_luong_khong_dat
    }

    QUYEN_TRUY_CAP_DON_HANG {
        bigint id PK
        bigint don_hang_id FK
        bigint chi_tiet_don_hang_id FK
        varchar muc_dich
        varchar token_hash UK
        timestamptz issued_at
        timestamptz expires_at
        timestamptz revoked_at
        timestamptz consumed_at
    }

    TINH_THANH {
        bigint id PK
        varchar ma UK
        varchar ten
        boolean dang_hieu_luc
    }

    PHUONG_XA {
        bigint id PK
        bigint tinh_thanh_id FK
        bigint khu_vuc_van_chuyen_id FK
        varchar ma
        varchar ten
        boolean dang_hieu_luc
    }

    KHU_VUC_VAN_CHUYEN {
        bigint id PK
        varchar ma_vung UK
        varchar ten_vung
        varchar mo_ta
        timestamptz created_at
    }

    BANG_PHI_VAN_CHUYEN {
        bigint id PK
        varchar loai_quy_tac
        varchar pham_vi
        bigint khu_vuc_van_chuyen_id FK
        bigint tinh_thanh_id FK
        bigint phuong_xa_id FK
        numeric phi
        numeric cuc_ly_co_so_km
        numeric buoc_nhay_km
        numeric phi_co_so
        numeric phi_buoc_nhay
        numeric phi_tran
        smallint so_ngay_min
        smallint so_ngay_max
        timestamptz hieu_luc_tu
        timestamptz hieu_luc_den
        boolean dang_ap_dung
    }

    NHAN_XET_SAN_PHAM {
        bigint id PK
        bigint chi_tiet_don_hang_id FK,UK
        bigint quyen_truy_cap_don_hang_id FK,UK
        text noi_dung
        varchar trang_thai
        timestamptz created_at
        timestamptz reviewed_at
    }

    ANH_NHAN_XET {
        bigint id PK
        bigint nhan_xet_id FK
        text object_key
        smallint thu_tu
        bigint kich_thuoc_bytes
    }

    TAI_KHOAN_NOI_BO {
        bigint id PK
        varchar ten_dang_nhap UK
        text mat_khau_hash
        varchar ho_ten
        boolean dang_hoat_dong
    }

    TAI_KHOAN_KHACH_HANG {
        bigint id PK
        varchar email UK
        varchar so_dien_thoai UK
        text mat_khau_hash
        varchar ho_ten
        timestamptz email_da_xac_minh_at
        timestamptz so_dien_thoai_da_xac_minh_at
        boolean dang_hoat_dong
        timestamptz created_at
        timestamptz updated_at
    }
    XAC_THUC_TAI_KHOAN_KHACH {
        bigint id PK
        bigint tai_khoan_khach_hang_id FK
        varchar muc_dich
        varchar token_hash UK
        timestamptz expires_at
        timestamptz consumed_at
        timestamptz created_at
    }
    VAI_TRO {
        bigint id PK
        varchar ma UK
        varchar ten
        boolean dang_hoat_dong
    }

    QUYEN {
        bigint id PK
        varchar ma UK
        varchar ten
    }

    TAI_KHOAN_VAI_TRO {
        bigint tai_khoan_id PK,FK
        bigint vai_tro_id PK,FK
        timestamptz assigned_at
    }

    VAI_TRO_QUYEN {
        bigint vai_tro_id PK,FK
        bigint quyen_id PK,FK
        timestamptz assigned_at
    }

    NHAT_KY_HOAT_DONG {
        bigint id PK
        bigint actor_tai_khoan_id FK
        varchar loai_su_kien
        varchar doi_tuong
        varchar ket_qua
        timestamptz created_at
    }

    LIEN_HE {
        bigint id PK
        varchar ho_ten
        varchar thong_tin_lien_he
        varchar chu_de
        varchar trang_thai
    }

    BAI_VIET {
        bigint id PK
        varchar tieu_de
        varchar slug UK
        varchar trang_thai
        bigint tac_gia_id FK
    }

    BANNER {
        bigint id PK
        varchar ten
        text image_key
        integer thu_tu
        boolean dang_hoat_dong
    }

    CAU_HINH_TRANG_CHU {
        bigint id PK
        varchar ma_cau_hinh UK
        jsonb du_lieu
        integer version
    }
```

---

## 3. CARDINALITY VÀ CHI TIẾT CÁC MỐI QUAN HỆ (ĐỦ 41 QUAN HỆ)

### A. Nhóm 31 quan hệ nghiệp vụ cốt lõi

| STT | Thực thể cha | Thực thể con | Cardinality | Khóa ngoại (FK) | Ý nghĩa nghiệp vụ |
|:---:|---|---|:---:|---|---|
| 1 | `danh_muc` | `san_pham` | $1 - N$ | `san_pham.danh_muc_id` | Phân loại sản phẩm theo 5 nhóm danh mục. |
| 2 | `san_pham` | `anh_san_pham` | $1 - N$ | `anh_san_pham.san_pham_id` | Bộ sưu tập ảnh sản phẩm. |
| 3 | `san_pham` | `bien_the_san_pham` | $1 - N$ | `bien_the_san_pham.san_pham_id` | Quy cách đóng gói/biến thể của sản phẩm. |
| 4 | `tinh_thanh` | `phuong_xa` | $1 - N$ | `phuong_xa.tinh_thanh_id` | Phường/xã thuộc trực tiếp một tỉnh/thành. |
| 5 | `khu_vuc_van_chuyen` | `phuong_xa` | $1 - N$ | `phuong_xa.khu_vuc_van_chuyen_id` | Phường/xã được gán một phân vùng vận chuyển cơ sở. |
| 6 | `khu_vuc_van_chuyen` | `bang_phi_van_chuyen` | $0..1 - N$ | `bang_phi_van_chuyen.khu_vuc_van_chuyen_id` | Bảng giá vận chuyển theo vùng cơ sở (khi `pham_vi = 'VUNG'`). |
| 7 | `tinh_thanh` | `bang_phi_van_chuyen` | $0..1 - N$ | `bang_phi_van_chuyen.tinh_thanh_id` | Bảng giá vận chuyển theo tỉnh/thành (khi `pham_vi = 'TINH'`). |
| 8 | `phuong_xa` | `bang_phi_van_chuyen` | $0..1 - N$ | `bang_phi_van_chuyen.phuong_xa_id` | Bảng giá vận chuyển theo phường/xã (khi `pham_vi = 'PHUONG_XA'`). |
| 9 | `don_hang` | `chi_tiet_don_hang` | $1 - N$ | `chi_tiet_don_hang.don_hang_id` | Một đơn hàng gồm một hoặc nhiều dòng sản phẩm. |
| 10 | `bien_the_san_pham` | `chi_tiet_don_hang` | $1 - N$ | `chi_tiet_don_hang.bien_the_san_pham_id` | Một biến thể có thể xuất hiện trong nhiều dòng đơn hàng khác nhau. |
| 11 | `don_hang` | `lich_su_don_hang` | $1 - N$ | `lich_su_don_hang.don_hang_id` | Nhật ký chuyển trạng thái vòng đời đơn hàng. |
| 12 | `don_hang` | `lan_giao_hang` | $1 - N$ | `lan_giao_hang.don_hang_id` | Theo dõi các lần giao bưu tá thực tế. |
| 13 | `don_hang` | `phieu_hoan_hang` | $1 - 1$ | `phieu_hoan_hang.don_hang_id` | **D-06 đã chốt:** Mỗi đơn tối đa một phiếu hoàn tổng hợp (`UNIQUE`). |
| 14 | `lan_giao_hang` | `phieu_hoan_hang` | $0..1 - 0..1$ | `phieu_hoan_hang.lan_giao_hang_id` | **Hiệu chỉnh D-06:** Mỗi lần giao thất bại tối đa 1 phiếu hoàn (`UNIQUE`); không ép buộc mọi phiếu hoàn phải gắn lần giao (nullable). |
| 15 | `phieu_hoan_hang` | `chi_tiet_hang_hoan` | $1 - N$ | `chi_tiet_hang_hoan.phieu_hoan_hang_id` | Danh sách các mặt hàng hoàn thực nhận. |
| 16 | `chi_tiet_don_hang` | `chi_tiet_hang_hoan` | $1 - N$ | `chi_tiet_hang_hoan.chi_tiet_don_hang_id` | Dòng hàng hoàn đối chiếu với dòng đặt ban đầu. |
| 17 | `bang_phi_van_chuyen` | `don_hang` | $1 - N$ | `don_hang.(bang_phi_van_chuyen_id, loai_quy_tac_phi)` | Tham chiếu quy tắc cước áp dụng (Composite FK: đơn km trỏ `KM_STEP`, đơn fallback trỏ `FALLBACK_ZONE`). |
| 18 | `tinh_thanh` | `don_hang` | $1 - N$ | `don_hang.tinh_thanh_id` | Tỉnh/thành giao hàng của đơn. |
| 19 | `phuong_xa` | `don_hang` | $1 - N$ | `don_hang.phuong_xa_id` | Phường/xã giao hàng của đơn. |
| 20 | `bien_the_san_pham` | `bien_dong_ton_kho` | $1 - N$ | `bien_dong_ton_kho.bien_the_san_pham_id` | Sổ cái ghi nhận tăng/giảm tồn kho biến thể. |
| 21 | `chi_tiet_don_hang` | `bien_dong_ton_kho` | $0..1 - N$ | `bien_dong_ton_kho.chi_tiet_don_hang_id` | Xuất kho bán đơn hoặc hoàn tồn khi hủy đơn. |
| 22 | `chi_tiet_hang_hoan` | `bien_dong_ton_kho` | $0..1 - N$ | `bien_dong_ton_kho.chi_tiet_hang_hoan_id` | Nhập kho hàng hoàn thực tế đạt chuẩn bán lại. |
| 23 | `don_hang` | `quyen_truy_cap_don_hang` | $1 - N$ | `quyen_truy_cap_don_hang.don_hang_id` | Cấp token hash truy cập xem đơn (`XEM_DON`). |
| 24 | `chi_tiet_don_hang` | `quyen_truy_cap_don_hang` | $0..1 - N$ | `quyen_truy_cap_don_hang.chi_tiet_don_hang_id` | Cấp grant nhận xét (`GUI_NHAN_XET`) gắn với dòng đơn. |
| 25 | `chi_tiet_don_hang` | `nhan_xet_san_pham` | $1 - 1$ | `nhan_xet_san_pham.chi_tiet_don_hang_id` | Mỗi dòng đơn chỉ nhận xét tối đa một lần (`UNIQUE`). |
| 26 | `quyen_truy_cap_don_hang` | `nhan_xet_san_pham` | $1 - 1$ | `nhan_xet_san_pham.quyen_truy_cap_don_hang_id` | Grant nhận xét tiêu thụ duy nhất một lần (`UNIQUE`). |
| 27 | `nhan_xet_san_pham` | `anh_nhan_xet` | $1 - N$ | `anh_nhan_xet.nhan_xet_id` | Nhận xét đính kèm tối đa 3 ảnh (`thu_tu` 1..3). |
| 28 | `tai_khoan_noi_bo` | `tai_khoan_vai_tro` | $1 - N$ | `tai_khoan_vai_tro.tai_khoan_id` | Quan hệ N-N gán vai trò cho tài khoản nội bộ (PK ghép). |
| 29 | `vai_tro` | `tai_khoan_vai_tro` | $1 - N$ | `tai_khoan_vai_tro.vai_tro_id` | Vai trò được gán cho tài khoản (PK ghép). |
| 30 | `vai_tro` | `vai_tro_quyen` | $1 - N$ | `vai_tro_quyen.vai_tro_id` | Quan hệ N-N gán quyền cho vai trò (PK ghép). |
| 31 | `quyen` | `vai_tro_quyen` | $1 - N$ | `vai_tro_quyen.quyen_id` | Quyền nghiệp vụ trực thuộc vai trò (PK ghép). |

### B. Nhóm 10 quan hệ tác nhân và kiểm toán (Actor / Audit FK)

| STT | Thực thể cha | Thực thể con | Cardinality | Khóa ngoại (FK) | Ý nghĩa nghiệp vụ |
|:---:|---|---|:---:|---|---|
| 32 | `tai_khoan_noi_bo` | `lich_su_don_hang` | $0..1 - N$ | `lich_su_don_hang.actor_tai_khoan_id` | Nhân viên thực hiện chuyển trạng thái đơn hàng. |
| 33 | `tai_khoan_noi_bo` | `lan_giao_hang` | $0..1 - N$ | `lan_giao_hang.actor_tai_khoan_id` | Nhân viên điều phối bàn giao vận chuyển. |
| 34 | `tai_khoan_noi_bo` | `phieu_hoan_hang` | $0..1 - N$ | `phieu_hoan_hang.actor_tiep_nhan_id` | Nhân viên kho tiếp nhận và kiểm định hàng hoàn. |
| 35 | `tai_khoan_noi_bo` | `nhat_ky_hoat_dong` | $0..1 - N$ | `nhat_ky_hoat_dong.actor_tai_khoan_id` | Nhân viên/Admin thực hiện thao tác được ghi log audit. |
| 36 | `tai_khoan_noi_bo` | `nhan_xet_san_pham` | $0..1 - N$ | `nhan_xet_san_pham.reviewer_tai_khoan_id` | Quản trị viên thực hiện kiểm duyệt nhận xét. |
| 37 | `tai_khoan_noi_bo` | `lien_he` | $0..1 - N$ | `lien_he.assigned_to` | Nhân viên CSKH tiếp nhận và xử lý liên hệ của khách. |
| 38 | `tai_khoan_noi_bo` | `bai_viet` | $0..1 - N$ | `bai_viet.tac_gia_id` | Nhân sự biên tập bài viết cẩm nang. |
| 39 | `tai_khoan_noi_bo` | `banner` | $0..1 - N$ | `banner.updated_by` | Nhân sự cấu hình banner quảng bá. |
| 40 | `tai_khoan_noi_bo` | `cau_hinh_trang_chu` | $0..1 - N$ | `cau_hinh_trang_chu.updated_by` | Quản trị viên cập nhật khối nội dung trang chủ. |
| 41 | `tai_khoan_noi_bo` | `bang_phi_van_chuyen` | $0..1 - N$ | `bang_phi_van_chuyen.actor_cap_nhat_id` | Quản trị viên cấu hình biểu phí và công thức km. |

| 42 | tai_khoan_khach_hang | don_hang | 0..1 - N | don_hang.tai_khoan_khach_hang_id | Đơn đăng nhập gắn tài khoản; đơn vãng lai và đơn cũ giữ NULL. |
| 43 | tai_khoan_khach_hang | xac_thuc_tai_khoan_khach | 1 - N | xac_thuc_tai_khoan_khach.tai_khoan_khach_hang_id | Hash mã xác minh/khôi phục một lần, tự hết hạn. |
