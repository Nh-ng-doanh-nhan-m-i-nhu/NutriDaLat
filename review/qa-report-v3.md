# QA bộ pilot V3 NutriDaLat

Ảnh minh họa AI cho đồ án. Bản chỉnh giữ đúng 5 sản phẩm, 10 SKU và khối lượng trong pilot. Hai cỡ dùng bố cục bao bì riêng, cùng tỷ lệ xuất bên trong từng nhóm. Ảnh vẫn chờ Cường duyệt.

## Ảnh đã kiểm tra

- [Trà atisô túi lọc · 40 g và 100 g](pilot-tra-da-lat-v3.jpg)
- [Arabica rang mộc · 250 g hạt và 500 g bột](pilot-ca-phe-cau-dat-v3.jpg)
- [Matcha nguyên chất · 100 g và 250 g](pilot-matcha-v3.jpg)
- [Hồng treo gió · 250 g và 500 g](pilot-trai-cay-say-mut-v3.jpg)
- [Nhân mắc ca sấy mộc · 200 g và 400 g](pilot-hat-v3.jpg)

Đã xem 30 bố cục và rà tên, logo, khối lượng, tỷ lệ tương đối của hai quy cách, nét cấu tạo bao bì, nguyên liệu và phần nhãn bị che. Tên tiếng Việt và khối lượng được ghép từ dữ liệu đã duyệt. Logo lấy từ chính SVG NutriDaLat. Trong các ảnh cuối không phát hiện nhãn ngoài yêu cầu, mã QR hoặc chứng nhận.

## Thông số đã kiểm

- 30 WebP chính và 10 hero alpha có cạnh 1.600 px. 30 thumbnail có cạnh 600 px. 70 WebP V3 chiếm 3.140.234 byte, lớn nhất 228.646 byte. Đã kiểm giải mã, alpha, màu góc nền, SHA-256 và đường dẫn manifest trên đủ 70 tệp.
- 40 master V3 đã mở được ở 2.000 × 2.000 px. Tấm mẫu ImageGen gốc mỗi nhóm là 1.536 × 1.024 px, chia sáu bố cục. Master nội suy mỗi ô, còn chữ và logo được ghép trực tiếp ở khổ xuất.
- 5 lần dùng ImageGen cho 5 tấm mẫu. Không có số liệu tín dụng hoặc chi phí trong phản hồi công cụ.
- Đã sửa alpha sát biên của tấm mẫu ở các ô có giá trị 1 và 254. 10 hero xuất cuối có cả vùng trong suốt và phần bao bì đục. Đã xuất lại ảnh xem nhóm hạt bằng script trong repo và so SHA-256 trùng với bản đã duyệt kỹ thuật.
- Cả 70 URL V3 trả HTTP 200, MIME `image/webp` tại cổng 1573. Trang chủ và API demo hoạt động, đủ 74 sản phẩm. Build frontend thành công.

Bản V2 vẫn có đủ 70 WebP. Lần này cập nhật thư viện ảnh, chưa gắn các ảnh vào màn hình mua hàng. 354 bố cục thuộc các lô sau vẫn chờ duyệt kiểu bao bì.
