# MA TRẬN CHỨC NĂNG VÀ PHÂN QUYỀN NUTRIDALAT

**Phiên bản:** 2.1 (REV2)
**Trạng thái:** DRAFT – Cập nhật CR-SHIP-01 (Mô hình vận chuyển Hybrid Geoapify - Hiệu chỉnh REV2)
**Ngày cập nhật:** 13/11/2026
**Căn cứ phê duyệt:** Quyết định phê duyệt có điều kiện CR-SHIP-01 và yêu cầu hiệu chỉnh REV2 từ Điều phối tổng (Chat 00)
**Tài liệu tham chiếu:** `srs-nutridalat.md` (SRS V2.1), `quy-trinh-don-hang-va-ton-kho.md` (nghiệp vụ V2.1)
**Phạm vi:** Khách hàng không có tài khoản, Nhân viên, Admin

## 1. Mục đích

Tài liệu xác định quyền truy cập và thao tác đối với chức năng NutriDaLat, làm căn cứ triển khai Spring Security, REST API, giao diện và kiểm thử. Đây là ma trận **phân quyền dự kiến**, không xác nhận tính năng đã được lập trình hoặc kiểm thử.

## 2. Nhóm người dùng

### 2.1. Khách hàng

- Không phải tạo tài khoản khi mua COD.
- Được sử dụng các chức năng mua hàng công khai.
- Chỉ được xem thông tin riêng tư của **đúng đơn hàng** khi Backend chấp nhận quyền truy cập của yêu cầu đó.
- Chỉ được nhận xét dòng hàng đã giao thành công, trong 24 giờ, sau kiểm tra quyền bổ sung phù hợp.
- Không tự thay đổi trạng thái, sửa hay hủy đơn qua website; liên hệ nhân viên nếu cần hỗ trợ.

### 2.2. Nhân viên

- Phải đăng nhập bằng tài khoản nội bộ.
- Quyền được cấp theo từng thao tác, nguyên tắc ít quyền nhất.
- Không mặc nhiên được sử dụng mọi chức năng quản trị hoặc tự cấp quyền.
- Việc nhân viên sử dụng giao diện khách hàng không tạo ra quyền truy cập đơn hàng của khách khác.

### 2.3. Admin

- Phải đăng nhập và được kiểm tra quyền tại Backend.
- Chịu trách nhiệm quản lý người dùng nội bộ, phân quyền, cấu hình và giám sát.
- Quyền quản trị không được dùng để bỏ qua điều kiện tồn kho, trạng thái đơn và nhật ký.

## 3. Quy ước ma trận

| Ký hiệu | Ý nghĩa |
|---|---|
| C | Công khai, không yêu cầu đăng nhập; Backend vẫn kiểm tra dữ liệu và nghiệp vụ |
| V | Quyền truy cập giới hạn theo **đúng đơn/dòng hàng** đã được Backend kiểm tra; không đồng nghĩa QR hoặc `localStorage` tự chứng minh danh tính |
| P | Cần đăng nhập và có quyền nghiệp vụ tương ứng |
| A | Chỉ Admin có quyền nghiệp vụ tương ứng |
| - | Không được phép theo vai trò đó |

**Lưu ý:** C/P/A thể hiện điều kiện *vai trò*, không thay thế validation, kiểm tra trạng thái hoặc quyền tài nguyên. Thành viên nội bộ có thể mua như khách, nhưng muốn sử dụng quyền V phải qua cùng cơ chế kiểm tra quyền của khách. Quyền cụ thể của từng nhân viên được cấp riêng, không mặc định theo chức danh.

## 4. Ma trận chức năng khách hàng

| Chức năng | Khách hàng | Nhân viên | Admin | SRS |
|---|:---:|:---:|:---:|---|
| Xem danh sách sản phẩm công khai | C | C | C | FR-001 |
| Xem chi tiết sản phẩm | C | C | C | FR-002 |
| Tìm kiếm sản phẩm | C | C | C | FR-003 |
| Lọc, sắp xếp sản phẩm | C | C | C | FR-004 |
| Phân trang | C | C | C | FR-005 |
| Chọn biến thể | C | C | C | FR-006 |
| Kiểm tra khả năng mua biến thể | C | C | C | FR-007 |
| Thêm biến thể vào giỏ | C | C | C | FR-008 |
| Điều chỉnh số lượng giỏ | C | C | C | FR-009 |
| Xóa dòng giỏ | C | C | C | FR-010 |
| Xem tổng tiền giỏ | C | C | C | FR-011 |
| Nhập thông tin giao hàng | C | C | C | FR-012 |
| Đặt hàng COD | C | C | C | FR-013 |
| Xem kết quả đặt hàng, chọn Lưu/Không lưu Bill | C | C | C | FR-014 |
| Nhận Bill ảnh/QR và tham chiếu truy cập của **đơn vừa tạo** | C | C | C | FR-015 |
| Kiểm tra quyền mở liên kết Bill/QR | V | V | V | FR-016 |
| Xem chi tiết đúng đơn đã được cấp quyền | V | V | V | FR-017 |
| Gửi liên hệ | C | C | C | FR-018 |
| Xem kết quả gửi liên hệ | C | C | C | FR-019 |
| Kiểm tra quyền nhận xét cho dòng hàng | V | V | V | FR-020 |
| Gửi nhận xét văn bản, tối đa 3 ảnh | V | V | V | FR-021 |
| Xem nhận xét đã duyệt | C | C | C | FR-022 |
| Xem phí giao hàng và ETA dự kiến trước khi đặt | C | C | C | FR-045 |

**Ràng buộc:** `FR-015` chỉ trả quyền truy cập của đơn mới tạo sau khi giao dịch đặt hàng thành công; không phải endpoint công khai tạo Bill cho bất kỳ mã đơn nào. Quyền V phải do Backend xác thực theo phạm vi từng đơn hoặc từng dòng chi tiết đơn. Không hỗ trợ tìm đơn công khai bằng số điện thoại, tên hoặc mã đơn tuần tự. Khách không xem trạng thái vận hành nội bộ trên trang Bill/QR.

## 5. Ma trận chức năng quản trị

| Chức năng | Khách hàng | Nhân viên | Admin | SRS |
|---|:---:|:---:|:---:|---|
| Đăng nhập quản trị | - | P | A | FR-023 |
| Đăng xuất | - | P | A | FR-024 |
| Quản lý thông tin cá nhân | - | P | A | FR-025 |
| Đổi mật khẩu | - | P | A | FR-026 |
| Quản lý danh mục | - | P | A | FR-027 |
| Quản lý sản phẩm, xóa mềm | - | P | A | FR-028 |
| Quản lý biến thể, SKU, giá | - | P | A | FR-029 |
| Xem/điều chỉnh tồn kho | - | P | A | FR-030 |
| Xem danh sách đơn hàng | - | P | A | FR-031 |
| Xem chi tiết đơn hàng nội bộ | - | P | A | FR-032 |
| Cập nhật trạng thái đơn hợp lệ | - | P | A | FR-033 |
| Ghi nhận giao thành công, `delivered_at` | - | P | A | FR-034 |
| Quản lý tài khoản nội bộ | - | - | A | FR-035 |
| Quản lý vai trò và quyền | - | - | A | FR-036 |
| Quản lý bài viết | - | P | A | FR-037 |
| Quản lý banner | - | P | A | FR-038 |
| Quản lý nội dung trang chủ | - | - | A | FR-039 |
| Kiểm duyệt nhận xét | - | - | A | FR-040 |
| Quản lý liên hệ | - | P | A | FR-041 |
| Xem báo cáo quản trị | - | - | A | FR-042 |
| Xem nhật ký hoạt động | - | - | A | FR-043 |
| Cấu hình bảng phí vận chuyển | - | - | A | FR-044 |
| Gọi điện, xác nhận đơn trước chuẩn bị | - | P | A | FR-046 |
| Chỉnh sửa đơn trước bàn giao | - | P | A | FR-047 |
| Hủy đơn hợp lệ, ghi lý do, hoàn tồn phù hợp | - | P | A | FR-048 |
| Xử lý giao thất bại, giao lại hoặc chờ hoàn | - | P | A | FR-049 |
| Tiếp nhận, kiểm tra hàng hoàn | - | P | A | FR-050 |
| Cấp lại/thu hồi quyền truy cập Bill sau xác minh | - | P | A | FR-051 |

**Lưu ý:** Tác vụ tự động đánh dấu đơn chờ xác nhận quá 24 giờ hoặc chuyển giao thất bại quá 72 giờ do Backend thực hiện bằng tác vụ hệ thống, không cấp quyền C/V/P trực tiếp để gọi tùy ý. Admin vẫn phải tuân thủ điều kiện giao dịch và ghi nhật ký.

## 6. Danh mục quyền nghiệp vụ dự kiến

Tên quyền dùng chữ in hoa và dấu gạch dưới, để triển khai Spring Security. Danh mục dưới đây cần được nhóm thống nhất khi thiết kế endpoint; chưa phải tên enum/database đã triển khai.

### 6.1. Danh mục, sản phẩm và tồn kho

- `DANH_MUC_XEM`, `DANH_MUC_TAO`, `DANH_MUC_SUA`
- `SAN_PHAM_XEM`, `SAN_PHAM_TAO`, `SAN_PHAM_SUA`, `SAN_PHAM_XOA_MEM`
- `BIEN_THE_QUAN_LY`
- `TON_KHO_XEM`, `TON_KHO_DIEU_CHINH`

Không sử dụng quyền bật/tắt `DANG_BAN` thủ công để thay thế quy tắc tự xác định `CON_HANG` (tồn > 10) và `TAM_HET_HANG` (tồn ≤ 10). Quyền xóa mềm khác quyền điều chỉnh tồn.

### 6.2. Đơn hàng

- `DON_HANG_XEM`
- `DON_HANG_XEM_CHI_TIET`
- `DON_HANG_XAC_NHAN`
- `DON_HANG_CAP_NHAT_TRANG_THAI`
- `DON_HANG_XAC_NHAN_GIAO`
- `DON_HANG_CHINH_SUA`
- `DON_HANG_HUY`
- `DON_HANG_XU_LY_GIAO_THAT_BAI`
- `DON_HANG_XU_LY_HOAN`
- `BILL_HO_TRO_TRUY_CAP`

Mỗi quyền là điều kiện cần, không phải điều kiện đủ. Ví dụ `DON_HANG_XAC_NHAN` chỉ có hiệu lực khi đã liên hệ khách và Backend xác nhận tồn kho hợp lệ trong giao dịch trừ tồn.

### 6.3. Vận chuyển

- `PHI_VAN_CHUYEN_XEM`
- `PHI_VAN_CHUYEN_CAU_HINH` (Admin)

Khách hàng sử dụng API báo giá cước công khai theo địa chỉ được chọn. Hệ thống áp dụng mô hình vận chuyển Hybrid: ưu tiên xác định khoảng cách đường bộ thực tế bằng Geoapify API (Geocoding & Routing) kết hợp công thức phí tham số trong Backend; sử dụng biểu phí phân vùng dự phòng khi API gặp sự cố (timeout, 429/5xx, cạn quota 3.000 credits/ngày) hoặc địa bàn hải đảo. Áp dụng công thức cước phân bậc theo bước km đã phê duyệt chính thức theo Quyết định D-13/M-04 ngày 13/11/2026 ($\text{FeeRaw} = P_{\text{base}} + \lceil \max(0, \text{Distance} - d_{\text{base}}) / \Delta d \rceil \times P_{\text{step}}$); phương án tuyến tính không được lựa chọn cho phiên bản triển khai ban đầu; các tham số cụ thể ($d_{\text{base}}, \Delta d, P_{\text{base}}, P_{\text{step}}, P_{\text{cap}}$) tiếp tục ở trạng thái chờ quyết định vận hành/kinh doanh, không tự đặt giá trị cứng; chưa sửa đổi schema DB-01. Phân định minh bạch cự ly cấp công trình/số nhà (`result_type = 'building'`, không gọi là chính xác tuyệt đối tới cửa nhà; bắt buộc đối soát danh mục hành chính nội bộ), cự ly ước tính cấp đường (`result_type = 'street'`), và cự ly ước tính tâm Phường/Xã (dùng tham số truy vấn `type=locality`, không dùng `result_type = 'locality'`; không mặc định suburb/district là phường/xã, bắt buộc đối soát danh mục nội bộ). Nếu kết quả Geocoding cấp hành chính không đối soát chính xác được với Phường/Xã đã chọn thì không dùng centroid đó làm căn cứ tính cước, chuyển sang mức biểu phí fallback hợp lệ (`TINH > VUNG`) hoặc chặn tạo đơn COD nếu thiếu biểu phí dự phòng. Áp dụng quy tắc làm tròn lên 1.000 VND và mức phí trần $P_{\text{cap}}$ ($P_{\text{cap}} \ge P_{\text{base}}$ và là bội số 1.000 VND): $\text{FeeFinal} = \min(\lceil \text{FeeRaw}/1000 \rceil \times 1000, P_{\text{cap}})$. Biểu phí phân vùng dự phòng chuẩn hóa 3 cấp độ (`PHUONG_XA > TINH > VUNG`, không có cấp QUAN_HUYEN). Báo giá tạm tính được cấp kèm Quote Token (TTL 15 phút, cấu hình được). Backend thẩm định lại Quote Token, tính toán lại toàn bộ tiền hàng và cước phí khi tạo đơn, snapshot cố định vào đơn hàng (snapshot là thuộc tính dữ liệu nghiệp vụ, chưa sửa DDL DB-01); tuyệt đối không tin tưởng dữ liệu do frontend tự gửi. Nếu tổng tiền COD tính lại tăng so với mức khách đã xác nhận trên màn hình Checkout, Backend từ chối tạo đơn (HTTP 409 Conflict) và yêu cầu khách xác nhận lại trước khi tạo đơn. Không tạo đơn COD khi chưa xác định được cước phí hợp lệ (`don_hang.tong_cod` không được NULL). Giao diện hiển thị thông báo xử lý địa chỉ qua dịch vụ bản đồ bên thứ ba và attribution hợp lệ (Powered by Geoapify, © OpenStreetMap contributors); tuân thủ tối thiểu hóa dữ liệu chỉ gửi địa chỉ tối thiểu cần thiết để định vị, không gửi họ tên, SĐT, email, ghi chú, mã đơn hay PII không cần thiết.

### 6.4. Nội dung, nhận xét và liên hệ

- `BAI_VIET_QUAN_LY`
- `BANNER_QUAN_LY`
- `TRANG_CHU_QUAN_LY`
- `DANH_GIA_KIEM_DUYET`
- `LIEN_HE_XEM`, `LIEN_HE_XU_LY`

### 6.5. Quản trị hệ thống

- `TAI_KHOAN_QUAN_LY`
- `VAI_TRO_QUAN_LY`
- `PHAN_QUYEN_QUAN_LY`
- `BAO_CAO_XEM`
- `NHAT_KY_XEM`

## 7. Quy tắc kiểm soát truy cập

**AUTH-001:** Mọi API quản trị phải xác thực tài khoản nội bộ.

**AUTH-002:** Backend kiểm tra quyền nghiệp vụ và điều kiện trạng thái trước khi thực hiện thao tác.

**AUTH-003:** Nhân viên không được tự nâng quyền hoặc sửa vai trò của mình.

**AUTH-004:** API chi tiết đơn công khai chỉ cho phép truy cập đúng đơn hàng theo bằng chứng/quyền truy cập hợp lệ. Quyền phải có phạm vi, khả năng thu hồi và cơ chế bảo vệ phù hợp.

**AUTH-005:** Không coi ID đơn, số điện thoại, tên người nhận hoặc dữ liệu trong `localStorage` là bằng chứng sở hữu đơn.

**AUTH-006:** Thay đổi quyền và thao tác quản trị quan trọng phải ghi nhật ký, không ghi token hoặc bí mật.

**AUTH-007:** Điều chỉnh tồn phải kiểm tra quyền, số lượng, lịch sử biến động và toàn vẹn giao dịch. Không cho phép tồn âm hoặc hoàn tồn hai lần.

**AUTH-008:** Quyền nhận xét được kiểm tra tại Backend, gắn với đúng dòng hàng, đúng thời hạn 24 giờ và chưa gửi nhận xét trước đó. Liên kết QR có thể bị chuyển tiếp; **quy trình xác minh người nhận xét cụ thể cần được chốt ở thiết kế bảo mật**.

**AUTH-009:** Không sử dụng quyền xem Bill để sửa, hủy hoặc cập nhật trạng thái đơn.

**AUTH-010:** Người có quyền sửa đơn chỉ được thao tác trước khi bàn giao; thay đổi tiền hàng/phí cần sự đồng ý của khách và kiểm tra lại tại Backend.

**AUTH-011:** Người có quyền hủy đơn phải ghi lý do; hoàn tồn phụ thuộc trạng thái và bằng chứng đã trừ tồn, không theo lựa chọn trực tiếp của frontend.

**AUTH-012:** Quyền xác nhận giao thành công chỉ áp dụng chuyển trạng thái hợp lệ; ghi `delivered_at` tại Backend, không cho sửa tùy tiện.

**AUTH-013:** Xử lý giao thất bại/hoàn hàng theo mốc 72 giờ; chỉ cộng tồn hàng hoàn đã nhận và đủ điều kiện bán.

**AUTH-014:** Chỉ Admin có quyền cấu hình biểu phí (`PHI_VAN_CHUYEN_CAU_HINH`), gồm công thức cự ly phân bậc theo bước km đã phê duyệt chính thức (Quyết định D-13/M-04) với các tham số ($d_{\text{base}}, P_{\text{base}}, \Delta d, P_{\text{step}}, P_{\text{cap}}$) có ràng buộc $d_{\text{base}} \ge 0, \Delta d > 0, P_{\text{base}} \ge 0, P_{\text{step}} \ge 0, P_{\text{cap}} \ge P_{\text{base}}$ và $P_{\text{cap}}$ là bội số của 1.000 VND, quy tắc làm tròn lên 1.000đ, thời hạn Quote TTL (15 phút, cấu hình được) và biểu phí phân vùng dự phòng 3 cấp độ chuẩn hóa (`PHUONG_XA > TINH > VUNG`). API tính phí cho khách dùng cấu hình có hiệu lực và snapshot cố định mức phí cùng cự ly, phương thức tính cước tại thời điểm tạo đơn (snapshot là thuộc tính nghiệp vụ, chưa sửa DDL DB-01). Backend bắt buộc tính lại toàn bộ tiền hàng và phí giao để kiểm tra tổng COD thực tế; nếu tổng COD tăng so với mức khách đã xác nhận thì từ chối tạo đơn (HTTP 409 Conflict) và yêu cầu xác nhận lại. Cấm tự động tạo đơn COD khi chưa xác định được cước phí hợp lệ (`don_hang.tong_cod` không được NULL).

**AUTH-015:** Cấp lại liên kết Bill sau khi mất quyền truy cập cần xác minh thích hợp, giới hạn dữ liệu công khai và khả năng thu hồi liên kết cũ.

## 8. Nguyên tắc bảo mật khi triển khai

- Spring Security kiểm soát phiên và quyền API quản trị.
- Backend kiểm tra quyền ở API và tầng nghiệp vụ khi cần bảo vệ tài nguyên.
- API công khai vẫn có kiểm tra dữ liệu, chống gửi lặp và giới hạn tần suất phù hợp.
- Trả HTTP 401 khi chưa được xác thực nhưng endpoint yêu cầu xác thực; HTTP 403 khi đã xác thực mà thiếu quyền. Trường hợp truy cập đơn sai có thể phản hồi không tiết lộ sự tồn tại tài nguyên.
- Không tin tưởng quyền, giá, tình trạng hàng hoặc phí giao do frontend gửi.
- Không đưa bí mật kết nối PostgreSQL/Supabase vào frontend hay repository.
- Link/QR không chứa mã đơn dễ đoán làm bí mật truy cập. Bảo vệ token khỏi log, lịch sử truy cập và rò rỉ ngoài ý muốn; quyết định cách lưu token an toàn ở bước thiết kế.
- Không coi người cầm Bill là người mua đã xác minh cho mọi hành động.
- Ảnh nhận xét phải được kiểm tra định dạng, kích thước và nội dung an toàn; số lượng tối đa 3.
- Phân quyền cụ thể đối với nhân viên sẽ được ghi nhận trong dữ liệu tài khoản/vai trò, không hard-code mọi nhân viên có toàn quyền.

## 9. Kiểm thử phân quyền dự kiến

| Test case | Nội dung | Kết quả mong đợi |
|---|---|---|
| TC-AUTH-001 | Khách gọi API quản trị | Bị từ chối |
| TC-AUTH-002 | Nhân viên thiếu quyền sửa sản phẩm | Bị từ chối |
| TC-AUTH-003 | Nhân viên tự cấp quyền Admin | Bị từ chối |
| TC-AUTH-004 | Mở chi tiết đơn không có quyền hợp lệ | Bị từ chối, không lộ dữ liệu |
| TC-AUTH-005 | Dùng quyền đơn A truy cập đơn B | Bị từ chối |
| TC-AUTH-006 | Gửi nhận xét sai đơn/dòng hàng/quá 24 giờ hoặc trùng | Bị từ chối |
| TC-AUTH-007 | Admin có quyền thực hiện thao tác được phép | Cho phép nếu điều kiện nghiệp vụ hợp lệ |
| TC-AUTH-008 | Tài khoản bị vô hiệu hóa gọi API | Bị từ chối |
| TC-AUTH-009 | Nhân viên không có quyền xác nhận đơn | Bị từ chối, không trừ tồn |
| TC-AUTH-010 | Xác nhận đơn khi biến thể còn ≤ 10 | Bị từ chối, đơn giữ nguyên |
| TC-AUTH-011 | Hủy đơn thiếu lý do hoặc yêu cầu hoàn tồn hai lần | Bị từ chối |
| TC-AUTH-012 | Sửa đơn sau bàn giao | Bị từ chối |
| TC-AUTH-013 | Nhân viên không có quyền cấu hình phí | Bị từ chối |
| TC-AUTH-014 | Tự chuyển giao thất bại sang hoàn tồn khi chưa nhận hàng | Bị từ chối |
| TC-AUTH-015 | Dùng mã đơn tuần tự để mở Bill đơn khác | Bị từ chối |
| TC-AUTH-016 | Dùng QR của người khác để gửi nhận xét khi chưa đáp ứng xác minh | Bị từ chối |
| TC-AUTH-017 | Tài khoản thiếu quyền hỗ trợ cấp lại Bill | Bị từ chối |
| TC-AUTH-018 | Nhận xét chưa duyệt xuất hiện công khai | Không được hiển thị |

Các test case trên là kế hoạch dự kiến, **chưa thực hiện**. Kết quả thực tế và bằng chứng phải được cập nhật khi kiểm thử.

## 10. Đối chiếu SRS và trạng thái tài liệu

- Các mã từ `FR-001` đến `FR-051` đều được ánh xạ trong ma trận tại mục 4 và 5.
- Mục 4 chỉ mô tả chức năng phía khách hàng; mục 5 mô tả chức năng quản trị. Một số chức năng dùng chung (ví dụ mua COD) được thể hiện ở mục 4.
- Những quyền chi tiết trong mục 6 được đề xuất để triển khai `FR-027` đến `FR-051`, chưa xác nhận đã tạo trong mã nguồn.
- Quy tắc nghiệp vụ có tính ưu tiên theo tài liệu `quy-trinh-don-hang-va-ton-kho.md` V2.1 (REV2) và SRS V2.1 (REV2); khi phát hiện mâu thuẫn phải kiểm tra lại trước khi lập trình.
- Tài liệu phân quyền V2.1 (REV2) đã đồng bộ toàn diện với CR-SHIP-01 theo các yêu cầu rà soát của Điều phối tổng (Chat 00), đang chờ nghiệm thu tài liệu chính thức.
- Bộ tài liệu thiết kế cơ sở dữ liệu DB-01 (28 bảng) đang được Điều phối tổng rà soát song song, chưa nghiệm thu chính thức và chưa bàn giao DDL cuối cùng.
- Chức năng vận chuyển Hybrid Geoapify và cơ chế phân quyền là đặc tả thiết kế, CHƯA được lập trình hoặc kiểm thử trong source mới.

## LỊCH SỬ CẬP NHẬT

| Phiên bản | Nội dung | Trạng thái |
|---|---|---|
| 0.1 | Ma trận chức năng theo SRS bản đầu | Dự thảo |
| 2.0 | Đồng bộ 51 chức năng SRS và quy trình bán hàng V2.0 | Đã phê duyệt nội dung |
| 2.1 | Đồng bộ mô hình vận chuyển Hybrid Geoapify (CR-SHIP-01), làm rõ quyền cấu hình biểu phí AUTH-014, công thức cước trần và làm tròn, trạng thái DB-01 và cập nhật đối chiếu SRS V2.1 | Dự thảo chờ nghiệm thu |
| 2.1 (REV2) | Hiệu chỉnh REV2 theo yêu cầu review Chat 00 và đồng bộ Quyết định D-13/M-04 ngày 13/11/2026: Phê duyệt chính thức Phương án A — tính cước phân bậc theo bước km, loại bỏ phương án tuyến tính khỏi đặc tả triển khai ban đầu; chuẩn hóa test case biên TC-SHIP-06, đồng thời giữ đúng nội dung quyền AUTH-014; bổ sung yêu cầu Quote Token, TTL 15 phút, chặn tạo đơn khi thiếu phí, thẩm định lại tổng tiền COD (tiền hàng + phí ship) và trả về HTTP 409 Conflict vào Section 6.3 và AUTH-014; bổ sung quy tắc xử lý khi Geocoding cấp hành chính không đối soát được Phường/Xã nội bộ (chuyển fallback hoặc chặn tạo đơn); hoàn thiện kiểm soát bảo vệ dữ liệu SEC-014 (tối thiểu hóa dữ liệu chỉ gửi địa chỉ tối thiểu, không gửi họ tên, SĐT, email, ghi chú, mã đơn hay PII không cần thiết; khôi phục nghĩa vụ thông báo xử lý địa chỉ và attribution Powered by Geoapify, © OpenStreetMap contributors); làm rõ snapshot là thuộc tính dữ liệu nghiệp vụ chưa sửa DDL DB-01. | Dự thảo hoàn thiện chờ nghiệm thu |
