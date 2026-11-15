# NutriDaLat — Frontend Vue 3 (giai đoạn foundation)

Giao diện khách hàng theo SRS V2.1 REV2 và Design System NutriDaLat, **chưa phải website thương mại điện tử có thể tiếp nhận đơn thật**.

## Chạy trên Windows / VS Code

Yêu cầu Node.js >= 20.19. Tại thư mục repository:

```powershell
cd frontend
npm install
npm run test
npm run build
npm run dev
```

Truy cập http://localhost:5173/

Công nghệ: Vue 3, Vite, JavaScript, Vue Router, Pinia, Bootstrap 5, Lucide Vue Next, CSS riêng, Be Vietnam Pro.

## Phạm vi đã có trong source

- Trang chủ responsive và 5 nhóm sản phẩm (không có nhóm hộp quà).
- Danh sách sản phẩm mẫu, tìm kiếm tiếng Việt không dấu, bộ lọc danh mục, sắp xếp và phân trang.
- Chi tiết sản phẩm, lựa chọn biến thể, giỏ hàng Pinia lưu **chỉ ID biến thể và số lượng** ở localStorage.
- Trang thanh toán COD và tra cứu đơn **chủ động khóa nhập/gửi** cho đến khi Backend cung cấp API và cơ chế xác minh bảo mật.

## Giới hạn quan trọng

Dữ liệu sản phẩm, giá và mô tả ở `src/data/duLieuMau.js` chỉ nhằm kiểm thử giao diện. Không có dữ liệu tồn kho, ảnh có bản quyền, giao dịch thật, API báo giá vận chuyển hoặc tạo đơn COD. Không lưu PII và không chứa bí mật ở frontend.

Khi xây Backend, cần thống nhất API contract trước khi thay dữ liệu mẫu; Backend phải kiểm tra lại giá, tồn kho, quote 15 phút, tổng COD và quyền tra cứu từng đơn. Chưa có giao diện nhân viên/Admin, test E2E hay xác nhận sản phẩm ngoài thực tế.

## Chạy thử/ghi nhận bằng chứng

`npm run test` kiểm tra tính nhất quán dữ liệu mẫu; `npm run build` kiểm tra bundle. GitHub Actions `Frontend CI` chạy hai bước trên PR. Không đánh dấu PASS nếu log chưa chứng minh.
