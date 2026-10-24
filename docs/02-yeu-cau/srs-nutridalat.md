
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


## 3. YÊU CẦU CHỨC NĂNG

### 3.1. Xem và tìm kiếm sản phẩm

**FR-001: Xem danh sách sản phẩm**

- Tác nhân: Khách hàng.
- Mô tả: Hiển thị các sản phẩm đang được phép bán.
- Dữ liệu: Tên, hình ảnh, giá hiển thị, trạng thái.
- Kết quả: Khách hàng xem được danh sách sản phẩm.
- Tiêu chí chấp nhận: Sản phẩm ngừng kinh doanh
  không xuất hiện trong danh sách bán công khai.

**FR-002: Xem chi tiết sản phẩm**

- Tác nhân: Khách hàng.
- Mô tả: Xem hình ảnh, mô tả, giá, biến thể và
  thông tin liên quan của sản phẩm.
- Kết quả: Hiển thị đúng dữ liệu sản phẩm.
- Tiêu chí chấp nhận: Chỉ hiển thị dữ liệu
  được phép công khai.

**FR-003: Tìm kiếm sản phẩm**

- Tác nhân: Khách hàng.
- Mô tả: Tìm sản phẩm bằng từ khóa.
- Kết quả: Trả về danh sách phù hợp.
- Tiêu chí chấp nhận: Từ khóa không có kết quả
  phải được xử lý và hiển thị phù hợp.

**FR-004: Lọc và sắp xếp sản phẩm**

- Tác nhân: Khách hàng.
- Mô tả: Lọc theo danh mục và khoảng giá;
  sắp xếp theo các tiêu chí được hỗ trợ.
- Kết quả: Danh sách phù hợp điều kiện đã chọn.
- Tiêu chí chấp nhận: Kết quả phải thỏa mãn
  điều kiện lọc đã áp dụng.

**FR-005: Phân trang danh sách sản phẩm**

- Tác nhân: Khách hàng.
- Mô tả: Chia kết quả thành các trang.
- Kết quả: Khách hàng điều hướng được giữa các trang.
- Tiêu chí chấp nhận: Không trả trùng sản phẩm
  giữa các trang trong cùng một kết quả ổn định.

### 3.2. Biến thể sản phẩm

**FR-006: Chọn biến thể sản phẩm**

- Tác nhân: Khách hàng.
- Mô tả: Chọn biến thể như khối lượng hoặc quy cách.
- Kết quả: Hiển thị thông tin của biến thể được chọn.
- Tiêu chí chấp nhận: Giá và tình trạng hàng
  phải tương ứng với biến thể.

**FR-007: Kiểm tra khả năng mua biến thể**

- Tác nhân: Khách hàng.
- Mô tả: Kiểm tra biến thể có được phép bán hay không.
- Kết quả: Thông báo phù hợp nếu không thể mua.
- Tiêu chí chấp nhận: Backend kiểm tra trạng thái
  và tồn kho khi tiếp nhận yêu cầu đặt hàng.

### 3.3. Giỏ hàng

**FR-008: Thêm sản phẩm vào giỏ hàng**

- Tác nhân: Khách hàng.
- Mô tả: Thêm biến thể sản phẩm và số lượng.
- Kết quả: Giỏ hàng được cập nhật.
- Tiêu chí chấp nhận: Không chấp nhận số lượng
  không hợp lệ.

**FR-009: Thay đổi số lượng trong giỏ hàng**

- Tác nhân: Khách hàng.
- Mô tả: Tăng, giảm hoặc nhập số lượng.
- Kết quả: Cập nhật số lượng và tổng tiền tạm tính.
- Tiêu chí chấp nhận: Số lượng phải là số nguyên dương.

**FR-010: Xóa sản phẩm khỏi giỏ hàng**

- Tác nhân: Khách hàng.
- Mô tả: Xóa dòng sản phẩm được chọn.
- Kết quả: Giỏ hàng được cập nhật.
- Tiêu chí chấp nhận: Tổng tiền tạm tính
  được tính lại chính xác.

**FR-011: Xem tổng tiền giỏ hàng**

- Tác nhân: Khách hàng.
- Mô tả: Hiển thị tổng tiền tạm tính.
- Kết quả: Khách hàng biết tổng tiền sản phẩm.
- Tiêu chí chấp nhận: Tổng tiền phải phản ánh
  số lượng và giá hiển thị của từng dòng hàng.
- Lưu ý: Giá tại giỏ hàng không phải căn cứ
  xác nhận giá cuối cùng của đơn hàng.

### 3.4. Đặt hàng COD

**FR-012: Nhập thông tin giao hàng**

- Tác nhân: Khách hàng.
- Mô tả: Nhập thông tin người nhận, số điện thoại,
  địa chỉ giao hàng và ghi chú nếu có.
- Kết quả: Thông tin được kiểm tra trước khi đặt hàng.
- Tiêu chí chấp nhận: Các trường bắt buộc
  phải hợp lệ.

**FR-013: Đặt hàng không cần tài khoản**

- Tác nhân: Khách hàng.
- Điều kiện: Giỏ hàng có ít nhất một dòng hàng hợp lệ.
- Mô tả: Khách hàng xác nhận đơn hàng với
  phương thức thanh toán COD.
- Xử lý:
  1. Backend kiểm tra dữ liệu giao hàng.
  2. Backend kiểm tra sản phẩm và biến thể.
  3. Backend kiểm tra giá bán và tồn kho.
  4. Backend tính toán tổng tiền đơn hàng.
  5. Backend tạo đơn hàng khi điều kiện hợp lệ.
- Kết quả: Trả về kết quả đặt hàng phù hợp.
- Tiêu chí chấp nhận:
  - Không yêu cầu khách hàng đăng nhập.
  - Không sử dụng giá tiền do Frontend gửi
    làm giá xác nhận đơn hàng.
  - Không tạo đơn hàng không hợp lệ.
  - Không làm phát sinh dữ liệu đơn hàng
    không nhất quán khi xử lý thất bại.

**FR-014: Hiển thị kết quả đặt hàng**

- Tác nhân: Khách hàng.
- Mô tả: Thông báo đặt hàng thành công hoặc thất bại.
- Kết quả: Khách hàng biết trạng thái xử lý.
- Tiêu chí chấp nhận:
  - Thông báo thành công chỉ xuất hiện sau khi
    Backend xác nhận tạo đơn hàng thành công.
  - Không hiển thị dữ liệu nhạy cảm không cần thiết.
  - Không công khai thông tin đơn hàng riêng tư
    chỉ dựa vào mã đơn hàng.


### 3.5. Tra cứu đơn hàng

**FR-015: Yêu cầu tra cứu đơn hàng**

- Tác nhân: Khách hàng.
- Mô tả: Khách hàng nhập thông tin cần thiết
  để yêu cầu tra cứu đơn hàng.
- Điều kiện: Đơn hàng đã được tạo trong hệ thống.
- Kết quả: Hệ thống tiếp nhận yêu cầu xác minh.
- Tiêu chí chấp nhận:
  - Khách không bắt buộc đăng nhập.
  - Không công khai thông tin đơn hàng chỉ bằng
    một mã đơn hàng có thể đoán được.
  - Giới hạn tần suất yêu cầu nhằm hạn chế
    hành vi dò tìm đơn hàng.

**FR-016: Xác minh quyền tra cứu đơn hàng**

- Tác nhân: Khách hàng.
- Mô tả: Hệ thống xác minh người yêu cầu có
  quyền truy cập thông tin đơn hàng.
- Cơ chế dự kiến: Xác minh qua mã dùng một lần
  gửi đến kênh liên hệ đã được xác thực
  của đơn hàng.
- Điều kiện:
  - Thông tin xác minh hợp lệ.
  - Mã xác minh còn hiệu lực.
  - Chưa vượt quá số lần thử cho phép.
- Kết quả:
  - Thành công: Cho phép truy cập có giới hạn.
  - Thất bại: Từ chối truy cập.
- Tiêu chí chấp nhận:
  - Backend kiểm tra toàn bộ điều kiện.
  - Mã xác minh có thời hạn sử dụng.
  - Mã xác minh không được tái sử dụng.
  - Không tiết lộ dữ liệu đơn hàng khi
    xác minh thất bại.

**FR-017: Xem thông tin đơn hàng đã xác minh**

- Tác nhân: Khách hàng.
- Điều kiện: Đã xác minh quyền truy cập phù hợp.
- Mô tả: Hiển thị thông tin đơn hàng được phép xem.
- Thông tin dự kiến:
  - Mã đơn hàng.
  - Danh sách sản phẩm đã mua.
  - Số lượng và đơn giá tại thời điểm đặt.
  - Tổng tiền.
  - Trạng thái đơn hàng.
  - Thông tin giao hàng được phép hiển thị.
- Tiêu chí chấp nhận:
  - Không truy cập được đơn hàng khác.
  - Quyền truy cập có thời hạn.
  - Không hiển thị dữ liệu nội bộ không cần thiết.

### 3.6. Liên hệ

**FR-018: Gửi liên hệ**

- Tác nhân: Khách hàng.
- Mô tả: Gửi yêu cầu liên hệ đến NutriDaLat.
- Dữ liệu:
  - Họ tên.
  - Thông tin liên hệ.
  - Chủ đề.
  - Nội dung.
- Kết quả: Hệ thống ghi nhận liên hệ hợp lệ.
- Tiêu chí chấp nhận:
  - Các trường bắt buộc được kiểm tra.
  - Giới hạn độ dài dữ liệu.
  - Hạn chế gửi liên hệ hàng loạt.
  - Không chấp nhận dữ liệu nguy hiểm.

**FR-019: Xem kết quả gửi liên hệ**

- Tác nhân: Khách hàng.
- Mô tả: Thông báo kết quả tiếp nhận liên hệ.
- Kết quả:
  - Thành công: Hiển thị xác nhận đã tiếp nhận.
  - Thất bại: Hiển thị thông báo phù hợp.
- Tiêu chí chấp nhận:
  - Không hiển thị lỗi kỹ thuật nội bộ.
  - Không làm lộ thông tin nhạy cảm.

### 3.7. Đánh giá sản phẩm

**FR-020: Xác minh quyền đánh giá**

- Tác nhân: Khách hàng.
- Điều kiện:
  - Sản phẩm thuộc đơn hàng đã giao thành công.
  - Người mua đã hoàn tất xác minh.
  - Thời gian đánh giá vẫn còn hiệu lực.
- Mô tả: Backend kiểm tra quyền đánh giá
  đối với dòng sản phẩm trong đơn hàng.
- Tiêu chí chấp nhận:
  - Không cho phép người chưa xác minh đánh giá.
  - Không cho phép đánh giá sản phẩm không mua.
  - Không cho phép đánh giá đơn chưa giao thành công.

**FR-021: Gửi đánh giá sản phẩm**

- Tác nhân: Khách hàng đã được xác minh.
- Mô tả: Khách hàng gửi đánh giá cho sản phẩm
  đủ điều kiện.
- Dữ liệu dự kiến:
  - Mức đánh giá.
  - Nội dung nhận xét.
- Điều kiện thời gian:

  delivered_at <= now < delivered_at + 24 giờ

- Kết quả: Backend ghi nhận đánh giá hợp lệ.
- Tiêu chí chấp nhận:
  - Chỉ một đánh giá cho mỗi dòng sản phẩm
    thuộc một đơn hàng.
  - Backend xác minh điều kiện tại thời điểm gửi.
  - Không chấp nhận đánh giá quá thời hạn.
  - Kiểm tra dữ liệu đầu vào.
  - Không cho phép tạo đánh giá trùng khi
    gửi yêu cầu đồng thời.

**FR-022: Xem đánh giá sản phẩm**

- Tác nhân: Khách hàng.
- Mô tả: Hiển thị các đánh giá được phép công khai.
- Kết quả: Danh sách đánh giá gắn với sản phẩm.
- Tiêu chí chấp nhận:
  - Không hiển thị đánh giá bị ẩn.
  - Không tiết lộ thông tin cá nhân nhạy cảm.
  - Dữ liệu đánh giá được hiển thị an toàn.

### 3.8. Xác thực và tài khoản nội bộ

**FR-023: Đăng nhập hệ thống quản trị**

- Tác nhân: Nhân viên, Admin.
- Mô tả: Đăng nhập bằng tài khoản nội bộ.
- Kết quả: Tạo phiên xác thực hợp lệ.
- Tiêu chí chấp nhận:
  - Backend xác minh thông tin đăng nhập.
  - Không cho tài khoản bị vô hiệu hóa đăng nhập.
  - Giới hạn các lần đăng nhập thất bại.
  - Không tiết lộ tài khoản có tồn tại hay không.

**FR-024: Đăng xuất**

- Tác nhân: Nhân viên, Admin.
- Mô tả: Kết thúc phiên đăng nhập.
- Tiêu chí chấp nhận:
  - Phiên xác thực được vô hiệu hóa phù hợp.
  - Không thể tiếp tục sử dụng phiên đã hết hiệu lực.

**FR-025: Quản lý thông tin cá nhân**

- Tác nhân: Nhân viên, Admin.
- Mô tả: Xem và cập nhật thông tin cá nhân.
- Tiêu chí chấp nhận:
  - Chỉ được chỉnh sửa thông tin được phép.
  - Backend kiểm tra danh tính người thực hiện.

**FR-026: Đổi mật khẩu**

- Tác nhân: Nhân viên, Admin.
- Mô tả: Đổi mật khẩu tài khoản nội bộ.
- Tiêu chí chấp nhận:
  - Xác minh mật khẩu hiện tại hoặc áp dụng
    cơ chế xác minh an toàn phù hợp.
  - Kiểm tra chính sách mật khẩu.
  - Không lưu mật khẩu dạng văn bản thuần.
  - Xử lý các phiên đăng nhập theo chính sách bảo mật.

### 3.9. Quản lý danh mục và sản phẩm

**FR-027: Quản lý danh mục**

- Tác nhân: Nhân viên có quyền, Admin.
- Mô tả: Thêm, xem, sửa và thay đổi trạng thái danh mục.
- Tiêu chí chấp nhận:
  - Kiểm tra dữ liệu và quyền thao tác.
  - Không làm mất quan hệ dữ liệu sản phẩm.

**FR-028: Quản lý sản phẩm**

- Tác nhân: Nhân viên có quyền, Admin.
- Mô tả: Tạo, cập nhật và quản lý trạng thái sản phẩm.
- Tiêu chí chấp nhận:
  - Dữ liệu sản phẩm phải hợp lệ.
  - Không công khai sản phẩm chưa được phép bán.
  - Backend kiểm tra quyền tạo và sửa.

**FR-029: Quản lý biến thể sản phẩm**

- Tác nhân: Nhân viên có quyền, Admin.
- Mô tả: Quản lý SKU, giá, quy cách và trạng thái biến thể.
- Tiêu chí chấp nhận:
  - SKU phải tuân thủ quy tắc duy nhất.
  - Giá bán hợp lệ.
  - Biến thể phải thuộc sản phẩm tồn tại.

**FR-030: Quản lý tồn kho**

- Tác nhân: Nhân viên có quyền, Admin.
- Mô tả: Xem và điều chỉnh số lượng tồn kho.
- Tiêu chí chấp nhận:
  - Không cho phép số lượng tồn kho âm.
  - Ngăn cập nhật gây mất nhất quán dữ liệu.
  - Ghi nhận người thực hiện điều chỉnh quan trọng.

### 3.10. Quản lý đơn hàng

**FR-031: Xem danh sách đơn hàng**

- Tác nhân: Nhân viên có quyền, Admin.
- Mô tả: Xem, tìm kiếm và lọc danh sách đơn hàng.
- Tiêu chí chấp nhận:
  - Chỉ người có quyền mới được truy cập.
  - Không trả về dữ liệu nhạy cảm không cần thiết.

**FR-032: Xem chi tiết đơn hàng**

- Tác nhân: Nhân viên có quyền, Admin.
- Mô tả: Xem thông tin chi tiết đơn hàng.
- Tiêu chí chấp nhận:
  - Backend kiểm tra quyền xem.
  - Hiển thị thông tin cần thiết cho xử lý nghiệp vụ.

**FR-033: Cập nhật trạng thái đơn hàng**

- Tác nhân: Nhân viên có quyền, Admin.
- Mô tả: Cập nhật trạng thái xử lý đơn hàng.
- Tiêu chí chấp nhận:
  - Chỉ cho phép chuyển trạng thái hợp lệ.
  - Không cập nhật trạng thái tùy ý.
  - Ghi nhận lịch sử thay đổi trạng thái.

**FR-034: Ghi nhận giao hàng thành công**

- Tác nhân: Nhân viên có quyền, Admin.
- Mô tả: Ghi nhận thời điểm đơn hàng giao thành công.
- Kết quả: Lưu thời điểm delivered_at.
- Tiêu chí chấp nhận:
  - Chỉ thực hiện khi trạng thái chuyển hợp lệ.
  - Không cho phép sửa delivered_at tùy tiện.
  - Thời điểm được lưu nhất quán tại Backend.
  - Dữ liệu này được sử dụng để kiểm tra
    điều kiện đánh giá sản phẩm trong 24 giờ.

### 3.11. Quản lý tài khoản và phân quyền

**FR-035: Quản lý tài khoản nội bộ**

- Tác nhân: Admin.
- Mô tả: Tạo, cập nhật và vô hiệu hóa tài khoản nhân viên.
- Tiêu chí chấp nhận:
  - Chỉ Admin có quyền mới được thực hiện.
  - Không hiển thị mật khẩu hoặc dữ liệu xác thực bí mật.
  - Ghi nhật ký thao tác quản trị quan trọng.

**FR-036: Quản lý vai trò và quyền**

- Tác nhân: Admin.
- Mô tả: Gán, thay đổi và thu hồi quyền truy cập.
- Tiêu chí chấp nhận:
  - Kiểm tra quyền tại Backend.
  - Không cho phép tự nâng quyền trái phép.
  - Các thay đổi quyền phải được ghi nhật ký.

### 3.12. Quản lý nội dung website

**FR-037: Quản lý bài viết**

- Tác nhân: Admin hoặc nhân viên được cấp quyền.
- Mô tả: Tạo, sửa, ẩn và xuất bản bài viết.
- Tiêu chí chấp nhận:
  - Nội dung được kiểm tra trước khi lưu.
  - Chỉ nội dung công khai được hiển thị cho khách.

**FR-038: Quản lý banner**

- Tác nhân: Admin hoặc nhân viên được cấp quyền.
- Mô tả: Quản lý hình ảnh, liên kết và trạng thái banner.
- Tiêu chí chấp nhận:
  - Kiểm tra dữ liệu và quyền thao tác.
  - Không chấp nhận liên kết hoặc dữ liệu nguy hiểm.

**FR-039: Quản lý nội dung trang chủ**

- Tác nhân: Admin.
- Mô tả: Cấu hình các nội dung và khu vực
  được phép quản trị trên trang chủ.
- Tiêu chí chấp nhận:
  - Chỉ người có quyền mới được chỉnh sửa.
  - Nội dung được cập nhật nhất quán.

### 3.13. Quản lý đánh giá và liên hệ

**FR-040: Quản lý đánh giá sản phẩm**

- Tác nhân: Admin.
- Mô tả: Xem, kiểm duyệt, ẩn hoặc hiện đánh giá.
- Tiêu chí chấp nhận:
  - Không sửa nội dung gốc của khách tùy tiện.
  - Thao tác kiểm duyệt được ghi nhận.
  - Không công khai dữ liệu riêng tư.

**FR-041: Quản lý liên hệ**

- Tác nhân: Nhân viên có quyền, Admin.
- Mô tả: Xem và cập nhật trạng thái xử lý liên hệ.
- Tiêu chí chấp nhận:
  - Kiểm tra quyền xem và xử lý.
  - Bảo vệ thông tin liên hệ của khách hàng.

### 3.14. Báo cáo và nhật ký hoạt động

**FR-042: Xem báo cáo quản trị**

- Tác nhân: Admin.
- Mô tả: Xem số liệu đơn hàng, doanh thu
  và các thống kê được hệ thống hỗ trợ.
- Tiêu chí chấp nhận:
  - Dữ liệu thống kê phải có phạm vi rõ ràng.
  - Không hiển thị số liệu ngoài quyền truy cập.
  - Công thức thống kê phải thống nhất với nghiệp vụ.

**FR-043: Xem nhật ký hoạt động quản trị**

- Tác nhân: Admin có quyền.
- Mô tả: Tra cứu các hoạt động quản trị quan trọng.
- Dữ liệu dự kiến:
  - Người thực hiện.
  - Loại thao tác.
  - Đối tượng bị tác động.
  - Thời điểm.
  - Kết quả thao tác.
- Tiêu chí chấp nhận:
  - Chỉ người có quyền được truy cập nhật ký.
  - Không lưu mật khẩu, token hoặc secrets vào nhật ký.
  - Hạn chế sửa hoặc xóa nhật ký trái phép.

## 4. YÊU CẦU PHI CHỨC NĂNG


## 4. YÊU CẦU PHI CHỨC NĂNG

### 4.1. Hiệu năng

**NFR-001: Thời gian phản hồi API**

- Các API đọc dữ liệu thông thường cần có thời gian
  phản hồi p95 không vượt quá 1 giây.
- Đo tại Backend trong môi trường kiểm thử đã xác định.
- Không tính thời gian truyền dữ liệu qua mạng Internet.
- Các API nghiệp vụ phức tạp có thể được quy định
  ngưỡng riêng khi xây dựng kế hoạch kiểm thử.

**NFR-002: Hiệu năng tải trang**

- Trang chủ, danh sách sản phẩm và trang chi tiết
  sản phẩm cần được tối ưu tài nguyên.
- Mục tiêu Largest Contentful Paint (LCP)
  không vượt quá 2,5 giây ở phân vị 75.
- Đo trong điều kiện thiết bị, mạng và dữ liệu
  được ghi rõ trong tài liệu kiểm thử.
- Sử dụng Lighthouse để hỗ trợ đánh giá,
  không coi điểm Lighthouse là kết quả
  trải nghiệm thực tế của mọi người dùng.

**NFR-003: Khả năng xử lý đồng thời**

- Hệ thống cần được kiểm thử với tối thiểu
  20 người dùng ảo hoạt động đồng thời.
- Các kịch bản gồm xem sản phẩm, tìm kiếm
  và đặt hàng COD.
- Không phát sinh lỗi dữ liệu, đơn hàng trùng
  do xử lý đồng thời hoặc tồn kho âm.
- Kết quả phải ghi nhận thời gian phản hồi,
  tỷ lệ lỗi và điều kiện môi trường kiểm thử.

### 4.2. Giao diện và khả năng sử dụng

**NFR-004: Responsive**

- Giao diện hỗ trợ desktop, tablet và mobile.
- Kiểm thử tại các viewport đại diện:
  375px, 768px, 1024px và 1440px.
- Không xuất hiện cuộn ngang ngoài ý muốn.
- Các thao tác mua hàng quan trọng phải sử dụng
  được trên thiết bị di động.

**NFR-005: Tính nhất quán giao diện**

- Sử dụng Design System NutriDaLat.
- Font chính: Be Vietnam Pro.
- Màu thương hiệu:
  - Xanh thông: #244F38
  - Xanh đậm: #193B29
  - Kem sáng: #F8F5EC
  - Nâu trà: #A97A48
- Thành phần giao diện có kiểu dáng,
  trạng thái và phản hồi nhất quán.

**NFR-006: Khả năng sử dụng**

- Các chức năng chính có nhãn và thông báo rõ ràng.
- Biểu mẫu hiển thị lỗi gần trường dữ liệu liên quan.
- Người dùng được thông báo khi thao tác thành công,
  thất bại hoặc đang xử lý.
- Không làm mất dữ liệu đã nhập khi xảy ra lỗi
  có thể khôi phục.
- Hỗ trợ thao tác bàn phím đối với
  các thành phần tương tác chính.

**NFR-007: Khả năng tiếp cận**

- Hướng đến WCAG 2.2 mức AA cho các luồng chính.
- Nội dung cần có độ tương phản phù hợp.
- Hình ảnh có văn bản thay thế khi cần.
- Biểu mẫu có label và trạng thái lỗi dễ nhận biết.
- Không chỉ sử dụng màu sắc để truyền đạt trạng thái.
- Kết quả được xác minh bằng kiểm tra tự động
  kết hợp kiểm tra thủ công.

### 4.3. Độ tin cậy và toàn vẹn dữ liệu

**NFR-008: Toàn vẹn dữ liệu đơn hàng**

- Các thao tác tạo đơn hàng và cập nhật tồn kho
  phải bảo đảm tính nhất quán dữ liệu.
- Không cho phép tồn kho âm.
- Khi giao dịch thất bại, hệ thống phải xử lý
  rollback phù hợp.
- Kiểm thử các trường hợp gửi yêu cầu đồng thời,
  gửi lặp và lỗi trong quá trình xử lý.

**NFR-009: Xử lý lỗi**

- API trả về mã HTTP và cấu trúc lỗi thống nhất.
- Lỗi validation phải có thông báo phù hợp.
- Không trả stack trace hoặc thông tin nội bộ
  nhạy cảm cho khách hàng.
- Các lỗi quan trọng được ghi log phục vụ xử lý.

**NFR-010: Sao lưu và khôi phục dữ liệu**

- Phải xây dựng quy trình sao lưu và khôi phục
  phù hợp với gói Supabase đang sử dụng.
- Tài liệu triển khai phải mô tả phương pháp,
  tần suất và trách nhiệm sao lưu.
- Thực hiện ít nhất một lần kiểm thử khôi phục
  trên môi trường không phải production.
- Không tuyên bố có khả năng khôi phục
  khi chưa kiểm thử thành công.

### 4.4. Bảo trì và mở rộng

**NFR-011: Khả năng bảo trì mã nguồn**

- Frontend chia component, router, stores và services.
- Backend phân tách Controller, Service,
  Repository và các lớp dữ liệu phù hợp.
- Tuân thủ quy tắc đặt tên của dự án.
- Không lặp lại logic nghiệp vụ quan trọng
  ở nhiều nơi khi có thể tái sử dụng.
- Các module được tổ chức rõ ràng để dễ kiểm thử.

**NFR-012: Quản lý thay đổi Database**

- Cấu trúc Database được quản lý bằng Flyway.
- Migration phải được lưu trong Git.
- Không chỉnh sửa migration đã áp dụng
  tùy tiện trên môi trường dùng chung.
- Mọi thay đổi schema cần được kiểm tra
  tính tương thích với ứng dụng.

**NFR-013: Khả năng mở rộng**

- Hệ thống cần tách Frontend, Backend và Database.
- REST API có thể được sử dụng bởi nhiều giao diện
  nếu có nhu cầu mở rộng.
- Các chức năng được tổ chức thành module.
- Việc mở rộng không được bỏ qua kiểm tra
  xác thực, phân quyền và dữ liệu.

### 4.5. Triển khai và tương thích

**NFR-014: Khả năng triển khai**

- Frontend và Backend có cấu hình theo môi trường.
- Secrets được quản lý ngoài mã nguồn.
- Cấu hình production không dùng thông tin
  đăng nhập hoặc khóa bí mật của môi trường phát triển.
- Hệ thống sử dụng HTTPS khi triển khai công khai.
- Có tài liệu hướng dẫn build, chạy và triển khai.
- Quy trình triển khai phải có bước kiểm tra
  hoạt động sau khi phát hành.

**NFR-015: Tương thích trình duyệt**

- Hỗ trợ các phiên bản ổn định hiện hành
  của Chrome, Edge và Firefox.
- Kiểm thử Safari trên thiết bị hoặc
  môi trường kiểm thử phù hợp khi có điều kiện.
- Các luồng chính cần hoạt động nhất quán:
  xem sản phẩm, giỏ hàng, đặt hàng và quản trị.
- Những giới hạn tương thích được ghi nhận
  trong báo cáo kiểm thử.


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
