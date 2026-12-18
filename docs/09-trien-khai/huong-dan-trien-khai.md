# HƯỚNG DẪN CÀI ĐẶT VÀ TRIỂN KHAI HỆ THỐNG NUTRIDALAT

> **Dự án:** NutriDaLat — Website Thương mại điện tử Đặc sản Đà Lạt  
> **Nhánh:** `rebuild/antigravity-fresh-start`  
> **Công nghệ:** Java 21 · Spring Boot 3.4.3 · PostgreSQL / Supabase · Vue 3 · Vite

---

## 1. YÊU CẦU MÔI TRƯỜNG HỆ THỐNG

| Thành phần | Phiên bản tối thiểu | Mục đích sử dụng |
| :--- | :--- | :--- |
| **Java Development Kit (JDK)** | OpenJDK / Oracle JDK 21+ | Biên dịch và chạy Backend Spring Boot |
| **Node.js** | Node.js v20+ & npm v10+ | Quản lý gói và build Frontend Vue 3 |
| **Apache Maven** | Maven 3.9+ (hoặc dùng `mvnw`) | Quản lý phụ thuộc và đóng gói file JAR |
| **PostgreSQL** | PostgreSQL 16+ (hoặc Supabase) | Hệ quản trị cơ sở dữ liệu quan hệ |
| **Trình duyệt Web** | Chrome, Edge, Firefox, Safari | Trải nghiệm giao diện Storefront & Admin |

---

## 2. CẤU HÌNH CƠ SỞ DỮ LIỆU & FLYWAY MIGRATION

Bản COD quản lý 30 bảng nghiệp vụ và dữ liệu khởi tạo qua các migration Flyway tại `backend/src/main/resources/db/migration/`:
- `V1__initial_schema.sql`: 28 bảng, 41 quan hệ khóa ngoại, ràng buộc CHECK và khóa loại trừ Exclusion Constraint `btree_gist`.
- `V2__seed_rbac_and_initial_data.sql`: 33 quyền nguyên tử, 3 vai trò chuẩn (`ADMIN`, `NHAN_VIEN_BAN_HANG`, `NHAN_VIEN_KHO`), 5 danh mục đặc sản, danh mục tỉnh/phường và biểu phí cước vận chuyển.

- V3 thêm hai bảng `khuyen_mai` và `tin_nhan_chat`. Đơn hàng giữ mã ưu đãi và tiền giảm tại thời điểm đặt. Các đơn cũ được gán tiền giảm bằng 0.
- V4 thêm chỉ mục duy nhất theo email đã bỏ khoảng trắng ở hai đầu và chuyển chữ thường. Trước khi chạy trên cơ sở dữ liệu đã sử dụng, kiểm tra có bao nhiêu nhóm email trùng để đối chiếu và xử lý theo từng tài khoản. Nếu còn trùng, Flyway sẽ dừng ở V4.

```sql
SELECT count(*) AS so_nhom_email_trung
FROM (
    SELECT LOWER(BTRIM(email))
    FROM tai_khoan_noi_bo
    WHERE email IS NOT NULL AND BTRIM(email) <> ''
    GROUP BY LOWER(BTRIM(email))
    HAVING count(*) > 1
) AS nhom_trung;
```

### Thanh toán khi nhận hàng và thanh toán online

Cửa hàng hỗ trợ COD và thanh toán online qua VietQR Techcombank.

Cấu hình `NUTRIDALAT_VIETQR_ACCOUNT_NO` và `NUTRIDALAT_VIETQR_ACCOUNT_NAME` trong môi trường backend. Khi cả hai hợp lệ, checkout hiển thị VietQR. API NutriDaLat sinh ảnh theo số tiền và mã đơn. Người có quyền xem Bill được tải QR của đơn đang chờ thanh toán.

Trong chi tiết đơn, quản trị viên nhập **Số tiền thực nhận** rồi bấm **Xác nhận đơn**. Khi số tiền khớp, backend ghi nhận thanh toán, trừ tồn và chuyển đơn sang **Đang chuẩn bị** trong cùng giao dịch. Phiếu giao hàng của đơn trả trước ghi thu hộ bằng 0.

Để thử VietQR, chạy backend với profile `local`, địa chỉ bind `127.0.0.1` và `NUTRIDALAT_VIETQR_DEMO_ENABLED=true` trên cơ sở dữ liệu demo. Đặt đơn VietQR, lấy số tiền trên trang kết quả đặt hàng và nhập số tiền đó trong màn hình quản trị. Sau khi tạo đơn online, mã VietQR hiển thị trong khung **Đơn hàng của bạn** trên trang thanh toán. Bấm **Thanh toán** để mở Bill và xem trạng thái xác nhận tiền. Chế độ thử hiển thị QR văn bản có ghi rõ là mã thử nghiệm. Trong chế độ thật, mã VietQR chuyển khoản được tạo riêng cho từng đơn.

Giữ nguyên migration V5 và V6 để Flyway xác minh các bản đã áp dụng và giữ lịch sử thanh toán của đơn đã lưu.

### Cấu hình `application.yml` (hoặc biến môi trường):
```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/nutridalat_db}
    username: ${SPRING_DATASOURCE_USERNAME:postgres}
    password: ${SPRING_DATASOURCE_PASSWORD:postgres}
  flyway:
    enabled: true
    baseline-on-migrate: true

nutridalat:
  jwt:
    secret: ${JWT_SECRET:NutriDaLatProductionJwtSecretKeyAtLeast256BitsLong2026!}
    expiration-ms: 86400000 # 24 giờ
  quote:
    secret: ${QUOTE_SECRET:NutriDaLatQuoteSigningSecretKeyAtLeast256Bits2026!}
    ttl-minutes: 15
  geoapify:
    api-key: ${GEOAPIFY_API_KEY:}
```

---

## 3. KHỞI CHẠY VÀ KIỂM THỬ TẠI MÔI TRƯỜNG PHÁT TRIỂN (LOCAL)

### 3.1. Chạy Backend Spring Boot
Mở terminal tại thư mục gốc của dự án:
```powershell
cd backend
# Chạy toàn bộ kiểm thử tự động
mvn test

# Khởi động dịch vụ Backend trên cổng 8080
mvn spring-boot:run
```
Kiểm tra sức khỏe hệ thống tại: `http://localhost:8080/api/v1/he-thong/suc-khoe`

### 3.2. Chạy Frontend Vue 3 + Vite
Mở một cửa sổ terminal khác:
```powershell
cd frontend
# Cài đặt các thư viện phụ thuộc
npm install

# Chạy kiểm thử Frontend
npm test

# Khởi chạy máy chủ phát triển Vite trên cổng 5173
npm run dev
```
Truy cập giao diện tại: `http://localhost:5173`

---

## 4. TÀI KHOẢN ĐĂNG NHẬP MẪU PHỤC VỤ CHẤM ĐỒ ÁN

| Tài khoản | Mật khẩu | Vai trò | Chức năng chính |
| :--- | :--- | :--- | :--- |
| **admin** | `Admin@123456` | `ADMIN` (Quản trị viên) | Toàn quyền cấu hình hệ thống, quản lý danh mục, đơn hàng, nhân sự |
| **nv_banhang** | `BanHang@123456` | `NHAN_VIEN_BAN_HANG` | Tiếp nhận đơn, gọi điện xác nhận, trừ tồn kho, bàn giao shipper |
| **nv_kho** | `KhoHang@123456` | `NHAN_VIEN_KHO` | Tiếp nhận hàng hoàn kho, phân loại đạt chuẩn / không đạt |

---

## 5. ĐÓNG GÓI SẢN PHẨM SẴN SÀNG TRIỂN KHAI PRODUCTION

### 5.1. Đóng gói Frontend:
```powershell
cd frontend
npm run build
```
Kết quả bản dựng tối ưu hóa nằm tại thư mục `frontend/dist/`.

### 5.2. Đóng gói Backend:
```powershell
cd backend
mvn clean package -DskipTests
```
Kết quả file thực thi JAR nằm tại `backend/target/nutridalat-backend-0.1.0-SNAPSHOT.jar`.

### 5.3. Khởi chạy Production bằng lệnh Java:
```powershell
java -jar -Dspring.profiles.active=prod backend/target/nutridalat-backend-0.1.0-SNAPSHOT.jar
```


## Tài khoản khách, thanh toán và vận chuyển

Khách có thể đặt hàng COD hoặc thanh toán online mà không cần tài khoản. Người đăng nhập thấy các đơn thuộc tài khoản trong **Đơn hàng của tôi**. Liên kết Bill vẫn dùng được cho đơn khách vãng lai.

### Tài khoản và thanh toán

- Chạy profile local để xem mã xác minh thử trong ứng dụng. Trên môi trường thật, cấu hình NUTRIDALAT_RESEND_API_KEY và NUTRIDALAT_EMAIL_FROM bằng khóa gửi mail và địa chỉ thuộc tên miền đã xác minh. Mã được gửi qua email. Số điện thoại ở hồ sơ vẫn có thể dùng để giao hàng.
- Cấu hình JWT_SECRET và QUOTE_SECRET riêng cho từng môi trường. Dùng thông tin giả khi thử địa chỉ và đơn hàng trên máy phát triển.
- COD có sẵn theo mặc định. Bật ZaloPay bằng NUTRIDALAT_ZALOPAY_ENABLED và cấu hình mã ứng dụng, Key1, Key2, callback, return URL theo từng môi trường. Dùng sandbox và HTTPS cho ca kiểm chứng callback. Đơn mới chờ thanh toán cho tới khi backend đối soát kết quả. Bật VietQR thử bằng NUTRIDALAT_VIETQR_DEMO_ENABLED khi cần trình diễn mã QR.

### GHTK khi chưa có GHN Sandbox

GHTK có thể kết nối trực tiếp môi trường Production mà không phụ thuộc Sandbox GHN. Cấu hình trên máy chủ và dùng kho hợp lệ trước khi bật ở trang quản trị.

1. Cấu hình NUTRIDALAT_GHTK_ENABLED=true, NUTRIDALAT_GHTK_SANDBOX=false, NUTRIDALAT_GHTK_TOKEN và NUTRIDALAT_GHTK_PARTNER_CODE. Cấu hình tên, số điện thoại, địa chỉ, tỉnh và phường của kho. Khi dùng danh sách kho GHTK, đặt NUTRIDALAT_GHTK_PICK_ADDRESS_ID. Bỏ tên huyện nếu địa chỉ kho đã dùng địa giới hai cấp.
2. Mở **Giao hàng** trong trang quản trị, bật GHTK và đánh dấu **Ưu tiên tại thanh toán**. Chạy báo giá thử với địa chỉ mẫu trước khi cho khách chọn. Nếu kết nối báo lỗi, giữ giao hàng nội bộ khi cửa hàng còn phục vụ tuyến đó.
3. Kiểm tra khối lượng đóng gói và kích thước của các SKU trước khi đưa cước ra cửa hàng thật. Các quy cách chưa thiết lập dùng kích thước mặc định của dữ liệu demo. Cước GHTK sử dụng báo giá và bảo hiểm API trả về. Thời gian giao GHTK là ước tính của cửa hàng.
4. Khi staff bấm bàn giao đơn, backend mới tạo vận đơn. Staff có thể tra cứu trạng thái từ trang chi tiết đơn. Nếu yêu cầu tạo vận đơn bị gián đoạn, tra mã đơn NutriDaLat tại cổng hãng trước khi thử lại. Khi staff đổi hãng và cập nhật phí, chi phí của hãng được lưu riêng để giữ nguyên tổng tiền đã chốt với khách.

GHN là lựa chọn thứ hai. Dùng NUTRIDALAT_GHN_SANDBOX=false khi đã có Token và Shop ID Production, cùng mã phường kho theo GHN hoặc cặp mã huyện/phường tương thích. Phân tách cơ sở dữ liệu thử và thật để mã vận đơn luôn được tra đúng môi trường.

Tài liệu hãng [GHTK](https://api.ghtk.vn/docs/submit-order/calculate-shipping-fee/) và [GHN](https://developer.ghn.vn/en/docs/getting-started/overview).
