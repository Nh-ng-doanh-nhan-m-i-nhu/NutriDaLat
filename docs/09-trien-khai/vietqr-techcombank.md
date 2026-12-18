# Nhận chuyển khoản VietQR Techcombank

- Mặc định bản bảo vệ dùng VietQR mô phỏng, không chứa thông tin định tuyến ngân hàng. COD không phụ thuộc VietQR.
- Frontend gọi API của NutriDaLat để lấy VietQR động cho đơn hợp lệ. Backend dùng một tài khoản Techcombank (BIN `970407`) được cấu hình trên máy chủ, tổng tiền lấy từ đơn và mã tham chiếu lấy từ hệ thống. Không để khách nhập tài khoản nhận hoặc tự đặt lại tổng tiền. QR tạo trực tiếp tại máy chủ; không gửi dữ liệu đơn sang cổng tạo mã bên thứ ba.
- Muốn dùng nhận tiền thật: đối chiếu số tài khoản và tên người thụ hưởng trong ứng dụng Techcombank, sau đó cấu hình các biến bên dưới ở môi trường máy chủ. Không commit giá trị thật vào repo, tài liệu hay log.

```dotenv
NUTRIDALAT_VIETQR_DEMO_ENABLED=false
NUTRIDALAT_VIETQR_LIVE_ENABLED=true
NUTRIDALAT_VIETQR_ACCOUNT_NO=
NUTRIDALAT_VIETQR_ACCOUNT_NAME=
```

- Kiểm tra bằng cách mở QR ở app ngân hàng, đối chiếu ngân hàng, người nhận, số tiền và nội dung, dừng ở màn hình xác nhận nếu chỉ nghiệm thu giao diện. Tạo hoặc quét QR không xác nhận tiền đã vào. Chỉ ghi nhận trả tiền sau khi đối soát giao dịch đã nhận, không tự đổi trạng thái từ thao tác quét.
- Không dùng endpoint `POST /v2/generate` của VietQR.io cho tích hợp mới, do [nhà cung cấp công bố ngừng hoạt động từ 01/01/2027](https://www.vietqr.io/generate). Không có kết nối sao kê hoặc webhook ngân hàng trong cấu hình này.
