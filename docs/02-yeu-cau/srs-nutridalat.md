
# ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS)
# DỰ ÁN NUTRIDALAT

**Phiên bản:** 2.0  
**Trạng thái:** Đã phê duyệt nội dung SRS V2.0, chờ đồng bộ GitHub  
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
- Xem Bill sau đặt hàng và chọn Lưu/Không lưu ảnh Bill.
- Mở lại chi tiết đúng đơn bằng liên kết QR hoặc tham chiếu lưu trên trình duyệt.
- Không sử dụng tra cứu công khai bằng họ tên/SĐT.
- Gửi liên hệ.
- Gửi nhận xét bằng văn bản và tối đa 3 ảnh tùy chọn khi đủ điều kiện.

#### 2.2.2. Nhân viên

Nhân viên phải đăng nhập để sử dụng
các chức năng quản trị được cấp quyền.

Các chức năng có thể bao gồm:

- Quản lý thông tin cá nhân.
- Quản lý danh mục sản phẩm.
- Quản lý sản phẩm và biến thể.
- Gọi điện xác nhận, sửa/hủy đơn và xử lý trạng thái theo quyền.
- Tiếp nhận hàng hoàn và cập nhật tồn kho theo quyền.
- Hỗ trợ cấp lại Bill sau khi xác minh yêu cầu.
- Xử lý liên hệ.

Phạm vi thao tác phụ thuộc vào quyền được cấp.

#### 2.2.3. Admin

Admin có các chức năng quản trị:

- Quản lý tài khoản nội bộ.
- Quản lý vai trò và phân quyền.
- Quản lý sản phẩm, biến thể và đơn hàng.
- Quản lý bài viết, banner và nội dung trang chủ.
- Cấu hình phí vận chuyển theo địa bàn.
- Kiểm duyệt nhận xét và quản lý liên hệ.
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

**BR-001:** Khách hàng được đặt hàng không cần tài khoản.

**BR-002:** Phương thức thanh toán ban đầu là COD.

**BR-003:** Backend kiểm tra giá, biến thể, số lượng và tồn kho khi tạo đơn. Đơn mới ở `CHO_XAC_NHAN`, chưa trừ tồn. Khi nhân viên xác nhận và chuyển `DANG_CHUAN_BI`, Backend kiểm tra lại và trừ tồn trong cùng giao dịch.

**BR-004:** Khách chỉ xem đúng đơn qua liên kết Bill/QR hợp lệ hoặc tham chiếu lưu tại trình duyệt được Backend kiểm tra. Mã đơn không phải bằng chứng quyền truy cập.

**BR-005:** Nhân viên và Admin phải xác thực trước khi dùng chức năng quản trị.

**BR-006:** Backend kiểm tra vai trò, quyền nghiệp vụ và quyền trên từng tài nguyên.

**BR-007:** Chỉ cho gửi nhận xét với dòng hàng thuộc đơn `GIAO_THANH_CONG` và có quyền gửi hợp lệ. Việc chỉ sở hữu QR không mặc nhiên chứng minh danh tính người mua; cơ chế cấp quyền cụ thể cần hoàn thiện khi thiết kế bảo mật.

**BR-008:** Thời hạn nhận xét là `delivered_at <= now < delivered_at + 24 giờ`.

**BR-009:** Một dòng chi tiết đơn chỉ được nhận xét tối đa một lần, kể cả đang chờ duyệt.

**BR-010:** Backend kiểm tra toàn bộ điều kiện nhận xét; Admin duyệt trước khi hiển thị công khai.

**BR-011:** Tồn kho tính theo biến thể; `> 10` là Còn hàng, từ `0` đến `10` là Tạm hết hàng và không nhận đơn mới.

**BR-012:** Khi tồn kho `> 10`, khách được đặt số lượng không vượt tồn thực tế, kể cả khi tồn sau khi trừ xuống dưới 10. Không giữ trước hàng khi đơn `CHO_XAC_NHAN`.

**BR-013:** Nhân viên gọi khách để xác nhận thông tin trước khi chuyển đơn sang `DANG_CHUAN_BI`. Các thay đổi phải được khách đồng ý trước khi xác nhận.

**BR-014:** Đơn `CHO_XAC_NHAN` quá 24 giờ tính từ `created_at` được đánh dấu cần xử lý, không tự hủy.

**BR-015:** Sau khi tiếp nhận đơn, hiển thị Bill ảnh có QR ở header. Ngay dưới thông báo đặt thành công có câu hỏi “Lưu thông tin đơn hàng về thiết bị?” và nút Lưu/Không lưu. Cả hai lựa chọn đều lưu tham chiếu truy cập đơn tại trình duyệt; Không lưu chỉ bỏ qua tải ảnh.

**BR-016:** Ngừng kinh doanh sản phẩm bằng xóa mềm và ẩn công khai, vẫn bảo tồn lịch sử đơn hàng.

**BR-017:** Nhân viên có quyền được sửa đơn trước bàn giao. Backend tính lại tiền và điều chỉnh tồn theo trạng thái. Nếu không đủ tồn thì giữ nguyên đơn cũ và liên hệ khách.

**BR-018:** Khách liên hệ nhân viên khi muốn hủy. Hủy bắt buộc có lý do. Chưa xác nhận thì không hoàn tồn; đã chuẩn bị nhưng chưa giao thì hoàn tồn đúng một lần; đang giao phải thu hồi/hoàn hàng, không hoàn tồn ngay.

**BR-019:** Giao thất bại được xử lý trong 72 giờ. Quá hạn chưa có hướng xử lý hợp lệ thì chuyển `CHO_HOAN_HANG`, chưa hoàn tồn.

**BR-020:** Hàng hoàn chỉ được cộng vào tồn bán được khi đã nhận thực tế và kiểm tra đủ điều kiện.

**BR-021:** Kho xuất phát Hải Phòng; phí Hải Phòng 15.000–20.000đ (dự kiến ngày hôm sau), miền Bắc ngoài Hải Phòng 25.000–30.000đ (2–3 ngày), miền Trung/Nam 35.000đ (4–5 ngày). Admin cấu hình mức cụ thể theo đơn vị hành chính hiện hành lưu trong PostgreSQL. Không tính km, không dùng Google Maps/API địa chỉ ngoài. Mốc dự kiến tính từ lúc nhân viên xác nhận.

**BR-022:** Luồng chính `CHO_XAC_NHAN → DANG_CHUAN_BI → DANG_GIAO → GIAO_THANH_CONG`. Ngoại lệ: `GIAO_THAT_BAI`, `CHO_HOAN_HANG`, `DA_HOAN_HANG`, `DA_HUY`. Khách không xem tiến trình nội bộ.

**BR-023:** Nhận xét yêu cầu văn bản, cho tối đa 3 ảnh tùy chọn, không có điểm sao. Admin duyệt trước khi công khai.

### 2.5. Nguyên tắc bảo mật

- Mật khẩu tài khoản nội bộ phải được băm an toàn.
- API quản trị phải kiểm tra xác thực và phân quyền.
- Không tin tưởng dữ liệu giá từ Frontend.
- Không sử dụng localStorage làm căn cứ duy nhất
  để cho phép truy cập dữ liệu nhạy cảm.
- Liên kết Bill/QR phải có mã truy cập khó đoán và cơ chế thu hồi phù hợp.
- Không đưa mã truy cập vào nhật ký; hạn chế dữ liệu cá nhân trên trang QR.
- Cơ chế cho phép nhận xét không tài khoản cần được thiết kế và kiểm thử riêng.
- Ngăn trừ tồn âm, cập nhật cạnh tranh và hoàn tồn lặp.
- Không đưa thông tin kết nối database vào Frontend.
- Không commit mật khẩu hoặc khóa bí mật lên GitHub.
- Dữ liệu đầu vào phải được kiểm tra tại Backend.
- Các thao tác quan trọng cần được ghi nhật ký phù hợp.
- Các cơ chế bảo mật phải được kiểm thử trước triển khai.

---

## 3. YÊU CẦU CHỨC NĂNG

### 3.1. Xem và tìm kiếm sản phẩm

**FR-001: Xem danh sách sản phẩm**

- Tác nhân: Khách hàng.
- Hiển thị sản phẩm chưa xóa mềm; sản phẩm tạm hết hàng vẫn có thể hiển thị.
- Không công khai sản phẩm ngừng kinh doanh.

**FR-002: Xem chi tiết sản phẩm**

- Tác nhân: Khách hàng.
- Xem mô tả, hình ảnh, giá, biến thể và trạng thái hàng tự động.
- Biến thể tạm hết hàng không cho thao tác mua.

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
- Hiển thị đúng giá, SKU, quy cách và tồn kho ở dạng trạng thái Còn hàng/Tạm hết hàng của từng biến thể.
- Tồn kho thực tế không nhất thiết phải công khai.

**FR-007: Kiểm tra khả năng mua biến thể**

- Tác nhân: Khách hàng.
- Tồn biến thể `> 10`: cho mua số lượng nguyên dương không vượt tồn.
- Tồn từ `0` đến `10`: tạm hết hàng, khóa thêm giỏ/đặt mới.
- Backend kiểm tra lại điều kiện khi tạo đơn và khi nhân viên xác nhận.

### 3.3. Giỏ hàng

**FR-008: Thêm biến thể vào giỏ hàng**

- Tác nhân: Khách hàng.
- Cho thêm biến thể hợp lệ đang Còn hàng, với số lượng nguyên dương không vượt tồn được kiểm tra.
- Không cho thêm biến thể Tạm hết hàng.

**FR-009: Điều chỉnh số lượng trong giỏ hàng**

- Tác nhân: Khách hàng.
- Tăng, giảm số lượng nguyên dương; cập nhật tiền tạm tính.
- Không cho cập nhật lên số lượng lớn hơn tồn hiện có; kiểm tra lại khi đặt.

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
- Bắt buộc: họ tên người nhận, số điện thoại, tỉnh/thành, phường/xã, địa chỉ chi tiết.
- Tùy chọn: ghi chú giao hàng.
- Dùng dữ liệu hành chính được lưu tại Backend/PostgreSQL.
- Không triển khai lưu lại biểu mẫu giao hàng cho lần mua sau; một SĐT có thể đặt hộ nhiều người nhận.

**FR-013: Đặt hàng COD không cần tài khoản**

- Tác nhân: Khách hàng.
- Khách xem lại sản phẩm, phí giao và tổng COD, sau đó xác nhận lần cuối.
- Backend kiểm tra thông tin giao hàng, trạng thái sản phẩm/biến thể, ngưỡng tồn `> 10`, số lượng và tính lại giá, phí vận chuyển.
- Tạo đơn `CHO_XAC_NHAN`, lưu chi tiết và số tiền tại thời điểm đặt; chưa trừ hay giữ tồn.
- Ngăn đơn trùng do yêu cầu gửi lặp và rollback toàn bộ khi tạo thất bại.
- Kết quả: ghi nhận yêu cầu đặt hàng, chờ nhân viên gọi xác nhận.

**FR-014: Hiển thị kết quả đặt hàng và lựa chọn lưu Bill**

- Tác nhân: Khách hàng.
- Sau khi Backend tạo đơn thành công, hiển thị “Đặt hàng thành công!” và Bill thông tin đơn.
- Ngay bên dưới thông báo có câu “Lưu thông tin đơn hàng về thiết bị?” với Lưu/Không lưu.
- Lưu: tải ảnh Bill có QR; Không lưu: không tải ảnh và không hủy đơn.
- Cả hai trường hợp đều giữ tham chiếu truy cập đơn tại trình duyệt; không tự lưu biểu mẫu giao hàng cho lần mua sau.
- Truy cập không dựa vào mã đơn tuần tự.

### 3.5. Tra cứu đơn hàng

**FR-015: Tạo Bill ảnh và liên kết truy cập đơn**

- Tác nhân: Khách hàng.
- Sau khi tạo đơn, hệ thống sinh Bill có tên thương hiệu, mã đơn, thời điểm, người nhận, sản phẩm/biến thể, số lượng, giá, phí giao, tổng COD và QR ở header.
- Bill là phiếu tiếp nhận đơn, không phải chứng từ xác nhận đã thanh toán.
- QR trỏ tới đúng đơn thông qua cơ chế cấp quyền truy cập khó đoán, không tiết lộ thông tin cá nhân trong nội dung QR.
- Phiên bản đầu chỉ tải ảnh Bill, không xuất PDF.

**FR-016: Kiểm tra quyền truy cập qua Bill/QR**

- Tác nhân: Khách hàng.
- Backend xác minh liên kết truy cập hợp lệ và chỉ cấp quyền xem đúng đơn tương ứng.
- Tham chiếu lưu trong trình duyệt không tự làm bằng chứng được quyền truy cập.
- Phải có cách thu hồi/cấp lại quyền phù hợp nếu Bill bị lộ hoặc mất.
- Không dùng OTP SMS hoặc chức năng tra cứu công khai bằng họ tên/SĐT.

**FR-017: Xem chi tiết đơn từ QR hoặc trình duyệt**

- Tác nhân: Khách có quyền truy cập đơn hợp lệ.
- Hiển thị mã đơn, ngày đặt, danh sách hàng, số lượng, đơn giá, phí vận chuyển, tổng COD và thông tin nhận hàng ở phạm vi cần thiết.
- Không hiển thị tiến trình xử lý nội bộ, không cho tự sửa hoặc hủy đơn.
- Không truy cập được đơn khác bằng cách đổi mã ID.
- Sau khi giao thành công, có thể xuất hiện nút nhận xét cho dòng hàng đủ điều kiện.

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

**FR-020: Kiểm tra quyền nhận xét sản phẩm**

- Tác nhân: Khách có quyền gửi nhận xét hợp lệ.
- Backend kiểm tra quyền nhận xét được cấp phù hợp, dòng hàng thuộc đơn `GIAO_THANH_CONG`, thời hạn và số lần gửi.
- Quyền xem Bill không tự động chứng minh danh tính người mua; cách cấp quyền nhận xét riêng phải được hoàn thiện trong thiết kế bảo mật.

**FR-021: Gửi nhận xét sản phẩm**

- Tác nhân: Khách có quyền gửi nhận xét hợp lệ.
- Dữ liệu: nội dung văn bản bắt buộc, tối đa 3 ảnh tùy chọn; không có số sao.
- Chỉ tiếp nhận khi `delivered_at <= now < delivered_at + 24 giờ` và chưa nhận xét cho dòng chi tiết đơn.
- Backend kiểm tra dữ liệu, ảnh và yêu cầu gửi đồng thời; ghi nhận ở trạng thái `CHO_DUYET`.
- Một nhận xét chờ duyệt hoặc bị từ chối vẫn tính vào giới hạn một lần.

**FR-022: Xem nhận xét sản phẩm đã duyệt**

- Tác nhân: Khách hàng.
- Chỉ hiển thị nhận xét được Admin duyệt, bao gồm văn bản và ảnh hợp lệ.
- Không hiển thị nhận xét đang chờ duyệt, bị từ chối hoặc bị ẩn.
- Không hiển thị thông tin cá nhân nhạy cảm.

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
- Tạo, sửa sản phẩm, xóa mềm khi ngừng kinh doanh và ẩn khỏi danh mục công khai.
- Không dùng trạng thái thủ công Đang bán/Tạm ngừng bán thay thế ngưỡng tồn kho.
- Bảo toàn sản phẩm đã có trong lịch sử đơn.

**FR-029: Quản lý biến thể sản phẩm**

- Tác nhân: Nhân viên có quyền, Admin.
- Quản lý SKU duy nhất, giá, quy cách và tồn kho theo từng biến thể.
- Hai tình trạng hiển thị được tính tự động theo ngưỡng tồn kho `> 10` và `<= 10`.

**FR-030: Quản lý tồn kho**

- Tác nhân: Nhân viên có quyền, Admin.
- Xem và điều chỉnh tồn kho theo biến thể, nhập thêm hàng và ghi lịch sử biến động.
- Tồn kho được trừ khi chuyển đơn `CHO_XAC_NHAN` sang `DANG_CHUAN_BI`, không trừ lúc khách tạo đơn.
- Ngăn tồn âm, trừ/hoàn lặp và lỗi cập nhật đồng thời.

### 3.10. Quản lý đơn hàng

**FR-031: Xem danh sách đơn hàng**

- Tác nhân: Nhân viên có quyền, Admin.
- Xem, tìm kiếm, lọc theo trạng thái và phát hiện đơn mới `CHO_XAC_NHAN`.
- Đơn chưa xác nhận quá 24 giờ từ `created_at` được đánh dấu cần xử lý, không tự hủy.
- Chỉ hiển thị dữ liệu theo quyền nghiệp vụ.

**FR-032: Xem chi tiết đơn hàng nội bộ**

- Tác nhân: Nhân viên có quyền, Admin.
- Xem hàng, giá, địa chỉ, lịch sử, phí giao, các lần điều chỉnh và lý do hủy phù hợp quyền.
- Khác với trang Bill cho khách, trang nội bộ có trạng thái xử lý đơn.

**FR-033: Cập nhật trạng thái đơn hàng**

- Tác nhân: Nhân viên có quyền, Admin.
- Luồng chính: `CHO_XAC_NHAN -> DANG_CHUAN_BI -> DANG_GIAO -> GIAO_THANH_CONG`.
- Khi chuyển sang `DANG_CHUAN_BI`, phải ghi nhận khách đã xác nhận qua điện thoại, kiểm tra lại tồn `> 10`, đủ số lượng và trừ tồn cùng giao dịch.
- Nếu thiếu hàng, giữ nguyên đơn chờ và thông báo nhân viên liên hệ khách.
- Các trạng thái ngoại lệ gồm `DA_HUY`, `GIAO_THAT_BAI`, `CHO_HOAN_HANG`, `DA_HOAN_HANG`; chỉ chuyển theo quy tắc hợp lệ và ghi lịch sử.

**FR-034: Ghi nhận giao hàng thành công**

- Tác nhân: Nhân viên có quyền, Admin.
- Chỉ chuyển hợp lệ từ `DANG_GIAO` sang `GIAO_THANH_CONG`.
- Backend ghi `delivered_at` chính xác, không được sửa tùy tiện.
- Thời điểm này mở cửa sổ nhận xét 24 giờ, không hiển thị tiến trình xử lý cho khách.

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

**FR-040: Kiểm duyệt nhận xét sản phẩm**

- Tác nhân: Admin.
- Xem nội dung và tối đa 3 ảnh, duyệt, từ chối hoặc ẩn nhận xét vi phạm.
- Chỉ nhận xét `DA_DUYET` được công khai.
- Không tùy ý chỉnh nội dung gốc hoặc thêm điểm sao; lưu lịch sử kiểm duyệt.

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

### 3.15. Nghiệp vụ bán hàng bổ sung V2.0

**FR-044: Cấu hình bảng phí vận chuyển**

- Tác nhân: Admin.
- Quản lý mức phí chính xác và thời gian giao dự kiến theo tỉnh/thành, có ngoại lệ phường/xã khi cần.
- Dữ liệu địa chỉ hành chính Việt Nam hiện hành được quản lý trong Backend/PostgreSQL, không gọi API ngoài.
- Không cấu hình tính phí theo km.

**FR-045: Tính phí giao hàng và thời gian dự kiến**

- Tác nhân: Khách hàng, Backend.
- Căn cứ địa chỉ giao, Backend trả về một mức phí cụ thể trước khi khách xác nhận COD.
- Hải Phòng: 15.000–20.000đ, ngày hôm sau; miền Bắc ngoài Hải Phòng: 25.000–30.000đ, 2–3 ngày; miền Trung/Nam: 35.000đ, 4–5 ngày.
- Thời gian dự kiến tính từ lúc nhân viên xác nhận đơn; phí áp dụng tại thời điểm đặt được lưu cố định vào đơn.

**FR-046: Gọi điện xác nhận đơn**

- Tác nhân: Nhân viên có quyền, Admin.
- Liên hệ khách, xác nhận có đặt hàng, thông tin giao, sản phẩm, số lượng và tổng COD.
- Chỉ sau khi hợp lệ mới chuyển `DANG_CHUAN_BI` và trừ tồn.
- Nếu chưa xác nhận quá 24 giờ, cảnh báo cần xử lý chứ không tự hủy.

**FR-047: Chỉnh sửa đơn hàng trước bàn giao**

- Tác nhân: Nhân viên có quyền, Admin.
- Chỉnh người nhận, SĐT, địa chỉ, ghi chú, sản phẩm và số lượng khi đủ điều kiện.
- Backend tính lại giá, phí, chênh lệch tồn kho trong giao dịch an toàn; các thay đổi tiền phải được khách đồng ý.
- Nếu thiếu hàng thì từ chối sửa, giữ nguyên đơn và yêu cầu liên hệ khách.

**FR-048: Hủy đơn và xử lý hoàn tồn**

- Tác nhân: Nhân viên có quyền, Admin.
- Hủy trước giao theo điều kiện hợp lệ và bắt buộc nhập lý do.
- Chờ xác nhận chưa trừ tồn: không hoàn; đang chuẩn bị chưa bàn giao: hoàn đúng một lần; đang giao: không hủy trực tiếp, chuyển quy trình thu hồi.
- Lưu lịch sử thao tác.

**FR-049: Xử lý giao hàng thất bại**

- Tác nhân: Nhân viên có quyền, Admin, tác vụ Backend.
- Ghi nhận thời điểm thất bại, liên hệ khách để chọn giao lại hoặc hoàn hàng.
- Quá 72 giờ không có hướng xử lý hợp lệ, hệ thống tự chuyển `CHO_HOAN_HANG` và lưu lịch sử; chưa hoàn tồn.

**FR-050: Tiếp nhận và kiểm tra hàng hoàn**

- Tác nhân: Nhân viên có quyền, Admin.
- Chỉ cập nhật hoàn hàng sau khi nhận lại thực tế.
- Phân loại hàng đủ điều kiện bán; chỉ phần đạt mới cộng lại vào tồn, chống cộng lặp.
- Chuyển `DA_HOAN_HANG` sau xử lý hợp lệ.

**FR-051: Hỗ trợ cấp lại và thu hồi quyền truy cập Bill**

- Tác nhân: Nhân viên có quyền, Admin.
- Tiếp nhận yêu cầu của khách bị mất Bill/quyền truy cập, xác minh theo quy trình bảo mật được phê duyệt.
- Có khả năng cấp lại hoặc thu hồi quyền truy cập đơn; không cấp quyền chỉ dựa vào họ tên, SĐT hoặc mã đơn.
- Ghi nhật ký, tránh làm lộ mã truy cập trong log.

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
- Bao gồm chuyển xác nhận/trừ tồn, sửa/hủy đơn,
  hoàn tồn và xử lý giao thất bại quá hạn.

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
### 5.1. Xác thực người dùng nội bộ

**SEC-001: Xác thực tại Backend**

- Nhân viên và Admin phải đăng nhập trước khi truy cập
  các chức năng quản trị.
- Spring Security chịu trách nhiệm xác thực.
- Không tin tưởng vai trò do Frontend tự khai báo.
- Kiểm thử: Truy cập API quản trị khi chưa đăng nhập
  phải bị từ chối.

**SEC-002: Bảo vệ mật khẩu**

- Mật khẩu phải được băm bằng thuật toán phù hợp,
  chẳng hạn Argon2id hoặc BCrypt.
- Không lưu mật khẩu dạng văn bản thuần.
- Không trả mật khẩu hoặc giá trị băm qua API.
- Kiểm thử: Database không chứa mật khẩu thuần.

**SEC-003: Chống dò mật khẩu**

- Hạn chế số lần đăng nhập thất bại.
- Áp dụng giới hạn tần suất theo tài khoản
  và các tín hiệu rủi ro phù hợp.
- Không tiết lộ tài khoản có tồn tại hay không.
- Kiểm thử: Đăng nhập sai liên tiếp phải
  kích hoạt cơ chế hạn chế.

**SEC-004: Quản lý phiên đăng nhập**

- Phiên xác thực phải có thời hạn hiệu lực.
- Đăng xuất phải vô hiệu hóa phiên phù hợp.
- Khi thay đổi quyền hoặc vô hiệu hóa tài khoản,
  quyền truy cập phải được cập nhật kịp thời.
- Cookie phiên, nếu được sử dụng, phải cấu hình
  HttpOnly, Secure khi dùng HTTPS và SameSite phù hợp.
- Không lưu thông tin xác thực nhạy cảm
  trong localStorage.
- Kiểm thử: Phiên hết hạn không truy cập được API bảo vệ.

### 5.2. Phân quyền

**SEC-005: Kiểm soát quyền theo vai trò**

- Hệ thống phân biệt Khách hàng, Nhân viên và Admin.
- Nhân viên chỉ được sử dụng chức năng được cấp quyền.
- Backend kiểm tra quyền tại các API.
- Kiểm thử: Nhân viên không có quyền
  không được sử dụng chức năng Admin.

**SEC-006: Chống truy cập trái phép dữ liệu**

- Backend phải kiểm tra quyền trên từng tài nguyên.
- Không được truy cập dữ liệu khác chỉ bằng cách
  thay đổi ID trong đường dẫn hoặc request.
- Kiểm thử: Yêu cầu truy cập tài nguyên không có quyền
  phải bị từ chối.

**SEC-007: Ngăn tự nâng quyền**

- Chỉ Admin có quyền mới được phân quyền.
- Không chấp nhận vai trò do client tự gửi
  nếu người thực hiện không có thẩm quyền.
- Ghi nhật ký thay đổi quyền.
- Kiểm thử: Nhân viên không tự cấp quyền Admin.

### 5.3. Bảo vệ REST API

**SEC-008: Validation dữ liệu đầu vào**

- Backend kiểm tra kiểu dữ liệu, độ dài,
  định dạng và các ràng buộc nghiệp vụ.
- Không tin tưởng dữ liệu từ Frontend.
- Không xử lý dữ liệu vượt giới hạn cho phép.
- Kiểm thử: Request không hợp lệ bị từ chối an toàn.

**SEC-009: Phòng chống SQL Injection**

- Truy vấn dữ liệu sử dụng cơ chế tham số hóa.
- Không nối trực tiếp dữ liệu người dùng
  thành câu lệnh SQL.
- Tài khoản kết nối Database có quyền tối thiểu.
- Kiểm thử: Dữ liệu đầu vào không thể làm thay đổi
  cấu trúc truy vấn ngoài ý muốn.

**SEC-010: Phòng chống XSS**

- Nội dung do người dùng nhập phải được xử lý an toàn
  trước khi hiển thị trên trình duyệt.
- Hạn chế render HTML không đáng tin cậy.
- Nội dung HTML được phép sử dụng phải được làm sạch
  bằng cơ chế phù hợp.
- Kiểm thử: Nội dung nhập vào không thực thi
  mã ngoài ý muốn trên trình duyệt.

**SEC-011: Bảo vệ CSRF và CORS**

- Xác định cơ chế xác thực trước khi cấu hình CSRF.
- Nếu sử dụng xác thực bằng Cookie,
  phải có biện pháp chống CSRF phù hợp.
- CORS chỉ cho phép các origin được phê duyệt.
- Không coi CORS là cơ chế xác thực hay phân quyền.
- Kiểm thử: Request không hợp lệ từ nguồn ngoài
  bị xử lý theo chính sách bảo mật.

**SEC-012: Giới hạn tần suất yêu cầu**

- Hạn chế lạm dụng API đăng nhập, tạo đơn, liên hệ,
  truy cập liên kết Bill và gửi nhận xét.
- Không tiết lộ thông tin đơn hàng khi yêu cầu thất bại.
- Kiểm thử: Gửi dồn dập bị hạn chế phù hợp.


### 5.4. Bảo vệ dữ liệu khách hàng

**SEC-013: Bảo vệ quyền truy cập Bill/QR**

- Không công khai đơn chỉ bằng mã đơn tuần tự.
- Backend phải kiểm tra quyền truy cập gắn với đúng đơn.
- Liên kết QR cần mã khó đoán, có cách thu hồi/cấp lại.
- Tham chiếu localStorage không tự cấp quyền tại Backend.
- Không lưu mã truy cập nhạy cảm vào log.
- Giới hạn dữ liệu cá nhân có thể xem từ Bill.
- Kiểm thử: Mã không hợp lệ, hết hiệu lực hoặc
  thuộc đơn khác không được xem dữ liệu riêng tư.


**SEC-014: Bảo vệ dữ liệu cá nhân**

- Chỉ thu thập thông tin cần thiết cho nghiệp vụ.
- Chỉ người có quyền mới được xem thông tin riêng tư.
- Không trả về dữ liệu cá nhân không cần thiết.
- Có chính sách lưu trữ và xử lý dữ liệu phù hợp.
- Kiểm thử: API không trả về trường dữ liệu vượt quyền.

**SEC-015: Bảo vệ quyền gửi nhận xét**

- Quyền xem Bill không tự động là bằng chứng danh tính.
- Backend kiểm tra quyền gửi nhận xét theo cơ chế
  được thiết kế riêng và được phê duyệt.
- Chỉ dòng đơn đã giao thành công, trong thời hạn
  `delivered_at <= now < delivered_at + 24 giờ`.
- Mỗi dòng chỉ một nhận xét, có ràng buộc chống trùng.
- Kiểm tra nội dung và tối đa 3 ảnh tải lên an toàn.
- Kiểm thử: Không đủ quyền, quá hạn, gửi trùng,
  quá số ảnh hoặc đơn chưa giao đều bị từ chối.


### 5.5. Bảo vệ Database và cấu hình

**SEC-016: Bảo vệ kết nối Database**

- Frontend không kết nối trực tiếp PostgreSQL.
- Chỉ Backend được sử dụng thông tin kết nối Database.
- Áp dụng TLS cho kết nối khi môi trường hỗ trợ
  và yêu cầu cấu hình an toàn.
- Tách quyền ứng dụng khỏi quyền quản trị Database.
- Kiểm thử: Frontend không chứa mật khẩu Database.

**SEC-017: Quản lý thông tin bí mật**

- Không đưa mật khẩu, API secret hoặc private key
  vào mã nguồn hay tài liệu GitHub.
- Sử dụng biến môi trường hoặc dịch vụ quản lý secrets.
- Tạo file cấu hình mẫu không chứa thông tin thật.
- Secret bị lộ phải được thu hồi hoặc thay đổi.
- Kiểm thử: Kiểm tra repository và cấu hình build
  không chứa secrets.

### 5.6. Nhật ký và xử lý lỗi

**SEC-018: Nhật ký hoạt động bảo mật**

- Ghi nhận đăng nhập thất bại, từ chối truy cập,
  thay đổi quyền và các thao tác quản trị quan trọng.
- Nhật ký có người thực hiện, hành động,
  thời điểm và kết quả khi phù hợp.
- Không ghi mật khẩu, mã OTP, token hoặc secrets.
- Bảo vệ nhật ký khỏi truy cập và sửa đổi trái phép.
- Kiểm thử: Sự kiện quan trọng được ghi nhận chính xác.

**SEC-019: Xử lý lỗi an toàn**

- API trả về mã HTTP và thông báo lỗi phù hợp.
- Không công khai stack trace, truy vấn SQL,
  đường dẫn hệ thống hoặc thông tin bí mật.
- Lỗi nội bộ được ghi nhận ở phía Backend.
- Kiểm thử: Request gây lỗi không làm lộ
  thông tin cấu hình hệ thống.

### 5.7. Kiểm thử bảo mật

**SEC-020: Kiểm thử trước triển khai**

- Kiểm thử xác thực và phân quyền.
- Kiểm thử truy cập trái phép dữ liệu đơn hàng.
- Kiểm thử validation và bảo vệ API.
- Kiểm thử điều kiện đánh giá sản phẩm.
- Kiểm thử quản lý phiên và bảo vệ secrets.
- Ghi nhận kết quả thực tế và lỗi cần khắc phục.
- Không triển khai production khi còn lỗ hổng
  nghiêm trọng chưa được xử lý.


## 6. TIÊU CHÍ CHẤP NHẬN VÀ TRUY VẾT YÊU CẦU

### 6.1. Mục đích

Thiết lập mối liên hệ giữa yêu cầu hệ thống,
quy tắc nghiệp vụ và các trường hợp kiểm thử.

Mỗi yêu cầu phải có phương pháp xác minh
và kết quả kiểm thử được ghi nhận rõ ràng.

### 6.2. Quy ước mã định danh

| Mã | Ý nghĩa |
|---|---|
| FR-xxx | Yêu cầu chức năng |
| NFR-xxx | Yêu cầu phi chức năng |
| BR-xxx | Quy tắc nghiệp vụ |
| SEC-xxx | Yêu cầu bảo mật |
| TC-xxx | Trường hợp kiểm thử |

Các mã được sử dụng nhất quán trong SRS,
tài liệu API, thiết kế hệ thống và kiểm thử.

### 6.3. Nguyên tắc chấp nhận

Một yêu cầu chỉ được xác nhận đạt khi:

1. Chức năng đã được triển khai.
2. Đáp ứng đúng yêu cầu đã được phê duyệt.
3. Có trường hợp kiểm thử tương ứng.
4. Kết quả thực tế phù hợp kết quả mong đợi.
5. Không còn lỗi nghiêm trọng ảnh hưởng
   đến yêu cầu được kiểm tra.
6. Có bằng chứng kiểm thử khi cần thiết.

Trạng thái kiểm thử bao gồm:

- Chưa thực hiện.
- Đạt.
- Không đạt.
- Bị chặn.
- Không áp dụng (cần nêu lý do).

### 6.4. Tiêu chí chấp nhận nghiệp vụ

**AC-001: Xem sản phẩm**

- Khách hàng xem được sản phẩm đang bán.
- Sản phẩm bị ẩn không xuất hiện công khai.
- Thông tin biến thể và giá hiển thị phù hợp.
- Liên kết: FR-001, FR-002, FR-006, FR-007.

**AC-002: Tìm kiếm và lọc**

- Tìm kiếm trả về kết quả phù hợp từ khóa.
- Lọc và phân trang hoạt động đúng.
- Không có kết quả được xử lý phù hợp.
- Liên kết: FR-003, FR-004, FR-005.

**AC-003: Giỏ hàng**

- Khách có thể thêm, sửa và xóa dòng hàng.
- Số lượng phải hợp lệ.
- Tổng tiền tạm tính chính xác.
- Liên kết: FR-008 đến FR-011.

**AC-004: Đặt hàng COD và Bill**

- Khách đặt không tài khoản, xem lại tổng COD và tạo
  đơn `CHO_XAC_NHAN` mà chưa trừ tồn.
- Bill ảnh có QR hiển thị và Lưu/Không lưu hoạt động đúng.
- Trường hợp Không lưu vẫn lưu tham chiếu đơn trên trình duyệt.
- Liên kết: FR-012 đến FR-016, BR-001 đến BR-004,
  BR-015, NFR-008.

**AC-005: Truy cập chi tiết đơn**

- Chỉ liên kết có quyền hợp lệ mở được đúng đơn.
- Không lộ tiến trình nội bộ và không cho truy cập đơn khác.
- Không cần OTP SMS hay tra cứu công khai theo SĐT.
- Liên kết: FR-015 đến FR-017, FR-051,
  BR-004, SEC-013.

**AC-006: Nhận xét sản phẩm**

- Chỉ nhận xét khi đơn đã giao, đủ quyền, trong 24 giờ.
- Nội dung văn bản bắt buộc, tối đa 3 ảnh, không có sao.
- Chỉ một nhận xét trên một dòng đơn; cần Admin duyệt.
- Liên kết: FR-020 đến FR-022, FR-040,
  BR-007 đến BR-010, BR-023, SEC-015.


**AC-007: Xác thực và phân quyền**

- Nhân viên, Admin đăng nhập hợp lệ.
- Tài khoản không có quyền bị từ chối.
- Không thể tự nâng quyền trái phép.
- Liên kết: FR-023 đến FR-026,
  FR-035, FR-036; SEC-001 đến SEC-007.

**AC-008: Quản lý sản phẩm và tồn kho**

- Sản phẩm ngừng kinh doanh được xóa mềm.
- Tồn kho theo biến thể `> 10` là Còn hàng,
  từ `0` đến `10` là Tạm hết hàng.
- Không trừ tồn khi khách vừa tạo đơn.
- Không tồn âm hoặc trừ tồn đồng thời quá số lượng.
- Liên kết: FR-027 đến FR-030, BR-011, BR-012, BR-016.

**AC-009: Quản lý vòng đời đơn và giao hàng**

- Nhân viên gọi xác nhận trước khi trừ tồn/chuyển chuẩn bị.
- Đơn chờ xác nhận quá 24 giờ được cảnh báo, không tự hủy.
- Sửa đơn thiếu hàng giữ nguyên đơn cũ; hủy phải có lý do.
- Đơn thất bại quá 72 giờ chưa xử lý chuyển chờ hoàn.
- Hoàn tồn chỉ cho hàng đã thực nhận đủ điều kiện bán.
- Liên kết: FR-031 đến FR-034, FR-046 đến FR-050,
  BR-013, BR-014, BR-017 đến BR-020, BR-022.


**AC-010: Quản lý nội dung**

- Người có quyền quản lý bài viết,
  banner và nội dung trang chủ.
- Nội dung chưa công khai không hiển thị.
- Liên kết: FR-037 đến FR-039.

**AC-011: Liên hệ và kiểm duyệt**

- Khách hàng gửi liên hệ hợp lệ.
- Người có quyền xử lý liên hệ.
- Admin quản lý đánh giá theo quyền.
- Liên kết: FR-018, FR-019,
  FR-040, FR-041.

**AC-012: Báo cáo và nhật ký**

- Admin có quyền xem báo cáo.
- Hoạt động quản trị quan trọng
  được ghi nhận theo yêu cầu.
- Liên kết: FR-042, FR-043;
  SEC-018.

**AC-013: Vận chuyển theo địa bàn**

- Backend tính phí cụ thể dựa vào tỉnh/thành, phường/xã
  với dữ liệu lưu nội bộ.
- Thời gian giao dự kiến tính từ lúc nhân viên xác nhận.
- Không gọi API bản đồ, không tính km.
- Liên kết: FR-044, FR-045, BR-021.

### 6.5. Ma trận truy vết ban đầu

| Mã yêu cầu | Test case dự kiến | Trạng thái |
|---|---|---|
| FR-001 | TC-001 | Chưa thực hiện |
| FR-008 | TC-002 | Chưa thực hiện |
| FR-013 | TC-003 | Chưa thực hiện |
| FR-016 | TC-SALE-021 | Chưa thực hiện |
| FR-021 | TC-005 | Chưa thực hiện |
| FR-023 | TC-006 | Chưa thực hiện |
| FR-033 | TC-007 | Chưa thực hiện |
| FR-036 | TC-008 | Chưa thực hiện |
| SEC-006 | TC-009 | Chưa thực hiện |
| SEC-013 | TC-SALE-020, TC-SALE-021 | Chưa thực hiện |
| SEC-015 | TC-011 | Chưa thực hiện |
| NFR-004 | TC-012 | Chưa thực hiện |
| NFR-008 | TC-SALE-007, TC-SALE-009, TC-SALE-013 | Chưa thực hiện |
| FR-045 | TC-SALE-029 | Chưa thực hiện |
| FR-048 | TC-SALE-014 | Chưa thực hiện |
| FR-049 | TC-SALE-016 | Chưa thực hiện |
| FR-050 | TC-SALE-018 | Chưa thực hiện |

Bảng trên là mẫu truy vết ban đầu,
chưa bao phủ toàn bộ yêu cầu hệ thống.

Ma trận đầy đủ sẽ được lập trong:
docs/02-yeu-cau/ma-tran-chuc-nang.md

Mỗi yêu cầu có thể liên kết với nhiều test case.
Mỗi test case có thể kiểm tra nhiều yêu cầu.

### 6.6. Quy trình xác minh

1. Kiểm tra mã yêu cầu trong SRS.
2. Xác định các tình huống cần kiểm thử.
3. Thiết kế test case với dữ liệu đầu vào,
   các bước thực hiện và kết quả mong đợi.
4. Thực hiện kiểm thử trong môi trường xác định.
5. Ghi nhận kết quả thực tế và bằng chứng.
6. Tạo issue đối với lỗi phát hiện.
7. Kiểm thử lại sau khi sửa.
8. Cập nhật trạng thái truy vết.

### 6.7. Trách nhiệm kiểm thử

- Vũ Quốc Cường phụ trách kiểm thử tích hợp
  và kiểm thử toàn hệ thống.
- Các thành viên Backend kiểm thử module
  do mình phát triển.
- Cả nhóm tham gia rà soát yêu cầu
  và trường hợp kiểm thử liên quan.
- Kết quả phải phản ánh đúng quá trình
  kiểm thử đã thực hiện.

### 6.8. Điều kiện nghiệm thu

Hệ thống chỉ được đề xuất nghiệm thu khi:

- Các yêu cầu bắt buộc đã được triển khai.
- Các test case quan trọng được thực hiện.
- Các lỗi nghiêm trọng đã được xử lý.
- Các yêu cầu bảo mật quan trọng đạt kiểm thử.
- Tài liệu và kết quả kiểm thử được cập nhật.
- Phiên bản triển khai hoạt động theo phạm vi
  đã được nhóm phê duyệt.

### 6.9. Trạng thái hiện tại

Tài liệu SRS phiên bản 2.0 đang chờ phê duyệt và đồng bộ lên GitHub.

Chưa có kết quả kiểm thử hệ thống được xác nhận.
Các tiêu chí và mã test case là kế hoạch dự kiến.


---

## LỊCH SỬ CẬP NHẬT

| Phiên bản | Nội dung | Trạng thái |
|---|---|---|
| 0.1 | Giới thiệu, tổng quan và quy tắc nghiệp vụ nền tảng | Dự thảo |
| 2.0 | Đồng bộ nghiệp vụ bán hàng với tài liệu quy trình V2.0 | Đã phê duyệt nội dung |
