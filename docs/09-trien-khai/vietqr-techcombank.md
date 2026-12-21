# Nhận chuyển khoản VietQR

- Mặc định bản bảo vệ dùng VietQR mô phỏng, không chứa thông tin định tuyến ngân hàng. COD không phụ thuộc VietQR.
- Frontend gọi API của NutriDaLat để lấy VietQR động cho đơn hợp lệ. Backend dùng một tài khoản nhận được cấu hình trên máy chủ. Mã ngân hàng được lưu theo đơn để thay cấu hình không đổi QR cũ, tổng tiền lấy từ đơn và mã tham chiếu lấy từ hệ thống. Không để khách nhập tài khoản nhận hoặc tự đặt lại tổng tiền. QR tạo trực tiếp tại máy chủ; không gửi dữ liệu đơn sang cổng tạo mã bên thứ ba.
- Muốn dùng nhận tiền thật: đối chiếu số tài khoản và tên người thụ hưởng trong ứng dụng của ngân hàng nhận, sau đó cấu hình các biến bên dưới ở môi trường máy chủ. Không commit giá trị thật vào repo, tài liệu hay log.

```dotenv
NUTRIDALAT_VIETQR_DEMO_ENABLED=false
NUTRIDALAT_VIETQR_LIVE_ENABLED=true
NUTRIDALAT_VIETQR_BANK_CODE=MB
NUTRIDALAT_VIETQR_ACCOUNT_NO=
NUTRIDALAT_VIETQR_ACCOUNT_NAME=
```

- Cấu hình một ngân hàng nhận: `MB`, `ACB`, hoặc `TCB` (mặc định cho tương thích, không dùng SePay).
- Kiểm tra bằng cách mở QR ở app ngân hàng, đối chiếu ngân hàng, người nhận, số tiền và nội dung, dừng ở màn hình xác nhận nếu chỉ nghiệm thu giao diện. Tạo hoặc quét QR không xác nhận tiền đã vào. Chỉ ghi nhận trả tiền sau khi đối soát giao dịch đã nhận, không tự đổi trạng thái từ thao tác quét.
- Không dùng endpoint `POST /v2/generate` của VietQR.io cho tích hợp mới, do [nhà cung cấp công bố ngừng hoạt động từ 01/01/2027](https://www.vietqr.io/generate). Đối soát tự động chỉ hoạt động khi bật và kết nối webhook như bên dưới.

## Tự động đối soát qua SePay (tùy chọn)

Chỉ bật sau khi xác minh tài khoản MB hoặc ACB nhận tiền đã kết nối SePay và hỗ trợ webhook giao dịch tiền vào. Dùng tài khoản và cấu hình của NutriDaLat, không lấy khóa từ dự án khác.

- Đặt `NUTRIDALAT_VIETQR_SEPAY_WEBHOOK_ENABLED=true` và `NUTRIDALAT_VIETQR_SEPAY_WEBHOOK_API_KEY` ở môi trường backend. Hai biến Spring tương ứng là `nutridalat.vietqr.sepay-webhook-enabled` và `nutridalat.vietqr.sepay-webhook-api-key`. Dùng khóa ngẫu nhiên riêng, tối thiểu 32 ký tự; không commit khóa. Giữ cờ tắt ở bản demo mặc định.
- Trên [SePay](https://docs.sepay.vn/tich-hop-webhooks.html), chọn đúng tài khoản ngân hàng, sự kiện **Có tiền vào**, JSON, xác thực **API Key** và URL HTTPS của backend kết thúc bằng `/api/v1/cong-khai/thanh-toan/sepay/thong-bao`. Localhost không phải địa chỉ SePay truy cập được.
- Chỉ khi thông báo đến đúng tài khoản, nội dung có duy nhất một mã đơn dạng `NDLYYMMDDNNNNN`, đúng số tiền, đúng thời gian và tham chiếu ngân hàng chưa dùng, hệ thống mới ghi nhận thanh toán. Đủ tồn thì chuyển sang chuẩn bị hàng; nếu thiếu tồn vẫn ghi đã nhận tiền và chờ kho xử lý. Các khoản lệch, không nhận diện được, hoặc về sau khi đơn không còn chờ phải đối soát ngoại lệ trên sao kê. Các lần gửi lại không ghi hai lần.
- Nghiệm thu callback bằng chức năng Gửi thử trong môi trường kiểm thử riêng; sau đó chỉ khi chủ tài khoản cho phép mới thử một giao dịch thật có kiểm soát và đối chiếu sao kê. Dùng HTTPS ở môi trường triển khai, không dùng cấu hình thật cho môi trường của người khác.

## Local automatic SePay reconciliation (no webhook)

Use an existing persistent PostgreSQL database, not the in-memory demo profile. Keep the frontend at http://localhost:1573 and bind the backend to 127.0.0.1. The server makes outbound HTTPS GET requests only; no tunnel, no incoming callback, and no hosting are required. Keep separate databases for demo and live orders. Set the live MB account number and official recipient name in the local backend environment, not on GitHub:

    NUTRIDALAT_VIETQR_BANK_CODE=MB
    NUTRIDALAT_VIETQR_DEMO_ENABLED=false
    NUTRIDALAT_VIETQR_LIVE_ENABLED=true
    NUTRIDALAT_VIETQR_SEPAY_WEBHOOK_ENABLED=false
    NUTRIDALAT_VIETQR_SEPAY_POLL_ENABLED=true
    NUTRIDALAT_VIETQR_SEPAY_POLL_BANK_ACCOUNT_ID=<linked MB account UUID in SePay>
    NUTRIDALAT_VIETQR_SEPAY_POLL_TOKEN=<production token on this computer only>

The MB account UUID is not the bank account number. Use the official SePay transactions API and the API Access token (not a webhook key). SePay documents that tokens are not scope-restricted, so do not put the token in a terminal command history, the frontend, logs, or GitHub. Revoke it if disclosed.

While the backend is running it periodically reads incoming transactions for the configured account, matching the existing bank, account, order memo, amount, time, and unique bank reference checks. It looks back three days and caps work per run; review older transactions or overloaded batches manually. A stopped local process cannot check payments. Before the first real transfer, confirm PostgreSQL preserves orders, the bank account in the QR is correct, and the read API succeeds with the selected account. The customer only sees Paid after server-side reconciliation.
