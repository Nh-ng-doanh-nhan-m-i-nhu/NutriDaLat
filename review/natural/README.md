# NutriDaLat · Bộ ảnh ánh sáng tự nhiên

Cường đã chốt bộ 384 góc ảnh và nội dung nhãn cho 63 sản phẩm với 128 quy cách. Bản dùng chung của nhóm ở commit `2ac7f50`, gồm ảnh, tên rút gọn, logo NutriDaLat và khối lượng trên nhãn.

![Ảnh đại diện của năm nhóm](tong-quan.jpg)

Bộ ảnh minh họa AI cho đồ án gồm 63 sản phẩm, 128 quy cách và 384 góc ảnh. Nhãn ghép từ logo SVG NutriDaLat hiện có, tên rút gọn và khối lượng trong danh mục đã duyệt. Hai ảnh chính Culi Arabica 250 g và mứt dâu tây 280 g giữ nguyên tệp đã duyệt. 382 góc còn lại đã qua rà soát nội bộ.

## Bảng ảnh và rà soát theo nhóm

- [Trà Đà Lạt · 78 góc](qa-tra-da-lat.md)
- [Cà phê Cầu Đất · 72 góc](qa-ca-phe-cau-dat.md)
- [Matcha · 72 góc](qa-matcha.md)
- [Trái cây sấy và mứt · 90 góc](qa-trai-cay-say-mut.md)
- [Hạt · 72 góc](qa-hat.md)

## Kết quả kiểm của bộ đã chốt ban đầu

- Đã giải mã ảnh, kiểm 896 WebP hiện hành và đối chiếu kích thước, dung lượng, SHA-256 trên cổng 1573. Một góc có WebP 1.600 px và thumbnail 600 px. Mỗi quy cách có một ảnh tách nền.
- Tệp WebP lớn nhất là 228.646 byte. Bộ đường dẫn hiện hành dùng 51.230.878 byte. Phần mới bổ sung 780 WebP và 41.760.044 byte.
- Đã đối chiếu 896 WebP nền kem với SHA-256 cũ. Mỗi đường dẫn cũ có trong `studioFiles`. 116 ảnh tách nền được dùng chung cho hai bộ. Có 396 tệp master mới 2.000 × 2.000 px lưu ngoài ứng dụng.
- API danh mục local trả về 74 sản phẩm. 59 slug hiện có trong thư viện đều khớp API. Bốn sản phẩm đề xuất chỉ có ảnh.
## Ảnh bổ sung cho danh mục đang bán

Các ảnh bổ sung gồm 93 góc cho 31 SKU. Trong số này, 15 sản phẩm lần đầu có bộ ảnh và hai sản phẩm có thêm ảnh cho quy cách mới được đối chiếu. Mỗi SKU có chính diện, góc nghiêng, cận nhãn và ảnh tách nền. Trà thảo mộc ghi “20 túi lọc” theo dữ liệu hiện có. Hai SKU khoai lang mật dùng mẫu túi bạc để minh họa kiểu đóng gói.

- [Trà · 15 góc](anh-bo-sung/tra-da-lat.jpg)
- [Cà phê · 15 góc](anh-bo-sung/ca-phe-cau-dat.jpg)
- [Matcha · 12 góc](anh-bo-sung/matcha.jpg)
- [Trái cây sấy và mứt · 36 góc](anh-bo-sung/trai-cay-say-mut.jpg)
- [Hạt · 15 góc](anh-bo-sung/hat.jpg)

## Tích hợp cửa hàng local

- Danh mục local có 74 sản phẩm và 136 SKU khớp ảnh theo slug và SKU. Vite đọc manifest để đưa đường dẫn ảnh vào frontend. Danh mục và giá lấy từ API.
- Kệ trang chủ dùng năm ảnh tách nền. Danh mục đầy đủ tải ảnh của cả 74 thẻ sản phẩm. Đã xác minh 1.113 WebP trên cổng 1573 theo SHA-256 và mở ba góc ảnh của tám SKU bổ sung trên Chrome.
- Chrome mở ba góc ảnh trên năm trang chi tiết ở độ rộng 390 px hoặc 1.440 px. Đổi quy cách làm mới ảnh chính theo SKU. Giỏ hàng và phần tóm tắt đặt hàng đọc đúng ảnh của SKU đã chọn, kể cả với giỏ lưu trước khi có ảnh.
- Chế độ giảm chuyển động hiển thị danh sách ở dạng lưới. Các màn hình có ảnh từ thư viện đều ghi “Ảnh minh họa AI”.
- Bốn sản phẩm đề xuất vẫn có ảnh trong thư viện. Chúng cần bản ghi sản phẩm để có thể đặt mua.

## Bộ tem cao nguyên áp dụng toàn thư viện

Thư viện hoàn tất 477 góc ảnh cho 159 quy cách của 78 sản phẩm. Ảnh chính, góc nghiêng, ảnh cận nhãn, thumbnail và bản tách nền đều dùng tem đã duyệt. Tên ngắn, quy cách và khối lượng lấy theo từng dòng danh mục. Năm mẫu được duyệt trước được giữ đúng tệp ảnh.

- [Trà Đà Lạt · 15 sản phẩm](tem-phat-hanh/tra-da-lat.jpg)
- [Cà phê Cầu Đất · 15 sản phẩm](tem-phat-hanh/ca-phe-cau-dat.jpg)
- [Matcha và các dòng liên quan · 14 sản phẩm](tem-phat-hanh/matcha.jpg)
- [Trái cây sấy và mứt · 20 sản phẩm](tem-phat-hanh/trai-cay-say-mut.jpg)
- [Hạt · 14 sản phẩm](tem-phat-hanh/hat.jpg)

Bản tích hợp đưa bộ ảnh và các điểm hiển thị ảnh vào trang chủ, danh mục, trang chi tiết, giỏ hàng và tóm tắt thanh toán. Các thay đổi tại giỏ hàng và thanh toán chỉ nối đường dẫn ảnh theo SKU. Giá, kho, phương thức thanh toán và danh sách mặt hàng lấy theo dữ liệu của dự án. Bốn mặt hàng đề xuất nằm trong thư viện ảnh.

## Tái tạo

Mẫu bao bì nền kem và ảnh pilot V3 là đầu vào của bộ mới. Bốn lượt tạo ảnh ở đợt này cung cấp tấm nền, hai tấm mẫu hũ trong và tấm góc nghiêng của hai ảnh duyệt. Tên và khối lượng trên nhãn ghép bằng Pillow theo tọa độ mặt bao bì. Dùng `natural-catalog.py` với một nhóm mỗi lần. Script nhận thư mục ảnh công khai, đầu vào thư viện nền kem, thư mục bối cảnh mới có `studio-manifest.json`, thư mục ảnh duyệt, thư mục xuất master và đầu vào pilot V3. Tệp đã tạo sẽ được kiểm lại khi chạy tiếp.

- [Lệnh và tùy chọn](../../tools/product-images/natural-catalog.py)
- [Prompt đã dùng](../../tools/product-images/natural-prompts.md)
- [Mẫu bao bì, tọa độ nhãn và ảnh duyệt](../../tools/product-images/natural-templates.json)
- [Manifest JSON](../../frontend/public/products/manifest.json)
- [Danh mục SKU CSV](../../frontend/public/products/manifest.csv)
