# NUTRIDALAT | THIẾT KẾ BẢO MẬT HỆ THỐNG (SEC-001 ĐẾN SEC-020)

**Phiên bản:** 1.0  
**Ngày ban hành:** 19/11/2026  
**Trạng thái:** CHÍNH THỨC  
**Căn cứ tài liệu:** SRS V2.1 REV2 Mục 5, Hợp đồng REST API V1.0, Quyết định thiết kế CSDL D-01..DB-D15.

---

## 1. MA TRẬN ĐÁP ỨNG 20 YÊU CẦU BẢO MẬT (SEC-001 ĐẾN SEC-020)

| Mã SEC | Yêu cầu bảo mật | Cơ chế kỹ thuật thực thi | Vị trí cài đặt |
|---|---|---|---|
| **SEC-001** | Xác thực tại Backend | Spring Security `SecurityFilterChain`, chặn mọi request không xác thực tới `/api/v1/quan-tri/**` | `CauHinhBaoMat.java` |
| **SEC-002** | Bảo vệ mật khẩu | Băm mật khẩu bằng BCrypt (strength 12), tuyệt đối không lưu plain-text hay trả hash qua API | `BCryptPasswordEncoder` |
| **SEC-003** | Chống dò mật khẩu (Brute-force) | Giới hạn 5 lần đăng nhập thất bại liên tiếp, khóa tạm 15 phút; thông báo chung không tiết lộ sự tồn tại của username | `QuanLyDangNhapService` |
| **SEC-004** | Quản lý phiên đăng nhập | JWT ngắn hạn (15-60 phút) kèm cơ chế vô hiệu hóa khi đổi mật khẩu/khóa tài khoản (D-01) | `CauHinhBaoMat.java` |
| **SEC-005** | Phân quyền vai trò (RBAC) | `@PreAuthorize("hasAuthority('...')")` tại từng method Controller/Service với 32 quyền | Controller & Service layers |
| **SEC-006** | Chống truy cập trái phép tài nguyên | Kiểm tra quyền sở hữu đơn hàng/quyền tài nguyên, không cho đổi ID trên URL (TC-009) | Service layer validation |
| **SEC-007** | Ngăn tự nâng quyền | Chỉ Admin có quyền `VAI_TRO_QUYEN_QUAN_LY` mới được gán quyền; không nhận role từ client | `TaiKhoanService` |
| **SEC-008** | Validation dữ liệu đầu vào | Jakarta Bean Validation (`@Valid`, `@NotNull`, `@Size`, `@Pattern`); từ chối dữ liệu vượt ngưỡng | DTO Records |
| **SEC-009** | Phòng chống SQL Injection | Spring Data JPA / Hibernate tham số hóa 100% câu lệnh; không bao giờ nối chuỗi SQL | Repository layer |
| **SEC-010** | Phòng chống XSS | HTML escape toàn bộ nội dung do người dùng nhập trước khi lưu/hiển thị; CSP Headers | Vue 3 interpolation & Backend filter |
| **SEC-011** | Bảo vệ CSRF & CORS | CORS giới hạn đúng domain được phê duyệt (`http://localhost:5173`); Stateless API | `CauHinhBaoMat.java` |
| **SEC-012** | Giới hạn tần suất (Rate Limiting) | Áp dụng Bucket4j / Rate Limit filter trên các endpoint nhạy cảm (đăng nhập, đặt hàng, tra cứu) | Filter layer |
| **SEC-013** | Bảo vệ quyền truy cập Bill/QR | Token ngẫu nhiên 32 bytes URL-safe Base64; CSDL chỉ lưu SHA-256 `token_hash`; mask SĐT (D-02) | `QuyenTruyCapDonHangService` |
| **SEC-014** | Tối thiểu hóa dữ liệu & Bảo vệ PII | Mask SĐT `098***1234` trên Bill; khi gọi Geoapify chỉ gửi địa chỉ tối thiểu, cấm gửi tên/SĐT; hiển thị attribution | Client Geocoding & Backend integration |
| **SEC-015** | Bảo vệ quyền gửi nhận xét | Cửa sổ 24h sau giao; mỗi dòng 1 nhận xét; xác minh độc lập bằng 10 số SĐT (D-03); Composite FK | `NhanXetService` |
| **SEC-016** | Bảo vệ kết nối Database | Chỉ Backend được nắm chuỗi kết nối PostgreSQL qua biến môi trường; TLS enforced trên Supabase | `application.yml` |
| **SEC-017** | Quản lý thông tin bí mật | `.gitignore` cấm commit secrets; sử dụng `.env` ngoài mã nguồn; secret mẫu `CHANGE_ME` | `.env.example`, `.gitignore` |
| **SEC-018** | Nhật ký hoạt động bảo mật | Ghi nhận đăng nhập sai, đổi quyền, xóa mềm vào `nhat_ky_hoat_dong`; allowlist metadata, băm IP (D-09) | `AuditLogService` |
| **SEC-019** | Xử lý lỗi an toàn | `XuLyLoiToanCuc` bắt toàn bộ Exception, chỉ trả mã lỗi chuẩn, tuyệt đối không trả stack trace ra ngoài | `XuLyLoiToanCuc.java` |
| **SEC-020** | Kiểm thử bảo mật định kỳ | Bộ test case bảo mật tự động `TC-AUTH-001..018`, `TC-SEC-014` chạy trong pipeline CI/CD | JUnit 5 & Vitest tests |

---

## 2. QUY CHUẨN XÁC MINH NHẬN XÉT KHÔNG TÀI KHOẢN (D-03 & SEC-015)

### Vấn đề:
Khách hàng mua hàng COD không có tài khoản. Trang web Bill công khai chỉ che bớt SĐT (ví dụ: `098***4321`). Kẻ nhặt được mã QR hoặc URL Bill có thể nhìn thấy 4 số cuối này.

### Giải pháp kỹ thuật đã phê duyệt:
1. **Xác minh số điện thoại đầy đủ (Phương án 2):** Khi khách mở form nhận xét từ trang Bill QR, Backend yêu cầu khách nhập toàn bộ 10 chữ số của Số điện thoại đặt hàng.
2. **So khớp tại Backend:** Backend kiểm tra `soDienThoaiXacMinh.equals(donHang.getSoDienThoai())`. Kẻ chỉ cầm mã QR không thể biết 6 số đầu để vượt qua bước này.
3. **Cưỡng chế Composite FK:** Bảng `nhan_xet_san_pham` có `FOREIGN KEY (quyen_truy_cap_don_hang_id, chi_tiet_don_hang_id) REFERENCES quyen_truy_cap_don_hang(id, chi_tiet_don_hang_id)`, ngăn chặn tuyệt đối việc dùng grant của dòng này để nhận xét cho dòng khác.
4. **Cửa sổ thời gian 24 giờ:** CSDL và Backend kiểm tra:
   $$\text{delivered\_at} \le \text{CURRENT\_TIMESTAMP} < \text{delivered\_at} + 24\text{ giờ}$$

---

## 3. TỐI THIỂU HÓA DỮ LIỆU ĐỊA CHỈ CHO GEOAPIFY (SEC-014)

Khi tính cước vận chuyển qua Geoapify Geocoding & Routing API:
- **Dữ liệu ĐƯỢC PHÉP gửi sang Geoapify:**
  - `street`: Số nhà, tên đường (hoặc tâm phường/xã).
  - `locality` / `city`: Tên Phường/Xã, Tỉnh/Thành phố.
  - `country`: Vietnam (`VN`).
- **Dữ liệu TUYỆT ĐỐI KHÔNG gửi sang Geoapify:**
  - Họ tên người nhận (`ho_ten_nguoi_nhan`).
  - Số điện thoại (`so_dien_thoai`).
  - Email.
  - Ghi chú giao hàng (`ghi_chu_giao_hang`).
  - Mã đơn hàng (`ma_don_hang`).
- **Nghĩa vụ bản quyền (Attribution):**
  Giao diện khu vực tính cước Checkout hiển thị nhãn: *"Powered by Geoapify, dữ liệu bản đồ © OpenStreetMap contributors"*.
