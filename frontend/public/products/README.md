# Thư viện ảnh sản phẩm NutriDaLat

Cường đã chốt bộ 384 góc ảnh và nội dung nhãn cho 63 sản phẩm với 128 quy cách. Bản dùng chung của nhóm ở commit `2ac7f50`, gồm ảnh, tên rút gọn, logo NutriDaLat và khối lượng trên nhãn.

Ảnh minh họa AI cho đồ án. Bao bì và sản phẩm trong ảnh là hư cấu. Ảnh không xác nhận xuất xứ, cơ sở sản xuất hoặc chứng nhận.

## Bộ ảnh ánh sáng tự nhiên

Manifest hiện trỏ đến bộ ảnh có ánh sáng cửa sổ, mặt bàn gỗ hoặc đá và kèm ảnh cận nhãn theo từng quy cách. Tên rút gọn, logo NutriDaLat và khối lượng vẫn lấy từ danh mục. Hai tệp ảnh chính Culi Arabica 250 g và mứt dâu tây 280 g từng được duyệt giữ tại đường dẫn gốc. Bản tem thử dùng lại bối cảnh và bao bì của hai mẫu.

Các loại mứt và hạt phù hợp dùng mẫu hũ trong nhìn thấy đúng nguyên liệu. Những quy cách còn lại dùng bao bì đã kiểm ở thư viện nền kem, ghép vào bối cảnh ánh sáng cửa sổ tạo từ ImageGen. Bộ ảnh là minh họa cho đồ án.

Các đường dẫn nền trơn đã duyệt trước đây nằm ở `studioFiles` của từng dòng manifest. `files` chứa ảnh đang chọn cho bộ thư viện. Hero tách nền của dạng bao bì giữ nguyên được dùng lại, các hũ thay mẫu và hai ảnh đã duyệt có bản tách nền riêng. [Bảng ảnh và kết quả kiểm](../../../review/natural/README.md)

## Nội dung

Bản đã chốt đầu tiên có 63 sản phẩm và 128 quy cách. Sau khi đối chiếu danh mục đang bán, thư viện có 78 sản phẩm và 159 quy cách, gồm cả bốn sản phẩm đề xuất. Mỗi quy cách có chính diện, góc nghiêng, cận nhãn, ba thumbnail và một bản tách nền. Manifest giữ dấu vết tạo ảnh. Hai ảnh được duyệt riêng ở lượt xem mẫu lưu trạng thái `approved` trong `originalLabel`. Các ảnh tem thử có trạng thái `generated`. 30 ảnh pilot V3 nền kem đã duyệt và bản V2 vẫn có thể mở ở đường dẫn lưu trước đây.

- `manifest.json` chứa file, thumbnail, cutout, tên trên nhãn, tên gốc, slug, SKU, khối lượng, trạng thái và SHA-256.
- `manifest.csv` dùng để lọc và đối chiếu ảnh theo nhóm, tên và SKU.
- Bốn sản phẩm đánh dấu `new` mới có ảnh và quy cách đề xuất. Việc tạo ảnh không thêm mặt hàng hoặc quy cách vào cơ sở dữ liệu bán hàng.

## Cách tạo bộ ảnh nền kem

Dùng các tấm bao bì trống do ImageGen tạo, chọn theo chất liệu và dạng đóng gói trong quy cách. Ghép nguyên logo SVG NutriDaLat vào mặt nhãn và in tên ngắn cùng khối lượng bằng Cambria và Segoe UI. Dùng hai góc ảnh của mẫu tương ứng và chụp cận nhãn để khách đọc rõ. Điều này tránh sử dụng hình nguyên liệu của SKU khác. Mẫu pilot vẫn có góc cùng nguyên liệu đã duyệt. Các ảnh nền kem dùng `#FAF5EA` của bộ nhận diện. [Prompt mẫu bao bì](../../../tools/product-images/catalog-prompts.md) · [Tọa độ và loại bao bì](../../../tools/product-images/catalog-templates.json)

Master 2.000 × 2.000 px lưu ngoài app. Chúng được dựng từ các tấm mẫu gốc rồi ghép chữ và logo ở cỡ xuất. Các WebP công khai là 1.600 px và thumbnail 600 px, giới hạn 250 KB mỗi tệp. [Kết quả theo nhóm](../../../review/catalog/README.md)

## Chạy lại theo từng nhóm

Đặt `catalog-templates.json`, `logo-nutridalat.png` và thư mục `nguon/` trong thư mục làm việc cho pipeline. Tạo PNG logo bằng `render-logo.cjs` từ gốc repo bằng SVG chính thức. Chuẩn bị manifest từ danh mục đã duyệt để giữ các trường `plannedFile` của ảnh cần tạo.

Dùng Python với Pillow và NumPy để chạy `tools/product-images/catalog.py <nhóm> --assets <thư_mục_làm_việc>`. Các nhóm là `tra-da-lat`, `ca-phe-cau-dat`, `matcha`, `trai-cay-say-mut` và `hat`. Mỗi lô sinh tối đa chín góc chính. Script tiếp tục từ các tệp đã có, kiểm lại từng ảnh và ghi bảng ảnh, số liệu QA theo nhóm. Thư mục `masters/` và file kiểm tra nằm trong thư mục làm việc, bên ngoài mã phục vụ khách hàng.

## Ảnh bổ sung cho danh mục đang bán

31 SKU bổ sung có trường `photoBatch` bằng `sku-coverage` trong JSON. Mỗi mục lưu mẫu bao bì, tên nhãn, quy cách, đường dẫn, dung lượng và SHA-256. Có thể chạy lại `natural-catalog.py` theo từng nhóm từ manifest. Khi thêm một lô quy cách mới, dùng `--extra-plan` với các mục cùng cấu trúc manifest trước khi tạo ảnh. Ảnh đã duyệt nền kem có đường dẫn riêng ở các mục từng xuất từ bộ nền kem.

## Tem Cao nguyên trong từng món quà

Toàn bộ 78 sản phẩm và 159 quy cách trong thư viện dùng tem đã duyệt. 74 sản phẩm và 136 SKU hiện có trong cửa hàng. Bộ tem dùng chung hình đồi và bảng màu NutriDaLat. Minh họa nguyên liệu được chọn theo tên sản phẩm, còn cảnh đồi thông dùng cho những món không có minh họa riêng. Hộp và hũ có mặt tem rộng dùng bố cục ngang. Gói có mặt tem hẹp dùng bố cục dọc. Quy cách và khối lượng lấy từ danh mục.

477 góc ảnh hiện hành có hậu tố `tem-03`. `previousLabel` lưu bản liền trước và `originalLabel` lưu bản gốc ở những góc đã qua nhiều lượt thiết kế. Dùng `natural-catalog.py <nhóm> ... --label-products <slug>` để tái tạo tem theo từng sản phẩm. [Tem trên ảnh bao bì](../../../review/natural/tem-cao-nguyen.jpg) · [Bảng ảnh của cả năm nhóm](../../../review/natural/README.md)

## Cửa hàng local

Vite phục vụ tệp ở URL `/products/` và đọc manifest để tạo danh sách ảnh dùng trên cửa hàng. Trang chủ, danh mục và dải ngang chọn ảnh đại diện theo slug. Trang chi tiết, giỏ hàng và tóm tắt thanh toán chọn ảnh theo SKU. Kệ trang chủ lấy ảnh tách nền cho năm nhóm. Ảnh trong thư viện hiển thị cùng ghi chú “Ảnh minh họa AI”. Bốn sản phẩm đề xuất vẫn nằm trong thư viện ảnh. [Kết quả tích hợp](../../../review/natural/README.md)
