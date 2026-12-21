# NutriDaLat – Bản chạy bảo vệ HP19

Bản này kế thừa lịch sử của nhánh tích hợp tại `6619a720f9632e6a9d089877a7baa7887c5d51e7`. Dùng Java 21, Maven và Node.js (22 hoặc phiên bản tương thích Vite 6). Chạy trên máy local với cơ sở dữ liệu H2 riêng, VietQR mô phỏng và phí giao hàng cửa hàng quản lý.

## Chạy backend và frontend

Mở PowerShell từ thư mục `backend` của nhánh này. Tạo tệp JAR và chạy trên loopback.

```powershell
mvn -DskipTests package
$env:SPRING_PROFILES_ACTIVE = 'local'
$env:SPRING_DATASOURCE_URL = 'jdbc:h2:mem:nutridalat_hp19;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE'
$env:SPRING_DATASOURCE_USERNAME = 'sa'
$env:SPRING_DATASOURCE_PASSWORD = ''
$demoArgs = @(
    '--server.address=127.0.0.1',
    '--server.port=8085',
    '--spring.flyway.enabled=false',
    '--nutridalat.cors.allowed-origins=http://localhost:1573,http://127.0.0.1:1573',
    '--nutridalat.vietqr.demo-enabled=false',
    '--nutridalat.vietqr.account-no=',
    '--nutridalat.vietqr.account-name=',
    '--nutridalat.van-chuyen.chi-thu-cong=true',
    '--nutridalat.van-chuyen.ghn.enabled=false',
    '--nutridalat.van-chuyen.ghtk.enabled=false',
    '--nutridalat.zalopay.enabled=false',
    '--nutridalat.geoapify.api-key=',
    '--nutridalat.khach-hang.email.resend-api-key=',
    '--nutridalat.khach-hang.email.from=',
    '--nutridalat.cua-hang.url='
)
java -jar target/nutridalat-backend-0.1.0-SNAPSHOT.jar @demoArgs
```

Chờ thông báo khởi tạo dữ liệu demo hoàn tất. Trong PowerShell khác tại `frontend`, chạy:

```powershell
npm ci
$env:NUTRI_API_TARGET = 'http://127.0.0.1:8085'
npm run dev -- --host 127.0.0.1 --port 1573 --strictPort
```

- Cửa hàng tại http://localhost:1573/
- Quản trị đơn hàng tại http://localhost:1573/admin?tab=don-hang
- Quản trị kho tại http://localhost:1573/admin?tab=kho

Dùng tài khoản demo từ lớp `DuLieuKhoiTaoLocal`. Với đơn VietQR thử, đối soát bằng đúng tổng tiền hệ thống tính và mã giao dịch thử duy nhất bắt đầu bằng `THU-`. Dữ liệu H2 của phiên chạy này tồn tại trong bộ nhớ.

## Email giả (tùy chọn)

Chỉ dùng địa chỉ đuôi `@example.test`. Có thể chạy một HTTP sink thử trên loopback nhận POST JSON tại `/emails`, giữ nội dung trong bộ nhớ rồi trả HTTP 200 hoặc 503 để thử lỗi. Khi chạy backend, thay đối số URL rỗng bằng `--nutridalat.cua-hang.url=https://nutridalat.example.invalid` và thêm `--nutridalat.khach-hang.email.test-sink-port=8133`. Sink cần lắng nghe trên `127.0.0.1:8133`. Miền example.invalid chỉ minh họa liên kết trong thư. Cấu hình và gửi thư thật cần được kiểm chứng ở bước triển khai sau.

## Hồi quy

Chạy Maven test theo profile test với H2 và tắt PostgreSQL thử nếu chưa chuẩn bị máy chủ riêng; chạy `npm test` và `npm run build` trong frontend. Kiểm checkout khách/thành viên, COD/VietQR mô phỏng, quyền Bill, đối soát, vận đơn thủ công, giao thất bại và hàng hoàn, lịch sử SKU, email giả. PostgreSQL Flyway cần môi trường thử riêng. Chế độ hiện tại dành cho demo, các thanh toán, gửi thư, giao vận và xử lý hoàn tiền thật cần cấu hình và nghiệm thu riêng trước khi đưa vào sử dụng.

Môi trường đóng băng trước khi tạo nhánh đã có 73 ca backend đạt, 24 ca PostgreSQL được bỏ qua theo điều kiện môi trường, 8 ca frontend đạt và build thành công. Dùng `git rev-parse HEAD` để in mã nhận diện chính xác của bản đang chạy.

### Kiểm thử checkout khi tắt GHN/GHTK và cách phân biệt fallback nội bộ

- **Lệnh chạy bài kiểm thử hồi quy mục tiêu** (từ thư mục gốc repo, trỏ tới JDK 21+ và `mvn`):
  `mvn -f backend/pom.xml test -Dtest=VanChuyenKhongCauHinhHangIntegrationTest`
  Có thể chạy kèm các bài kiểm thử đơn hàng và vận chuyển liên quan:
  `mvn -f backend/pom.xml test -Dtest=VanChuyenKhongCauHinhHangIntegrationTest,DonHangIntegrationTest,VanChuyenDaHangIntegrationTest,DonHangCongKhaiControllerTest`
- **Phân biệt fallback nội bộ với tích hợp hãng vận chuyển thật** (qua JSON báo giá `/api/v1/cong-khai/van-chuyen/bao-gia`, dữ liệu đơn hàng và `/api/v1/cong-khai/don-hang/tra-cuu`):
  - **Fallback nội bộ (`NOI_BO`):** `maHangVanChuyen = "NOI_BO"`, `phuongThucTinhPhi = "FALLBACK_ZONE"` (khi không cấu hình Geoapify), `nguonKhoangCach = "FALLBACK"`, `moTaDichVu = "Phí và thời gian dự kiến theo biểu phí cửa hàng"`, và sau khi bàn giao (`PUT /api/v1/quan-tri/don-hang/{id}/ban-giao`) trường `maVanDonDoiTac` vẫn là `null`.
  - **Tích hợp hãng vận chuyển (`GHN` / `GHTK`):** `maHangVanChuyen = "GHN"` hoặc `"GHTK"`, `phuongThucTinhPhi = "HANG_VAN_CHUYEN"`, `nguonKhoangCach = "API_HANG"`, và sau khi bàn giao trường `maVanDonDoiTac` có mã vận đơn do đối tác cấp (khác `null`).

### Xác minh dịch vụ thật

- VietQR không bật mặc định. Để chạy thật, dùng PostgreSQL và cấu hình riêng cho môi trường, bật `NUTRIDALAT_VIETQR_LIVE_ENABLED` và `NUTRIDALAT_VIETQR_SEPAY_POLL_ENABLED`; điền tài khoản MB, mã tài khoản ngân hàng đã liên kết ở SePay và token trong biến môi trường, không đưa vào Git. Chỉ công bố thanh toán thật sau khi đã kiểm chứng đơn chưa trả tiền vẫn chờ và giao dịch khớp được xác nhận đúng một lần.
- Mã xác minh tài khoản chỉ được gửi qua email. Cần cấu hình `NUTRIDALAT_RESEND_API_KEY` và `NUTRIDALAT_EMAIL_FROM` phù hợp, sau đó kiểm tra email đến hộp thư.
- Để lấy cước thật, cấu hình token và Shop ID GHN trong môi trường, bật GHN thật và bật hãng trong cấu hình vận chuyển. Kiểm tra cước ở giỏ mà không đặt đơn. Không bật tạo vận đơn chỉ để kiểm tra báo giá.
