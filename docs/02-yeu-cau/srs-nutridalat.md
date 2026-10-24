
# ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS)
# DỰ ÁN NUTRIDALAT

**Phiên bản:** 0.1  
**Trạng thái:** Bản dự thảo  
**Nhóm thực hiện:** 5 sinh viên  
**Tên hệ thống:** NutriDaLat  
**Slogan:** Tinh hoa Đà Lạt trong từng món quà  

---

## 1. GIỚI THIỆU

### 1.1. Mục đích tài liệu

Tài liệu Software Requirements Specification (SRS)
mô tả các yêu cầu chức năng, phi chức năng và quy tắc
nghiệp vụ của website thương mại điện tử NutriDaLat.

Tài liệu là cơ sở để:

- Phân tích và thống nhất yêu cầu hệ thống.
- Thiết kế kiến trúc và cơ sở dữ liệu.
- Thiết kế giao diện người dùng.
- Xây dựng Backend và REST API.
- Xây dựng kế hoạch và trường hợp kiểm thử.
- Đánh giá mức độ hoàn thành dự án.

### 1.2. Tổng quan hệ thống

NutriDaLat là website thương mại điện tử chuyên
kinh doanh đặc sản Đà Lạt đóng gói.

Hệ thống hỗ trợ khách hàng tìm kiếm, lựa chọn
và đặt mua sản phẩm trực tuyến.

Khách hàng không bắt buộc đăng ký hoặc đăng nhập
để thực hiện đặt hàng.

Nhân viên và Admin sử dụng hệ thống quản trị
để quản lý hoạt động kinh doanh theo quyền được cấp.

### 1.3. Phạm vi sản phẩm

Hệ thống kinh doanh 5 nhóm sản phẩm:

1. Trà Đà Lạt.
2. Cà phê Cầu Đất và các dòng cà phê.
3. Bột Matcha và sản phẩm liên quan.
4. Trái cây sấy, hồng treo gió và mứt.
5. Hạt dinh dưỡng như mắc ca và hạt điều.

Không bao gồm nhóm sản phẩm hộp quà.

### 1.4. Mục tiêu hệ thống

- Cung cấp trải nghiệm mua sắm trực tuyến thuận tiện.
- Hỗ trợ đặt hàng COD không cần tài khoản.
- Quản lý danh mục, sản phẩm và biến thể.
- Quản lý đơn hàng và trạng thái xử lý.
- Quản lý nội dung website.
- Cung cấp hệ thống quản trị có xác thực và phân quyền.
- Bảo vệ dữ liệu khách hàng và dữ liệu kinh doanh.
- Đảm bảo khả năng mở rộng và bảo trì.

### 1.5. Thuật ngữ

| Thuật ngữ | Ý nghĩa |
|---|---|
| SRS | Đặc tả yêu cầu phần mềm |
| Frontend | Giao diện tương tác với người dùng |
| Backend | Hệ thống xử lý nghiệp vụ |
| REST API | Giao diện trao đổi dữ liệu giữa các hệ thống |
| COD | Thanh toán khi nhận hàng |
| Admin | Người quản trị hệ thống |
| SKU | Mã định danh đơn vị sản phẩm hoặc biến thể |
| RBAC | Kiểm soát truy cập dựa trên vai trò |
| ORM | Ánh xạ đối tượng và cơ sở dữ liệu |
| Migration | Quản lý thay đổi cấu trúc cơ sở dữ liệu |

---

## 2. MÔ TẢ TỔNG QUAN

### 2.1. Kiến trúc hệ thống

Hệ thống gồm ba thành phần chính:

1. Frontend: Vue 3 và Vite.
2. Backend: Java Spring Boot.
3. Database: PostgreSQL trên Supabase.

Frontend giao tiếp với Backend thông qua REST API.

Backend xử lý logic nghiệp vụ, xác thực,
phân quyền và truy cập cơ sở dữ liệu.

Frontend không truy cập trực tiếp database.

### 2.2. Nhóm người sử dụng

#### 2.2.1. Khách hàng

Khách hàng có thể:

- Xem danh sách sản phẩm.
- Tìm kiếm và lọc sản phẩm.
- Xem chi tiết sản phẩm và biến thể.
- Thêm, cập nhật và xóa sản phẩm trong giỏ hàng.
- Đặt hàng COD không cần đăng nhập.
- Tùy chọn lưu thông tin giao hàng trên trình duyệt.
- Tra cứu đơn hàng sau khi xác minh phù hợp.
- Gửi liên hệ.
- Đánh giá sản phẩm khi đáp ứng điều kiện.

#### 2.2.2. Nhân viên

Nhân viên phải đăng nhập để sử dụng
các chức năng quản trị được cấp quyền.

Các chức năng có thể bao gồm:

- Quản lý thông tin cá nhân.
- Quản lý danh mục sản phẩm.
- Quản lý sản phẩm và biến thể.
- Quản lý đơn hàng.
- Xử lý liên hệ.

Phạm vi thao tác phụ thuộc vào quyền được cấp.

#### 2.2.3. Admin

Admin có các chức năng quản trị:

- Quản lý tài khoản nội bộ.
- Quản lý vai trò và phân quyền.
- Quản lý sản phẩm, biến thể và đơn hàng.
- Quản lý bài viết, banner và nội dung trang chủ.
- Quản lý đánh giá và liên hệ.
- Xem báo cáo.
- Theo dõi nhật ký hoạt động quản trị.

### 2.3. Môi trường công nghệ

#### Frontend

- Vue 3
- Vite
- JavaScript
- Vue Router
- Pinia
- Bootstrap 5
- Lucide Vue Next
- CSS tùy chỉnh
- Font Be Vietnam Pro

#### Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- Maven
- REST API

#### Database

- PostgreSQL
- Supabase
- Flyway

#### Quản lý mã nguồn

- Git
- GitHub
- Pull Request
- Code Review

### 2.4. Các nguyên tắc nghiệp vụ nền tảng

**BR-001:** Khách hàng có thể đặt hàng mà không cần
đăng ký hoặc đăng nhập.

**BR-002:** Phương thức thanh toán ban đầu là COD.

**BR-003:** Giá bán và tồn kho phải được kiểm tra
ở Backend trước khi xác nhận tạo đơn hàng.

**BR-004:** Thông tin đơn hàng riêng tư chỉ được
truy cập sau khi đáp ứng cơ chế xác minh phù hợp.

**BR-005:** Nhân viên và Admin phải được xác thực
trước khi truy cập các chức năng quản trị.

**BR-006:** Backend chịu trách nhiệm kiểm tra
quyền truy cập theo vai trò và quyền nghiệp vụ.

**BR-007:** Khách hàng chỉ được đánh giá sản phẩm
thuộc đơn hàng đã giao thành công và đã hoàn tất
xác minh người mua.

**BR-008:** Thời gian đánh giá phải thỏa mãn:

delivered_at <= now < delivered_at + 24 giờ

**BR-009:** Mỗi dòng sản phẩm của một đơn hàng
chỉ được tạo tối đa một đánh giá.

**BR-010:** Backend chịu trách nhiệm kiểm tra
toàn bộ điều kiện đánh giá.

### 2.5. Nguyên tắc bảo mật

- Mật khẩu tài khoản nội bộ phải được băm an toàn.
- API quản trị phải kiểm tra xác thực và phân quyền.
- Không tin tưởng dữ liệu giá từ Frontend.
- Không sử dụng localStorage làm căn cứ duy nhất
  để cho phép truy cập dữ liệu nhạy cảm.
- Không đưa thông tin kết nối database vào Frontend.
- Không commit mật khẩu hoặc khóa bí mật lên GitHub.
- Dữ liệu đầu vào phải được kiểm tra tại Backend.
- Các thao tác quan trọng cần được ghi nhật ký phù hợp.
- Các cơ chế bảo mật phải được kiểm thử trước triển khai.

---

## 3. YÊU CẦU CHỨC NĂNG

Chưa đặc tả trong phiên bản 0.1.

Các yêu cầu sẽ được bổ sung với mã FR-xxx.

## 4. YÊU CẦU PHI CHỨC NĂNG

Chưa đặc tả trong phiên bản 0.1.

Các yêu cầu sẽ được bổ sung với mã NFR-xxx.

## 5. YÊU CẦU BẢO MẬT CHI TIẾT

Chưa đặc tả trong phiên bản 0.1.

Các yêu cầu sẽ được bổ sung với mã SEC-xxx.

## 6. TIÊU CHÍ CHẤP NHẬN VÀ TRUY VẾT

Chưa đặc tả trong phiên bản 0.1.

Các tiêu chí sẽ được xây dựng sau khi thống nhất
yêu cầu chức năng và phi chức năng.

---

## LỊCH SỬ CẬP NHẬT

| Phiên bản | Nội dung | Trạng thái |
|---|---|---|
| 0.1 | Giới thiệu, tổng quan và quy tắc nghiệp vụ nền tảng | Dự thảo |
