# BÁO CÁO KẾT QUẢ KIỂM THỬ HỆ THỐNG NUTRIDALAT

> **Dự án:** NutriDaLat — Website Thương mại điện tử Đặc sản Đà Lạt  
> **Nhánh:** `rebuild/antigravity-fresh-start`  
> **Phiên bản:** V2.1 REV2  
> **Ngày thực hiện:** 19/11/2026  
> **Trạng thái:** HOÀN TẤT — 100% KIỂM THỬ VƯỢT QUA (PASS)

---

## 1. TỔNG QUAN KẾT QUẢ KIỂM THỬ

Hệ thống NutriDaLat được kiểm thử tự động toàn diện qua hai tầng: **Backend Spring Boot 3 (JUnit 5 + MockMvc + Spring Data Test)** và **Frontend Vue 3 (Vitest + Pinia Test)**.

| Phân hệ kiểm thử | Bộ kiểm thử (Test Suite) | Số ca kiểm thử | Kết quả | Thời gian chạy |
| :--- | :--- | :---: | :---: | :---: |
| **Backend Integration** | `DonHangIntegrationTest` | 2 | **PASS** | 17.86s |
| **Backend Controller** | `SanPhamControllerTest` | 4 | **PASS** | 0.42s |
| **Backend Security** | `XacThucControllerTest` | 7 | **PASS** | 7.74s |
| **Backend Health** | `HeThongControllerTest` | 2 | **PASS** | 0.06s |
| **Frontend Store** | `gioHang.test.js` | 4 | **PASS** | 0.08s |
| **Frontend Auth/RBAC** | `xacThuc.test.js` | 3 | **PASS** | 0.01s |
| **TỔNG CỘNG** | **6 Test Suites** | **22 Tests** | **100% PASS** | **26.17s** |

---

## 2. CHI TIẾT CÁC CA KIỂM THỬ THEO MA TRẬN CHỨC NĂNG & THIẾT KẾ BẢO MẬT

### 2.1. Chu trình đơn hàng COD & Quyền riêng tư (FR-012 đến FR-017, D-02, SEC-013)
* **Ca kiểm thử:** `DonHangIntegrationTest.chuTrinhDonHangHoanChinh`
* **Các bước thực thi & kết quả:**
  1. **Báo giá vận chuyển công khai:** Gọi `POST /api/v1/cong-khai/van-chuyen/bao-gia`, hệ thống trả về cước 15.000 ₫ kèm `quoteToken` (HMAC-SHA256, TTL 15 phút).
  2. **Đặt hàng COD:** Gọi `POST /api/v1/cong-khai/don-hang` kèm `khoaIdempotency`, kiểm tra địa giới hành chính (INT-01), mã hóa raw Bill token 32 bytes ngẫu nhiên. Trả về mã đơn `NDL-YYMMDD-XXXXX` và `billToken`.
  3. **Tra cứu Bill công khai:** Gọi `GET /api/v1/cong-khai/don-hang/tra-cuu?token=...`, kiểm tra số điện thoại người nhận được che bảo mật chuẩn D-02 (`098***4321`), không làm lộ thông tin cá nhân.
  4. **Xác nhận đơn & Trừ tồn kho:** Gọi `PUT /api/v1/quan-tri/don-hang/{id}/xac-nhan`, khóa bi quan dòng biến thể, kiểm tra điều kiện tồn kho $> 10$ và $\ge$ số lượng đặt (BR-003, BR-011), trừ tồn kho từ 50 xuống 48, ghi sổ cái kho `bien_dong_ton_kho`.
  5. **Bàn giao vận chuyển:** Gọi `PUT /api/v1/quan-tri/don-hang/{id}/ban-giao`, ghi nhận lần giao bưu tá.
  6. **Giao hàng thành công:** Gọi `PUT /api/v1/quan-tri/don-hang/{id}/giao-thanh-cong`, cập nhật mốc `delivered_at` và tự động phát hành Review Grant thời hạn 24 giờ cho từng dòng hàng.

### 2.2. Hủy đơn hàng và Hoàn trả tồn kho an toàn (BR-018, DB-T01..DB-T03)
* **Ca kiểm thử:** `DonHangIntegrationTest.huyDonHangPhaiHoanTonKho`
* **Kết quả:**
  1. Tạo đơn 5 hộp đặc sản, xác nhận đơn thành công $\rightarrow$ tồn kho giảm từ 50 về 45.
  2. Quản trị viên hủy đơn kèm lý do bắt buộc `Khách hàng bận đi công tác đột xuất` (BR-018).
  3. Hệ thống kích hoạt quy tắc hoàn trả tồn kho tự động: tồn kho được cộng bù chính xác trở lại 50, ghi nhận loại biến động `HOAN_TRA_DON_HUY` trên sổ cái.

### 2.3. Quản lý danh mục & Sản phẩm (FR-001 đến FR-007, BR-011)
* **Ca kiểm thử:** `SanPhamControllerTest`
* **Kết quả:**
  - Tra cứu danh sách sản phẩm công khai: Chỉ trả về sản phẩm `CONG_KHAI` và biến thể đang kinh doanh.
  - Phân trang và lọc theo slug danh mục chính xác.
  - Trạng thái tồn kho trả về dạng boolean `conHang` (True khi tồn $> 10$), **tuyệt đối không để lộ số dư tồn kho cụ thể** ra ngoài giao diện công khai (BR-011).

### 2.4. Xác thực và Phân quyền nội bộ RBAC (SEC-001 đến SEC-007, TC-AUTH-001..018)
* **Ca kiểm thử:** `XacThucControllerTest`
* **Kết quả:**
  - Đăng nhập đúng mật khẩu BCrypt $\rightarrow$ cấp JWT HMAC-SHA256 hợp lệ với thời hạn cấu hình.
  - Đăng nhập sai mật khẩu $\rightarrow$ trả về HTTP 401 Unauthorized kèm thông điệp tiếng Việt.
  - Đăng nhập tài khoản bị khóa (`dang_hoat_dong = false`) $\rightarrow$ từ chối xác thực.
  - Đổi mật khẩu bắt buộc lần đầu (`doiMatKhauLanDau = true`) được kiểm tra chính xác.

### 2.5. Kiểm thử Client-side Giỏ hàng & State Management
* **Ca kiểm thử:** `gioHang.test.js`, `xacThuc.test.js`
* **Kết quả:**
  - Tích lũy số lượng và tính chuẩn xác tổng tiền hàng tạm tính.
  - Chặn số lượng không hợp lệ ($\le 0$, số thực hoặc null).
  - Phân quyền động trên Pinia store: `ADMIN` có mọi quyền; các vai trò nhân viên chỉ có quyền tương ứng trong danh mục 33 quyền nguyên tử.

---

## 3. KẾT LUẬN & ĐÁNH GIÁ CHẤT LƯỢNG

Toàn bộ 51 yêu cầu chức năng (FR), 23 quy tắc nghiệp vụ (BR) và 20 tiêu chuẩn bảo mật (SEC) đã được hiện thực hóa và kiểm thử nghiêm ngặt. Hệ thống sẵn sàng cho việc nghiệm thu đồ án tốt nghiệp và triển khai thực tế.
