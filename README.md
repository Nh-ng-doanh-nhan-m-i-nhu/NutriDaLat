
# NutriDaLat

**Quà tặng & Đặc sản Đà Lạt**

*Cao nguyên trong từng món quà*

NutriDaLat là đồ án tốt nghiệp của nhóm 5 sinh viên, tập trung xây dựng website thương mại điện tử chuyên kinh doanh đặc sản Đà Lạt đóng gói.

Dự án hướng đến việc xây dựng một hệ thống có khả năng triển khai thực tế, hỗ trợ khách hàng mua sắm thuận tiện và giúp doanh nghiệp quản lý hoạt động kinh doanh hiệu quả.

## 1. Mục tiêu dự án

- Xây dựng website thương mại điện tử responsive.
- Cho phép khách hàng đặt hàng mà không cần đăng ký tài khoản.
- Hỗ trợ thanh toán COD.
- Quản lý sản phẩm, biến thể, đơn hàng và nội dung website.
- Xây dựng hệ thống quản trị có xác thực và phân quyền.
- Đảm bảo bảo mật thông tin và dữ liệu khách hàng.
- Tổ chức mã nguồn rõ ràng, dễ mở rộng và bảo trì.

## 2. Nhóm sản phẩm

NutriDaLat kinh doanh 5 nhóm sản phẩm chính:

1. Trà Đà Lạt.
2. Cà phê Cầu Đất và các dòng cà phê.
3. Bột Matcha và sản phẩm liên quan.
4. Trái cây sấy, hồng treo gió và mứt.
5. Hạt dinh dưỡng như mắc ca và hạt điều.

## 3. Công nghệ sử dụng

### Frontend

- Vue 3
- Vite
- JavaScript
- Vue Router
- Pinia
- Bootstrap 5
- Lucide Vue Next
- CSS tùy chỉnh
- Font Be Vietnam Pro

### Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- REST API
- Maven

### Database

- PostgreSQL
- Supabase
- Flyway Migration

### Quản lý mã nguồn

- Git
- GitHub
- Pull Request
- Code Review

## 4. Kiến trúc hệ thống

Hệ thống được tổ chức theo ba thành phần:

Frontend (Vue 3)
        |
        | REST API / HTTPS
        v
Backend (Spring Boot)
        |
        | JPA / Hibernate
        v
Database (Supabase PostgreSQL)

Backend chịu trách nhiệm xử lý nghiệp vụ, kiểm tra dữ liệu, xác thực và phân quyền.

Frontend không kết nối trực tiếp đến database.

## 5. Nhóm người dùng

### Khách hàng

- Xem, tìm kiếm và lọc sản phẩm.
- Xem chi tiết sản phẩm và biến thể.
- Quản lý giỏ hàng.
- Đặt hàng COD không cần tài khoản.
- Tra cứu đơn hàng sau khi xác minh.
- Gửi liên hệ và đánh giá khi đủ điều kiện.

### Nhân viên

- Đăng nhập, đăng xuất.
- Quản lý thông tin cá nhân.
- Quản lý sản phẩm, danh mục, biến thể và đơn hàng theo quyền được cấp.
- Xử lý liên hệ theo quyền.

### Admin

- Quản lý tài khoản nội bộ và phân quyền.
- Quản lý sản phẩm và đơn hàng.
- Quản lý bài viết, banner và nội dung trang chủ.
- Quản lý đánh giá và liên hệ.
- Xem báo cáo và nhật ký hoạt động.

## 6. Yêu cầu bảo mật

Dự án định hướng áp dụng:

- Xác thực nhân viên và Admin bằng Spring Security.
- Phân quyền theo vai trò và quyền nghiệp vụ.
- Băm mật khẩu bằng thuật toán an toàn.
- Kiểm tra quyền truy cập tại Backend.
- Validation dữ liệu đầu vào.
- Phòng chống SQL Injection, XSS và CSRF.
- Bảo vệ thông tin cá nhân của khách hàng.
- Xác minh quyền truy cập thông tin đơn hàng.
- Kiểm tra giá bán và tồn kho tại Backend.
- Quản lý secrets qua biến môi trường hoặc dịch vụ cấu hình an toàn.
- Không lưu mật khẩu database trong Frontend.
- Ghi nhật ký các hoạt động quản trị quan trọng.
- Kiểm thử bảo mật và kiểm tra phân quyền.

Các biện pháp trên là yêu cầu thiết kế và triển khai, không phải xác nhận rằng chúng đã được hoàn thành.

## 7. Cấu trúc dự án dự kiến

NutriDaLat/
├── frontend/
├── backend/
├── docs/
├── .gitignore
└── README.md

Các thư mục frontend, backend và docs sẽ được tạo trong các giai đoạn tiếp theo.

## 8. Quy tắc đặt tên

- Vue Component: PascalCase tiếng Việt không dấu.
- Biến và hàm JavaScript: camelCase tiếng Việt không dấu.
- Database: snake_case tiếng Việt không dấu.
- URL: kebab-case.
- Giữ nguyên các tên chuẩn của công nghệ.

Ví dụ:

- TrangChu.vue
- ChiTietSanPham.vue
- danhSachSanPham
- bien_the_san_pham
- /tra-cuu-don-hang

## 9. Quy trình Git

Các nhánh sử dụng:

- main: phiên bản ổn định.
- develop: nhánh tích hợp.
- feature/*: phát triển chức năng.
- fix/*: sửa lỗi.
- docs/*: cập nhật tài liệu.
- chore/*: cấu hình và bảo trì.

Quy trình đề xuất:

1. Tạo nhánh mới từ develop.
2. Thực hiện thay đổi.
3. Commit với thông điệp rõ ràng.
4. Push nhánh lên GitHub.
5. Tạo Pull Request vào develop.
6. Nhờ thành viên khác review.
7. Kiểm thử và squash merge.
8. Tích hợp vào main khi đạt yêu cầu phát hành.

Lưu ý: Repository Private hiện chưa được GitHub thực thi Ruleset bảo vệ nhánh trên gói đang sử dụng. Quy trình review hiện là quy ước bắt buộc của nhóm.

## 10. Thiết kế giao diện

Logo, favicon và quy tắc hiển thị nằm trong [quy chuẩn logo website](docs/06-giao-dien/logo-website.md). Bảng màu giao diện dưới đây dùng cho các thành phần của website.

### Màu giao diện

- Xanh thông: #203F32
- Xanh đồi: #55715C
- Nâu đất: #92502E
- Vàng nắng: #BA7A48
- Kem: #FAF5EA
- Xanh đồi sáng: #A9BC9F
- Vàng sáng: #EDB781
- Chữ chính: #1A3429
- Viền: #DFE5DC
- Trắng: #FFFFFF

Font chữ chính: Be Vietnam Pro.

Phong cách: Tự nhiên, tinh tế, hiện đại và mang bản sắc Đà Lạt.

## 11. Thành viên thực hiện

Dự án được thực hiện bởi nhóm 5 sinh viên.

Hiện có 4 thành viên tham gia GitHub Organization. Thành viên thứ 5 sẽ được bổ sung sau.

Vai trò và nhiệm vụ cụ thể sẽ được cập nhật trong tài liệu phân công chính thức.

## 12. Trạng thái phát triển

Dự án đang trong giai đoạn thiết lập nền tảng và chuẩn hóa tài liệu.

Đã thực hiện:
- Tạo GitHub Organization.
- Tạo repository Private.
- Tạo nhóm phát triển trên GitHub.
- Thiết lập nhánh main và develop.
- Thiết lập .gitignore.
- Cấu hình phương thức Pull Request.
- Tạo Ruleset protect-main (chưa được thực thi trên gói GitHub hiện tại).

Đang thực hiện:
- Chuẩn hóa tài liệu dự án.
- Thiết lập quy trình làm việc nhóm và bảo mật.

Chưa xác nhận hoàn thành:
- Khởi tạo Frontend và Backend mới.
- Thiết kế database và migrations.
- Phát triển chức năng nghiệp vụ.
- Kiểm thử hệ thống.
- Triển khai website.

---

**NutriDaLat – Cao nguyên trong từng món quà**

Đồ án tốt nghiệp | Nhóm 5 sinh viên
