# Duyệt thư viện ảnh NutriDaLat

Bộ thư viện có **63 sản phẩm, 128 quy cách và 384 góc ảnh**. 30 góc thuộc pilot V3 đã được Cường duyệt. 354 góc mới có trạng thái `generated` sau kiểm tra nội bộ. 896 WebP trong manifest gồm 384 ảnh chính, 384 thumbnail và 128 hero tách nền. Toàn bộ là minh họa AI của đồ án.

## Bảng ảnh và kiểm tra từng nhóm

- **Trà Đà Lạt** · 13 sản phẩm, 26 quy cách, 78 góc. [Bảng ảnh](catalog-tra-da-lat.jpg) · [QA](qa-tra-da-lat.md)
- **Cà phê Cầu Đất** · 12 sản phẩm, 24 quy cách, 72 góc. [Bảng ảnh](catalog-ca-phe-cau-dat.jpg) · [QA](qa-ca-phe-cau-dat.md)
- **Matcha và sản phẩm liên quan** · 12 sản phẩm, 24 quy cách, 72 góc. [Bảng ảnh](catalog-matcha.jpg) · [QA](qa-matcha.md)
- **Trái cây sấy và mứt** · 14 sản phẩm, 30 quy cách, 90 góc. [Bảng ảnh](catalog-trai-cay-say-mut.jpg) · [QA](qa-trai-cay-say-mut.md)
- **Hạt dinh dưỡng** · 12 sản phẩm, 24 quy cách, 72 góc. [Bảng ảnh](catalog-hat.jpg) · [QA](qa-hat.md)

Các lô tiến hành theo từng nhóm, kiểm bảng ảnh khi hoàn thành một nhóm. Đợt tạo thư viện dùng bốn lượt ImageGen bổ sung cho các tấm mẫu bao bì. Các góc ảnh thành phẩm được kết xuất bằng script. 896 WebP hoạt động chiếm 31.704.786 byte và tệp lớn nhất 228.646 byte. 70 WebP của V2 vẫn có nguyên đường dẫn để đối chiếu.

## Kiểm tra local và điểm tích hợp

- [Cổng 1573](http://localhost:1573/) phục vụ đúng MIME WebP và nội dung khớp SHA-256 cho cả 896 đường dẫn. Frontend build thành công và Vitest đạt 7/7.
- Trong Chrome đã đưa đường dẫn ảnh vào phản hồi thử của API chi tiết ở 5 sản phẩm, mỗi nhóm một sản phẩm. Trang hiển thị ảnh chính và đổi được cả hai ảnh còn lại khi nhấn thumbnail. Kiểm ở 390 px và 1440 px. Phép kiểm chỉ tồn tại trong phiên thử trình duyệt, dữ liệu mà khách xem vẫn giữ nguyên.
- Khi gắn ảnh trong dữ liệu thật, danh sách dùng `anhDaiDien`, còn gallery dùng `danhSachAnh[].objectKey`, `laAnhDaiDien` và thứ tự ảnh. Dải ngang dùng `anhBaoBiTheoSanPham`, kệ dùng `baoBiTheoNhom`. Ảnh của biến thể là đường dẫn riêng trong manifest. API hiện có gallery theo sản phẩm, nên đổi gallery theo SKU cần điểm nối bổ sung nếu nhóm muốn hành vi đó. Giao diện cần nhãn “Ảnh minh họa AI” cạnh ảnh dùng. [Gallery chi tiết](../../frontend/src/views/ChiTietSanPham.vue) · [Ánh xạ của dải và kệ](../../frontend/src/utils/baoBi.js)
- Đối chiếu với API local thấy đủ 59 slug có sẵn. Bốn mặt hàng mới trong kế hoạch ảnh chưa có bản ghi bán hàng. 23 quy cách đề xuất đã có ảnh để duyệt hình ảnh. Việc tạo ảnh giữ nguyên dữ liệu sản phẩm, tồn kho và giá hiện hành.

[Mẫu tổng quan](tong-quan.jpg) · [Manifest JSON](../../frontend/public/products/manifest.json) · [Manifest CSV](../../frontend/public/products/manifest.csv)
