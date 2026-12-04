# Đối chiếu Flyway cho PR #45, #46 và #47

Ngày đối chiếu: 04/12/2026. Tài liệu này ghi nhận xung đột số phiên bản và kế hoạch kiểm thử để nhóm chốt trước khi tích hợp. Đây **chưa phải quyết định đổi số migration**; không sửa migration đã phát hành hoặc chạy trên Supabase.

## Trạng thái các nhánh đã đối chiếu

Nền chung của các PR là `main` tại `9fe6927ee8dba1552fe6a880ddb8ae1b186dbc33`, đang có Flyway V1–V4.

| PR | Migration trên nhánh | Nội dung |
|---|---|---|
| #46, `tinh-nang/hieu-tai-khoan-khach` (`57ecf53`) | V5 `tai_khoan_khach_hang`; V6 `ma_xac_thuc_tai_khoan_khach` | Tạo bảng tài khoản khách và liên kết đơn nullable; tạo bảng mã xác minh. |
| #45, `tinh-nang/cuong-thanh-toan-da-kenh` (`8ae8f49`) | V5 `thanh_toan_vnpay`; V6 `thanh_toan_vietqr`; V7 `cong_thanh_toan_online` | Bổ sung cột/ràng buộc cho VNPay, VietQR và cổng ZaloPay. |
| #47, `tinh-nang/ngan-thanh-vien-tra-cuu` (`c11bd3b`) | V5 tài khoản khách; V6 mã xác minh; V7 VNPay; V8 VietQR; V9 cổng online | Nhánh này đã thể hiện một thứ tự tuần tự cho cả hai nhóm thay đổi. |

GitHub trả cùng blob SHA cho cặp V5/V6 tài khoản ở #46 và #47 (`daeab992`, `fb5ffef6`). Ba file thanh toán ở #45 cũng trùng blob SHA với V7/V8/V9 tương ứng ở #47 (`c2eca230`, `b9fe8146`, `4f7e1ac1`). Như vậy xung đột hiện thấy là số thứ tự Flyway; nội dung migration tương ứng trong các PR đã đối chiếu trùng nhau.

## Thứ tự đề xuất để nhóm xác nhận

Giữ nguyên V1–V4. Dùng thứ tự đang có trên nhánh #47 làm phương án thảo luận:

1. V5 tài khoản khách và liên kết đơn nullable.
2. V6 mã xác minh tài khoản khách.
3. V7 thay đổi VNPay.
4. V8 thay đổi VietQR.
5. V9 dữ liệu cổng thanh toán online.

Trước khi nhóm chốt, PR #46 giữ nguyên các file V5/V6 của mình. Nếu Cường chọn thứ tự khác, cập nhật kế hoạch và các nhánh tích hợp sau khi xác nhận. Không đổi phiên bản chỉ để làm CI xanh và không viết lại tên/nội dung migration đã được ghi nhận trong `flyway_schema_history` của một môi trường dùng chung.

## Kế hoạch kiểm thử sau khi chốt thứ tự

Chỉ chạy trên PostgreSQL kiểm thử do CI khởi tạo, không dùng cơ sở dữ liệu thật:

1. **CSDL rỗng:** chạy toàn bộ V1–V9, kiểm tra Flyway `validate` và Hibernate `ddl-auto=validate`.
2. **Dữ liệu cũ:** tạo schema V1–V4 và đơn COD mẫu trước khi nâng; chạy V5–V9, xác nhận đơn cũ giữ nguyên và `tai_khoan_khach_hang_id` vẫn `NULL`.
3. **Ràng buộc thanh toán:** kiểm tra COD/VNPAY/VietQR/ZALOPAY hợp lệ theo đúng nhóm trường và từ chối tổ hợp trạng thái sai.
4. **Chạy lặp kiểm tra:** chạy `validate` sau khi nâng, xác nhận lịch sử migration và thử lại các kiểm thử hồi quy đơn vãng lai, tài khoản khách, VietQR cũ và cổng thanh toán.

## Bằng chứng đối chiếu

- [PR #45 — thanh toán nhiều kênh](https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/pull/45)
- [PR #46 — tài khoản khách và chủ sở hữu đơn](https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/pull/46)
- [PR #47 — nhánh tích hợp có thứ tự V5–V9](https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/pull/47)
