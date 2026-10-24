
# PHÂN CÔNG THÀNH VIÊN DỰ ÁN NUTRIDALAT

**Dự án:** Website thương mại điện tử đặc sản Đà Lạt  
**Slogan:** Tinh hoa Đà Lạt trong từng món quà  
**Quy mô:** 5 sinh viên  
**Phiên bản tài liệu:** 1.0  
**Trạng thái:** Đã thống nhất phân công chức năng

## 1. Danh sách thành viên

| STT | Họ và tên | MSSV | GitHub |
|---|---|---|---|
| 1 | Vũ Quốc Cường | TP00650 | cuongvq06 |
| 2 | Vũ Minh Hiếu | TP00692 | MingHieuu |
| 3 | Vũ Minh Hoàng | TP00710 | lamgicungdc |
| 4 | Trần Thị Kim Ngân | TP00840 | Nganttk1 |
| 5 | Nguyễn Mạnh Tùng | TH05473 | TungJob-ship-it |

Cả 5 thành viên đã tham gia GitHub Organization của nhóm.

## 2. Nguyên tắc phân công

- Phân công dựa trên nhóm chức năng, không chia đều công việc.
- Một sinh viên có thể phụ trách nhiều nhóm chức năng.
- Một nhóm chức năng có thể do nhiều sinh viên cùng thực hiện.
- Vũ Quốc Cường chịu trách nhiệm phát triển kỹ thuật chính.
- Các thành viên khác phát triển Backend Java Spring Boot theo chức năng được giao.
- Tất cả thành viên cùng tham gia thực hiện tài liệu và báo cáo.
- Mỗi người chịu trách nhiệm về chất lượng phần việc thực tế của mình.
- Lịch sử GitHub phản ánh trung thực đóng góp của từng thành viên.

## 3. Bảng phân công chức năng

| Mã | Nhóm chức năng | Người phụ trách |
|---|---|---|
| TV1 | Frontend, Database, kiểm thử và tích hợp | Vũ Quốc Cường |
| TV2 | Backend danh mục, sản phẩm và biến thể | Vũ Minh Hiếu, Vũ Minh Hoàng |
| TV3 | Backend giỏ hàng, đặt hàng và đơn hàng | Vũ Quốc Cường |
| TV4 | Backend xác thực, phân quyền và tài khoản nội bộ | Vũ Quốc Cường |
| TV5 | Backend đánh giá, liên hệ và nội dung | Trần Thị Kim Ngân, Nguyễn Mạnh Tùng |

TV1 đến TV5 là mã nhóm chức năng, không phải mã định danh sinh viên.

## 4. Chi tiết nhiệm vụ

### 4.1. TV1: Frontend, Database, kiểm thử và tích hợp

**Phụ trách:** Vũ Quốc Cường

- Xây dựng toàn bộ Frontend bằng Vue 3.
- Phát triển giao diện khách hàng và trang quản trị.
- Thiết kế PostgreSQL trên Supabase.
- Quản lý cấu trúc dữ liệu và Flyway Migration.
- Thống nhất hợp đồng REST API.
- Tích hợp Frontend, Backend và Database.
- Kiểm thử chức năng và kiểm thử tích hợp.
- Kiểm thử tổng thể và các luồng bảo mật quan trọng.
- Quản lý GitHub, phối hợp triển khai hệ thống.

### 4.2. TV2: Backend sản phẩm

**Phụ trách:** Vũ Minh Hiếu, Vũ Minh Hoàng

- Xây dựng REST API danh mục sản phẩm.
- Xây dựng API sản phẩm và biến thể.
- Phát triển tìm kiếm, lọc và phân trang sản phẩm.
- Kiểm tra dữ liệu đầu vào.
- Kiểm soát quyền quản lý sản phẩm.
- Kiểm thử module và cập nhật tài liệu API.

### 4.3. TV3: Backend đơn hàng

**Phụ trách:** Vũ Quốc Cường

- Xử lý nghiệp vụ giỏ hàng phía Backend khi cần.
- Xây dựng API đặt hàng COD.
- Kiểm tra giá bán và tồn kho trước khi đặt hàng.
- Quản lý đơn hàng và trạng thái xử lý.
- Xây dựng cơ chế xác minh quyền tra cứu đơn hàng.
- Kiểm thử nghiệp vụ đơn hàng.

### 4.4. TV4: Backend xác thực và phân quyền

**Phụ trách:** Vũ Quốc Cường

- Triển khai Spring Security.
- Xây dựng chức năng đăng nhập và đăng xuất.
- Quản lý tài khoản người dùng nội bộ.
- Kiểm soát quyền của nhân viên và Admin.
- Bảo vệ các API quản trị.
- Kiểm thử xác thực, phân quyền và truy cập trái phép.

### 4.5. TV5: Backend đánh giá, liên hệ và nội dung

**Phụ trách:** Trần Thị Kim Ngân, Nguyễn Mạnh Tùng

- Xây dựng API đánh giá sản phẩm.
- Kiểm tra điều kiện đánh giá sau khi giao hàng thành công.
- Giới hạn thời gian đánh giá trong vòng 24 giờ.
- Xây dựng API liên hệ.
- Xây dựng API quản lý bài viết, banner và nội dung website.
- Kiểm tra dữ liệu đầu vào và quyền truy cập.
- Kiểm thử module và cập nhật tài liệu API.

## 5. Trách nhiệm phối hợp và kiểm thử

| Hạng mục | Phụ trách | Hỗ trợ | Kiểm thử | Tích hợp |
|---|---|---|---|---|
| Frontend | Cường | Nhóm Backend theo API liên quan | Cường | Cường |
| Database | Cường | Hiếu, Hoàng | Cường | Cường |
| Backend sản phẩm | Hiếu, Hoàng | Cường | Hiếu, Hoàng, Cường | Cường |
| Backend đơn hàng | Cường | Hiếu, Hoàng | Cường | Cường |
| Xác thực và phân quyền | Cường | Các thành viên Backend | Cường | Cường |
| Đánh giá, liên hệ, nội dung | Ngân, Tùng | Cường | Ngân, Tùng, Cường | Cường |
| Tài liệu dự án | Cả nhóm | Cả nhóm | Cả nhóm | Cường |
| Báo cáo tốt nghiệp | Cả nhóm | Cả nhóm | Cả nhóm | Cường |

## 6. Quy tắc Database

- Vũ Quốc Cường phụ trách thiết kế và quản lý Database.
- Thành viên Backend phải tuân thủ cấu trúc dữ liệu đã thống nhất.
- Thay đổi schema phải được trao đổi trước.
- Migration được quản lý bằng Flyway.
- Không tự ý chỉnh sửa cơ sở dữ liệu production.
- Không đưa mật khẩu hoặc khóa bí mật lên GitHub.

## 7. Trách nhiệm bảo mật

- Xác thực và phân quyền được triển khai ở Spring Boot.
- Backend kiểm tra quyền truy cập ở từng chức năng.
- Mật khẩu phải được băm bằng thuật toán an toàn.
- API phải kiểm tra dữ liệu đầu vào và xử lý lỗi phù hợp.
- Thông tin đơn hàng phải được bảo vệ và xác minh trước khi truy cập.
- Giá bán và tồn kho phải được kiểm tra tại Backend.
- Không lưu secrets trong Frontend hoặc GitHub.
- Ghi nhật ký hoạt động quản trị quan trọng.
- Kiểm thử các trường hợp truy cập trái phép.

Vũ Quốc Cường phụ trách bảo mật tích hợp. Các thành viên Backend phải đảm bảo an toàn cho các module mình phát triển.

## 8. Trách nhiệm tài liệu chung

Cả 5 thành viên cùng tham gia:

- Tổng quan dự án.
- SRS và yêu cầu nghiệp vụ.
- UML và kiến trúc hệ thống.
- ERD và từ điển dữ liệu.
- Tài liệu REST API.
- Tài liệu bảo mật.
- Test plan và test cases.
- Nhật ký phát triển.
- Báo cáo và slide bảo vệ tốt nghiệp.

Mỗi thành viên cung cấp thông tin chính xác về phần việc mình thực hiện.

## 9. Quy trình phát triển

1. Thống nhất yêu cầu nghiệp vụ.
2. Thống nhất thiết kế Database và API.
3. Tạo nhánh chức năng từ develop.
4. Phát triển module được phân công.
5. Kiểm thử trước khi bàn giao.
6. Tạo Pull Request.
7. Thành viên khác thực hiện Code Review.
8. Tích hợp vào develop.
9. Kiểm thử tích hợp và sửa lỗi.
10. Đưa phiên bản ổn định lên main khi đáp ứng yêu cầu.

## 10. Nguyên tắc đánh giá đóng góp

- Ghi nhận nhiệm vụ thực tế của từng người.
- Sử dụng GitHub Issues, commit và Pull Request làm bằng chứng.
- Không giả mạo lịch sử commit hoặc kết quả kiểm thử.
- Không ghi nhận công việc chưa được thực hiện.
- Mỗi thành viên phải hiểu và trình bày được phần chức năng mình phụ trách.

## 11. Trạng thái

Phân công chức năng đã được nhóm trưởng xác nhận.

Việc phát triển và bàn giao từng module sẽ được cập nhật theo tiến độ thực tế của dự án.
