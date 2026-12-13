# Chuẩn hóa tên sản phẩm trên cơ sở dữ liệu đã có

Bản sửa cập nhật dữ liệu mẫu Matcha trong V2 và bổ sung migration lặp lại để chuẩn hóa mục đã được lưu. V2 hiện có checksum Flyway -425510802. V2 trước lần sửa này có checksum 299688938. Cơ sở dữ liệu mới chạy migrate bình thường.

Với cơ sở dữ liệu đã áp dụng V2 cũ, sao lưu trước và kiểm tra trên bản sao. Dùng cấu hình Flyway, schema và thư mục migration của đúng bản sẽ triển khai. Xác minh checksum đã áp dụng là 299688938 và sai lệch version duy nhất là V2. Báo cáo validate cũng có thể nêu migration lặp lại về chuẩn hóa tên sản phẩm đang chờ chạy lại.

Sau khi đối chiếu, người triển khai chạy Flyway repair một lần với cấu hình đã kiểm tra, rồi migrate và validate. Xác minh repair chỉ cập nhật checksum V2, không xóa hay đánh dấu migration nào là đã xóa. Nếu xuất hiện sai lệch khác, dừng để đối chiếu lịch sử migration. Migration lặp lại giữ ID sản phẩm, SKU, ảnh và liên kết đơn hàng, đồng thời cập nhật đường dẫn và nội dung mẫu hiển thị.
