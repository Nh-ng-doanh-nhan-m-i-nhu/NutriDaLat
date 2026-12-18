# Thanh toán online theo cấu hình

Checkout luôn có COD. Danh sách cổng đến từ máy chủ. VietQR xuất hiện khi cấu hình Techcombank hợp lệ hoặc bật chế độ thử trong profile `local`. Đơn VietQR và VNPay cũ giữ cách đọc trạng thái và dữ liệu đối soát cũ.


Với VietQR thật, cấu hình NUTRIDALAT_VIETQR_ACCOUNT_NO bằng tài khoản Techcombank đuôi 6789 được chủ dự án cung cấp riêng. Cấu hình NUTRIDALAT_VIETQR_ACCOUNT_NAME theo tên thụ hưởng đã đối chiếu với ngân hàng. Khung thanh toán hiển thị riêng nhãn cửa hàng Quà tặng và đặc sản NutriDaLat. Mã QR được tạo tại backend theo số tiền và mã đơn. Khách mở Bill sau khi nhận mã, còn trạng thái thanh toán được cập nhật sau đối soát.

## Hợp đồng

- `GET /api/v1/cong-khai/thanh-toan/phuong-thuc` trả danh sách cổng đang bật với `ma` và `ten`. COD là phương thức có sẵn.
- `POST /api/v1/cong-khai/don-hang` nhận `phuongThucThanhToan: "ZALOPAY"` khi có cấu hình. Backend tính và lưu tổng tiền của đơn. Đơn ở trạng thái chờ xác nhận, thanh toán ở trạng thái chờ.
- `POST /api/v1/cong-khai/thanh-toan/tao-phien` nhận `token` xem hóa đơn. Mỗi đơn giữ một mã phiên và dùng lại liên kết đã cấp. Số tiền lấy từ đơn đã lưu.
- `POST /api/v1/cong-khai/thanh-toan/doi-soat` nhận `token` xem hóa đơn và đối chiếu trạng thái từ cổng. Giao diện gọi lại khi người mua quay về.
- `POST /api/v1/cong-khai/thanh-toan/zalopay/thong-bao` nhận thông báo từ ZaloPay. Backend kiểm tra chữ ký, ứng dụng, mã phiên, số tiền và mã giao dịch. Thông báo thành công lặp lại giữ nguyên kết quả.

Máy chủ chỉ ghi đã thanh toán sau thông báo có chữ ký hợp lệ hoặc truy vấn thành công từ ZaloPay. Đơn vẫn chờ nhân viên kiểm tra tồn và xác nhận. Khi phiên đang chờ hoặc đã nhận tiền, cần đối soát trước khi hủy. Khách có thể hủy khi chưa tạo liên kết hoặc sau khi cổng xác nhận hết hạn.

## Chạy thử ZaloPay

1. Dùng thông tin ứng dụng sandbox từ Merchant Portal hoặc bộ thông tin dùng thử trong tài liệu chính thức.
2. Đặt các biến môi trường `NUTRIDALAT_ZALOPAY_ENABLED=true`, `NUTRIDALAT_ZALOPAY_SANDBOX=true`, `NUTRIDALAT_ZALOPAY_APP_ID`, `NUTRIDALAT_ZALOPAY_KEY1` và `NUTRIDALAT_ZALOPAY_KEY2`.
3. Đặt `NUTRIDALAT_ZALOPAY_CALLBACK_URL` là địa chỉ HTTPS đến đường dẫn thông báo. Đặt `NUTRIDALAT_ZALOPAY_RETURN_URL=http://localhost:1573/tra-cuu-don-hang?tuCongThanhToan=1` khi thử trên máy này. Đăng ký callback và địa chỉ quay lại theo cấu hình của đối tác. Callback từ sandbox cần một địa chỉ đối tác truy cập được.
4. Chọn Cổng ZaloPay tại checkout. Từ hóa đơn, mở trang thanh toán rồi kiểm tra trạng thái sau khi quay về. Sử dụng ứng dụng sandbox và dữ liệu thử.

Kiểm thử tích hợp dùng thông báo ký bằng khóa dành riêng cho test, kiểm tra đúng tiền, sai tiền, sai chữ ký và thông báo lặp. Thử COD và đơn VietQR cũ trong cùng bộ kiểm thử.

## Chuẩn bị MoMo

MoMo cần ứng dụng thử gồm Partner Code, Access Key, Secret Key, địa chỉ quay lại và địa chỉ nhận IPN. Khi có quyền truy cập, triển khai một `CongThanhToan` mới, mở rộng ràng buộc mã phương thức bằng Flyway và bổ sung bộ đọc IPN. Kiểm thử tạo link, xác thực IPN, truy vấn trạng thái, số tiền, giao dịch lặp và thất bại trước khi bật.

[Tạo đơn ZaloPay](https://docs.zalopay.vn/docs/specs/order-create/) · [Thông báo ZaloPay](https://docs.zalopay.vn/docs/specs/callback-api/) · [Tra trạng thái ZaloPay](https://docs.zalopay.vn/docs/specs/order-query/) · [Thông tin thử ZaloPay](https://developer.zalopay.vn/v2/start/) · [Tích hợp MoMo](https://developers.momo.vn/v3/docs/payment/onboarding/integration-process/)
