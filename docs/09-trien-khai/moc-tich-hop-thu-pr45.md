# Mốc tích hợp thử thanh toán

Mốc duy nhất đã chốt là PR #45 tại `8ae8f49be393121d004576d61671f3f42d5a9515`. Các thử nghiệm dùng cơ sở dữ liệu mẫu. Trình tự sau áp dụng khi bản sửa của các PR phụ thuộc đã được rà.

| Phiên bản | Nội dung | Cách đưa vào bản thử |
| --- | --- | --- |
| V1–V4 | Lược đồ và dữ liệu nền | Giữ nguyên nội dung và phiên bản |
| V5–V7 | VNPay cũ, VietQR, cổng thanh toán online | Giữ đúng tệp #45. Ba tệp tương đương ở V7–V9 của #47 có cùng nội dung |
| V8–V9 | Tài khoản khách và mã xác minh | Dự kiến đưa lần lượt sau V7. Tệp V5/V6 của #46 và #47 giống nhau, mỗi tệp chỉ đưa vào một lần |
| V20 | Vận chuyển đa hãng | Đưa vào sau V8/V9 khi #48 đạt kiểm tra tích hợp |

Nhánh thử ghép #45 và #46 dùng đầu #46 `24c16e7`. Hai tệp tài khoản chỉ đổi số thành V8 và V9 trên nhánh thử. #47 và #48 chưa đưa vào lượt thử này.

Từ nền đã chạy V7, áp dụng theo thứ tự V8, V9 rồi V20. Bản thử từng chạy theo thứ tự khác dùng cơ sở dữ liệu thử mới hoặc bản sao thử ở mốc tương thích. Giữ checksum của các migration đã chạy và đối chiếu dữ liệu trước/sau.

## Kiểm tra Flyway trước khi ghép

Dùng PostgreSQL thử chỉ nghe trên máy. Đặt `NUTRIDALAT_TEST_POSTGRES=true`, các biến `SPRING_DATASOURCE_*` trỏ đến cơ sở dữ liệu thử mới và bật `SPRING_FLYWAY_ENABLED=true`. Đặt `SPRING_JPA_HIBERNATE_DDL_AUTO=validate` và dialect PostgreSQL. Từ thư mục backend, chạy hai ca:

```powershell
mvn.cmd '-Dtest=FlywayPostgreSqlIntegrationTest#flyway,FlywayNangCapThanhToanPostgreSqlTest' test
```

Ca thứ nhất kiểm tra Flyway V1–V9 trên lược đồ sạch. Ca thứ hai tạo lược đồ riêng, thêm đơn COD ở V4, VNPay ở V5, VietQR ở V6, kèm dòng hàng và quyền xem hóa đơn tương ứng. Sau khi lên V7, ca kiểm thử áp dụng tiếp V8/V9, đối chiếu dữ liệu cũ và xác nhận chủ đơn cũ vẫn rỗng. Flyway kiểm tra hợp lệ và chạy lại không áp dụng thêm phiên bản.

## Kiểm tra khi có bản sửa để ghép

1. Chốt SHA #46 và #48 đã được rà, đối chiếu lại migration và phần trùng với #47. Tạo nhánh thử từ đúng mốc #45.
2. Kiểm tra Flyway trên cơ sở dữ liệu sạch và trên dữ liệu mẫu ở V7. Đối chiếu đơn, quyền xem Bill, phí và trạng thái thanh toán cũ.
3. Tại localhost cổng 1573, đi từ giỏ hàng đến hóa đơn với khách vãng lai và khách đăng nhập. Trong mỗi nhóm, thử COD và ZaloPay sandbox.
4. Đối chiếu phí và ETA theo hãng. Thử đổi giỏ, báo giá hết hạn hoặc hãng không khả dụng. Kiểm tra tra cứu đơn cũ và quyền xem chi tiết. Ghi rõ ca giả lập, ca đối tác sandbox và ca chưa thể thử.
5. ZaloPay cần người có ví sandbox thực hiện thao tác xác nhận. Callback đánh giá riêng bằng URL HTTPS thử đã được cấp và truy cập được từ đối tác. Bản loopback có thể thử tạo phiên, truy vấn và kiểm thử mô phỏng callback.

Nếu Flyway hoặc ca hồi quy thất bại, dừng lượt ghép. Giữ log, SHA, phiên bản migration và số liệu cần đối chiếu. Khi đưa cổng 1573 về mốc ổn định, dùng cơ sở dữ liệu thử riêng của mốc #45 hoặc bản sao thử đã xác nhận tương thích.

[Mốc PR #45](https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/pull/45) · [Phần việc #40](https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/issues/40#issuecomment-7388694739) · [Chuẩn nghiệm thu #39](https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/issues/39#issuecomment-7388697902)
