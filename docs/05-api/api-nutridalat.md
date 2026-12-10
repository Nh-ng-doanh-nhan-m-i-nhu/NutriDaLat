# NUTRIDALAT | ĐẶC TẢ HỢP ĐỒNG REST API (V1.0)

**Phiên bản tài liệu:** 1.0  
**Trạng thái:** CHÍNH THỨC (Baseline phát triển Frontend Vue 3 và Backend Spring Boot 3)  
**Ngày ban hành:** 19/11/2026  
**Căn cứ tài liệu:**
- SRS V2.1 REV2 (`docs/02-yeu-cau/srs-nutridalat.md` — 51 FR, 23 BR, 20 SEC)
- Ma trận chức năng & phân quyền V2.1 REV2 (`docs/02-yeu-cau/ma-tran-chuc-nang.md` — 32 mã quyền, `AUTH-001..015`)
- Quy trình đơn hàng & tồn kho V2.1 REV2 (`docs/02-yeu-cau/quy-trinh-don-hang-va-ton-kho.md`)
- Bộ quyết định thiết kế CSDL DB-01-V1.3 (`docs/04-database/quyet-dinh-thiet-ke-db.md` — `D-01..DB-D15` đã phê duyệt)
- Từ điển dữ liệu PostgreSQL V1.3 (`docs/04-database/tu-dien-du-lieu-v1.md` — 28 bảng nghiệp vụ)

---

## 1. NGUYÊN TẮC THIẾT KẾ & QUY ƯỚC CHUNG

### 1.1. Base URL & Phân vùng định tuyến
Mọi endpoint đều có tiền tố phiên bản `/api/v1`:
- `/api/v1/cong-khai/**`: Endpoint dành cho khách hàng vãng lai (không yêu cầu đăng nhập).
- `/api/v1/khach-hang/**`: API tài khoản khách; đăng ký/đăng nhập/xác minh/khôi phục công khai, hồ sơ và đơn hàng yêu cầu JWT khách riêng.
- `/api/v1/quan-tri/**`: Endpoint dành cho nhân viên nội bộ và quản trị viên (yêu cầu đăng nhập, kiểm soát qua Spring Security và RBAC 32 quyền).
- `/api/v1/he-thong/**`: Endpoint kiểm tra trạng thái sức khỏe, phiên bản nền tảng.

### 1.2. Định dạng dữ liệu & Múi giờ
- Định dạng trao đổi: JSON UTF-8 (`Content-Type: application/json; charset=UTF-8`).
- Mốc thời gian (Timestamps): Luôn sử dụng chuẩn ISO 8601 kèm múi giờ UTC (`yyyy-MM-dd'T'HH:mm:ss.SSSX`, ví dụ: `2026-11-19T04:30:00.000Z`). Frontend chịu trách nhiệm hiển thị theo múi giờ `Asia/Ho_Chi_Minh`.
- Tiền tệ: Đơn vị Đồng Việt Nam (VND), kiểu số nguyên (`Long` trong Java / `numeric(14,0)` trong DB), không gửi số thực trôi nổi.

### 1.3. Cấu trúc phản hồi chuẩn (Response Envelope)
Mọi phản hồi từ máy chủ đều đóng gói theo record `PhanHoiApi<T>`:

#### Phản hồi thành công (HTTP 200, 201):
```json
{
  "thanhCong": true,
  "maLoi": null,
  "thongDiep": "Thông điệp thành công thân thiện",
  "duLieu": { ... },
  "thoiGian": "2026-11-19T04:30:00.000Z"
}
```

#### Phản hồi phân trang danh sách (Pagination):
```json
{
  "thanhCong": true,
  "maLoi": null,
  "thongDiep": null,
  "duLieu": {
    "noiDung": [ ... ],
    "trangHienTai": 0,
    "kichThuocTrang": 12,
    "tongSoPhanTu": 48,
    "tongSoTrang": 4,
    "laTrangDau": true,
    "laTrangCuoi": false
  },
  "thoiGian": "2026-11-19T04:30:00.000Z"
}
```

#### Phản hồi thất bại (HTTP 4xx, 5xx):
```json
{
  "thanhCong": false,
  "maLoi": "MA_LOI_CHUAN_HOA",
  "thongDiep": "Thông báo lỗi an toàn cho người dùng",
  "duLieu": {
    "truongA": "Lý do vi phạm cụ thể",
    "truongB": "Lý do vi phạm cụ thể"
  },
  "thoiGian": "2026-11-19T04:30:00.000Z"
}
```

### 1.4. Bảng mã lỗi HTTP & Mã lỗi nghiệp vụ thống nhất
| HTTP Status | Mã lỗi nghiệp vụ | Ý nghĩa & Tình huống kích hoạt |
|---|---|---|
| **400 Bad Request** | `DU_LIEU_KHONG_HOP_LE` | Vi phạm Bean Validation (`@Valid`), thiếu trường bắt buộc, sai định dạng |
| **400 Bad Request** | `TOKEN_KHONG_HOP_LE` | Quote Token bị sai chữ ký HMAC hoặc thiếu tham số bắt buộc |
| **401 Unauthorized** | `CHUA_XAC_THUC` | Chưa đăng nhập khi truy cập endpoint quản trị (`SEC-001`) |
| **401 Unauthorized** | `DANG_NHAP_THAT_BAI` | Tên đăng nhập hoặc mật khẩu không chính xác |
| **403 Forbidden** | `KHONG_CO_QUYEN` | Nhân viên thiếu quyền nghiệp vụ RBAC tương ứng (`AUTH-002`) |
| **403 Forbidden** | `TOKEN_HET_HAN` | Token Bill/QR hoặc Quote Token đã quá thời hạn hiệu lực |
| **403 Forbidden** | `TOKEN_DA_THU_HOI` | Quyền truy cập đơn hàng đã bị thu hồi bởi nhân viên (`FR-051`) |
| **403 Forbidden** | `HET_HAN_NHAN_XET` | Gửi nhận xét ngoài cửa sổ 24 giờ sau giao hàng thành công (`BR-008`) |
| **403 Forbidden** | `XAC_MINH_THAT_BAI` | Số điện thoại xác minh nhận xét không khớp với số điện thoại đặt hàng (`D-03`) |
| **404 Not Found** | `KHONG_TIM_THAY` | Tài nguyên không tồn tại (sản phẩm, đơn hàng, danh mục) |
| **409 Conflict** | `TONG_COD_THAY_DOI` | Cước phí hoặc giá sản phẩm thay đổi làm tổng COD mới tăng hơn mức báo giá tạm tính (bắt buộc khách xác nhận lại theo `TC-SHIP-08`, `DB-D14`) |
| **409 Conflict** | `YEU_CAU_TRUNG_LAP` | Trùng `X-Idempotency-Key` nhưng khác `hash_yeu_cau` (`D-07`) |
| **409 Conflict** | `DON_HANG_DA_NHAN_XET` | Dòng sản phẩm này đã được gửi nhận xét trước đó (`BR-009`) |
| **422 Unprocessable** | `TAM_HET_HANG` | Biến thể có tồn $\le 10$ hoặc số lượng mua vượt tồn khả dụng (`BR-011`, `BR-012`) |
| **422 Unprocessable** | `KHONG_THE_TINH_CUOC` | Địa chỉ không định vị được và không có biểu phí phân vùng dự phòng (`TC-SHIP-09`) |
| **429 Too Many Req** | `GIOI_HAN_TAN_SUAT` | Vượt ngưỡng tần suất gửi request cho phép (`SEC-012`) |
| **500 Internal Error** | `LOI_HE_THONG` | Lỗi máy chủ; không lộ stack trace hay SQL ra ngoài (`SEC-019`) |

---

## 2. PHÂN HỆ KHÁCH HÀNG & MUA SẮM CÔNG KHAI (`/api/v1/cong-khai`)

### 2.1. Danh mục & Sản phẩm (FR-001 đến FR-007)

#### `GET /api/v1/cong-khai/danh-muc`
- **Mục đích:** Lấy danh sách 5 nhóm danh mục sản phẩm đang hoạt động để hiển thị menu và thanh lọc.
- **Quyền:** Công khai (`C`).
- **Phản hồi mẫu:**
```json
{
  "thanhCong": true,
  "maLoi": null,
  "thongDiep": null,
  "duLieu": [
    {
      "id": 1,
      "ten": "Trà Đà Lạt",
      "slug": "tra-da-lat",
      "moTa": "Trà ô long, trà atiso và các dòng trà cao nguyên đóng gói",
      "thuTu": 1
    },
    {
      "id": 2,
      "ten": "Cà phê Cầu Đất & các dòng cà phê",
      "slug": "ca-phe-cau-dat",
      "moTa": "Cà phê Arabica Cầu Đất nguyên chất và Robusta Lâm Đồng",
      "thuTu": 2
    },
    {
      "id": 3,
      "ten": "Bột Matcha & sản phẩm liên quan",
      "slug": "bot-matcha",
      "moTa": "Bột trà xanh matcha nguyên chất và các chế phẩm",
      "thuTu": 3
    },
    {
      "id": 4,
      "ten": "Trái cây sấy, hồng treo gió & mứt",
      "slug": "trai-cay-say-hong-treo-gio-mut",
      "moTa": "Hồng treo gió công nghệ Nhật, trái cây sấy dẻo và mứt truyền thống",
      "thuTu": 4
    },
    {
      "id": 5,
      "ten": "Hạt dinh dưỡng",
      "slug": "hat-dinh-duong",
      "moTa": "Hạt mắc ca nứt vỏ, hạt điều rang củi",
      "thuTu": 5
    }
  ],
  "thoiGian": "2026-11-19T04:30:00.000Z"
}
```

#### `GET /api/v1/cong-khai/san-pham`
- **Mục đích:** Danh sách sản phẩm có tìm kiếm không dấu, lọc theo danh mục, khoảng giá, sắp xếp và phân trang (FR-001, FR-003, FR-004, FR-005).
- **Quyền:** Công khai (`C`).
- **Tham số truy vấn (Query Params):**
  - `tuKhoa` (string, tùy chọn): Từ khóa tìm kiếm tiếng Việt theo tên và mô tả ngắn; không phân biệt dấu, ví dụ `ca phe` khớp `cà phê`.
  - `danhMucId` (long, tùy chọn): ID danh mục dùng để lọc; sản phẩm thuộc danh mục ẩn hoặc đã xóa mềm không xuất hiện.
  - `giaTu` (number, tùy chọn): Giá thấp nhất (VND).
  - `giaDen` (number, tùy chọn): Giá cao nhất (VND).
  - `sapXep` (string, mặc định `moi-nhat`): `moi-nhat`, `gia-tang-dan`, `gia-giam-dan`, `ban-chay`.
  - `trang` (int, mặc định `0`): Chỉ số trang (bắt đầu từ 0).
  - `kichThuoc` (int, mặc định `12`): Số sản phẩm mỗi trang.
- **Quy tắc hiển thị (FR-006, BR-011):** Sản phẩm chỉ hiển thị các biến thể chưa xóa mềm (`deleted_at IS NULL`). Mỗi biến thể tự động tính trạng thái:
  - Tồn kho $> 10$: `trangThaiTonKho = 'CON_HANG'`.
  - Tồn kho $\le 10$: `trangThaiTonKho = 'TAM_HET_HANG'`.
- **Phản hồi mẫu:**
```json
{
  "thanhCong": true,
  "duLieu": {
    "noiDung": [
      {
        "id": 10,
        "ten": "Trà Atiso Túi Lọc Đặc Biệt",
        "slug": "tra-atiso-tui-loc-dac-biet",
        "moTaNgan": "100% bông atiso nguyên chất Đà Lạt, thanh nhiệt giải độc",
        "danhMucId": 1,
        "tenDanhMuc": "Trà Đà Lạt",
        "anhDaiDien": "/products/matcha/tra-sua-matcha-latte-hoa-tan/matcha-latte-10/matcha-latte-10--01-hero-tem-03.webp",
        "giaThapNhat": 85000,
        "giaCaoNhat": 160000,
        "conHang": true,
        "soLuongBienThe": 2
      }
    ],
    "trangHienTai": 0,
    "kichThuocTrang": 12,
    "tongSoPhanTu": 1,
    "tongSoTrang": 1
  }
}
```

#### `GET /api/v1/cong-khai/san-pham/{slug}`
- **Mục đích:** Xem chi tiết sản phẩm, bộ sưu tập ảnh và danh sách biến thể đóng gói (FR-002, FR-006, FR-007).
- **Quyền:** Công khai (`C`).
- **Phản hồi mẫu:**
```json
{
  "thanhCong": true,
  "duLieu": {
    "id": 10,
    "ten": "Trà Atiso Túi Lọc Đặc Biệt",
    "slug": "tra-atiso-tui-loc-dac-biet",
    "moTaNgan": "100% bông atiso nguyên chất Đà Lạt, thanh nhiệt giải độc",
    "moTa": "Nội dung chi tiết về vùng trồng, hương vị, hướng dẫn sử dụng và chứng nhận cơ sở...",
    "danhMuc": {
      "id": 1,
      "ten": "Trà Đà Lạt",
      "slug": "tra-da-lat"
    },
    "danhSachAnh": [
      {
        "id": 1,
        "url": "/products/matcha/tra-sua-matcha-latte-hoa-tan/matcha-latte-10/matcha-latte-10--01-hero-tem-03.webp",
        "altText": "Hộp trà Atiso túi lọc NutriDaLat",
        "laAnhDaiDien": true
      }
    ],
    "danhSachBienThe": [
      {
        "id": 101,
        "sku": "ATISO-TL-20",
        "tenBienThe": "Hộp 20 túi lọc (40g)",
        "quyCach": "Hộp 20 túi lọc",
        "giaBan": 85000,
        "trangThaiTonKho": "CON_HANG",
        "choPhepDat": true
      },
      {
        "id": 102,
        "sku": "ATISO-TL-50",
        "tenBienThe": "Hộp 50 túi lọc (100g)",
        "quyCach": "Hộp 50 túi lọc",
        "giaBan": 160000,
        "trangThaiTonKho": "TAM_HET_HANG",
        "choPhepDat": false
      }
    ]
  }
}
```

---

### 2.2. Địa giới hành chính nội bộ (FR-012, D-05)

#### `GET /api/v1/cong-khai/dia-ban/tinh-thanh`
- **Mục đích:** Danh sách tỉnh/thành phố trực thuộc Trung ương đang có hiệu lực.
- **Phản hồi mẫu:**
```json
{
  "thanhCong": true,
  "duLieu": [
    { "id": 1, "ma": "HP", "ten": "Hải Phòng" },
    { "id": 2, "ma": "HN", "ten": "Hà Nội" },
    { "id": 3, "ma": "LD", "ten": "Lâm Đồng" }
  ]
}
```

#### `GET /api/v1/cong-khai/dia-ban/phuong-xa?tinhThanhId={tinhThanhId}`
- **Mục đích:** Danh sách phường/xã trực thuộc tỉnh/thành đã chọn.
- **Ràng buộc:** `tinhThanhId` bắt buộc, chỉ trả về các phường/xã có `dang_hieu_luc = true`.

---

### 2.3. Báo giá cước tạm tính và đặt hàng (FR-012, FR-013, FR-045, DB-D14, DB-D15)

#### `POST /api/v1/cong-khai/van-chuyen/bao-gia-tam-tinh`
- **Mục đích:** Tính cước vận chuyển Hybrid (ưu tiên cự ly km qua Geoapify Routing API, fallback biểu phí 3 cấp) và sinh `Quote Token` có chữ ký HMAC-SHA256, TTL 15 phút.
- **Quyền:** Công khai (`C`). Tối thiểu hóa dữ liệu (SEC-014): chỉ nhận địa chỉ để định vị, tuyệt đối không gửi họ tên hay SĐT.
- **Request Body:**
```json
{
  "tinhThanhId": 1,
  "phuongXaId": 15,
  "diaChiChiTiet": "Số 42 Lạch Tray",
  "danhSachMuc": [
    { "bienTheId": 101, "soLuong": 2 }
  ]
}
```
- **Xử lý Backend:**
  1. Thẩm định biến thể, giá bán và tồn kho $> 10$.
  2. Định vị địa chỉ qua Geoapify Geocoding API (hoặc fallback).
  3. Tính cước theo công thức phân bậc bước km (Phương án A, D-13/M-04):
     $$\text{FeeRaw} = P_{\text{base}} + \left\lceil \frac{\max(0, \text{Distance} - d_{\text{base}})}{\Delta d} \right\rceil \times P_{\text{step}}$$
     $$\text{FeeFinal} = \min\left(\left\lceil \frac{\text{FeeRaw}}{1000} \right\rceil \times 1000, P_{\text{cap}}\right)$$
  4. Tạo payload signed token và ký số HMAC-SHA256 bằng khóa máy chủ (`server_secret`).
- **Phản hồi mẫu:**
```json
{
  "thanhCong": true,
  "duLieu": {
    "quoteToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "thoiHanGiay": 900,
    "hetHanLuc": "2026-11-19T04:45:00.000Z",
    "tienHang": 170000,
    "phiVanChuyen": 25000,
    "tongCod": 195000,
    "khoangCachKm": 8.450,
    "nguonKhoangCach": "GEOAPIFY_PRECISE",
    "phuongThucTinhPhi": "GEOAPIFY_KM",
    "soNgayGiaoMin": 1,
    "soNgayGiaoMax": 2,
    "thongBaoDichVu": "Cước vận chuyển được tính toán dựa trên cự ly đường bộ từ kho Hải Phòng qua dịch vụ bản đồ Geoapify (dữ liệu bản đồ © OpenStreetMap contributors)."
  }
}
```

#### `POST /api/v1/cong-khai/don-hang`

Khách đặt hàng bằng COD hoặc thanh toán online qua VietQR. Trường `phuongThucThanhToan` nhận `COD` hoặc `VIETQR` và mặc định là `COD`. Phương thức khác trả HTTP 400.
- **Request Body:**
```json
{
  "quoteToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "hoTenNguoiNhan": "Nguyễn Văn An",
  "soDienThoai": "0987654321",
  "tinhThanhId": 1,
  "phuongXaId": 15,
  "diaChiChiTiet": "Số 42 Lạch Tray",
  "ghiChuGiaoHang": "Giao giờ hành chính",
  "khoaIdempotency": "e0169f09-ff74-4dbb-89d6-8dc88267767f",
  "danhSachDongHang": [
    { "bienTheId": 101, "soLuong": 2 }
  ],
  "tongCodXacNhan": 195000,
  "phuongThucThanhToan": "VIETQR"
}
```
- **Quy trình thẩm định Backend:**
  1. Kiểm tra `khoaIdempotency` trong body. Nếu khóa và hash trùng, trả kết quả đơn cũ.
  2. Xác thực chữ ký HMAC của `quoteToken`: kiểm tra thời hạn và so khớp mã tỉnh, xã của báo giá với địa chỉ đặt hàng.
  3. Thẩm định lại toàn bộ tồn kho $> 10$ và tính lại tiền hàng + cước phí theo biểu phí đang áp dụng.
  4. **Kiểm tra chênh lệch tổng tiền (TC-SHIP-08, DB-D14):** Nếu tổng tiền tính lại **cao hơn** `tongCodXacNhan` (do biểu phí vừa đổi hoặc giá đổi) $\implies$ Trả `HTTP 409 Conflict` kèm bảng phân tích số tiền mới, từ chối tạo đơn âm thầm.
  5. Tạo đơn ở trạng thái `CHO_XAC_NHAN`, snapshot cố định toàn bộ thông tin vận chuyển, sinh `token_xem_don` (32 bytes ngẫu nhiên) và lưu SHA-256 hash vào `quyen_truy_cap_don_hang`. **Chưa trừ tồn kho (BR-003).**
- **Phản hồi thành công (HTTP 201 Created):**
```json
{
  "thanhCong": true,
  "duLieu": {
    "maDonHang": "NDL-261127-00001",
    "tienHang": 170000,
    "phiVanChuyen": 25000,
    "tongCod": 195000,
    "billToken": "<token>",
    "duongDanBill": "/tra-cuu-don-hang?token=<token>",
    "soNgayGiaoMin": 1,
    "soNgayGiaoMax": 3
  }
}
```

Với đơn VietQR đang chờ thanh toán, gọi `POST /api/v1/cong-khai/thanh-toan/vietqr/ma-qr` với body `{"token":"<billToken>"}` để lấy mã. Quản trị viên có quyền `DON_HANG_XAC_NHAN` gửi `{"soTienThucNhan":195000}` đến `POST /api/v1/quan-tri/don-hang/{id}/xac-nhan-vietqr`. Khi số tiền khớp, backend ghi nhận thanh toán và chuyển đơn sang `DANG_CHUAN_BI`.

---

### 2.4. Tra cứu đơn hàng Bill/QR & Đánh giá (FR-015 đến FR-017, FR-020 đến FR-022)

#### `POST /api/v1/cong-khai/don-hang/tra-cuu-so-dien-thoai`

Gửi JSON chứa `soDienThoai` ở dạng nội địa hoặc `+84`. Trả tối đa 5 đơn gần nhất, gồm mã đơn rút gọn và trạng thái xử lý. Các trường tên, địa chỉ và số điện thoại trả chuỗi `**`. Chi tiết Bill tiếp tục dùng liên kết có token. Phản hồi đặt `Cache-Control: no-store` và có giới hạn tần suất.

#### `GET /api/v1/cong-khai/don-hang/tra-cuu`
- **Mục đích:** Xem chi tiết đơn hàng thông qua liên kết Bill hoặc quét mã QR (FR-016, FR-017, D-02).
- **Tham số truy vấn (Query Params):**
  - `token` (string, bắt buộc): Chuỗi token xem đơn ngẫu nhiên 32 bytes.
- **Xử lý Backend:**
  - Băm SHA-256 `token` gửi lên, tìm trong `quyen_truy_cap_don_hang` với `muc_dich = 'XEM_DON'`.
  - Kiểm tra `revoked_at IS NULL`. Nếu quyền có hạn dùng, kiểm tra `expires_at > NOW()`.
  - Thiếu token, token hết hạn, bị thu hồi hoặc gắn với đơn khác trả HTTP 403. Mã đơn dùng để đối chiếu khi có token hợp lệ.
  - Khách yêu cầu hủy qua cửa hàng theo BR-018. API hủy công khai trả HTTP 403, nhân viên xử lý qua API quản trị.
  - Áp dụng Masking số điện thoại: chỉ hiển thị dạng `098***4321`.
  - Tuyệt đối không trả về tiến trình xử lý nội bộ của nhân viên (BR-004, BR-022).
- **Phản hồi mẫu:**
```json
{
  "thanhCong": true,
  "duLieu": {
    "maDonHang": "NDL20261119-0001",
    "ngayDat": "2026-11-19T04:32:00.000Z",
    "hoTenNguoiNhan": "Nguyễn Văn An",
    "soDienThoaiMasked": "098***4321",
    "diaChiGiaoHang": "Số 42 Lạch Tray, Phường Lạch Tray, Hải Phòng",
    "danhSachHang": [
      {
        "chiTietDonHangId": 501,
        "tenSanPham": "Trà Atiso Túi Lọc Đặc Biệt",
        "tenBienThe": "Hộp 20 túi lọc (40g)",
        "sku": "ATISO-TL-20",
        "soLuong": 2,
        "donGia": 85000,
        "thanhTien": 170000,
        "choPhepNhanXet": false,
        "lyDoChuaNhanXet": "Đơn hàng chưa được giao thành công."
      }
    ],
    "tienHang": 170000,
    "phiVanChuyen": 25000,
    "tongCod": 195000,
    "phuongThucThanhToan": "COD"
  }
}
```

#### `POST /api/v1/cong-khai/don-hang/nhan-xet`
- **Mục đích:** Khách hàng gửi nhận xét sản phẩm cho dòng hàng đã giao thành công (FR-020, FR-021, BR-007..010, BR-023, D-03).
- **Request Body (hỗ trợ `multipart/form-data` hoặc JSON kèm upload ảnh):**
```json
{
  "chiTietDonHangId": 501,
  "soDienThoaiXacMinh": "0987654321",
  "noiDung": "Trà thơm thanh, vị ngọt nhẹ rất dễ uống. Đóng gói cẩn thận.",
  "danhSachObjectKeyAnh": [
    "reviews/2026/11/review_501_1.webp"
  ]
}
```
- **Quy tắc thẩm định Backend:**
  1. Đơn hàng phải ở trạng thái `GIAO_THANH_CONG`.
  2. Thời hạn: `delivered_at <= now < delivered_at + 24 giờ` (`BR-008`).
  3. Dòng đơn chưa từng gửi nhận xét (`UNIQUE chi_tiet_don_hang_id`).
  4. Xác minh độc lập (D-03 Phương án 2): So khớp chính xác 10 số của `soDienThoaiXacMinh` với `don_hang.so_dien_thoai`. Kẻ nhặt được mã QR (chỉ thấy 4 số cuối `098***4321`) sẽ bị chặn ngay lập tức.
  5. Nội dung văn bản bắt buộc, tối đa 3 ảnh, không có điểm sao (`BR-023`).
  6. Lưu nhận xét ở trạng thái `CHO_DUYET`.

#### `GET /api/v1/cong-khai/nhan-xet/san-pham/{sanPhamId}`
- **Mục đích:** Xem các nhận xét của sản phẩm đã được Admin duyệt (`DA_DUYET`) (FR-022).
- **Quyền:** Công khai (`C`). Không hiển thị nhận xét chờ duyệt, bị từ chối hoặc bị ẩn.

---

### 2.5. Liên hệ (FR-018, FR-019)

#### `POST /api/v1/cong-khai/lien-he`
- **Mục đích:** Khách gửi yêu cầu liên hệ hoặc đề nghị khảo sát tuyến vận chuyển (khi không tính được cước).
- **Quyền:** Công khai (`C`).
- **Ràng buộc & Bảo mật (FR-018, FR-019, SEC-008, SEC-010, SEC-012, SEC-019):**
  - Bắt buộc nhập `hoTen` (tối đa 180 ký tự), `thongTinLienHe` (tối đa 254 ký tự, phải chứa email hoặc số điện thoại hợp lệ), `chuDe` (tối đa 200 ký tự), `noiDung` (tối đa 5.000 ký tự).
  - Từ chối dữ liệu chứa thẻ HTML, script hoặc chuỗi nguy hiểm (`HTTP 400`, `maLoi = "DU_LIEU_KHONG_HOP_LE"` hoặc `"THAM_SO_KHONG_HOP_LE"`).
  - Giới hạn tần suất gửi liên hệ hàng loạt theo địa chỉ IP (`HTTP 429 Too Many Requests`, `maLoi = "GIOI_HAN_TAN_SUAT"`).
  - Phản hồi an toàn, không làm lộ thông tin kỹ thuật nội bộ khi xảy ra lỗi.
- **Request Body:**
```json
{
  "hoTen": "Trần Thị Lan",
  "thongTinLienHe": "lan.tran@example.com hoặc 0912345678",
  "chuDe": "Hỗ trợ khảo sát cước vận chuyển huyện đảo Cát Hải",
  "noiDung": "Tôi muốn đặt 3 hộp hồng treo gió chuyển về đảo Cát Hải, nhờ cửa hàng báo cước."
}
```
- **Phản hồi thành công (HTTP 201 Created):**
```json
{
  "thanhCong": true,
  "thongDiep": "Đã tiếp nhận yêu cầu liên hệ của quý khách. NutriDaLat sẽ phản hồi trong thời gian sớm nhất.",
  "duLieu": {
    "id": 12,
    "trangThai": "CHO_XU_LY",
    "thoiGianTiepNhan": "2026-11-25T03:45:00.000Z"
  },
  "thoiGian": "2026-11-25T03:45:00.000Z"
}
```

---

### 2.6. Nội dung Website Công khai (FR-037, FR-038, FR-039)

#### `GET /api/v1/cong-khai/trang-chu`
- **Mục đích:** Lấy dữ liệu tổng hợp trang chủ gồm danh sách banner đang kích hoạt và còn trong khung giờ hiển thị, 5 danh mục hoạt động, sản phẩm nổi bật (`CONG_KHAI`, chưa xóa mềm) và cấu hình `TRANG_CHU_CHINH`.
- **Quyền:** Công khai (`C`).

#### `GET /api/v1/cong-khai/noi-dung/banner`
- **Mục đích:** Lấy danh sách banner quảng bá đang hiển thị công khai.
- **Quyền:** Công khai (`C`).
- **Quy tắc lọc:** Chỉ trả về các banner có `dang_hoat_dong = true`, `hien_tu IS NULL OR hien_tu <= NOW()` và `hien_den IS NULL OR hien_den > NOW()`, sắp xếp theo `thu_tu ASC`. Tuyệt đối không trả banner đã ẩn hoặc ngoài thời hạn hiển thị.

#### `GET /api/v1/cong-khai/noi-dung/bai-viet`
- **Mục đích:** Danh sách bài viết cẩm nang đặc sản đã xuất bản (`trang`, `kichThuoc`).
- **Quyền:** Công khai (`C`).
- **Quy tắc lọc (FR-037):** Chỉ trả về bài viết có `trang_thai = 'XUAT_BAN'` và `published_at IS NULL OR published_at <= NOW()`, sắp xếp mới nhất trước. Không trả bài `BAN_NHAP` hoặc `AN`.

#### `GET /api/v1/cong-khai/noi-dung/bai-viet/{slug}`
- **Mục đích:** Xem chi tiết một bài viết đã xuất bản theo đường dẫn `slug`.
- **Quyền:** Công khai (`C`).
- **Quy tắc lọc:** Nếu bài viết không tồn tại hoặc có trạng thái `BAN_NHAP` / `AN` (hoặc `published_at > NOW()`), trả về `HTTP 404 Not Found` (`maLoi = "KHONG_TIM_THAY"`).

---

### 2.6. Mã ưu đãi và chat hỗ trợ cho bản COD

- `GET /api/v1/cong-khai/khuyen-mai/hieu-luc` trả các mã đang bật trong khoảng `ngayBatDau <= thời điểm hiện tại < ngayKetThuc`.
- `GET /api/v1/cong-khai/khuyen-mai/kiem-tra?ma=...&tongTienHang=...` tính tạm mức giảm trên tiền hàng. Mỗi mã là một khoản giảm theo phần trăm hoặc số tiền cố định, với ngưỡng đơn và mức giảm tối đa tùy cấu hình.
- `POST /api/v1/cong-khai/don-hang` nhận một trường tùy chọn `maKhuyenMai`. Backend tính lại tiền hàng, giảm giá và phí giao. Tổng COD bằng tiền hàng trừ tiền giảm cộng phí giao. Nếu tổng tăng so với số tiền khách đã xác nhận, API trả HTTP 409. Đơn đã tạo giữ nguyên mã và số tiền giảm lúc đặt. Trường `phuongThucThanhToan` nhận `COD` hoặc `VIETQR` và mặc định là `COD`.
- `POST /api/v1/cong-khai/chat/gui-tin-nhan` nhận `noiDung` tối đa 2.000 ký tự và `tenNguoiGui` tùy chọn. Lần gửi đầu cấp cookie phiên `nutridalat_chat` dạng HttpOnly, SameSite Strict và có hạn 30 ngày trên trình duyệt. CSDL chỉ lưu mã phiên dẫn xuất bằng SHA-256.
- `GET /api/v1/cong-khai/chat/lich-su` đọc lịch sử theo cookie. `GET /api/v1/quan-tri/chat/phien-chat`, `GET /api/v1/quan-tri/chat/lich-su?phienChatId=...` và `POST /api/v1/quan-tri/chat/tra-loi` dành cho quản trị viên và nhân viên bán hàng. Tên người trả lời lấy từ tài khoản đã xác thực.

### 2.7. Tài khoản khách hàng và đơn hàng của tôi (Issue #41, phần bổ sung DRAFT)

Các endpoint này dùng `tai_khoan_khach_hang` riêng, không dùng tài khoản nội bộ. Khách vẫn có thể đặt COD không đăng nhập. Mật khẩu dài tối thiểu 12 ký tự, tối đa 72 byte UTF-8 và chỉ lưu BCrypt hash. Khách không có quyền gọi API nội bộ.

| Method & endpoint | Xác thực | Mục đích |
|---|---|---|
| `POST /api/v1/khach-hang/dang-ky` | Công khai | Tạo tài khoản và mã xác minh kênh liên hệ |
| `POST /api/v1/khach-hang/dang-nhap` | Công khai | Đăng nhập bằng email hoặc số điện thoại đã xác minh |
| `POST /api/v1/khach-hang/xac-minh` | Công khai | Xác minh email hoặc số điện thoại bằng mã 6 chữ số |
| `POST /api/v1/khach-hang/xac-minh/yeu-cau?dinhDanh=...&kenh=...` | Công khai | Yêu cầu gửi lại mã, phản hồi không tiết lộ tài khoản có tồn tại |
| `POST /api/v1/khach-hang/xac-minh/gui-lai?kenh=EMAIL%7CSO_DIEN_THOAI` | JWT khách | Cấp mã xác minh mới |
| `POST /api/v1/khach-hang/khoi-phuc/yeu-cau?dinhDanh=...` | Công khai | Yêu cầu mã khôi phục, không tiết lộ tài khoản có tồn tại |
| `POST /api/v1/khach-hang/khoi-phuc/dat-lai` | Công khai | Đặt mật khẩu mới với mã một lần |
| `GET/PUT /api/v1/khach-hang/ho-so` | JWT khách | Đọc/cập nhật hồ sơ; email/điện thoại mới cần xác minh lại |
| `POST /api/v1/khach-hang/dang-xuat` | JWT khách | Thu hồi phiên khách hiện tại |
| `GET /api/v1/khach-hang/don-hang` | JWT khách | Liệt kê đơn gắn với đúng tài khoản |
| `GET /api/v1/khach-hang/don-hang/{id}` | JWT khách | Xem chi tiết khi đơn thuộc đúng tài khoản |
| `POST /api/v1/khach-hang/don-hang/nhan-don-cu` | JWT khách + điện thoại đã xác minh | Gắn đơn vãng lai cũ sau khi kiểm tra số điện thoại, mã đơn và token Bill |

Kênh gửi thật chưa được cấu hình. Trong profile `local`, có thể bật `nutridatalat.khach-hang.test-channel.enabled=true` để API trả `maThuNghiem` cho kiểm thử; mặc định false, không dùng cấu hình này khi triển khai thật. DB chỉ lưu HMAC-SHA-256 của mã, hết hạn sau 15 phút và chỉ dùng một lần. Đơn vãng lai cũ không tự gắn vào tài khoản.

Ví dụ request nhận đơn cũ: `{ "maDonHang": "NDL-...", "tokenBill": "..." }`. Backend yêu cầu số điện thoại đã xác minh trên tài khoản trùng số điện thoại người nhận và Bill token phải mở đúng mã đơn; chỉ khi khớp mới cập nhật chủ tài khoản.

**Hợp đồng định danh và quyền xem bàn giao cho #44:** JWT khách dùng `accountType=KHACH_HANG`, `userId=<tai_khoan_khach_hang.id>` và quyền `ROLE_KHACH_HANG`; không dùng ID hoặc quyền của tài khoản nội bộ. Checkout đã đăng nhập gắn `don_hang.tai_khoan_khach_hang_id` từ principal phía máy chủ, không nhận ID chủ đơn từ payload. Checkout vãng lai để trường này `NULL`. Danh sách và chi tiết đơn chỉ truy vấn theo `userId` trong JWT; không tìm thấy đơn hoặc đơn thuộc tài khoản khác đều bị từ chối. Nhận lại đơn cũ yêu cầu số điện thoại đã xác minh, mã đơn và Bill token cùng khớp; thao tác gắn chủ đơn được khóa trong giao dịch để tránh hai yêu cầu đồng thời ghi đè nhau. Hợp đồng này cung cấp định danh và quyền sở hữu đơn cho tích hợp thẻ/điểm ở #44; chính sách điểm, hạng và voucher chưa thuộc phạm vi #41.

## 3. PHÂN HỆ QUẢN TRỊ NỘI BỘ (`/api/v1/quan-tri`)

### 3.1. Xác thực & Tài khoản (FR-023 đến FR-026, FR-035, FR-036)

#### `POST /api/v1/xac-thuc/dang-nhap`
- **Mục đích:** Đăng nhập nhân viên/admin bằng tài khoản nội bộ (FR-023, SEC-001..004).
- **Request Body:**
```json
{
  "tenDangNhap": "admin",
  "matKhau": "MatKhauBaoMat@123"
}
```
- **Phản hồi:** Trả về access token JWT kèm thông tin tài khoản, mã quyền RBAC và cờ `doiMatKhauLanDau`.

#### `POST /api/v1/xac-thuc/dang-xuat`
- **Mục đích:** Ghi nhận đăng xuất và vô hiệu hóa ngay các JWT đã cấp cho tài khoản bằng mốc cập nhật tài khoản (FR-024, SEC-004).

#### `PUT /api/v1/xac-thuc/doi-mat-khau`
- **Mục đích:** Đổi mật khẩu cá nhân; mật khẩu mới tối thiểu 8 ký tự (FR-026).
- **Request Body:** `matKhauCu`, `matKhauMoi`.
- Tài khoản có `doiMatKhauLanDau = true` chỉ được gọi API đổi mật khẩu hoặc đăng xuất cho tới khi đổi thành công.
- Đổi mật khẩu thành công trả JWT mới cho thiết bị hiện tại; JWT cũ của tài khoản hết hiệu lực. Thay đổi trạng thái, hồ sơ hoặc vai trò cũng làm hết hiệu lực JWT đã cấp trước thay đổi.

#### `GET/POST /api/v1/quan-tri/tai-khoan` và các API tài khoản theo ID
- **Quyền:** Vai trò `ADMIN` và quyền `TAI_KHOAN_QUAN_LY`.
- **Mục đích:** Liệt kê và tạo tài khoản nội bộ; mật khẩu được băm, email chuẩn hóa chữ thường (FR-035).
- **Phân trang danh sách:** `trang` (mặc định `0`), `kichThuoc` (mặc định `10`, tối đa `50`), `tuKhoa`, `vaiTro`, `trangThai` (`ACTIVE`, `LOCKED`, `ALL`). Response có `content`, `number`, `size`, `totalPages`, `totalElements`, cùng các tổng số liệu toàn hệ thống.
- Tài khoản mới và tài khoản được đặt lại mật khẩu phải đổi mật khẩu ở lần đăng nhập tiếp theo.

#### `PUT /api/v1/quan-tri/tai-khoan/{id}`
- **Quyền:** `TAI_KHOAN_QUAN_LY`.
- **Mục đích:** Cập nhật họ tên, email và số điện thoại; email phải duy nhất.

#### `PUT /api/v1/quan-tri/tai-khoan/{id}/trang-thai`, `/{id}/vai-tro`, `/{id}/dat-lai-mat-khau`
- **Quyền:** `TAI_KHOAN_QUAN_LY`.
- **Mục đích:** Khóa/mở khóa, gán vai trò và đặt lại mật khẩu. Không cho tự đổi vai trò hoặc khóa Admin cuối cùng.

#### `GET /api/v1/quan-tri/vai-tro`
- **Quyền:** Vai trò `ADMIN` và một trong các quyền `TAI_KHOAN_QUAN_LY`, `VAI_TRO_QUAN_LY`.

#### `GET /api/v1/quan-tri/quyen`, `PUT /api/v1/quan-tri/vai-tro/{id}/quyen`
- **Quyền:** Vai trò `ADMIN` và quyền `PHAN_QUYEN_QUAN_LY`; ma trận quyền của `ADMIN` không thể sửa.

---

### 3.2. Quản lý Sản phẩm, Danh mục & Tồn kho (FR-027 đến FR-030)

#### `POST /api/v1/quan-tri/san-pham` / `PUT /api/v1/quan-tri/san-pham/{id}`
- **Quyền:** `SAN_PHAM_TAO`, `SAN_PHAM_SUA`.
- **Nghiệp vụ:** Quản lý thông tin sản phẩm, không dùng trạng thái thủ công thay thế ngưỡng tồn kho (BR-011).

#### `DELETE /api/v1/quan-tri/san-pham/{id}`
- **Quyền:** `SAN_PHAM_XOA_MEM`.
- **Nghiệp vụ:** Ngừng kinh doanh sản phẩm bằng xóa mềm (`deleted_at = NOW()`), bảo toàn lịch sử đơn cũ (BR-016).

#### `POST /api/v1/quan-tri/ton-kho/dieu-chinh`
- **Quyền:** `TON_KHO_DIEU_CHINH`.
- **Nghiệp vụ:** Điều chỉnh kiểm kê, nhập hàng mới từ nhà cung cấp hoặc xuất hủy hàng hỏng. Bắt buộc ghi sổ cái `bien_dong_ton_kho`, cập nhật `ton_sau = ton_truoc + delta` nguyên tử.

---

### 3.3. Quản lý Đơn hàng & Vòng đời COD (FR-031 đến FR-034, FR-046 đến FR-051)

#### `GET /api/v1/quan-tri/don-hang`
- **Quyền:** `DON_HANG_XEM`.
- **Nghiệp vụ:** Danh sách đơn hàng nội bộ, lọc theo trạng thái. Tự động gắn cờ cảnh báo `canXuLy = true` cho các đơn `CHO_XAC_NHAN` quá 24 giờ (BR-014, FR-031).

#### `GET /api/v1/quan-tri/don-hang/{id}`
- **Quyền:** `DON_HANG_XEM_CHI_TIET`.
- **Nghiệp vụ:** Xem đầy đủ chi tiết đơn hàng, lịch sử chuyển trạng thái, các lần giao hàng và phiếu hoàn.

#### `POST /api/v1/quan-tri/don-hang/{id}/xac-nhan-don`
- **Quyền:** `DON_HANG_XAC_NHAN` (FR-046, BR-003, BR-013).
- **Request Body:**
```json
{
  "ghiChuGoiDien": "Đã gọi xác nhận với khách lúc 09:30, khách đồng ý tổng COD 195.000đ."
}
```
- **Xử lý Transactional Backend:**
  1. Khóa dòng đơn hàng `FOR UPDATE`. Kiểm tra trạng thái hiện tại là `CHO_XAC_NHAN`.
  2. Khóa các biến thể sản phẩm theo thứ tự `id ASC` (`DB-T01`, `DB-T02`).
  3. Kiểm tra điều kiện tồn kho thời điểm xác nhận: Mọi biến thể phải còn tồn $> 10$ VÀ đủ số lượng đặt (`TC-SALE-008`).
  4. Trừ tồn kho và ghi sổ `bien_dong_ton_kho` loại `XUAT_BAN_DON` (`so_luong_thay_doi < 0`).
  5. Chuyển trạng thái đơn sang `DANG_CHUAN_BI`, ghi nhận `confirmed_at = NOW()`.
  6. Ghi nhật ký vào `lich_su_don_hang`.

#### `PUT /api/v1/quan-tri/don-hang/{id}/chinh-sua`
- **Quyền:** `DON_HANG_CHINH_SUA` (FR-047, AUTH-010, DB-T06).
- **Điều kiện:** Đơn phải ở trạng thái `CHO_XAC_NHAN` hoặc `DANG_CHUAN_BI` (chưa bàn giao shipper). Bắt buộc khách hàng đã đồng ý.
- **Nghiệp vụ:** Nếu sửa địa chỉ, Backend tính lại cước phí, cự ly và cập nhật snapshot; nếu sửa số lượng hàng, tính delta và điều chỉnh tồn kho đồng bộ.

#### `POST /api/v1/quan-tri/don-hang/{id}/huy-don`
- **Quyền:** `DON_HANG_HUY` (FR-048, BR-018, DB-T04, DB-T05).
- **Request Body:**
```json
{
  "lyDoHuy": "Khách hàng đổi ý, yêu cầu hủy đơn qua điện thoại"
}
```
- **Xử lý Backend:** Bắt buộc có lý do. Nếu đơn `CHO_XAC_NHAN`: chỉ chuyển `DA_HUY`, không hoàn tồn. Nếu đơn `DANG_CHUAN_BI`: chuyển `DA_HUY` và hoàn tồn kho đúng một lần qua sổ `bien_dong_ton_kho` loại `HOAN_TRA_DON_HUY` trong cùng transaction.

#### `POST /api/v1/quan-tri/don-hang/{id}/ban-giao-van-chuyen`
- **Quyền:** `DON_HANG_CAP_NHAT_TRANG_THAI`.
- **Nghiệp vụ:** Chuyển trạng thái từ `DANG_CHUAN_BI` sang `DANG_GIAO`, ghi nhận bản ghi `lan_giao_hang` lần thứ nhất.

#### `POST /api/v1/quan-tri/don-hang/{id}/giao-thanh-cong`
- **Quyền:** `DON_HANG_XAC_NHAN_GIAO` (FR-034, BR-008, BR-022).
- **Nghiệp vụ:** Chuyển trạng thái từ `DANG_GIAO` sang `GIAO_THANH_CONG`, ghi nhận `delivered_at = NOW()`. Mốc thời gian này mở cửa sổ nhận xét 24 giờ cho khách hàng.

#### `POST /api/v1/quan-tri/don-hang/{id}/giao-that-bai`
- **Quyền:** `DON_HANG_XU_LY_GIAO_THAT_BAI` (FR-049, BR-019).
- **Nghiệp vụ:** Chuyển đơn sang `GIAO_THAT_BAI`. Kích hoạt mốc theo dõi 72 giờ (tính từ `lan_giao_hang.thoi_diem_ket_thuc`).

#### `POST /api/v1/quan-tri/don-hang/{id}/phieu-hoan-hang`
- **Quyền:** `DON_HANG_XU_LY_HOAN` (FR-050, BR-020, D-06, BLOCK-01).
- **Nghiệp vụ:** Tiếp nhận hàng hoàn về kho. Mỗi đơn tối đa 1 phiếu hoàn tổng hợp (`phieu_hoan_hang`). Phân loại `so_luong_dat_chuan` và `so_luong_khong_dat`. **Chỉ phần đạt chuẩn mới được cộng tăng tồn kho bán được** qua sổ `bien_dong_ton_kho` loại `NHAP_HANG_HOAN_DAT_CHUAN`.

#### `POST /api/v1/quan-tri/don-hang/{id}/cap-lai-bill`
- **Quyền:** `BILL_HO_TRO_TRUY_CAP` (FR-051, D-02).
- **Nghiệp vụ:** Thu hồi token xem đơn cũ và cấp token mới cho khách sau khi xác minh danh tính.

---

### 3.4. Cấu hình Vận chuyển & Phân vùng (FR-044, DB-D13, DB-D15)

#### `GET /api/v1/quan-tri/van-chuyen/bang-phi`
- **Quyền:** `PHI_VAN_CHUYEN_XEM` hoặc `PHI_VAN_CHUYEN_CAU_HINH`.
- **Nghiệp vụ:** Xem danh sách các quy tắc cước `KM_STEP` và `FALLBACK_ZONE`.

#### `POST /api/v1/quan-tri/van-chuyen/bang-phi`
- **Quyền:** `PHI_VAN_CHUYEN_CAU_HINH` (Admin duy nhất).
- **Nghiệp vụ:** Cập nhật công thức bước km hoặc biểu phí dự phòng. Áp dụng cơ chế **quản lý phiên bản bất biến (DB-D15)**: đóng hiệu lực bản ghi cũ (`dang_ap_dung = false, hieu_luc_den = NOW()`) và chèn bản ghi mới với ID mới trong cùng transaction.

---

### 3.5. Kiểm duyệt Đánh giá, CSKH, CMS & Báo cáo (FR-037 đến FR-043)

#### `GET /api/v1/quan-tri/lien-he`
- **Quyền:** `LIEN_HE_XEM` (FR-041).
- **Tham số truy vấn:** `trangThai` (`CHO_XU_LY` | `DANG_XU_LY` | `DA_XU_LY`, tùy chọn), `tuKhoa` (tùy chọn), `trang` (mặc định `0`), `kichThuoc` (mặc định `20`, tối đa `50`).
- **Phạm vi truy cập dữ liệu (SEC-006):**
  - Tài khoản vai trò `ADMIN` được xem toàn bộ danh sách liên hệ.
  - Nhân viên có quyền `LIEN_HE_XEM` chỉ xem được các liên hệ chưa phân công (`assignedTo IS NULL`) hoặc được phân công cho chính mình (`assignedTo = currentUserId`).

#### `GET /api/v1/quan-tri/lien-he/{id}`
- **Quyền:** `LIEN_HE_XEM` (FR-041).
- **Nghiệp vụ & Bảo mật:** Trả chi tiết một yêu cầu liên hệ; từ chối `HTTP 403` (`KHONG_CO_QUYEN`) nếu nhân viên không phải `ADMIN` cố truy xuất liên hệ đang do nhân viên khác phụ trách.

#### `PUT /api/v1/quan-tri/lien-he/{id}`
- **Quyền:** `LIEN_HE_XU_LY` (FR-041).
- **Request Body:**
```json
{
  "trangThai": "DANG_XU_LY",
  "ghiChuXuLy": "Đã liên hệ tư vấn cước vận chuyển cho khách.",
  "assignedTo": 2
}
```
- **Nghiệp vụ & Bảo mật:**
  - Nhân viên chỉ được xử lý liên hệ chưa gán (hệ thống tự gán cho người thực hiện khi chuyển sang `DANG_XU_LY` / `DA_XU_LY`) hoặc liên hệ đã gán cho chính mình. Chỉ `ADMIN` mới được phân công (`assignedTo`) cho nhân viên khác hoặc mở lại liên hệ `DA_XU_LY`.
  - Khi chuyển sang `DA_XU_LY`, Backend tự động ghi nhận `resolvedAt = NOW()`.
  - Ghi nhật ký hoạt động `XU_LY_LIEN_HE` (không lưu PII khách hàng vào `metadata`).

#### `GET /api/v1/quan-tri/noi-dung/bai-viet`
- **Quyền:** `BAI_VIET_QUAN_LY` (FR-037).
- **Tham số truy vấn:** `trangThai` (`BAN_NHAP` | `XUAT_BAN` | `AN`, tùy chọn), `trang` (mặc định `0`), `kichThuoc` (mặc định `25`).

#### `POST /api/v1/quan-tri/noi-dung/bai-viet` & `PUT /api/v1/quan-tri/noi-dung/bai-viet/{id}`
- **Quyền:** `BAI_VIET_QUAN_LY` (FR-037).
- **Nghiệp vụ:** Tạo mới hoặc cập nhật bài viết. Kiểm tra an toàn nội dung (chặn HTML/script nguy hiểm, kiểm tra `anhDaiDienKey` theo quy chuẩn `/` hoặc `https://`), kiểm tra duy nhất `slug`, tự gán `publishedAt` khi chuyển sang `XUAT_BAN` và ghi nhật ký hoạt động.

#### `PATCH /api/v1/quan-tri/noi-dung/bai-viet/{id}/trang-thai`
- **Quyền:** `BAI_VIET_QUAN_LY` (FR-037).
- **Request Body:** `{ "trangThai": "BAN_NHAP" | "XUAT_BAN" | "AN" }`.
- **Nghiệp vụ:** Xuất bản, ẩn hoặc đưa bài viết về bản nháp; ghi nhật ký `XUAT_BAN_BAI_VIET` / `AN_BAI_VIET` / `CHUYEN_NHAP_BAI_VIET`.

#### `GET /api/v1/quan-tri/noi-dung/banner`
- **Quyền:** `BANNER_QUAN_LY` (FR-038).
- **Nghiệp vụ:** Lấy danh sách toàn bộ banner (kể cả đã ẩn) sắp xếp theo `thuTu ASC`.

#### `POST /api/v1/quan-tri/noi-dung/banner` & `PUT /api/v1/quan-tri/noi-dung/banner/{id}`
- **Quyền:** `BANNER_QUAN_LY` (FR-038).
- **Nghiệp vụ:** Tạo hoặc cập nhật banner (`ten`, `imageKey`, `altText`, `linkUrl`, `thuTu`, `dangHoatDong`, tùy chọn `hienTu`, `hienDen`). Kiểm tra an toàn đường dẫn/chuỗi, ràng buộc `hienDen > hienTu`, ghi nhật ký hoạt động.

#### `PATCH /api/v1/quan-tri/noi-dung/banner/{id}/trang-thai`
- **Quyền:** `BANNER_QUAN_LY` (FR-038).
- **Request Body:** `{ "dangHoatDong": true | false }`.

#### `GET /api/v1/quan-tri/noi-dung/trang-chu` & `PUT /api/v1/quan-tri/noi-dung/trang-chu`
- **Quyền:** `TRANG_CHU_QUAN_LY` (FR-039, chỉ Admin).
- **Nghiệp vụ:** Xem và cập nhật cấu hình nội dung banner chính trang chủ (`tieuDe`, `tieuDePhu`, `moTa`), kiểm tra an toàn văn bản, tăng `version` và ghi nhật ký `CAP_NHAT_TRANG_CHU`.

#### `PUT /api/v1/quan-tri/nhan-xet/{id}/kiem-duyet`
- **Quyền:** `DANH_GIA_KIEM_DUYET` (Admin).
- **Request Body:** `{ "trangThai": "DA_DUYET" | "TU_CHOI", "lyDoTuChoi": "..." }`.

#### `GET /api/v1/quan-tri/bao-cao/doanh-thu-va-don-hang`
- **Quyền:** `BAO_CAO_XEM` (Admin).

#### `GET /api/v1/quan-tri/nhat-ky-hoat-dong`
- **Quyền:** `NHAT_KY_XEM` (Admin).

---

## 4. TỔNG HỢP ÁNH XẠ 51 YÊU CẦU CHỨC NĂNG (FR) VÀO API

| Mã FR | Tên chức năng | Phân vùng | Phương thức & Đường dẫn API | Mã quyền RBAC |
|---|---|---|---|---|
| `FR-001` | Xem danh sách sản phẩm | Công khai | `GET /api/v1/cong-khai/san-pham` | Công khai (`C`) |
| `FR-002` | Xem chi tiết sản phẩm | Công khai | `GET /api/v1/cong-khai/san-pham/{slug}` | Công khai (`C`) |
| `FR-003` | Tìm kiếm sản phẩm | Công khai | `GET /api/v1/cong-khai/san-pham?tuKhoa=...` | Công khai (`C`) |
| `FR-004` | Lọc và sắp xếp sản phẩm | Công khai | `GET /api/v1/cong-khai/san-pham?danhMucId=...` | Công khai (`C`) |
| `FR-005` | Phân trang danh sách | Công khai | `GET /api/v1/cong-khai/san-pham?trang=0&kichThuoc=12` | Công khai (`C`) |
| `FR-006` | Chọn biến thể sản phẩm | Công khai | Nằm trong `GET /api/v1/cong-khai/san-pham/{slug}` | Công khai (`C`) |
| `FR-007` | Kiểm tra khả năng mua | Công khai | Nằm trong `trangThaiTonKho` và `choPhepDat` | Công khai (`C`) |
| `FR-008` | Thêm biến thể vào giỏ | Client | Quản lý tại Pinia Store `gioHang.js` | Công khai (`C`) |
| `FR-009` | Điều chỉnh số lượng giỏ | Client | Quản lý tại Pinia Store `gioHang.js` | Công khai (`C`) |
| `FR-010` | Xóa sản phẩm khỏi giỏ | Client | Quản lý tại Pinia Store `gioHang.js` | Công khai (`C`) |
| `FR-011` | Xem tổng tiền tạm tính | Client | Computed property trong Pinia Store | Công khai (`C`) |
| `FR-012` | Nhập thông tin giao hàng | Công khai | Dữ liệu nộp tại endpoint tính cước & đặt hàng | Công khai (`C`) |
| `FR-013` | Đặt hàng COD hoặc VietQR | Công khai | `POST /api/v1/cong-khai/don-hang` | Công khai (`C`) |
| `FR-014` | Kết quả đặt hàng & lưu Bill | Công khai | Payload phản hồi của `dat-cod` | Công khai (`C`) |
| `FR-015` | Tạo Bill ảnh & QR | Công khai | Payload `dat-cod` trả `tokenXemDon` & QR URL | Công khai (`C`) |
| `FR-016` | Kiểm tra quyền truy cập Bill | Công khai | Backend xác minh SHA-256 hash của token | Quyền xem (`V`) |
| `FR-017` | Xem chi tiết đúng đơn | Công khai | `GET /api/v1/cong-khai/don-hang/tra-cuu?token=...` | Quyền xem (`V`) |
| `FR-018` | Gửi liên hệ | Công khai | `POST /api/v1/cong-khai/lien-he` | Công khai (`C`) |
| `FR-019` | Xem kết quả gửi liên hệ | Công khai | Phản hồi của `POST /api/v1/cong-khai/lien-he` | Công khai (`C`) |
| `FR-020` | Kiểm tra quyền nhận xét | Công khai | `GET /api/v1/cong-khai/don-hang/tra-cuu` (`choPhepNhanXet`) | Quyền xem (`V`) |
| `FR-021` | Gửi nhận xét sản phẩm | Công khai | `POST /api/v1/cong-khai/don-hang/nhan-xet` | Quyền xem (`V`) + SĐT |
| `FR-022` | Xem nhận xét đã duyệt | Công khai | `GET /api/v1/cong-khai/nhan-xet/san-pham/{sanPhamId}` | Công khai (`C`) |
| `FR-023` | Đăng nhập quản trị | Quản trị | `POST /api/v1/quan-tri/auth/dang-nhap` | Công khai xác thực |
| `FR-024` | Đăng xuất | Quản trị | `POST /api/v1/quan-tri/auth/dang-xuat` | Xác thực (`P/A`) |
| `FR-025` | Quản lý thông tin cá nhân | Quản trị | `GET/PUT /api/v1/quan-tri/nguoi-dung/ho-so` | Xác thực (`P/A`) |
| `FR-026` | Đổi mật khẩu | Quản trị | `POST /api/v1/quan-tri/auth/doi-mat-khau` | Xác thực (`P/A`) |
| `FR-027` | Quản lý danh mục | Quản trị | `POST/PUT /api/v1/quan-tri/danh-muc` | `DANH_MUC_TAO`, `DANH_MUC_SUA` |
| `FR-028` | Quản lý sản phẩm | Quản trị | `POST/PUT/DELETE /api/v1/quan-tri/san-pham` | `SAN_PHAM_TAO`, `SAN_PHAM_SUA`, `SAN_PHAM_XOA_MEM` |
| `FR-029` | Quản lý biến thể | Quản trị | `POST/PUT /api/v1/quan-tri/bien-the` | `BIEN_THE_QUAN_LY` |
| `FR-030` | Quản lý tồn kho | Quản trị | `GET/POST /api/v1/quan-tri/ton-kho/...` | `TON_KHO_XEM`, `TON_KHO_DIEU_CHINH` |
| `FR-031` | Xem danh sách đơn hàng | Quản trị | `GET /api/v1/quan-tri/don-hang` | `DON_HANG_XEM` |
| `FR-032` | Xem chi tiết đơn nội bộ | Quản trị | `GET /api/v1/quan-tri/don-hang/{id}` | `DON_HANG_XEM_CHI_TIET` |
| `FR-033` | Cập nhật trạng thái đơn | Quản trị | Các endpoint trạng thái chuyên biệt | `DON_HANG_CAP_NHAT_TRANG_THAI` |
| `FR-034` | Ghi nhận giao thành công | Quản trị | `POST /api/v1/quan-tri/don-hang/{id}/giao-thanh-cong` | `DON_HANG_XAC_NHAN_GIAO` |
| `FR-035` | Quản lý tài khoản nội bộ | Quản trị | `GET/POST/PUT /api/v1/quan-tri/tai-khoan` | `TAI_KHOAN_QUAN_LY` (Admin) |
| `FR-036` | Quản lý vai trò & quyền | Quản trị | `GET/PUT /api/v1/quan-tri/vai-tro` | `VAI_TRO_QUAN_LY`, `PHAN_QUYEN_QUAN_LY` |
| `FR-037` | Quản lý bài viết | Quản trị / Công khai | `GET/POST/PUT/PATCH /api/v1/quan-tri/noi-dung/bai-viet/**`, `GET /api/v1/cong-khai/noi-dung/bai-viet/**` | `BAI_VIET_QUAN_LY` / `C` |
| `FR-038` | Quản lý banner | Quản trị / Công khai | `GET/POST/PUT/PATCH /api/v1/quan-tri/noi-dung/banner/**`, `GET /api/v1/cong-khai/noi-dung/banner` | `BANNER_QUAN_LY` / `C` |
| `FR-039` | Quản lý nội dung trang chủ | Quản trị / Công khai | `GET/PUT /api/v1/quan-tri/noi-dung/trang-chu`, `GET /api/v1/cong-khai/trang-chu` | `TRANG_CHU_QUAN_LY` (Admin) / `C` |
| `FR-040` | Kiểm duyệt nhận xét | Quản trị | `PUT /api/v1/quan-tri/nhan-xet/{id}/kiem-duyet` | `DANH_GIA_KIEM_DUYET` (Admin) |
| `FR-041` | Quản lý liên hệ | Quản trị | `GET/PUT /api/v1/quan-tri/lien-he/**` | `LIEN_HE_XEM`, `LIEN_HE_XU_LY` |
| `FR-042` | Xem báo cáo quản trị | Quản trị | `GET /api/v1/quan-tri/bao-cao/...` | `BAO_CAO_XEM` (Admin) |
| `FR-043` | Xem nhật ký hoạt động | Quản trị | `GET /api/v1/quan-tri/nhat-ky-hoat-dong` | `NHAT_KY_XEM` (Admin) |
| `FR-044` | Cấu hình bảng phí ship | Quản trị | `POST /api/v1/quan-tri/van-chuyen/bang-phi` | `PHI_VAN_CHUYEN_CAU_HINH` (Admin) |
| `FR-045` | Tính phí giao hàng & ETA | Công khai | `POST /api/v1/cong-khai/van-chuyen/bao-gia-tam-tinh` | Công khai (`C`) |
| `FR-046` | Gọi điện xác nhận đơn | Quản trị | `POST /api/v1/quan-tri/don-hang/{id}/xac-nhan-don` | `DON_HANG_XAC_NHAN` |
| `FR-047` | Chỉnh sửa đơn trước bàn giao | Quản trị | `PUT /api/v1/quan-tri/don-hang/{id}/chinh-sua` | `DON_HANG_CHINH_SUA` |
| `FR-048` | Hủy đơn và xử lý hoàn tồn | Quản trị | `POST /api/v1/quan-tri/don-hang/{id}/huy-don` | `DON_HANG_HUY` |
| `FR-049` | Xử lý giao thất bại | Quản trị | `POST /api/v1/quan-tri/don-hang/{id}/giao-that-bai` | `DON_HANG_XU_LY_GIAO_THAT_BAI` |
| `FR-050` | Tiếp nhận kiểm tra hoàn | Quản trị | `POST /api/v1/quan-tri/don-hang/{id}/phieu-hoan-hang` | `DON_HANG_XU_LY_HOAN` |
| `FR-051` | Cấp lại / thu hồi quyền Bill | Quản trị | `POST /api/v1/quan-tri/don-hang/{id}/cap-lai-bill` | `BILL_HO_TRO_TRUY_CAP` |


---

## Bổ sung Mốc 2 & Mốc 3 — Vận chuyển đa hãng & Hợp đồng bàn giao cho `#40` / `#42` / `#44` (Issue #43)

### 1. Báo giá vận chuyển đa hãng (`POST /api/v1/cong-khai/van-chuyen/bao-gia`)
- **Request (`BaoGiaVanChuyenRequest`):** Hỗ trợ đầy đủ danh sách dòng hàng (`danhSachDongHang`), phương thức thanh toán (`COD` hoặc `ONLINE`) và hãng/gói dịch vụ ưu tiên (`maHangVanChuyen`, `maDichVuVanChuyen`), đồng thời giữ tương thích ngược nếu chỉ gửi `tinhThanhId`, `phuongXaId`, `diaChiChiTiet`.

```json
{
  "tinhThanhId": 1,
  "phuongXaId": 15,
  "diaChiChiTiet": "12 Lê Đại Hành",
  "maHangVanChuyen": "GHN",
  "maDichVuVanChuyen": "2",
  "phuongThucThanhToan": "COD",
  "danhSachDongHang": [
    { "bienTheId": 101, "soLuong": 1 },
    { "bienTheId": 102, "soLuong": 1 }
  ]
}
```

- **Response thành công — Phương án `COD` (HTTP `200 OK`, `BaoGiaVanChuyenResponse`):**
```json
{
  "thanhCong": true,
  "maLoi": null,
  "thongDiep": "Thành công",
  "duLieu": {
    "phiVanChuyen": 32000,
    "phuongThucTinhPhi": "HANG_VAN_CHUYEN",
    "khoangCachKm": null,
    "nguonKhoangCach": "API_HANG",
    "soNgayMin": 1,
    "soNgayMax": 2,
    "quoteToken": "eyJ0aW5oVGhhbmhJZCI6MSwicGh1b25nWGFJZCI6MTV9.hmac_sha256_signature",
    "thongBaoGeoapify": "Cước tính trực tiếp từ API Giao Hàng Nhanh (Sandbox)",
    "maHangVanChuyen": "GHN",
    "tenHangVanChuyen": "Giao Hàng Nhanh (GHN)",
    "maDichVuVanChuyen": "2",
    "tenDichVuVanChuyen": "Hàng nhẹ (Chuẩn GHN)",
    "khoiLuongGram": 1000,
    "thoiGianGiaoDuKien": "2026-12-06T10:00:00+07:00",
    "danhSachLuaChon": [
      {
        "maHangVanChuyen": "NOI_BO",
        "tenHangVanChuyen": "Giao hàng nội bộ NutriDaLat",
        "maDichVuVanChuyen": "TIEU_CHUAN",
        "tenDichVuVanChuyen": "Giao hàng tiêu chuẩn NutriDaLat",
        "phiVanChuyen": 25000,
        "phuongThucTinhPhi": "FALLBACK_ZONE",
        "khoangCachKm": null,
        "nguonKhoangCach": "FALLBACK",
        "soNgayMin": 1,
        "soNgayMax": 2,
        "thoiGianGiaoDuKien": "2026-12-06T09:00:00+07:00",
        "quoteToken": "eyJtYUhhbmdWYW5DaHV5ZW4iOiJOT0lfQk8ifQ.hmac_sha256_signature",
        "moTaDichVu": "Áp dụng biểu phí phân vùng dự phòng"
      },
      {
        "maHangVanChuyen": "GHN",
        "tenHangVanChuyen": "Giao Hàng Nhanh (GHN)",
        "maDichVuVanChuyen": "2",
        "tenDichVuVanChuyen": "Hàng nhẹ (Chuẩn GHN)",
        "phiVanChuyen": 32000,
        "phuongThucTinhPhi": "HANG_VAN_CHUYEN",
        "khoangCachKm": null,
        "nguonKhoangCach": "API_HANG",
        "soNgayMin": 1,
        "soNgayMax": 2,
        "thoiGianGiaoDuKien": "2026-12-06T10:00:00+07:00",
        "quoteToken": "eyJtYUhhbmdWYW5DaHV5ZW4iOiJHSE4ifQ.hmac_sha256_signature",
        "moTaDichVu": "Cước tính trực tiếp từ API Giao Hàng Nhanh (Sandbox)"
      }
    ],
    "hangKhongKhaDung": [
      {
        "maHang": "GHTK",
        "tenHang": "Giao Hàng Tiết Kiệm (GHTK)",
        "maLyDo": "CHUA_CAU_HINH_KHOA",
        "lyDo": "Hãng GHTK chưa được bật trong cấu hình môi trường máy chủ (NUTRIDALAT_GHTK_ENABLED=false)."
      }
    ]
  },
  "thoiGian": "2026-12-04T12:00:00Z"
}
```

- **Quy tắc đổi giỏ hàng hoặc đổi phương thức thanh toán (`COD` <-> `ONLINE`):**
  - Khi thay đổi `danhSachDongHang` (SKU hoặc số lượng), `QuyDoiKienHangService` tính lại `khoiLuongGram`, kích thước và `giaTriKhaiGia` → `phiVanChuyen` và `quoteToken` thay đổi tương ứng (ví dụ kiện nặng hơn 1.000g phí GHN tăng từ `32000` lên `42000`).
  - Khi đổi `phuongThucThanhToan` từ `"COD"` sang `"ONLINE"`:
    - `GhnCongVanChuyen` truyền `cod_value = 0` thay vì `giaTriKhaiGia`, nên phí và `quoteToken` thay đổi (ví dụ `32000` → `29000`).
    - Các hãng cấu hình `hoTroCod = false` sẽ bị loại khỏi `danhSachLuaChon` ở chế độ `COD` (xuất hiện trong `hangKhongKhaDung` với `maLyDo = "KHONG_HO_TRO_COD"`), nhưng khả dụng khi chọn `ONLINE`.
- **Mã lý do hãng không khả dụng (`hangKhongKhaDung[].maLyDo`):**
  - `DA_TAT_TRONG_QUAN_TRI`: Hãng đang tắt trong bảng `cau_hinh_hang_van_chuyen` (`dang_bat = false`).
  - `KHONG_HO_TRO_COD`: Hãng không bật thu hộ COD (`ho_tro_cod = false`) khi đơn chọn `COD`.
  - `CHUA_CAU_HINH_KHOA`: Biến môi trường kết nối của hãng chưa bật hoặc thiếu token/shopId/partnerCode.
  - `KHONG_CO_DIA_GIOI_ANH_XA`: Chưa ánh xạ được phường/xã sang mã địa bàn của đối tác.
  - `NGOAI_TUYEN_HO_TRO`: Tuyến giao ngoài phạm vi hỗ trợ của hãng hoặc thiếu biểu phí dự phòng.
  - `TIMEOUT_HANG` / `LOI_KET_NOI_HANG`: Quá thời gian chờ hoặc lỗi kết nối API đối tác.

### 2. Đặt hàng với `quoteToken` hết hạn (`POST /api/v1/cong-khai/don-hang`)
- Nếu `quoteToken` quá TTL 15 phút: trả về HTTP **`400 Bad Request`** để Frontend tự động gọi lại API báo giá:
```json
{
  "thanhCong": false,
  "maLoi": "QUOTE_TOKEN_HET_HAN",
  "thongDiep": "Báo giá cước vận chuyển đã hết hạn (quá 15 phút). Vui lòng báo giá lại trước khi đặt đơn.",
  "duLieu": {
    "yeuCauBaoGiaLai": true
  },
  "thoiGian": "2026-12-04T12:16:00Z"
}
```
- Lưu ý tương thích checkout hiện có: `POST /api/v1/cong-khai/don-hang` giữ nguyên kiểm tra `COD` (`phuongThucThanhToan` khác `COD` trả HTTP `400`).

### 3. Tương thích ngược đơn cũ (`NOI_BO` / `VIETQR`) chưa có mã vận đơn & ETA
- Khi đọc đơn từ `GET /api/v1/quan-tri/don-hang/{id}` (`DonHangQuanTriDto`) hoặc `GET /api/v1/cong-khai/don-hang/tra-cuu?token=...` (`TraCuuBillResponse`), các trường `maVanDonDoiTac`, `trangThaiVanDonDoiTac`, `thoiGianGiaoDuKien` cho phép `null` (bị lược bỏ hoặc `null` trong JSON nhờ `@JsonInclude` / DTO nullable) mà không gây lỗi:
```json
{
  "thanhCong": true,
  "maLoi": null,
  "thongDiep": "Thành công",
  "duLieu": {
    "maDonHang": "NDL-OLD-123456",
    "hoTenNguoiNhan": "Trần Thị B",
    "soDienThoaiMasked": "091***5678",
    "diaChiDayDu": "45 Phan Đình Phùng, Phường Xuân Hương - Đà Lạt, Lâm Đồng",
    "trangThai": "CHO_XAC_NHAN",
    "tienHang": 200000,
    "tienGiamGia": 0,
    "phiVanChuyen": 0,
    "tongCod": 0,
    "phuongThucThanhToan": "VIETQR",
    "trangThaiThanhToan": "CHUA_THANH_TOAN",
    "soNgayGiaoMin": 1,
    "soNgayGiaoMax": 2,
    "maHangVanChuyen": "NOI_BO"
  },
  "thoiGian": "2026-12-04T12:00:00Z"
}
```

### 4. Quản trị cấu hình hãng vận chuyển, Đổi hãng theo đơn & Webhook bảo mật
| Nhóm | Chức năng | Method & Endpoint | Quyền / Xác thực |
|---|---|---|---|
| Quản trị | Danh sách cấu hình hãng vận chuyển | `GET /api/v1/quan-tri/van-chuyen/hang` | `DON_HANG_XEM` / `DON_HANG_CAP_NHAT_TRANG_THAI` |
| Quản trị | Bật/tắt hãng, chọn dịch vụ mặc định | `PUT /api/v1/quan-tri/van-chuyen/hang/{maHang}` | `DON_HANG_CAP_NHAT_TRANG_THAI` |
| Quản trị | Xem bảng ánh xạ địa giới vận chuyển | `GET /api/v1/quan-tri/van-chuyen/anh-xa-dia-gioi` | `DON_HANG_XEM` / `DON_HANG_CAP_NHAT_TRANG_THAI` |
| Quản trị | Đổi hãng/dịch vụ trên đơn trước bàn giao | `PUT /api/v1/quan-tri/don-hang/{id}/doi-hang-van-chuyen` | `DON_HANG_CAP_NHAT_TRANG_THAI` |
| Quản trị | Bàn giao vận chuyển (tùy chọn chỉ định hãng/dịch vụ) | `PUT /api/v1/quan-tri/don-hang/{id}/ban-giao` | `DON_HANG_CAP_NHAT_TRANG_THAI` |
| Quản trị | Đồng bộ trạng thái vận đơn từ hãng (chống lùi trạng thái) | `POST /api/v1/quan-tri/don-hang/{id}/dong-bo-van-don` | `DON_HANG_CAP_NHAT_TRANG_THAI` |
| Webhook | Nhận cập nhật trạng thái từ hãng (idempotent, chống lùi) | `POST /api/v1/cong-khai/van-chuyen/webhook/{maHang}` | Header `X-Webhook-Secret` / `X-Webhook-Token` / `Token` / `Authorization: Bearer` hoặc HMAC `X-Webhook-Signature` / `X-Hub-Signature-256` |

- **Phản hồi mẫu Webhook hợp lệ (`200 OK`):**
```json
{
  "thanhCong": true,
  "maLoi": null,
  "thongDiep": "Đã tiếp nhận webhook vận chuyển",
  "duLieu": {
    "daXuLyMoi": true,
    "daCapNhatTrangThai": true,
    "ketQuaXuLy": "DA_CAP_NHAT",
    "trangThaiHienTai": "delivered",
    "maVanDonDoiTac": "GHN-MOCK-999"
  },
  "thoiGian": "2026-12-04T12:05:00Z"
}
```
- Khi thiếu hoặc sai token/chữ ký webhook: trả **`401 Unauthorized`** (`THIEU_XAC_THUC_WEBHOOK` hoặc `XAC_THUC_WEBHOOK_KHONG_HOP_LE`). Khi hãng chưa cấu hình secret ENV: trả **`403 Forbidden`** (`WEBHOOK_CHUA_CAU_HINH_SECRET`). Khi gửi trùng `maSuKien`: trả `200 OK` với `daXuLyMoi: false`, `ketQuaXuLy: "TRUNG_LAP"`. Khi sự kiện trễ kéo lùi trạng thái: trả `200 OK` với `daCapNhatTrangThai: false`, `ketQuaXuLy: "BO_QUA_LUI_TRANG_THAI"`.
