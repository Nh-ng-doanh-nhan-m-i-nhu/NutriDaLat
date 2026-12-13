# QA bộ pilot NutriDaLat

**Trạng thái** · Có đủ 30 góc ảnh của 5 sản phẩm, 10 quy cách. Ảnh ở trạng thái `pilot` chờ Cường duyệt. Toàn bộ là minh họa AI của đồ án.

## Kiểm tra đã chạy

- Mở đủ 30 ảnh chính và kiểm tra trực quan qua năm bảng duyệt. Logo ghép từ SVG gốc, phần tên và khối lượng đọc đúng, bao bì và nguyên liệu phù hợp với nhãn trong bản thử. Các mẫu đồng nhất về ánh sáng, nền kem và bóng sát mặt sàn. Không thấy chữ thừa, QR hoặc dấu chứng nhận trong ảnh xuất cuối.
- Script kiểm tra dấu tiếng Việt bằng việc dò ký tự thiếu trong font, và đối chiếu tên, SKU, khối lượng với CSV trước khi ghi manifest. Năm cặp trọng lượng đã so là atisô 40/100 g, Arabica 250/500 g, matcha 100/250 g, hồng 250/500 g và mắc ca 200/400 g.
- Giải mã đủ 70 WebP. Tất cả 30 ảnh chính và 10 cutout là 1.600 × 1.600 px. Cả 30 thumbnail là 600 × 600 px. 10 cutout có kênh alpha đầy đủ. Tổng WebP 2.760.996 byte, ảnh lớn nhất 154.430 byte. Manifest kèm SHA-256 và số byte theo tệp.
- 40 master v2 có kích thước 2.000 × 2.000 px. Gồm 30 bố cục nền kem và 10 hero alpha. Các tấm mẫu ImageGen gốc có khung 2.172 × 724 px chia thành ba bố cục. Ảnh master tăng độ phân giải của bao bì khi ghép và raster chữ trực tiếp ở cỡ xuất.
- Lượt này dùng năm lần ImageGen, mỗi lần cho một tấm mẫu bao bì. Hai cỡ theo từng sản phẩm và ảnh dẫn xuất tạo bằng script. Các lô thư viện ngoài pilot vẫn chờ duyệt.

## Lỗi đã sửa trên bản nháp

- `tra-da-lat/tra-atiso-tui-loc-thuong-hang/hop-40g/*` và `hop-100g/*` trước lần xuất đầu · Phông serif ban đầu thiếu glyph trong chữ “lọc”. Đã thay bằng Cambria và kiểm tra lại dấu trên sáu bố cục.
- Tệp WebP chưa có hậu tố `-v2` thuộc ba nhóm đầu · Khung nhãn cố định làm tỷ lệ logo bị co dọc hoặc ngang. Đã giữ tỷ lệ theo kích thước thật của mặt nhãn trên 18 ảnh và chuyển 42 tệp WebP nháp ra khỏi thư mục public. V2 là bản để duyệt.
- Khi xuất cutout master cà phê, đường dẫn Windows quá dài. Đã chuyển master vào thư mục ngắn hơn và chạy lại các bước báo lỗi. Kết quả v2 được kiểm tra đủ theo số lượng ở trên.

## Bảng duyệt theo nhóm

- [Trà atisô túi lọc](pilot-tra-da-lat.jpg)
- [Arabica rang mộc](pilot-ca-phe-cau-dat.jpg)
- [Matcha nguyên chất](pilot-matcha.jpg)
- [Hồng treo gió](pilot-trai-cay-say-mut.jpg)
- [Nhân mắc ca sấy mộc](pilot-hat.jpg)

Các đường dẫn mới đã trả HTTP 200 và MIME image/webp cho cả 70 tệp tại localhost:1573. Cửa hàng và API danh mục demo cùng hoạt động.
