
# TỔNG QUAN DỰ ÁN NUTRIDALAT

**Phiên bản:** 0.1  
**Trạng thái:** Dự thảo, chờ nhóm xác nhận  
**Loại dự án:** Đồ án tốt nghiệp  
**Quy mô nhóm:** 5 sinh viên

## 1. Giới thiệu dự án

NutriDaLat là website thương mại điện tử chuyên kinh doanh
đặc sản Đà Lạt đóng gói.

Slogan: Tinh hoa Đà Lạt trong từng món quà.

Dự án hướng đến việc xây dựng một hệ thống có khả năng
triển khai thực tế, hỗ trợ khách hàng mua sắm trực tuyến
và hỗ trợ doanh nghiệp quản lý hoạt động kinh doanh.

## 2. Mục tiêu

- Xây dựng website responsive trên desktop, tablet và mobile.
- Cung cấp chức năng tìm kiếm và mua sắm sản phẩm.
- Cho phép đặt hàng COD không cần tài khoản khách hàng.
- Quản lý danh mục, sản phẩm và biến thể sản phẩm.
- Quản lý đơn hàng và trạng thái xử lý.
- Cung cấp giao diện quản trị cho nhân viên và Admin.
- Xây dựng hệ thống xác thực, phân quyền và bảo vệ dữ liệu.
- Thiết kế hệ thống dễ bảo trì, mở rộng và triển khai.

## 3. Nhóm sản phẩm

NutriDaLat kinh doanh chính xác 5 nhóm sản phẩm:

1. Trà Đà Lạt.
2. Cà phê Cầu Đất và các dòng cà phê.
3. Bột Matcha và sản phẩm liên quan.
4. Trái cây sấy, hồng treo gió và mứt.
5. Hạt dinh dưỡng như mắc ca và hạt điều.

Không đưa nhóm hộp quà vào phạm vi dự án.

## 4. Nhóm người sử dụng

### 4.1. Khách hàng

- Xem và tìm kiếm sản phẩm.
- Lọc sản phẩm theo tiêu chí.
- Xem thông tin và biến thể sản phẩm.
- Quản lý giỏ hàng.
- Đặt hàng COD không cần đăng nhập.
- Tùy chọn lưu thông tin giao hàng trên trình duyệt.
- Tra cứu đơn hàng sau khi xác minh.
- Gửi liên hệ.
- Đánh giá sản phẩm khi đủ điều kiện.

### 4.2. Nhân viên

- Đăng nhập và đăng xuất.
- Quản lý thông tin cá nhân.
- Quản lý danh mục, sản phẩm và biến thể theo quyền.
- Xử lý đơn hàng theo quyền được cấp.
- Quản lý liên hệ theo quyền.

### 4.3. Admin

- Quản lý tài khoản nhân viên và phân quyền.
- Quản lý sản phẩm và đơn hàng.
- Quản lý bài viết, banner và nội dung trang chủ.
- Quản lý đánh giá và liên hệ.
- Xem báo cáo.
- Theo dõi nhật ký hoạt động quản trị.

## 5. Phạm vi chức năng

### 5.1. Chức năng cốt lõi

- Hiển thị danh sách và chi tiết sản phẩm.
- Tìm kiếm và lọc sản phẩm.
- Quản lý giỏ hàng.
- Đặt hàng COD.
- Tra cứu đơn hàng có xác minh.
- Quản trị danh mục, sản phẩm và biến thể.
- Quản trị đơn hàng.
- Xác thực và phân quyền người dùng nội bộ.
- Quản lý nội dung website.
- Quản lý liên hệ và đánh giá sản phẩm.

### 5.2. Quy tắc đánh giá sản phẩm

Khách hàng chỉ được đánh giá khi:

- Sản phẩm thuộc đơn hàng đã giao thành công.
- Người mua đã hoàn tất xác minh.
- Thời điểm đánh giá nằm trong vòng 24 giờ sau giao hàng.
- Mỗi dòng sản phẩm của một đơn hàng chỉ có một đánh giá.

Backend chịu trách nhiệm kiểm tra các điều kiện trên.

### 5.3. Chức năng mở rộng

- Chatbot trả lời câu hỏi mẫu trong giai đoạn đầu.
- Tích hợp AI nâng cao nếu đủ thời gian và điều kiện.

## 6. Công nghệ sử dụng

### Frontend

- Vue 3, Vite, JavaScript.
- Vue Router, Pinia.
- Bootstrap 5, CSS tùy chỉnh.
- Lucide Vue Next.
- Font Be Vietnam Pro.

### Backend

- Java 21.
- Spring Boot.
- Spring Security.
- Spring Data JPA / Hibernate.
- REST API.
- Maven.

### Database

- PostgreSQL trên Supabase.
- Flyway Migration.

### Quản lý mã nguồn

- Git và GitHub.
- Feature branches.
- Pull Request và Code Review.

## 7. Kiến trúc tổng quan

Frontend Vue 3
    |
    | HTTPS / REST API
    v
Backend Spring Boot
    |
    | Spring Data JPA
    v
Supabase PostgreSQL

Frontend không kết nối trực tiếp với database.

Backend kiểm soát logic nghiệp vụ, xác thực, phân quyền,
validation và quyền truy cập dữ liệu.

## 8. Yêu cầu bảo mật

- Bảo vệ mật khẩu tài khoản nội bộ bằng thuật toán băm an toàn.
- Kiểm tra xác thực và phân quyền tại Backend.
- Xác minh quyền truy cập thông tin đơn hàng.
- Kiểm tra dữ liệu đầu vào và xử lý lỗi an toàn.
- Phòng chống SQL Injection, XSS và CSRF.
- Kiểm tra giá bán và tồn kho tại Backend.
- Bảo vệ thông tin cá nhân của khách hàng.
- Quản lý secrets và biến môi trường an toàn.
- Không đưa khóa bí mật vào frontend hoặc GitHub.
- Giới hạn các thao tác nhạy cảm khi cần thiết.
- Ghi nhật ký hoạt động quản trị quan trọng.
- Xây dựng test case kiểm tra bảo mật.

Các yêu cầu này sẽ được đặc tả chi tiết trong
docs/07-bao-mat/.

## 9. Giới hạn phạm vi ban đầu

- Không bắt buộc khách hàng tạo tài khoản.
- Thanh toán COD là hình thức thanh toán ban đầu.
- Chưa triển khai cổng thanh toán trực tuyến.
- AI chatbot nâng cao không phải chức năng bắt buộc.
- Không phát triển nhóm sản phẩm hộp quà.

## 10. Tổ chức nhóm

Dự án có 5 sinh viên.

Vai trò cụ thể, người phụ trách chính, người hỗ trợ,
người kiểm thử và người tích hợp sẽ được xác định
trong tài liệu phân công nhóm.

## 11. Tiêu chí hoàn thành dự án

- Chức năng cốt lõi hoạt động theo yêu cầu đã được duyệt.
- Dữ liệu được lưu trữ và xử lý chính xác.
- Có xác thực, phân quyền và kiểm tra truy cập.
- Giao diện responsive.
- Có kiểm thử chức năng và bảo mật.
- Có tài liệu SRS, ERD, API và UML.
- Có hướng dẫn triển khai.
- Có lịch sử GitHub và bằng chứng đóng góp nhóm.
- Có báo cáo và slide bảo vệ tốt nghiệp.

## 12. Trạng thái phát triển

Dự án đang trong giai đoạn thiết lập nền tảng
và hoàn thiện tài liệu.

Các chức năng nghiệp vụ chưa được xác nhận hoàn thành
trên phiên bản xây dựng mới.
