# NUTRIDALAT | TỪ ĐIỂN DỮ LIỆU POSTGRESQL V1.4 (DRAFT)

**Trạng thái tài liệu:** DRAFT – ĐÃ HIỆU CHỈNH THEO REVIEW CHAT 00 (CHỜ NGHIỆM THU)  
**Phiên bản thiết kế:** DB-01-V1.4 (Đề xuất tài khoản khách theo Issue #41; kế thừa V1.3)
**Ngày cập nhật:** 03/12/2026
**Căn cứ tài liệu:** SRS V2.1 REV2 ([srs-nutridalat.md](../02-yeu-cau/srs-nutridalat.md)), Quy trình bán hàng & tồn kho V2.1 REV2 ([quy-trinh-don-hang-va-ton-kho.md](../02-yeu-cau/quy-trinh-don-hang-va-ton-kho.md)), Ma trận chức năng V2.1 REV2 ([ma-tran-chuc-nang.md](../02-yeu-cau/ma-tran-chuc-nang.md)), Quyết định D-13/M-04 (13/11/2026), ERD V1.3 ([erd-nutridalat.md](erd-nutridalat.md)), Quyết định thiết kế CSDL V1.3 ([quyet-dinh-thiet-ke-db.md](quyet-dinh-thiet-ke-db.md))  
**Tài liệu tham chiếu gốc:** `DB01_Tu_dien_du_lieu_V1.0_hop_nhat_review.md`  
**Hệ quản trị CSDL mục tiêu:** PostgreSQL 16+ (Supabase)

---

> [!NOTE]
> **Quy ước chuẩn hóa dữ liệu & Kiến trúc khóa:**
> - **Khóa chính (PK):** ERD V1.3 có 26 bảng khóa chính đơn và 2 bảng quan hệ N-N. Đề xuất V1.4 thêm `tai_khoan_khach_hang` và `xac_thuc_tai_khoan_khach`, tổng cộng 28 khóa chính đơn + 2 khóa chính ghép = 30 bảng ERD DRAFT. Flyway tạo 32 bảng ứng dụng sau V6 vì V3 đã thêm `khuyen_mai` và `tin_nhan_chat`, hai bảng này chưa có trong ERD V1.3.
> - **Tiền tệ (VND):** Sử dụng `numeric(14,0)` không phần thập phân, `CHECK (>= 0)`. Tuyệt đối không dùng kiểu `float`/`double`.
> - **Mốc thời gian:** Sử dụng `timestamptz` chuẩn hóa UTC trong CSDL; tầng ứng dụng chịu trách nhiệm chuyển đổi múi giờ (`Asia/Ho_Chi_Minh`).
> - **Trạng thái & Mã nghiệp vụ:** Sử dụng `varchar(...)` kèm ràng buộc `CHECK` theo danh mục enum thống nhất.
> - **Chỉ số hiệu năng:** Các chỉ mục (B-tree Indexes) được thiết kế định hướng đáp ứng mục tiêu thời gian phản hồi API đọc $p95 < 1\text{s}$ (NFR-001). Đây là **giả thuyết và mục tiêu thiết kế**, chưa được khẳng định là đã đạt kết quả thực tế khi chưa tiến hành benchmark trên hạ tầng thật.

---

## PHÂN HỆ 1: DANH MỤC & SẢN PHẨM (4 BẢNG)

### 1.1. Bảng `danh_muc`
Quản lý 5 nhóm danh mục đặc sản chính (Trà, Cà phê Cầu Đất, Bột Matcha, Trái cây sấy/mứt, Hạt dinh dưỡng). Không có danh mục hộp quà.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh danh mục |
| `ten` | `varchar(150)` | NO | | Tên danh mục |
| `slug` | `varchar(180)` | NO | `UNIQUE` | Đường dẫn URL chuẩn SEO |
| `mo_ta` | `text` | YES | | Mô tả danh mục |
| `thu_tu` | `integer` | NO | `DEFAULT 0`, `CHECK (thu_tu >= 0)` | Thứ tự hiển thị menu |
| `dang_hoat_dong` | `boolean` | NO | `DEFAULT true` | Cờ trạng thái hoạt động |
| `deleted_at` | `timestamptz` | YES | | Thời điểm xóa mềm |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm sửa |

**Chỉ mục:** `idx_danh_muc_slug` UNIQUE ON `(slug)`; `idx_danh_muc_hien_thi` ON `(dang_hoat_dong, thu_tu)` WHERE `deleted_at IS NULL`.

---

### 1.2. Bảng `san_pham`
Quản lý thông tin chung của sản phẩm đặc sản Đà Lạt.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh sản phẩm |
| `danh_muc_id` | `bigint` | NO | `FK -> danh_muc(id) ON DELETE RESTRICT` | Danh mục trực thuộc |
| `ten` | `varchar(250)` | NO | | Tên sản phẩm đầy đủ |
| `slug` | `varchar(280)` | NO | `UNIQUE` | URL thân thiện chi tiết sản phẩm |
| `mo_ta_ngan` | `varchar(500)` | YES | | Đoạn tóm tắt trên danh sách/card |
| `mo_ta` | `text` | YES | | Nội dung chi tiết, hương vị, HDSD |
| `trang_thai` | `varchar(24)` | NO | `CHECK (trang_thai IN ('CONG_KHAI', 'AN_NOI_BO'))` | Trạng thái hiển thị |
| `deleted_at` | `timestamptz` | YES | | Thời điểm xóa mềm ngừng kinh doanh (BR-016) |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm sửa |

**Chỉ mục:** `idx_san_pham_slug` UNIQUE ON `(slug)`; `idx_san_pham_danh_muc_trang_thai` ON `(danh_muc_id, trang_thai)` WHERE `deleted_at IS NULL`; `idx_san_pham_search` ON `(ten)`.

---

### 1.3. Bảng `anh_san_pham`
Quản lý bộ sưu tập hình ảnh thực tế của từng sản phẩm.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh ảnh |
| `san_pham_id` | `bigint` | NO | `FK -> san_pham(id) ON DELETE CASCADE` | Sản phẩm sở hữu ảnh |
| `object_key` | `text` | NO | | Khóa lưu trữ ảnh trên Object Storage |
| `alt_text` | `varchar(250)` | YES | | Văn bản thay thế hỗ trợ Accessibility (NFR-007) |
| `thu_tu` | `integer` | NO | `DEFAULT 0`, `CHECK (thu_tu >= 0)` | Thứ tự hiển thị |
| `la_anh_dai_dien` | `boolean` | NO | `DEFAULT false` | Đánh dấu ảnh đại diện chính |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tải lên |

**Chỉ mục:** `idx_anh_san_pham_sp_order` ON `(san_pham_id, thu_tu)`.

---

### 1.4. Bảng `bien_the_san_pham`
Quản lý các quy cách đóng gói và tồn kho theo biến thể (BR-011, BR-012).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh biến thể |
| `san_pham_id` | `bigint` | NO | `FK -> san_pham(id) ON DELETE RESTRICT` | Sản phẩm gốc |
| `sku` | `varchar(80)` | NO | `UNIQUE` | Mã quản lý kho duy nhất (SKU) |
| `ten_bien_the` | `varchar(180)` | NO | | Tên biến thể (ví dụ: "Hộp thiếc 250g") |
| `quy_cach` | `varchar(180)` | YES | | Trọng lượng/Quy cách đóng gói |
| `gia_ban` | `numeric(14,0)` | NO | `CHECK (gia_ban >= 0)` | Giá bán niêm yết (VND) |
| `so_luong_ton` | `integer` | NO | `DEFAULT 0`, `CHECK (so_luong_ton >= 0)` | Số lượng tồn kho thực tế |
| `dang_kinh_doanh`| `boolean` | NO | `DEFAULT true` | Cờ kinh doanh của riêng biến thể |
| `deleted_at` | `timestamptz` | YES | | Thời điểm xóa mềm |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm cập nhật |

> [!IMPORTANT]
> **Phân biệt điều kiện kiểm tra thời điểm và ràng buộc dữ liệu thường trực:**
> - **Ràng buộc dữ liệu thường trực (CHECK tĩnh):** CSDL chỉ áp đặt `CHECK (so_luong_ton >= 0)` nhằm đảm bảo số dư kho không bao giờ bị âm.
> - **Điều kiện kiểm tra nghiệp vụ tại thời điểm giao dịch (Precondition Check):**
>   1. *Tại thời điểm khách đặt hàng:* Hệ thống kiểm tra điều kiện `so_luong_ton > 10` để cho phép tạo đơn (không trừ tồn, không giữ tồn).
>   2. *Tại thời điểm nhân viên gọi điện xác nhận đơn:* Hệ thống kiểm tra điều kiện `so_luong_ton > 10` VÀ `so_luong_ton >= so_luong_dat`. Nếu thỏa mãn thì mới trừ tồn và chuyển đơn sang `DANG_CHUAN_BI`.
>   3. *Trường hợp sau khi trừ tồn:* Tồn kho thực tế có thể giảm xuống $\le 10$ (ví dụ: tồn 15 trừ 8 còn 7 $\implies$ biến thể chuyển trạng thái hiển thị "Tạm hết hàng", khóa đặt mới). Khi đó `so_luong_dat = 8 > so_luong_ton = 7`, nhưng giao dịch này là hoàn toàn hợp lệ! Vì vậy, điều kiện này thuộc về Transaction Service logic, **không thể và không được áp đặt dưới dạng CHECK constraint tĩnh** trong CSDL.

---

## PHÂN HỆ 2: ĐỊA GIỚI HÀNH CHÍNH & VẬN CHUYỂN (4 BẢNG)

### 2.1. Bảng `khu_vuc_van_chuyen`
Danh mục phân vùng vận chuyển cơ sở (Nội thành Hải Phòng, Ngoại thành Hải Phòng, Miền Bắc ngoài HP, Miền Trung, Miền Nam).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh phân vùng |
| `ma_vung` | `varchar(32)` | NO | `UNIQUE` | Mã phân vùng (`HP_NOI_THANH`, `MIEN_BAC`,...) |
| `ten_vung` | `varchar(120)` | NO | | Tên hiển thị phân vùng |
| `mo_ta` | `varchar(255)` | YES | | Mô tả phạm vi phân vùng |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |

---

### 2.2. Bảng `tinh_thanh`
Danh mục tỉnh/thành phố trực thuộc Trung ương (FR-012, BR-021).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh tỉnh/thành |
| `ma` | `varchar(30)` | NO | `UNIQUE` | Mã tỉnh chuẩn hành chính |
| `ten` | `varchar(150)` | NO | | Tên tỉnh/thành phố |
| `dang_hieu_luc` | `boolean` | NO | `DEFAULT true` | Cờ hiệu lực hành chính |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm sửa |

---

### 2.3. Bảng `phuong_xa`
Danh mục phường/xã và liên kết trực tiếp với phân vùng vận chuyển cơ sở.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh phường/xã |
| `tinh_thanh_id` | `bigint` | NO | `FK -> tinh_thanh(id) ON DELETE RESTRICT` | Tỉnh/thành trực thuộc |
| `khu_vuc_van_chuyen_id`| `bigint`| NO | `FK -> khu_vuc_van_chuyen(id)` | Phân vùng vận chuyển cơ sở |
| `ma` | `varchar(30)` | NO | `UNIQUE` | Mã phường/xã chuẩn hành chính |
| `ten` | `varchar(180)` | NO | | Tên phường/xã |
| `dang_hieu_luc` | `boolean` | NO | `DEFAULT true` | Cờ hiệu lực hành chính |
| `hieu_luc_tu` | `date` | YES | | Ngày bắt đầu hiệu lực |
| `hieu_luc_den` | `date` | YES | | Ngày kết thúc hiệu lực |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm sửa |

**Ràng buộc INT-01:** Khóa ghép `UNIQUE (id, tinh_thanh_id)` phục vụ FK composite bảo đảm đơn hàng không chọn sai cặp xã–tỉnh.

---

### 2.4. Bảng `bang_phi_van_chuyen`
Cấu hình công thức cước phân bậc theo bước km (D-13/M-04, DB-D13) và biểu phí phân vùng dự phòng 3 cấp (BR-021, FR-044, DB-D13).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh quy tắc phí |
| `loai_quy_tac` | `varchar(16)` | NO | `CHECK (loai_quy_tac IN ('KM_STEP', 'FALLBACK_ZONE'))` | Phân loại quy tắc tính cước (DB-D13) |
| `pham_vi` | `varchar(16)` | YES | `CHECK (pham_vi IN ('VUNG', 'TINH', 'PHUONG_XA'))` | Cấp độ áp dụng quy tắc fallback (chỉ dùng khi `loai_quy_tac = 'FALLBACK_ZONE'`; bắt buộc NULL khi là `'KM_STEP'`) |
| `khu_vuc_van_chuyen_id`| `bigint`| YES | `FK -> khu_vuc_van_chuyen(id)` | Phân vùng áp dụng (bắt buộc khi `pham_vi = 'VUNG'`; bắt buộc NULL khi là `'KM_STEP'`) |
| `tinh_thanh_id` | `bigint` | YES | `FK -> tinh_thanh(id)` | Tỉnh áp dụng (bắt buộc khi `pham_vi = 'TINH'`; bắt buộc NULL khi là `'KM_STEP'`) |
| `phuong_xa_id` | `bigint` | YES | `FK -> phuong_xa(id)` | Phường/xã áp dụng (bắt buộc khi `pham_vi = 'PHUONG_XA'`; bắt buộc NULL khi là `'KM_STEP'`) |
| `phi` | `numeric(14,0)` | YES | `CHECK (phi >= 0)` | Mức phí giao hàng cố định áp dụng cho phân vùng dự phòng (VND) (bắt buộc $\ge 0$ khi `loai_quy_tac = 'FALLBACK_ZONE'`; cho phép = 0 nếu miễn phí vận chuyển; bắt buộc NULL khi là `'KM_STEP'`) |
| `cuc_ly_co_so_km` | `numeric(8,3)` | YES | `CHECK (cuc_ly_co_so_km >= 0)` | Cự ly cơ sở $d_{\text{base}}$ (km) áp dụng cước cơ sở (D-13/M-04) (bắt buộc $\ge 0$ khi `loai_quy_tac = 'KM_STEP'`; bắt buộc NULL khi là `'FALLBACK_ZONE'`) |
| `buoc_nhay_km` | `numeric(8,3)` | YES | `CHECK (buoc_nhay_km > 0)` | Bước nhảy cự ly $\Delta d$ (km) (D-13/M-04) (bắt buộc $> 0$ khi `loai_quy_tac = 'KM_STEP'`; bắt buộc NULL khi là `'FALLBACK_ZONE'`) |
| `phi_co_so` | `numeric(14,0)` | YES | `CHECK (phi_co_so >= 0)` | Mức cước cơ sở $P_{\text{base}}$ (VND) (D-13/M-04) (bắt buộc $\ge 0$ khi `loai_quy_tac = 'KM_STEP'`; cho phép = 0 nếu miễn phí cước cơ sở; bắt buộc NULL khi là `'FALLBACK_ZONE'`) |
| `phi_buoc_nhay` | `numeric(14,0)` | YES | `CHECK (phi_buoc_nhay >= 0)` | Đơn giá cước mỗi bước nhảy $P_{\text{step}}$ (VND/bước) (D-13/M-04) (bắt buộc $\ge 0$ khi `loai_quy_tac = 'KM_STEP'`; bắt buộc NULL khi là `'FALLBACK_ZONE'`) |
| `phi_tran` | `numeric(14,0)` | YES | `CHECK (phi_tran >= phi_co_so AND phi_tran % 1000 = 0)` | Mức cước trần tối đa $P_{\text{cap}}$ (VND) (D-13/M-04) (bắt buộc $\ge P_{\text{base}}$ và là bội số 1.000đ khi `loai_quy_tac = 'KM_STEP'`; bắt buộc NULL khi là `'FALLBACK_ZONE'`) |
| `so_ngay_min` | `smallint` | NO | `CHECK (so_ngay_min >= 0)` | Số ngày giao tối thiểu dự kiến (ETA) |
| `so_ngay_max` | `smallint` | NO | `CHECK (so_ngay_max >= so_ngay_min)` | Số ngày giao tối đa dự kiến (ETA) |
| `hieu_luc_tu` | `timestamptz` | NO | | Bắt đầu áp dụng |
| `hieu_luc_den` | `timestamptz` | YES | `CHECK (hieu_luc_den IS NULL OR hieu_luc_den > hieu_luc_tu)` | Kết thúc áp dụng (NULL: vô thời hạn; nếu có thì phải lớn hơn hieu_luc_tu) |
| `dang_ap_dung` | `boolean` | NO | `DEFAULT true` | Cờ kích hoạt quy tắc |
| `actor_cap_nhat_id`| `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Người cập nhật |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm sửa |

**Khóa duy nhất ghép phục vụ Composite FK (DB-D15):**
```sql
ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT uq_bang_phi_id_loai UNIQUE (id, loai_quy_tac);
```

**Ràng buộc thời gian hiệu lực:**
```sql
ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT chk_bang_phi_thoi_gian_hieu_luc
CHECK (hieu_luc_den IS NULL OR hieu_luc_den > hieu_luc_tu);
```

**Ràng buộc toàn vẹn đối tượng theo loại quy tắc (NULL-safe CHECK Constraint):**
> [!NOTE]
> Mệnh đề `CHECK` được thiết kế chặt chẽ theo ngữ nghĩa của PostgreSQL: kiểm tra đối xứng tường minh `IS NOT NULL` cho các cột bắt buộc của nhánh tương ứng và `IS NULL` cho toàn bộ các cột thuộc nhánh còn lại. Ngăn chặn triệt để hiện tượng lọt dữ liệu rác do biểu thức đánh giá thành `UNKNOWN` (NULL). Mức phí bằng 0 ($P_{\text{base}} = 0, P_{\text{step}} = 0, P_{\text{cap}} = 0$ hoặc $\text{phi} = 0$) được công nhận là hợp lệ khi Admin chủ động cấu hình chính sách miễn phí vận chuyển (Freeship), hoàn toàn phân biệt với lỗi không xác định được quy tắc cước.
```sql
ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT chk_loai_quy_tac_toan_ven CHECK (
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
);
```

**Chính sách lựa chọn quy tắc phí theo địa bàn (Resolution Policy):**
- Khi khách hàng chọn địa chỉ nhận hàng:
  1. Hệ thống ưu tiên gọi Geoapify Routing API để xác định cự ly km thực tế và áp dụng quy tắc `KM_STEP` đang có hiệu lực (`dang_ap_dung = true`).
  2. Trường hợp gặp sự cố kết nối, quá thời gian phản hồi (>3000ms), cạn hạn ngạch (3.000 credits/ngày) hoặc địa bàn hải đảo không có tuyến đường bộ liên tục: Hệ thống tự động fallback trong suốt sang biểu phí phân vùng dự phòng `FALLBACK_ZONE`. Mức phí và ETA fallback được truy vấn theo thứ tự ưu tiên giảm dần:
     - `pham_vi = 'PHUONG_XA'` và `phuong_xa_id = :phuong_xa_id`
     - Nếu không có, tìm `pham_vi = 'TINH'` và `tinh_thanh_id = :tinh_thanh_id`
     - Nếu không có, tìm `pham_vi = 'VUNG'` và `khu_vuc_van_chuyen_id = :khu_vuc_van_chuyen_id`
  *(Đảm bảo mỗi địa bàn luôn giải quyết đúng một quy tắc có mức độ ưu tiên cụ thể nhất).*

**Cơ chế chống chồng lấn thời gian hiệu lực (Exclusion Constraints qua `btree_gist`):**
> [!WARNING]
> Ràng buộc `UNIQUE` thông thường không thể chống chồng lấn các khoảng thời gian giao nhau (`&&`). Hệ thống sử dụng 4 Exclusion Constraints cấp CSDL để bảo vệ tính nhất quán thời gian:
```sql
-- Cấp PHUONG_XA (Fallback):
ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_phuong_xa
EXCLUDE USING gist (phuong_xa_id WITH =, tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
WHERE (loai_quy_tac = 'FALLBACK_ZONE' AND pham_vi = 'PHUONG_XA' AND dang_ap_dung = true);

-- Cấp TINH (Fallback):
ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_tinh
EXCLUDE USING gist (tinh_thanh_id WITH =, tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
WHERE (loai_quy_tac = 'FALLBACK_ZONE' AND pham_vi = 'TINH' AND dang_ap_dung = true);

-- Cấp VUNG (Fallback):
ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_vung
EXCLUDE USING gist (khu_vuc_van_chuyen_id WITH =, tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
WHERE (loai_quy_tac = 'FALLBACK_ZONE' AND pham_vi = 'VUNG' AND dang_ap_dung = true);

-- Cấp TOÀN QUỐC CÔNG THỨC KM (KM_STEP - DB-D13):
-- Đảm bảo tại một thời điểm chỉ có DUY NHẤT một công thức cước km có hiệu lực trên toàn hệ thống
ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_km_step
EXCLUDE USING gist (tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
WHERE (loai_quy_tac = 'KM_STEP' AND dang_ap_dung = true);
```

**Nguyên tắc quản lý phiên bản cấu hình phí và bất biến tham số giá đã sử dụng:**
- **Không ghi đè tham số (Parameter Immutability):** Khi Admin điều chỉnh giá hoặc tham số cước, hệ thống tuyệt đối không thực hiện câu lệnh `UPDATE` sửa đổi trực tiếp các cột giá/tham số của bản ghi cấu hình cũ đã từng được áp dụng.
- **Thao tác chuyển đổi phiên bản nhất quán nguyên tử (Atomic Version Transition):** Trong cùng 1 Transaction duy nhất:
  ```sql
  -- Bước 1: Đóng hiệu lực quy tắc cũ tại thời điểm hiện tại
  UPDATE bang_phi_van_chuyen
  SET hieu_luc_den = CURRENT_TIMESTAMP, dang_ap_dung = false, updated_at = CURRENT_TIMESTAMP
  WHERE id = :old_rule_id AND dang_ap_dung = true;

  -- Bước 2: Chèn quy tắc mới với tham số cập nhật, bắt đầu hiệu lực từ thời điểm hiện tại
  INSERT INTO bang_phi_van_chuyen (
      loai_quy_tac, pham_vi, khu_vuc_van_chuyen_id, tinh_thanh_id, phuong_xa_id,
      phi, cuc_ly_co_so_km, buoc_nhay_km, phi_co_so, phi_buoc_nhay, phi_tran,
      so_ngay_min, so_ngay_max, hieu_luc_tu, hieu_luc_den, dang_ap_dung, actor_cap_nhat_id
  ) VALUES (
      :loai_quy_tac, :pham_vi, :khu_vuc_id, :tinh_id, :phuong_id,
      :phi, :d_base, :delta_d, :p_base, :p_step, :p_cap,
      :eta_min, :eta_max, CURRENT_TIMESTAMP, NULL, true, :admin_id
  );
  ```
- **Tính nhất quán của Exclusion Constraint:** Nửa khoảng thời gian `[hieu_luc_tu, hieu_luc_den)` mở ở cận trên (toán tử `'[)'`) kết hợp mệnh đề `WHERE (dang_ap_dung = true)` bảo đảm rằng tại thời điểm `CURRENT_TIMESTAMP`, mốc kết thúc của quy tắc cũ không gây xung đột với mốc bắt đầu của quy tắc mới, ngăn chặn hoàn toàn lỗi vi phạm Exclusion Constraint trong quá trình chuyển đổi nguyên tử.
- Nhờ cơ chế quản lý phiên bản này kết hợp khóa ngoại `ON DELETE RESTRICT` từ `don_hang`, mọi đơn hàng đã tạo trong quá khứ tham chiếu vĩnh viễn tới đúng bản ghi cấu hình lịch sử, bảo đảm toàn vẹn dữ liệu kế toán và kiểm toán.
---

## PHÂN HỆ 3: ĐƠN HÀNG, TỒN KHO & HOÀN HÀNG (7 BẢNG)

### 3.1. Bảng `don_hang`
Quản lý toàn bộ đơn hàng COD, snapshot thông tin người nhận, snapshot địa giới hành chính, snapshot vận chuyển Hybrid (cự ly km, nguồn cự ly, phương thức tính phí, mức phí và ETA) và mốc thời gian.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Khóa chính nội bộ |
| tai_khoan_khach_hang_id | bigint | YES | FK -> tai_khoan_khach_hang(id) ON DELETE RESTRICT, INDEX | Chủ tài khoản của đơn đăng nhập; NULL với khách vãng lai/đơn cũ |
| `ma_don_hang` | `varchar(32)` | NO | `UNIQUE` | Mã đơn hiển thị công khai (không là secret) |
| `khoa_idempotency`| `varchar(128)` | NO | `UNIQUE` | Khóa chống tạo trùng request (UUID v4) |
| `hash_yeu_cau` | `varchar(128)` | NO | | SHA-256 hash của payload đặt hàng |
| `trang_thai` | `varchar(32)` | NO | `CHECK (trang_thai IN ('CHO_XAC_NHAN', 'DANG_CHUAN_BI', 'DANG_GIAO', 'GIAO_THANH_CONG', 'GIAO_THAT_BAI', 'CHO_HOAN_HANG', 'DA_HOAN_HANG', 'DA_HUY'))` | Trạng thái vòng đời đơn hàng (BR-022) |
| `ho_ten_nguoi_nhan` | `varchar(180)` | NO | | Snapshot họ tên người nhận |
| `so_dien_thoai` | `varchar(30)` | NO | | Snapshot số điện thoại người nhận |
| `tinh_thanh_id` | `bigint` | NO | `FK -> tinh_thanh(id)` | Tỉnh/thành giao hàng |
| `phuong_xa_id` | `bigint` | NO | `FK -> phuong_xa(id)` | Phường/xã giao hàng |
| `ma_tinh_snapshot` | `varchar(30)` | YES | | Snapshot mã tỉnh hành chính lúc đặt |
| `ten_tinh_snapshot` | `varchar(180)` | NO | | Snapshot tên tỉnh hành chính lúc đặt |
| `ma_phuong_xa_snapshot`| `varchar(30)`| YES | | Snapshot mã phường/xã hành chính lúc đặt |
| `ten_phuong_xa_snapshot`| `varchar(180)`| NO | | Snapshot tên phường/xã hành chính lúc đặt |
| `dia_chi_chi_tiet` | `varchar(500)` | NO | | Snapshot địa chỉ số nhà, tên đường (bản chất là snapshot người mua nhập) |
| `ghi_chu_giao_hang` | `varchar(1000)`| YES | | Ghi chú giao hàng |
| `bang_phi_van_chuyen_id`| `bigint` | NO | `FK -> bang_phi_van_chuyen(id)`| Tham chiếu rule phí đã áp dụng (Bảo toàn NOT NULL) |
| `loai_quy_tac_phi` | `varchar(16)` | NO | `CHECK (loai_quy_tac_phi IN ('KM_STEP', 'FALLBACK_ZONE'))` | Đồng bộ loại quy tắc cước đã áp dụng để ràng buộc Composite FK (DB-D15) |
| `khoang_cach_km` | `numeric(8,3)` | YES | `CHECK (khoang_cach_km >= 0)` | Snapshot cự ly đường bộ km thực tế từ Geoapify Routing API (bắt buộc $\ge 0$ khi tính cước km; bắt buộc NULL khi fallback) |
| `nguon_khoang_cach` | `varchar(30)` | NO | `CHECK (nguon_khoang_cach IN ('GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID', 'FALLBACK'))` | Snapshot nguồn dữ liệu cự ly (bắt buộc có giá trị: nguồn Geoapify khi tính cước km hoặc 'FALLBACK' khi áp dụng phân vùng dự phòng; không được NULL) |
| `phuong_thuc_tinh_phi`| `varchar(30)` | NO | `CHECK (phuong_thuc_tinh_phi IN ('GEOAPIFY_KM', 'FALLBACK_ZONE'))` | Phương thức tính cước áp dụng (KHÔNG DEFAULT, bắt buộc Backend gán tường minh) |
| `khu_vuc_van_chuyen_snapshot`| `varchar(40)`| NO | | Snapshot mã phân vùng lúc đặt |
| `tien_hang` | `numeric(14,0)` | NO | `CHECK (tien_hang >= 0)` | Tổng tiền sản phẩm (VND) |
| `phi_van_chuyen` | `numeric(14,0)` | NO | `CHECK (phi_van_chuyen >= 0)` | Snapshot mức phí vận chuyển áp dụng (cho phép = 0 nếu miễn phí vận chuyển hợp lệ) |
| `tong_cod` | `numeric(14,0)` | NO | `CHECK (tong_cod >= 0)` | Tổng tiền COD phải thu |
| `phuong_thuc_thanh_toan`| `varchar(16)`| NO | `DEFAULT 'COD'`, `CHECK (phuong_thuc_thanh_toan = 'COD')` | Phương thức thanh toán (BR-002) |
| `so_ngay_giao_min` | `smallint` | NO | `CHECK (so_ngay_giao_min >= 0)` | Snapshot ETA số ngày tối thiểu |
| `so_ngay_giao_max` | `smallint` | NO | `CHECK (so_ngay_giao_max >= so_ngay_giao_min)` | Snapshot ETA số ngày tối đa |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Mốc tạo đơn hàng (tính 24h chờ xác nhận) |
| `confirmed_at` | `timestamptz` | YES | | Mốc nhân viên gọi xác nhận và trừ tồn |
| `handed_to_carrier_at`| `timestamptz`| YES | | Mốc bàn giao đơn vị vận chuyển |
| `delivered_at` | `timestamptz` | YES | | Mốc giao thành công (tính 24h nhận xét BR-008) |
| `cancelled_at` | `timestamptz` | YES | | Mốc hủy đơn hàng |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Mốc cập nhật trạng thái gần nhất |

**Ràng buộc toàn vẹn số học & Khóa ngoại ghép:**
- `CHECK (tong_cod = tien_hang + phi_van_chuyen)` cùng bảng. *(Tổng các dòng `tien_hang = SUM(thanh_tien)` được kiểm soát chặt chẽ trong Transaction tầng Application Service).*
- `FOREIGN KEY (phuong_xa_id, tinh_thanh_id) REFERENCES phuong_xa(id, tinh_thanh_id)` (Ràng buộc INT-01).
- `FOREIGN KEY (bang_phi_van_chuyen_id, loai_quy_tac_phi) REFERENCES bang_phi_van_chuyen(id, loai_quy_tac) ON DELETE RESTRICT` (Khóa ngoại ghép DB-D15: cưỡng chế đơn hàng tham chiếu đúng bản ghi quy tắc cước có cùng loại).

**Ràng buộc toàn vẹn đồng bộ phương thức tính cước và cự ly (NULL-safe CHECK):**
> [!IMPORTANT]
> Tuân thủ nghiêm ngặt quy định đồng bộ nguồn cự ly (BLOCK-V13-01): Khi phương thức tính cước là `FALLBACK_ZONE`, `khoang_cach_km` bắt buộc là NULL và `nguon_khoang_cach` bắt buộc mang giá trị chuỗi `'FALLBACK'`. Tuyệt đối không để `nguon_khoang_cach` là NULL khi fallback.
```sql
ALTER TABLE don_hang ADD CONSTRAINT chk_don_hang_van_chuyen_toan_ven CHECK (
    (
        -- Đơn tính theo cước km Geoapify
        phuong_thuc_tinh_phi = 'GEOAPIFY_KM'
        AND loai_quy_tac_phi = 'KM_STEP'
        AND khoang_cach_km IS NOT NULL AND khoang_cach_km >= 0
        AND nguon_khoang_cach IN ('GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID')
    )
    OR
    (
        -- Đơn tính theo biểu phí phân vùng dự phòng
        phuong_thuc_tinh_phi = 'FALLBACK_ZONE'
        AND loai_quy_tac_phi = 'FALLBACK_ZONE'
        AND khoang_cach_km IS NULL
        AND nguon_khoang_cach = 'FALLBACK'
    )
);
```

**Cơ chế Snapshot bảo vệ đơn hàng và Quy trình sửa đơn hợp lệ trước bàn giao (FR-047, BLOCK-V13-04):**
- **Bảo vệ bất biến đơn hàng trước thay đổi cấu hình hệ thống:** Khi Admin cập nhật danh mục, thay đổi giá sản phẩm hoặc cập nhật biểu phí vận chuyển mới, các đơn hàng cũ đã tạo tuyệt đối KHÔNG bị cập nhật tự động. Bản ghi `don_hang` snapshot cố định đơn giá, cước vận chuyển, quy tắc cước, cự ly và phương thức tính phí tại thời điểm tạo đơn.
- **Quy trình nghiệp vụ sửa đơn hợp lệ trước bàn giao (FR-047, AUTH-010, TC-AUTH-012, DB-T06, Mục 6.6 ma trận kiểm thử Database):**
  - Khi đơn hàng ở trạng thái `CHO_XAC_NHAN` hoặc `DANG_CHUAN_BI` (chưa bàn giao bưu tá), nhân viên có thẩm quyền (`AUTH-010`) được phép chỉnh sửa đơn hàng **KHI ĐÃ CÓ SỰ ĐỒNG Ý CỦA KHÁCH HÀNG** qua điện thoại/tin nhắn.
  - Trường hợp sửa địa chỉ giao hàng:
    1. Nhân viên cập nhật địa chỉ giao hàng mới (số nhà, tên đường, phường/xã, tỉnh/thành).
    2. Backend bắt buộc thực hiện Geocoding/Routing lại địa chỉ mới, xác định cự ly và tính lại cước vận chuyển theo biểu phí đang áp dụng (`bang_phi_van_chuyen`), tính lại tổng COD và cập nhật lại ETA (`so_ngay_giao_min/max`).
    3. Cập nhật snapshot mới vào `don_hang` trong cùng một transaction.
    4. Ghi nhận đầy đủ lịch sử thay đổi vào `lich_su_don_hang`: ghi nhận vào cột `ly_do` (lý do khách hàng yêu cầu) và cột `metadata` (lưu trữ payload JSON đã lọc thông tin nhạy cảm: cước cũ, cước mới, cự ly mới, cờ xác nhận khách đồng ý); ghi nhận vào `nhat_ky_hoat_dong`. Tuyệt đối không mô tả hay sử dụng cột vật lý `ghi_chu` (không tồn tại trong schema CSDL).
  - Trường hợp sửa sản phẩm/số lượng: Tính delta và cập nhật sổ kho `bien_dong_ton_kho` đồng bộ.
  - Tuyệt đối không làm mất dữ liệu lịch sử kiểm toán và không mở rộng trạng thái đơn ngoài quy định SRS.

---

### 3.2. Bảng `chi_tiet_don_hang`
Lưu trữ danh sách biến thể trong đơn và snapshot thông tin sản phẩm tại thời điểm mua.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Khóa chính dòng chi tiết đơn |
| `don_hang_id` | `bigint` | NO | `FK -> don_hang(id)` | Đơn hàng trực thuộc |
| `bien_the_san_pham_id`| `bigint` | NO | `FK -> bien_the_san_pham(id)` | Biến thể sản phẩm đặt mua |
| `ten_san_pham_snapshot`| `varchar(250)`| NO | | Tên sản phẩm snapshot lúc đặt |
| `ten_bien_the_snapshot`| `varchar(180)`| NO | | Tên biến thể snapshot lúc đặt |
| `sku_snapshot` | `varchar(80)` | NO | | SKU snapshot lúc đặt |
| `quy_cach_snapshot`| `varchar(180)` | YES | | Quy cách đóng gói snapshot lúc đặt |
| `so_luong` | `integer` | NO | `CHECK (so_luong > 0)` | Số lượng mua |
| `don_gia` | `numeric(14,0)` | NO | `CHECK (don_gia >= 0)` | Đơn giá bán tại thời điểm đặt |
| `thanh_tien` | `numeric(14,0)` | NO | `CHECK (thanh_tien = so_luong * don_gia)` | Thành tiền của dòng hàng |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo dòng đơn |

**Ràng buộc liên bảng INT-02:**
- `UNIQUE (don_hang_id, bien_the_san_pham_id)`: Ngăn chặn dòng sản phẩm trùng biến thể trong cùng một đơn.
- Khóa ghép `UNIQUE (id, bien_the_san_pham_id)` làm đích tham chiếu cho `bien_dong_ton_kho`.
- Khóa ghép `UNIQUE (id, don_hang_id)` làm đích tham chiếu bảo vệ tính cùng đơn (INT-04/INT-06).

---

### 3.3. Bảng `lich_su_don_hang`
Nhật ký chuyển trạng thái phục vụ quản trị và kiểm toán vận hành (BR-022, FR-033).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Khóa chính nhật ký |
| `don_hang_id` | `bigint` | NO | `FK -> don_hang(id)` | Đơn hàng liên quan |
| `trang_thai_cu` | `varchar(32)` | YES | | Trạng thái trước khi chuyển |
| `trang_thai_moi` | `varchar(32)` | NO | | Trạng thái mới chuyển sang |
| `hanh_dong` | `varchar(40)` | NO | | Mã hành động nghiệp vụ |
| `ly_do` | `text` | YES | | Lý do chuyển trạng thái (bắt buộc khi hủy đơn theo validation tầng Service/Trigger) |
| `actor_tai_khoan_id`| `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Người thực hiện (NULL nếu hệ thống) |
| `nguon_thao_tac`| `varchar(24)` | NO | `CHECK (nguon_thao_tac IN ('KHACH_HANG', 'NHAN_VIEN', 'ADMIN', 'HE_THONG'))` | Nguồn phát sinh thao tác |
| `metadata` | `jsonb` | NO | `DEFAULT '{}'` | Metadata đã lọc thông tin nhạy cảm |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm ghi nhận |

> [!NOTE]
> **Giải thích về trường `ly_do` (BLOCK-05):** Cột `ly_do` trong schema CSDL vật lý có thuộc tính `Nullable: YES` vì các hành động chuyển trạng thái thông thường (xác nhận đơn, bàn giao shipper, giao thành công) không bắt buộc nhập lý do. Quy tắc BR-018 yêu cầu bắt buộc nhập lý do khi hủy đơn được thực thi dưới dạng **Validation điều kiện ở tầng Service/Trigger**: khi `trang_thai_moi IN ('DA_HUY', 'TU_CHOI_TIEP_NHAN')` thì kiểm tra `ly_do IS NOT NULL AND length(trim(ly_do)) > 0`.

---

### 3.4. Bảng `bien_dong_ton_kho`
Sổ cái ghi nhận mọi giao dịch tăng/giảm số dư kho (Inventory Movement Ledger), đảm bảo tính toàn vẹn và chống âm kho (NFR-008, BR-003, BR-020).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Khóa chính giao dịch kho |
| `bien_the_san_pham_id`| `bigint` | NO | `FK -> bien_the_san_pham(id)` | Biến thể chịu biến động |
| `chi_tiet_don_hang_id`| `bigint` | YES | `FK -> chi_tiet_don_hang(id)` | Dòng đơn gốc (nếu do xuất/hủy đơn) |
| `chi_tiet_hang_hoan_id`| `bigint` | YES | `FK -> chi_tiet_hang_hoan(id)`| Dòng hoàn gốc (nếu do nhập hoàn) |
| `loai_bien_dong`| `varchar(32)` | NO | `CHECK (loai_bien_dong IN ('XUAT_BAN_DON', 'HOAN_TRA_DON_HUY', 'NHAP_HANG_HOAN_DAT_CHUAN', 'NHAP_KHO_MOI', 'XUAT_HU_HONG', 'DIEU_CHINH_KIEM_KE'))` | Phân loại nghiệp vụ biến động kho |
| `so_luong_thay_doi`| `integer` | NO | `CHECK (so_luong_thay_doi <> 0)` | Số lượng delta (âm: xuất; dương: nhập) |
| `ton_truoc` | `integer` | NO | `CHECK (ton_truoc >= 0)` | Số tồn trước giao dịch |
| `ton_sau` | `integer` | NO | `CHECK (ton_sau >= 0)` | Số tồn sau giao dịch |
| `khoa_idempotency`| `varchar(160)` | NO | `UNIQUE` | Khóa chống lặp giao dịch kho |
| `ly_do` | `text` | YES | | Lý do bắt buộc khi điều chỉnh kiểm kê/hư hỏng |
| `actor_tai_khoan_id`| `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Người thực hiện |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm ghi sổ |

**Ràng buộc toàn vẹn số học & Nguồn gốc (FK Composite & CHECK) (BLOCK-05):**
- `CHECK (ton_sau = ton_truoc + so_luong_thay_doi)`.
- Ràng buộc ghép bảo đảm dòng đơn và dòng hoàn trỏ đúng cùng biến thể:
  `FOREIGN KEY (chi_tiet_don_hang_id, bien_the_san_pham_id) REFERENCES chi_tiet_don_hang(id, bien_the_san_pham_id)` (INT-02).
  `FOREIGN KEY (chi_tiet_hang_hoan_id, bien_the_san_pham_id) REFERENCES chi_tiet_hang_hoan(id, bien_the_san_pham_id)` (INT-03).
- **Ràng buộc tương thích toàn diện giữa loại biến động, dấu của delta và nguồn tham chiếu:**
  ```sql
  CHECK (
      -- 1. Xuất kho bán hàng: delta âm, nguồn từ dòng đơn
      (loai_bien_dong = 'XUAT_BAN_DON' AND so_luong_thay_doi < 0 AND chi_tiet_don_hang_id IS NOT NULL AND chi_tiet_hang_hoan_id IS NULL) OR
      -- 2. Hoàn tồn khi hủy đơn đã xác nhận: delta dương, nguồn từ dòng đơn
      (loai_bien_dong = 'HOAN_TRA_DON_HUY' AND so_luong_thay_doi > 0 AND chi_tiet_don_hang_id IS NOT NULL AND chi_tiet_hang_hoan_id IS NULL) OR
      -- 3. Nhập kho hàng hoàn đạt chuẩn: delta dương, nguồn từ dòng hàng hoàn
      (loai_bien_dong = 'NHAP_HANG_HOAN_DAT_CHUAN' AND so_luong_thay_doi > 0 AND chi_tiet_hang_hoan_id IS NOT NULL AND chi_tiet_don_hang_id IS NULL) OR
      -- 4. Nhập kho mới từ nhà cung cấp: delta dương, không có nguồn đơn/hoàn
      (loai_bien_dong = 'NHAP_KHO_MOI' AND so_luong_thay_doi > 0 AND chi_tiet_don_hang_id IS NULL AND chi_tiet_hang_hoan_id IS NULL) OR
      -- 5. Xuất hủy hàng hư hỏng/hết hạn: delta âm, không có nguồn đơn/hoàn, bắt buộc có lý do
      (loai_bien_dong = 'XUAT_HU_HONG' AND so_luong_thay_doi < 0 AND chi_tiet_don_hang_id IS NULL AND chi_tiet_hang_hoan_id IS NULL AND ly_do IS NOT NULL) OR
      -- 6. Điều chỉnh kiểm kê thực tế: delta <> 0, không có nguồn đơn/hoàn, bắt buộc có actor và lý do
      (loai_bien_dong = 'DIEU_CHINH_KIEM_KE' AND chi_tiet_don_hang_id IS NULL AND chi_tiet_hang_hoan_id IS NULL AND actor_tai_khoan_id IS NOT NULL AND ly_do IS NOT NULL)
  )
  ```

---

### 3.5. Bảng `lan_giao_hang`
Theo dõi tiến trình từng lần bàn giao và giao hàng thực tế (FR-033, FR-049, BR-019).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh lần giao |
| `don_hang_id` | `bigint` | NO | `FK -> don_hang(id)` | Đơn hàng được giao |
| `lan_thu` | `smallint` | NO | `CHECK (lan_thu > 0)` | Thứ tự lần giao (1, 2,...) |
| `ket_qua` | `varchar(24)` | NO | `CHECK (ket_qua IN ('DANG_XU_LY', 'THANH_CONG', 'THAT_BAI'))` | Kết quả lần giao |
| `thoi_diem_ban_giao`| `timestamptz` | YES | | Thời điểm bàn giao cho vận chuyển |
| `thoi_diem_ket_thuc`| `timestamptz` | YES | | Thời điểm kết thúc lần giao |
| `ly_do_that_bai` | `text` | YES | | Lý do giao không thành công |
| `actor_tai_khoan_id`| `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Nhân viên điều phối |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |

**Ràng buộc:** `UNIQUE (don_hang_id, lan_thu)`.  
**Khóa ghép phục vụ tham chiếu INT-05 (nếu dùng FK ghép):** `UNIQUE (id, don_hang_id)`.

---

### 3.6. Bảng `phieu_hoan_hang`
Quản lý hồ sơ hoàn hàng tổng hợp của đơn theo quyết định D-06 (mỗi đơn tối đa 1 phiếu hoàn tổng hợp).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh phiếu hoàn |
| `don_hang_id` | `bigint` | NO | `FK -> don_hang(id)`, `UNIQUE` | D-06: mỗi đơn tối đa 1 phiếu hoàn tổng hợp |
| `lan_giao_hang_id` | `bigint` | YES | `FK -> lan_giao_hang(id)`, `UNIQUE` | Lần giao thất bại liên quan (nullable, mỗi lần giao tối đa 1 phiếu hoàn) |
| `trang_thai` | `varchar(24)` | NO | `CHECK (trang_thai IN ('CHO_TIEP_NHAN', 'DA_TIEP_NHAN_KIEM_TRA', 'HOAN_TAT'))` | Tiến độ xử lý hàng hoàn |
| `ly_do` | `text` | YES | | Lý do phát sinh hoàn hàng |
| `thoi_diem_xac_nhan_nhan`| `timestamptz`| YES | | Thời điểm kho nhận được hàng hoàn thực tế |
| `actor_tiep_nhan_id`| `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Nhân viên kho ký nhận |
| `ghi_chu_kiem_tra`| `text` | YES | | Biên bản ghi nhận tình trạng kiện hàng |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm cập nhật |

> [!NOTE]
> **Đặc tả tính toàn vẹn của `lan_giao_hang_id` (BLOCK-01 & BLOCK-04):**
> 1. `lan_giao_hang_id` có thuộc tính `UNIQUE` (trong PostgreSQL, các dòng mang giá trị NULL không bị coi là trùng lặp, nhưng nếu có giá trị số thì mỗi lần giao chỉ phát sinh tối đa 1 phiếu hoàn).
> 2. Đảm bảo lần giao thuộc đúng đơn của phiếu hoàn: Khi `lan_giao_hang_id IS NOT NULL`, hệ thống bắt buộc kiểm tra tính khớp `lan_giao_hang.don_hang_id == phieu_hoan_hang.don_hang_id` thông qua Composite FK `(lan_giao_hang_id, don_hang_id) REFERENCES lan_giao_hang(id, don_hang_id)` hoặc Transaction kiểm tra có khóa bi quan ở tầng Service.
> 3. Khóa ghép đích: `UNIQUE (id, don_hang_id)` làm đích tham chiếu cho `chi_tiet_hang_hoan` nếu áp dụng Composite FK.

---

### 3.7. Bảng `chi_tiet_hang_hoan`
Chi tiết số lượng thực nhận và phân loại chất lượng của từng dòng hàng hoàn (BR-020, FR-050).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh dòng hàng hoàn |
| `phieu_hoan_hang_id`| `bigint` | NO | `FK -> phieu_hoan_hang(id) ON DELETE CASCADE`| Phiếu hoàn trực thuộc |
| `chi_tiet_don_hang_id`| `bigint`| NO | `FK -> chi_tiet_don_hang(id)` | Dòng chi tiết đơn gốc được hoàn |
| `bien_the_san_pham_id`| `bigint`| NO | `FK -> bien_the_san_pham(id)` | Biến thể sản phẩm hoàn về |
| `don_hang_id` | `bigint` | YES / NO | *(Xem phân tích 2 phương án bên dưới)* | Cột tham chiếu đơn hàng |
| `so_luong_thuc_nhan`| `integer` | NO | `CHECK (so_luong_thuc_nhan >= 0)` | Số lượng thực nhận về kho |
| `so_luong_dat_chuan`| `integer`| NO | `CHECK (so_luong_dat_chuan >= 0)` | Số lượng nguyên vẹn đủ chuẩn nhập lại kho (thống nhất D-06) |
| `so_luong_khong_dat`| `integer`| NO | `CHECK (so_luong_khong_dat >= 0)` | Số lượng hư hỏng/móp méo phải loại bỏ |
| `ly_do_phan_loai` | `text` | YES | | Giải trình chi tiết hàng không đạt |

**Ràng buộc toàn vẹn & Phân tích 2 phương án kiểm soát dòng hoàn thuộc đúng đơn (BLOCK-01):**
- `CHECK (so_luong_thuc_nhan = so_luong_dat_chuan + so_luong_khong_dat)`.
- `UNIQUE (phieu_hoan_hang_id, chi_tiet_don_hang_id)`: Một dòng đơn chỉ xuất hiện tối đa một lần trong phiếu hoàn tổng hợp.
- Khóa ghép `UNIQUE (id, bien_the_san_pham_id)` làm đích tham chiếu an toàn cho `bien_dong_ton_kho` (INT-03).
- **Rà soát 2 phương án kỹ thuật kiểm soát dòng hoàn thuộc đúng đơn:**
  - **Phương án A (Composite FK ở CSDL):**
    - Cột `chi_tiet_hang_hoan.don_hang_id` bắt buộc phải là **`bigint NOT NULL`** (vì trong PostgreSQL, cơ chế mặc định `MATCH SIMPLE` sẽ bỏ qua việc kiểm tra FK nếu bất kỳ thành phần nào mang giá trị NULL).
    - Thiết lập 2 khóa ngoại ghép:
      - `FOREIGN KEY (phieu_hoan_hang_id, don_hang_id) REFERENCES phieu_hoan_hang(id, don_hang_id) ON DELETE CASCADE`
      - `FOREIGN KEY (chi_tiet_don_hang_id, don_hang_id) REFERENCES chi_tiet_don_hang(id, don_hang_id) ON DELETE RESTRICT`
      *Ưu điểm:* CSDL cưỡng chế tuyệt đối không thể đưa dòng hàng của Đơn A vào phiếu hoàn của Đơn B. *Hạn chế:* Lưu lặp cột `don_hang_id` (denormalization nhẹ).
  - **Phương án B (Lược đồ 3NF tinh gọn + Transaction Service Validation):**
    - Loại bỏ cột `don_hang_id` khỏi `chi_tiet_hang_hoan`.
    - Khi nhân viên kho lập phiếu hoàn, Transaction thực hiện khóa dòng `phieu_hoan_hang` và dòng `chi_tiet_don_hang` tương ứng (`SELECT ... FOR UPDATE`), kiểm tra:
      ```java
      if (!chiTietDonHang.getDonHangId().equals(phieuHoanHang.getDonHangId())) {
          throw new BusinessValidationException("Dòng hàng hoàn không thuộc về đơn hàng của phiếu hoàn!");
      }
      ```
      *Ưu điểm:* Schema thuần 3NF không dư thừa dữ liệu. *Hạn chế:* Phụ thuộc hoàn toàn vào tính đúng đắn của code Backend.

---

## PHÂN HỆ 4: BẢO MẬT TRUY CẬP ĐƠN, TÀI KHOẢN KHÁCH & ĐÁNH GIÁ (4 BẢNG)

### 4.1. Bảng `quyen_truy_cap_don_hang`
Quản lý quyền truy cập xem đơn hàng (View Grant) và quyền nhận xét (Review Grant) không cần tài khoản theo mô hình bảo mật khó đoán (SEC-013, SEC-015, FR-015–017, FR-051).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh bản ghi cấp quyền |
| `don_hang_id` | `bigint` | NO | `FK -> don_hang(id)` | Đơn hàng được cấp quyền |
| `chi_tiet_don_hang_id`| `bigint` | YES | `FK -> chi_tiet_don_hang(id)` | Dòng đơn được cấp quyền nhận xét |
| `muc_dich` | `varchar(24)` | NO | `CHECK (muc_dich IN ('XEM_DON', 'GUI_NHAN_XET'))` | Mục đích cấp quyền |
| `token_hash` | `varchar(64)` | NO | `UNIQUE` | SHA-256 hash của token (không lưu token thô) |
| `issued_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm phát hành |
| `expires_at` | `timestamptz` | YES | | Thời điểm hết hạn token |
| `revoked_at` | `timestamptz` | YES | | Thời điểm bị thu hồi |
| `consumed_at` | `timestamptz` | YES | | Thời điểm đã tiêu thụ (dành cho `GUI_NHAN_XET`) |
| `ly_do_thu_hoi`| `text` | YES | | Lý do nhân viên thu hồi quyền theo yêu cầu khách |
| `actor_cap_id` | `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Nhân viên cấp lại |
| `actor_thu_hoi_id`| `bigint`| YES | `FK -> tai_khoan_noi_bo(id)` | Nhân viên thực hiện thu hồi |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |

**Ràng buộc phạm vi & Khóa ghép đích (BLOCK-02):**
- `CHECK ((muc_dich = 'GUI_NHAN_XET' AND chi_tiet_don_hang_id IS NOT NULL) OR (muc_dich = 'XEM_DON'))`.
- Ràng buộc ghép `FOREIGN KEY (chi_tiet_don_hang_id, don_hang_id) REFERENCES chi_tiet_don_hang(id, don_hang_id)` bảo đảm grant nhận xét thuộc đúng dòng đơn của đúng đơn hàng.
- Khóa ghép `UNIQUE (id, chi_tiet_don_hang_id)` làm đích tham chiếu cho `nhan_xet_san_pham` để ngăn chặn việc dùng grant của dòng này nhận xét cho dòng khác.

---

### 4.2. Bảng `nhan_xet_san_pham`
Quản lý nhận xét bằng văn bản từ khách hàng đã mua sản phẩm (BR-007..BR-010, BR-023, FR-020–022, FR-040).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh nhận xét |
| `chi_tiet_don_hang_id`| `bigint`| NO | `FK -> chi_tiet_don_hang(id)`, `UNIQUE` | Dòng đơn được nhận xét (1 nhận xét/dòng) |
| `quyen_truy_cap_don_hang_id`| `bigint`| NO | `FK -> quyen_truy_cap_don_hang(id)`, `UNIQUE`| Grant nhận xét hợp lệ đã tiêu thụ |
| `noi_dung` | `text` | NO | | Nội dung văn bản bắt buộc (BR-023) |
| `trang_thai` | `varchar(20)` | NO | `DEFAULT 'CHO_DUYET'`, `CHECK (trang_thai IN ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI'))` | Trạng thái kiểm duyệt Admin (BR-010) |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm gửi nhận xét |
| `reviewed_at` | `timestamptz` | YES | | Thời điểm Admin phê duyệt |
| `reviewer_tai_khoan_id`| `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Admin kiểm duyệt |
| `ly_do_tu_choi` | `text` | YES | | Lý do từ chối nếu nội dung vi phạm |

**Cơ chế cưỡng chế sử dụng đúng Grant cho đúng dòng đơn (BLOCK-02):**
> [!IMPORTANT]
> Để ngăn chặn việc dùng grant của dòng hàng $D_1$ để gửi nhận xét cho dòng hàng $D_2$:
> 1. **Phương án Composite FK ở CSDL:**
>    - Tạo khóa ngoại ghép: `FOREIGN KEY (quyen_truy_cap_don_hang_id, chi_tiet_don_hang_id) REFERENCES quyen_truy_cap_don_hang(id, chi_tiet_don_hang_id)`. Ràng buộc này bắt buộc cặp ID grant và dòng đơn phải hoàn toàn trùng khớp với bản ghi cấp quyền.
> 2. **Phương án Kiểm tra trong Transaction Service:**
>    - Khi nhận request gửi nhận xét: khóa bi quan bản ghi grant (`SELECT ... FOR UPDATE`), xác minh:
>      * `grant.chi_tiet_don_hang_id == request.chi_tiet_don_hang_id`
>      * `grant.muc_dich == 'GUI_NHAN_XET'`
>      * `grant.consumed_at IS NULL AND grant.revoked_at IS NULL`
>      * `grant.expires_at > CURRENT_TIMESTAMP`
>      * Đơn hàng đã `GIAO_THANH_CONG` và trong vòng 24 giờ kể từ `delivered_at`.
>      * Đánh dấu `grant.consumed_at = CURRENT_TIMESTAMP` ngay trong cùng transaction lưu nhận xét.

---

### 4.3. Bảng `anh_nhan_xet`
Quản lý tối đa 3 hình ảnh thực tế đính kèm theo mỗi nhận xét (BR-023, FR-021).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh ảnh |
| `nhan_xet_id` | `bigint` | NO | `FK -> nhan_xet_san_pham(id) ON DELETE CASCADE`| Nhận xét sở hữu ảnh |
| `object_key` | `text` | NO | | Khóa file ảnh trên Object Storage |
| `thu_tu` | `smallint` | NO | `CHECK (thu_tu BETWEEN 1 AND 3)` | Số thứ tự ảnh (tối đa 3 ảnh/nhận xét) |
| `mime_type` | `varchar(100)` | NO | | Định dạng ảnh (`image/jpeg`, `image/png`, `image/webp`) |
| `kich_thuoc_bytes`| `bigint` | NO | `CHECK (kich_thuoc_bytes > 0)` | Dung lượng file (bytes) (thống nhất D-10) |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tải lên |

**Ràng buộc:** `UNIQUE (nhan_xet_id, thu_tu)`.

---

### 4.4. Bảng tai_khoan_khach_hang (đề xuất theo Issue #41, DRAFT)
Tài khoản khách tách riêng khỏi tai_khoan_noi_bo. Khóa ngoại chủ đơn cho phép NULL để giữ nguyên đơn vãng lai và dữ liệu lịch sử; không tự gắn đơn cũ vào tài khoản.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| id | bigint | NO | PK, IDENTITY | Định danh tài khoản khách |
| email | varchar(254) | YES | Unique theo LOWER(BTRIM(email)) khi có giá trị | Kênh đăng nhập/xác minh email nếu được dùng |
| so_dien_thoai | varchar(30) | YES | Unique theo dạng chuẩn hóa chỉ gồm chữ số, `+84` đổi về `0` | Kênh đăng nhập/xác minh điện thoại nếu được dùng |
| mat_khau_hash | text | NO | | Chỉ lưu hash mật khẩu |
| ho_ten | varchar(180) | NO | | Tên hồ sơ |
| email_da_xac_minh_at | timestamptz | YES | | Thời điểm xác minh email |
| so_dien_thoai_da_xac_minh_at | timestamptz | YES | | Thời điểm xác minh số điện thoại |
| dang_hoat_dong | boolean | NO | DEFAULT true | Trạng thái tài khoản |
| created_at | timestamptz | NO | DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo |
| updated_at | timestamptz | NO | DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật |

Ràng buộc: phải có email hoặc số điện thoại; email và số điện thoại sau chuẩn hóa phải duy nhất. don_hang.tai_khoan_khach_hang_id là FK nullable với ON DELETE RESTRICT. Không backfill đơn vãng lai cũ. Migration V5 không được chạy trên Supabase thật khi chưa được duyệt.

### 4.5. Bảng `xac_thuc_tai_khoan_khach` (đề xuất theo Issue #41, DRAFT)
Lưu hash mã xác minh email/điện thoại hoặc mã khôi phục mật khẩu; mã gốc chỉ được trả qua kênh thử nghiệm khi cấu hình bật ở local. Không lưu mã gốc, mã có thời hạn 15 phút và chỉ dùng một lần.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Khóa dòng xác minh |
| `tai_khoan_khach_hang_id` | `bigint` | NO | `FK`, `ON DELETE CASCADE`, `INDEX` | Tài khoản sở hữu mã |
| `muc_dich` | `varchar(32)` | NO | `CHECK` thuộc `XAC_MINH_EMAIL`, `XAC_MINH_SDT`, `KHOI_PHUC_MAT_KHAU` | Giới hạn mã cho đúng luồng |
| `token_hash` | `varchar(64)` | NO | `UNIQUE` | HMAC-SHA-256 của tài khoản, mục đích và mã 6 chữ số; khóa lấy từ cấu hình secret |
| `expires_at` | `timestamptz` | NO | | Hết hạn sau 15 phút |
| `consumed_at` | `timestamptz` | YES | | Thời điểm dùng hoặc thu hồi mã |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo mã |

Migration V6 bổ sung bảng này. Không chạy V5/V6 trên Supabase thật khi chưa được nhóm duyệt; cần tích hợp nhà cung cấp email/SMS trước khi bật xác minh ngoài môi trường local.

---
## PHÂN HỆ 5: QUẢN TRỊ NỘI BỘ, RBAC & AUDIT (6 BẢNG)

### 5.1. Bảng `tai_khoan_noi_bo`
Quản lý tài khoản đăng nhập của nhân viên và quản trị viên hệ thống (FR-023–026, FR-035, SEC-001–004).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Khóa chính tài khoản |
| `ten_dang_nhap` | `varchar(120)` | NO | `UNIQUE` | Username đăng nhập |
| `mat_khau_hash` | `text` | NO | | Hash mật khẩu (BCrypt / Argon2id) |
| `ho_ten` | `varchar(180)` | NO | | Họ tên nhân sự |
| `email` | `varchar(254)` | YES | `UNIQUE` | Email công việc |
| `so_dien_thoai` | `varchar(30)` | YES | | Số điện thoại liên hệ |
| `dang_hoat_dong`| `boolean` | NO | `DEFAULT true` | Trạng thái hoạt động |
| `doi_mat_khau_lan_dau`| `boolean`| NO | `DEFAULT false` | Bắt buộc đổi mật khẩu khi đăng nhập lần đầu |
| `lan_dang_nhap_cuoi`| `timestamptz`| YES | | Mốc đăng nhập gần nhất |
| `disabled_at` | `timestamptz` | YES | | Mốc vô hiệu hóa tài khoản |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm sửa |

---

### 5.2. Bảng `vai_tro`
Định nghĩa các vai trò trong hệ thống (RBAC) (FR-036, SEC-005).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh vai trò |
| `ma` | `varchar(60)` | NO | `UNIQUE` | Mã vai trò (`ADMIN`, `NHAN_VIEN_BAN_HANG`, `NHAN_VIEN_KHO`) |
| `ten` | `varchar(120)` | NO | | Tên hiển thị vai trò |
| `mo_ta` | `text` | YES | | Mô tả chức trách |
| `dang_hoat_dong`| `boolean` | NO | `DEFAULT true` | Trạng thái hoạt động |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |

---

### 5.3. Bảng `quyen`
Danh mục các quyền nghiệp vụ chi tiết theo nguyên tắc đặc quyền tối thiểu.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh quyền |
| `ma` | `varchar(100)` | NO | `UNIQUE` | Mã quyền (`DON_HANG_XAC_NHAN`, `TON_KHO_DIEU_CHINH`,...) |
| `ten` | `varchar(150)` | NO | | Tên quyền |
| `mo_ta` | `text` | YES | | Mô tả quyền |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |

---

### 5.4. Bảng `tai_khoan_vai_tro`
Bảng liên kết gán vai trò cho tài khoản nội bộ (N-N). **Sử dụng khóa chính ghép**.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `tai_khoan_id` | `bigint` | NO | `PK-part`, `FK -> tai_khoan_noi_bo(id) ON DELETE CASCADE` | Tài khoản được gán |
| `vai_tro_id` | `bigint` | NO | `PK-part`, `FK -> vai_tro(id) ON DELETE RESTRICT` | Vai trò được trao |
| `assigned_by` | `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Admin gán quyền |
| `assigned_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm gán |

**Khóa chính:** `PRIMARY KEY (tai_khoan_id, vai_tro_id)`.

---

### 5.5. Bảng `vai_tro_quyen`
Bảng liên kết gán quyền cho vai trò (N-N). **Sử dụng khóa chính ghép**.

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `vai_tro_id` | `bigint` | NO | `PK-part`, `FK -> vai_tro(id) ON DELETE CASCADE` | Vai trò sở hữu quyền |
| `quyen_id` | `bigint` | NO | `PK-part`, `FK -> quyen(id) ON DELETE RESTRICT` | Quyền được trao |
| `assigned_by` | `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Admin cấu hình |
| `assigned_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm gán |

**Khóa chính:** `PRIMARY KEY (vai_tro_id, quyen_id)`.

---

### 5.6. Bảng `nhat_ky_hoat_dong`
Lưu trữ nhật ký kiểm toán các thao tác quản trị và sự kiện an ninh trọng yếu (FR-043, SEC-018).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh bản ghi audit |
| `actor_tai_khoan_id`| `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Người thực hiện (NULL nếu ẩn danh/hệ thống) |
| `loai_su_kien` | `varchar(80)` | NO | | Loại hành vi (`DANG_NHAP_THAT_BAI`, `DOI_QUYEN`, `XOA_MEM_SAN_PHAM`,...) |
| `doi_tuong` | `varchar(80)` | NO | | Bảng hoặc tài nguyên bị tác động |
| `doi_tuong_id` | `varchar(100)`| YES | | ID của đối tượng bị tác động |
| `request_id` | `varchar(100)`| YES | | ID truy vết request HTTP |
| `ket_qua` | `varchar(24)` | NO | `CHECK (ket_qua IN ('THANH_CONG', 'THAT_BAI', 'BI_TU_CHOI'))` | Kết quả hành động |
| `metadata` | `jsonb` | NO | `DEFAULT '{}'` | Metadata allowlist (không ghi token, password, PII thừa) |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm phát sinh |

**Chỉ mục:** `idx_audit_loai_created` ON `(loai_su_kien, created_at DESC)`.

---

## PHÂN HỆ 6: CSKH & CMS NỘI DUNG (4 BẢNG)

### 6.1. Bảng `lien_he`
Quản lý các yêu cầu liên hệ, thắc mắc từ khách hàng (FR-018, FR-019, FR-041).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh liên hệ |
| `ho_ten` | `varchar(180)` | NO | | Họ tên người gửi |
| `thong_tin_lien_he`| `varchar(254)`| NO | | Email hoặc số điện thoại phản hồi |
| `chu_de` | `varchar(200)` | NO | | Chủ đề liên hệ |
| `noi_dung` | `text` | NO | | Nội dung thắc mắc |
| `trang_thai` | `varchar(24)` | NO | `DEFAULT 'CHO_XU_LY'`, `CHECK (trang_thai IN ('CHO_XU_LY', 'DANG_XU_LY', 'DA_XU_LY'))` | Trạng thái tiếp nhận giải quyết |
| `assigned_to` | `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Nhân viên phụ trách xử lý |
| `ghi_chu_xu_ly` | `text` | YES | | Biên bản ghi chú giải quyết liên hệ |
| `resolved_at` | `timestamptz` | YES | | Thời điểm xử lý xong |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm gửi |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm cập nhật |

---

### 6.2. Bảng `bai_viet`
Quản lý các bài viết tin tức, cẩm nang đặc sản Đà Lạt (FR-037).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh bài viết |
| `tieu_de` | `varchar(250)` | NO | | Tiêu đề bài viết |
| `slug` | `varchar(280)` | NO | `UNIQUE` | URL chuẩn SEO |
| `mo_ta_ngan` | `varchar(500)` | YES | | Đoạn văn tóm tắt |
| `noi_dung` | `text` | NO | | Nội dung chi tiết |
| `anh_dai_dien_key`| `text` | YES | | Khóa file ảnh đại diện |
| `trang_thai` | `varchar(24)` | NO | `CHECK (trang_thai IN ('BAN_NHAP', 'XUAT_BAN', 'AN'))` | Trạng thái xuất bản |
| `published_at` | `timestamptz` | YES | | Thời điểm công khai |
| `tac_gia_id` | `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Tác giả biên tập |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm sửa |

---

### 6.3. Bảng `banner`
Quản lý banner quảng bá hình ảnh (FR-038).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh banner |
| `ten` | `varchar(180)` | NO | | Tên chiến dịch banner |
| `image_key` | `text` | NO | | Khóa file ảnh trên Storage |
| `alt_text` | `varchar(250)` | YES | | Văn bản thay thế (Accessibility) |
| `link_url` | `text` | YES | | Đường dẫn chuyển hướng |
| `thu_tu` | `integer` | NO | `DEFAULT 0`, `CHECK (thu_tu >= 0)` | Thứ tự hiển thị |
| `hien_tu` | `timestamptz` | YES | | Thời điểm bắt đầu hiển thị |
| `hien_den` | `timestamptz` | YES | | Thời điểm kết thúc hiển thị |
| `dang_hoat_dong`| `boolean` | NO | `DEFAULT true` | Cờ kích hoạt |
| `updated_by` | `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Người cập nhật |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm sửa |

---

### 6.4. Bảng `cau_hinh_trang_chu`
Quản lý cấu hình động các khối nội dung hiển thị trên trang chủ theo phiên bản (FR-039).

| Tên cột | Kiểu dữ liệu | Nullable | Khóa / Ràng buộc / Mặc định | Ý nghĩa nghiệp vụ |
|---|---|:---:|---|---|
| `id` | `bigint` | NO | `PK`, `IDENTITY` | Định danh cấu hình |
| `ma_cau_hinh` | `varchar(80)` | NO | `UNIQUE` | Khóa định danh khối nội dung |
| `du_lieu` | `jsonb` | NO | | Dữ liệu cấu hình đã qua validation schema |
| `version` | `integer` | NO | `DEFAULT 1`, `CHECK (version > 0)` | Phiên bản cấu hình |
| `updated_by` | `bigint` | YES | `FK -> tai_khoan_noi_bo(id)` | Người cập nhật |
| `created_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm tạo |
| `updated_at` | `timestamptz` | NO | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm sửa |
