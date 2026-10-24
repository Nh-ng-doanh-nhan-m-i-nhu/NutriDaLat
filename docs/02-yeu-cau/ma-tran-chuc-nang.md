
# MA TRẬN CHỨC NĂNG VÀ PHÂN QUYỀN NUTRIDALAT

**Phiên bản:** 0.1  
**Trạng thái:** Dự thảo thiết kế phân quyền  
**Tài liệu tham chiếu:** srs-nutridalat.md

## 1. Mục đích

Tài liệu xác định quyền truy cập và thao tác của
các nhóm người dùng trên hệ thống NutriDaLat.

Đây là cơ sở xây dựng Spring Security, REST API,
giao diện quản trị và kiểm thử phân quyền.

## 2. Các nhóm người dùng

### 2.1. Khách hàng

- Không bắt buộc đăng ký hoặc đăng nhập.
- Được sử dụng chức năng mua sắm công khai.
- Phải xác minh quyền khi truy cập dữ liệu đơn hàng
  hoặc gửi đánh giá sản phẩm.

### 2.2. Nhân viên

- Phải đăng nhập bằng tài khoản nội bộ.
- Được cấp các quyền nghiệp vụ cụ thể.
- Không mặc nhiên có quyền quản lý mọi chức năng.
- Không được tự nâng quyền.

### 2.3. Admin

- Phải đăng nhập bằng tài khoản nội bộ.
- Có quyền quản trị theo chính sách hệ thống.
- Chịu trách nhiệm quản lý tài khoản và phân quyền.
- Các thao tác nhạy cảm phải được ghi nhật ký.

## 3. Quy ước ma trận

| Ký hiệu | Ý nghĩa |
|---|---|
| C | Được truy cập công khai |
| V | Cần xác minh người mua |
| P | Cần quyền nghiệp vụ tương ứng |
| A | Chỉ Admin có quyền |
| - | Không được phép |

Lưu ý:

- Quyền được kiểm tra tại Backend.
- Việc ẩn chức năng trên Frontend không thay thế
  kiểm tra quyền truy cập.
- Người dùng nội bộ có thể sử dụng chức năng
  mua sắm công khai như khách hàng.

## 4. Ma trận chức năng khách hàng

| Chức năng | Khách hàng | Nhân viên | Admin | SRS |
|---|---|---|---|---|
| Xem sản phẩm | C | C | C | FR-001, FR-002 |
| Tìm kiếm sản phẩm | C | C | C | FR-003 |
| Lọc, phân trang | C | C | C | FR-004, FR-005 |
| Chọn biến thể | C | C | C | FR-006, FR-007 |
| Thêm vào giỏ hàng | C | C | C | FR-008 |
| Cập nhật giỏ hàng | C | C | C | FR-009 |
| Xóa dòng giỏ hàng | C | C | C | FR-010 |
| Xem tổng tạm tính | C | C | C | FR-011 |
| Nhập thông tin giao hàng | C | C | C | FR-012 |
| Đặt hàng COD | C | C | C | FR-013, FR-014 |
| Yêu cầu tra cứu đơn | C | C | C | FR-015 |
| Xác minh người mua | V | V | V | FR-016 |
| Xem đơn đã xác minh | V | V | V | FR-017 |
| Gửi liên hệ | C | C | C | FR-018, FR-019 |
| Gửi đánh giá | V | V | V | FR-020, FR-021 |
| Xem đánh giá công khai | C | C | C | FR-022 |

Các quyền V chỉ có hiệu lực với đơn hàng hoặc
dòng đơn hàng đã được xác minh phù hợp.

## 5. Ma trận chức năng quản trị

| Chức năng | Khách hàng | Nhân viên | Admin | SRS |
|---|---|---|---|---|
| Đăng nhập quản trị | - | P | A | FR-023 |
| Đăng xuất | - | P | A | FR-024 |
| Quản lý thông tin cá nhân | - | P | A | FR-025 |
| Đổi mật khẩu | - | P | A | FR-026 |
| Quản lý danh mục | - | P | A | FR-027 |
| Quản lý sản phẩm | - | P | A | FR-028 |
| Quản lý biến thể | - | P | A | FR-029 |
| Quản lý tồn kho | - | P | A | FR-030 |
| Xem danh sách đơn hàng | - | P | A | FR-031 |
| Xem chi tiết đơn hàng | - | P | A | FR-032 |
| Cập nhật trạng thái đơn | - | P | A | FR-033 |
| Ghi nhận giao thành công | - | P | A | FR-034 |
| Quản lý tài khoản nội bộ | - | - | A | FR-035 |
| Quản lý vai trò, quyền | - | - | A | FR-036 |
| Quản lý bài viết | - | P | A | FR-037 |
| Quản lý banner | - | P | A | FR-038 |
| Quản lý nội dung trang chủ | - | - | A | FR-039 |
| Kiểm duyệt đánh giá | - | - | A | FR-040 |
| Quản lý liên hệ | - | P | A | FR-041 |
| Xem báo cáo quản trị | - | - | A | FR-042 |
| Xem nhật ký hoạt động | - | - | A | FR-043 |

Ghi chú:

- P chỉ có hiệu lực khi tài khoản được cấp quyền.
- A yêu cầu tài khoản Admin có quyền thích hợp.
- Các API phải từ chối truy cập khi thiếu quyền.
- Người dùng nội bộ không được dùng chức năng
  công khai để bỏ qua cơ chế xác minh người mua.

## 6. Danh mục quyền nghiệp vụ dự kiến

### 6.1. Sản phẩm

- DANH_MUC_XEM
- DANH_MUC_TAO
- DANH_MUC_SUA
- SAN_PHAM_XEM
- SAN_PHAM_TAO
- SAN_PHAM_SUA
- SAN_PHAM_DOI_TRANG_THAI
- BIEN_THE_QUAN_LY
- TON_KHO_XEM
- TON_KHO_DIEU_CHINH

### 6.2. Đơn hàng

- DON_HANG_XEM
- DON_HANG_XEM_CHI_TIET
- DON_HANG_CAP_NHAT_TRANG_THAI
- DON_HANG_XAC_NHAN_GIAO

### 6.3. Nội dung và tương tác

- BAI_VIET_QUAN_LY
- BANNER_QUAN_LY
- TRANG_CHU_QUAN_LY
- DANH_GIA_KIEM_DUYET
- LIEN_HE_XEM
- LIEN_HE_XU_LY

### 6.4. Quản trị hệ thống

- TAI_KHOAN_QUAN_LY
- VAI_TRO_QUAN_LY
- PHAN_QUYEN_QUAN_LY
- BAO_CAO_XEM
- NHAT_KY_XEM

Danh mục quyền sẽ được rà soát khi thiết kế API.
Chưa coi đây là danh mục quyền cuối cùng.

## 7. Quy tắc kiểm soát truy cập

**AUTH-001:** Mọi API quản trị yêu cầu xác thực.

**AUTH-002:** Backend kiểm tra quyền tương ứng
trước khi thực hiện nghiệp vụ.

**AUTH-003:** Tài khoản nhân viên không được
tự nâng quyền hoặc sửa vai trò của mình.

**AUTH-004:** Mọi yêu cầu truy cập đơn hàng
của khách phải được xác minh phù hợp.

**AUTH-005:** Không sử dụng ID tài nguyên
làm bằng chứng sở hữu hoặc quyền truy cập.

**AUTH-006:** Thay đổi quyền phải được
ghi nhận trong nhật ký hoạt động.

**AUTH-007:** Chức năng chỉnh sửa tồn kho
phải kiểm tra quyền và tính hợp lệ dữ liệu.

**AUTH-008:** Chức năng đánh giá phải kiểm tra
điều kiện tại Backend, không chỉ tại Frontend.

## 8. Quy tắc bảo mật khi triển khai

- Dùng Spring Security kiểm soát xác thực.
- Dùng kiểm tra quyền ở API và tầng nghiệp vụ
  đối với dữ liệu cần bảo vệ.
- Áp dụng nguyên tắc quyền tối thiểu.
- Trả HTTP 401 khi yêu cầu cần xác thực
  nhưng chưa có phiên hợp lệ.
- Trả HTTP 403 khi đã xác thực nhưng thiếu quyền.
- Các trường hợp dữ liệu riêng tư cần xử lý
  phản hồi phù hợp để tránh tiết lộ sự tồn tại.
- Không tin tưởng quyền hoặc vai trò
  được Frontend gửi lên.
- Không dựa vào localStorage để cấp quyền.

## 9. Kiểm thử phân quyền dự kiến

| Test case | Nội dung | Kết quả mong đợi |
|---|---|---|
| TC-AUTH-001 | Khách truy cập API quản trị | Bị từ chối |
| TC-AUTH-002 | Nhân viên không có quyền sửa sản phẩm | Bị từ chối |
| TC-AUTH-003 | Nhân viên tự nâng quyền | Bị từ chối |
| TC-AUTH-004 | Truy cập đơn hàng chưa xác minh | Bị từ chối |
| TC-AUTH-005 | Người mua truy cập đơn khác | Bị từ chối |
| TC-AUTH-006 | Tạo đánh giá không đủ điều kiện | Bị từ chối |
| TC-AUTH-007 | Admin hợp lệ sử dụng chức năng được cấp | Được phép |
| TC-AUTH-008 | Tài khoản bị vô hiệu hóa truy cập API | Bị từ chối |

Các test case trên chưa được thực hiện.

## 10. Trạng thái tài liệu

Tài liệu ở phiên bản dự thảo.

Chưa triển khai cơ chế phân quyền thực tế.
Danh mục quyền và cơ chế xác minh sẽ được
hoàn thiện trong giai đoạn thiết kế Backend.
