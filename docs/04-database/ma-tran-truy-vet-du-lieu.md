# NUTRIDALAT | MA TRẬN TRUY VẾT DỮ LIỆU (TRACEABILITY MATRIX)

**Trạng thái tài liệu:** DRAFT – ĐÃ HIỆU CHỈNH THEO REVIEW CHAT 00 (CHỜ NGHIỆM THU)  
**Phiên bản thiết kế:** DB-01-V1.3 (Tích hợp mô hình vận chuyển Hybrid Geoapify, cước phân bậc theo bước km D-13/M-04, DB-D13, DB-D14, DB-D15)  
**Ngày cập nhật:** 14/11/2026  
**Căn cứ tài liệu:** SRS V2.1 REV2 ([srs-nutridalat.md](../02-yeu-cau/srs-nutridalat.md)), Quy trình bán hàng & tồn kho V2.1 REV2 ([quy-trinh-don-hang-va-ton-kho.md](../02-yeu-cau/quy-trinh-don-hang-va-ton-kho.md)), Ma trận chức năng V2.1 REV2 ([ma-tran-chuc-nang.md](../02-yeu-cau/ma-tran-chuc-nang.md)), Quyết định D-13/M-04 (13/11/2026), ERD V1.3 ([erd-nutridalat.md](erd-nutridalat.md)), Từ điển dữ liệu V1.3 ([tu-dien-du-lieu-v1.md](tu-dien-du-lieu-v1.md)), Quyết định thiết kế CSDL V1.3 ([quyet-dinh-thiet-ke-db.md](quyet-dinh-thiet-ke-db.md))  
**Tài liệu tham chiếu gốc:** `DB01_Tu_dien_du_lieu_V1.0_hop_nhat_review.md`

---

> [!NOTE]
> **Nguyên tắc truy vết minh bạch:**
> - Tài liệu này thiết lập mối liên kết kiểm toán giữa mô hình cơ sở dữ liệu 28 bảng với toàn bộ các yêu cầu của dự án (SRS V2.1 REV2, BR, NFR, SEC, AC, AUTH).
> - **Không gán quan hệ giả:** Đối với các yêu cầu thuộc phạm vi tầng giao diện (Frontend/Pinia Store) hoặc cấu hình hạ tầng mạng/DevOps không trực tiếp phát sinh bảng trong cơ sở dữ liệu, tài liệu ghi nhận rõ lý do và phạm vi chịu trách nhiệm thay vì cố tình tạo bảng cơ sở dữ liệu dư thừa.
> - **Duy trì chuẩn xác quy mô 28 bảng nghiệp vụ:** Mọi tích hợp mở rộng cước Hybrid (CR-SHIP-01, D-13/M-04, DB-D13, DB-D14, DB-D15) đều được giải quyết triệt để thông qua tái cấu trúc bảng hiện có và ràng buộc toàn vẹn CSDL, tuyệt đối không tạo thêm bảng thứ 29.

---

## 1. MA TRẬN TRUY VẾT YÊU CẦU CHỨC NĂNG (FR-001 ĐẾN FR-051)

| Mã FR | Tên yêu cầu chức năng | Thực thể / Bảng DB trực tiếp | Cơ chế kiểm soát dữ liệu & Ghi chú phạm vi |
|---|---|---|---|
| `FR-001` | Xem danh sách sản phẩm | `danh_muc`, `san_pham`, `anh_san_pham`, `bien_the_san_pham` | Lọc `san_pham.deleted_at IS NULL` và `trang_thai = 'CONG_KHAI'`. |
| `FR-002` | Xem chi tiết sản phẩm | `san_pham`, `anh_san_pham`, `bien_the_san_pham` | Đọc thông tin mô tả, bộ sưu tập ảnh và danh sách biến thể. |
| `FR-003` | Tìm kiếm sản phẩm | `san_pham`, `danh_muc` | Tìm kiếm theo từ khóa tên sản phẩm (`idx_san_pham_search`). |
| `FR-004` | Lọc và sắp xếp sản phẩm | `danh_muc`, `san_pham`, `bien_the_san_pham` | Lọc danh mục (`danh_muc_id`), khoảng giá (`gia_ban`), sắp xếp theo tiêu chí. |
| `FR-005` | Phân trang danh sách sản phẩm | `san_pham`, `bien_the_san_pham` | Phân trang với khóa sắp xếp phụ (`id`) đảm bảo kết quả ổn định không trùng lặp. |
| `FR-006` | Chọn biến thể sản phẩm | `bien_the_san_pham` | Hiển thị SKU, quy cách đóng gói, giá bán và trạng thái hàng hóa. |
| `FR-007` | Kiểm tra khả năng mua biến thể | `bien_the_san_pham` | Quy tắc ngưỡng tồn: `so_luong_ton > 10` cho phép đặt; `0..10` là Tạm hết hàng. |
| `FR-008` | Thêm biến thể vào giỏ hàng | *Không tạo bảng DB* | **Xử lý tại Pinia Store (Browser):** Khách không có tài khoản, giỏ lưu trên trình duyệt (BR-001). |
| `FR-009` | Điều chỉnh số lượng trong giỏ hàng | *Không tạo bảng DB* | **Xử lý tại Pinia Store (Browser):** Cập nhật số lượng tạm tính phía client. |
| `FR-010` | Xóa sản phẩm khỏi giỏ hàng | *Không tạo bảng DB* | **Xử lý tại Pinia Store (Browser):** Xóa dòng hàng khỏi store trình duyệt. |
| `FR-011` | Xem tổng tiền giỏ hàng | *Không tạo bảng DB* | **Xử lý tại Pinia Store (Browser):** Tiền giỏ hàng là tạm tính, giá chốt do Backend tính lại. |
| `FR-012` | Nhập thông tin giao hàng | `tinh_thanh`, `phuong_xa`, `khu_vuc_van_chuyen` | Chọn địa chỉ hành chính nội bộ; hỗ trợ đối soát địa chỉ qua Geocoding; snapshot tên địa bàn vào đơn hàng. |
| `FR-013` | Đặt hàng COD không cần tài khoản | `don_hang`, `chi_tiet_don_hang`, `lich_su_don_hang`, `bien_the_san_pham`, `bang_phi_van_chuyen` | Xác thực Quote Token có chữ ký HMAC-SHA256 (TTL 15 phút, TC-SHIP-07, DB-D14); thẩm định lại độc lập toàn bộ số học (giỏ hàng, cước theo rule hiện hành, tổng COD); nếu tổng COD mới tăng do đổi biểu phí $\implies$ trả lỗi `HTTP 409 Conflict` (TC-SHIP-08, BLOCK-V13-02); snapshot thông tin vận chuyển Hybrid (`bang_phi_van_chuyen_id`, `loai_quy_tac_phi`, `khoang_cach_km`, `nguon_khoang_cach`, `phuong_thuc_tinh_phi`, `so_ngay_giao_min/max` kiểu `smallint`); `nguon_khoang_cach` bắt buộc có giá trị (`'FALLBACK'` khi fallback, hoặc 3 nguồn Geoapify khi tính cước km); tạo đơn `CHO_XAC_NHAN`; **hoàn toàn chưa trừ/giữ tồn kho**. |
| `FR-014` | Hiển thị kết quả đặt hàng và lựa chọn lưu Bill | `don_hang`, `quyen_truy_cap_don_hang` | Sinh Bill điện tử; lưu tham chiếu truy cập đơn tại trình duyệt của khách. |
| `FR-015` | Tạo Bill ảnh và liên kết truy cập đơn | `don_hang`, `quyen_truy_cap_don_hang` | Token truy cập ngẫu nhiên trả về client; DB chỉ lưu `token_hash` SHA-256 (SEC-013). |
| `FR-016` | Kiểm tra quyền truy cập qua Bill/QR | `quyen_truy_cap_don_hang` | Backend băm token so khớp với `token_hash`, kiểm tra hạn dùng và trạng thái thu hồi. |
| `FR-017` | Xem chi tiết đơn từ QR hoặc trình duyệt | `don_hang`, `chi_tiet_don_hang` | Chỉ trả về dữ liệu đúng đơn được cấp quyền, che bớt PII nhạy cảm, không lộ tiến trình nội bộ. |
| `FR-018` | Gửi liên hệ | `lien_he` | Lưu thông tin liên hệ, nội dung thắc mắc, trạng thái `CHO_XU_LY`. |
| `FR-019` | Xem kết quả gửi liên hệ | *Không tạo bảng DB* | **Xử lý tại API Response / UI:** Trả về mã thành công/thất bại trực tiếp cho người dùng. |
| `FR-020` | Kiểm tra quyền nhận xét sản phẩm | `don_hang`, `chi_tiet_don_hang`, `quyen_truy_cap_don_hang` | Kiểm tra đơn `GIAO_THANH_CONG`, thời hạn 24h, dòng đơn chưa từng nhận xét (BR-007..BR-009). |
| `FR-021` | Gửi nhận xét sản phẩm | `nhan_xet_san_pham`, `anh_nhan_xet`, `quyen_truy_cap_don_hang` | Lưu văn bản bắt buộc, tối đa 3 ảnh, đánh dấu grant `consumed_at` trong cùng 1 transaction. |
| `FR-022` | Xem nhận xét sản phẩm đã duyệt | `nhan_xet_san_pham`, `anh_nhan_xet` | Chỉ hiển thị công khai nhận xét có trạng thái `trang_thai = 'DA_DUYET'` (BR-010). |
| `FR-023` | Đăng nhập hệ thống quản trị | `tai_khoan_noi_bo` | Xác thực Spring Security, kiểm tra `mat_khau_hash`, tài khoản đang hoạt động. |
| `FR-024` | Đăng xuất | `tai_khoan_noi_bo` | Vô hiệu hóa phiên làm việc tại Spring Security / Session Store. |
| `FR-025` | Quản lý thông tin cá nhân | `tai_khoan_noi_bo` | Cập nhật họ tên, email, số điện thoại của nhân sự đang đăng nhập. |
| `FR-026` | Đổi mật khẩu | `tai_khoan_noi_bo`, `nhat_ky_hoat_dong` | Băm mật khẩu mới bằng BCrypt/Argon2id, ghi sổ audit log sự kiện đổi mật khẩu. |
| `FR-027` | Quản lý danh mục | `danh_muc` | Thêm, sửa, sắp xếp thứ tự hiển thị, xóa mềm danh mục. |
| `FR-028` | Quản lý sản phẩm | `san_pham`, `anh_san_pham` | Tạo mới, cập nhật mô tả, quản lý ảnh, xóa mềm sản phẩm (`deleted_at`). |
| `FR-029` | Quản lý biến thể sản phẩm | `bien_the_san_pham` | Quản lý SKU, giá bán, quy cách; trạng thái hàng tự động theo ngưỡng tồn kho 10. |
| `FR-030` | Quản lý tồn kho | `bien_the_san_pham`, `bien_dong_ton_kho` | Xem tồn kho, nhập thêm hàng mới, điều chỉnh kiểm kê có lý do và actor rõ ràng. |
| `FR-031` | Xem danh sách đơn hàng | `don_hang` | Xem, lọc đơn theo trạng thái, phát hiện đơn chờ xác nhận quá 24h từ `created_at`. |
| `FR-032` | Xem chi tiết đơn hàng nội bộ | `don_hang`, `chi_tiet_don_hang`, `lich_su_don_hang` | Nhân viên có quyền xem đầy đủ địa chỉ, cước vận chuyển, phương thức tính và tiến trình xử lý. |
| `FR-033` | Cập nhật trạng thái đơn hàng | `don_hang`, `lich_su_don_hang`, `lan_giao_hang`, `bien_dong_ton_kho` | Luồng chuyển trạng thái hợp lệ; gọi xác nhận -> trừ tồn trong transaction an toàn. |
| `FR-034` | Ghi nhận giao hàng thành công | `don_hang`, `lan_giao_hang`, `lich_su_don_hang` | Ghi nhận `delivered_at` chính xác (chỉ ghi 1 lần duy nhất), mở cửa sổ nhận xét 24h. |
| `FR-035` | Quản lý tài khoản nội bộ | `tai_khoan_noi_bo`, `tai_khoan_vai_tro` | Admin tạo tài khoản nhân viên, gán vai trò, khóa tài khoản (`disabled_at`). |
| `FR-036` | Quản lý vai trò và quyền | `vai_tro`, `quyen`, `vai_tro_quyen` | Admin thiết lập ma trận phân quyền RBAC chi tiết. |
| `FR-037` | Quản lý bài viết | `bai_viet` | Tạo, biên tập, xuất bản bài viết cẩm nang đặc sản Đà Lạt. |
| `FR-038` | Quản lý banner | `banner` | Thiết lập ảnh, liên kết, thứ tự và thời gian hiển thị banner. |
| `FR-039` | Quản lý nội dung trang chủ | `cau_hinh_trang_chu` | Cấu hình dữ liệu JSON cho các khối hiển thị trang chủ theo phiên bản (`version`). |
| `FR-040` | Kiểm duyệt nhận xét sản phẩm | `nhan_xet_san_pham`, `nhat_ky_hoat_dong` | Admin duyệt (`DA_DUYET`) hoặc từ chối (`TU_CHOI`), ghi nhận lý do và audit log. |
| `FR-041` | Quản lý liên hệ | `lien_he`, `nhat_ky_hoat_dong` | Phân công nhân viên xử lý liên hệ, ghi chú phản hồi khách hàng. |
| `FR-042` | Xem báo cáo quản trị | `don_hang`, `chi_tiet_don_hang`, `bien_dong_ton_kho` | Truy vấn tổng hợp doanh thu COD, sản lượng bán ra theo khoảng thời gian. |
| `FR-043` | Xem nhật ký hoạt động quản trị | `nhat_ky_hoat_dong` | Admin tra cứu lịch sử thao tác quản trị và các cảnh báo an ninh. |
| `FR-044` | Cấu hình bảng phí vận chuyển | `khu_vuc_van_chuyen`, `bang_phi_van_chuyen`, `tinh_thanh`, `phuong_xa` | Cấu hình tham số công thức phân bậc bước km `KM_STEP` ($d_{\text{base}}, \Delta d, P_{\text{base}}, P_{\text{step}}, P_{\text{cap}}$) và cước cố định phân vùng dự phòng `FALLBACK_ZONE` (`PHUONG_XA > TINH > VUNG`); chống chồng lấn thời gian bằng 4 Exclusion Constraints; chính sách quản lý phiên bản cấu hình phí và bất biến tham số giá đã sử dụng. |
| `FR-045` | Tính phí giao hàng và thời gian dự kiến | `tinh_thanh`, `phuong_xa`, `khu_vuc_van_chuyen`, `bang_phi_van_chuyen` | Backend tính phí tự động theo mô hình Hybrid: ưu tiên tính theo cự ly Routing API (`GEOAPIFY_KM`), công thức phân bậc bước km D-13/M-04; kích hoạt fallback phân vùng `FALLBACK_ZONE` (`PHUONG_XA > TINH > VUNG`, `nguon_khoang_cach = 'FALLBACK'`) khi lỗi Geocoding/Routing hoặc cạn hạn ngạch credits API; cấp Quote Token có chữ ký HMAC-SHA256 TTL 15 phút ràng buộc hash giỏ hàng và hash địa chỉ chuẩn hóa. |
| `FR-046` | Gọi điện xác nhận đơn | `don_hang`, `lich_su_don_hang`, `bien_the_san_pham`, `bien_dong_ton_kho` | Nhân viên gọi khách, kiểm tra tồn $>10$ và đủ tồn, trừ tồn và chuyển `DANG_CHUAN_BI` cùng 1 transaction. |
| `FR-047` | Chỉnh sửa đơn hàng trước bàn giao | `don_hang`, `chi_tiet_don_hang`, `bien_dong_ton_kho`, `lich_su_don_hang` | Nhân viên có thẩm quyền (`AUTH-010`) sửa số lượng sản phẩm hoặc **sửa địa chỉ giao hàng** khi có sự đồng ý của khách; Backend gọi Geocoding/Routing lại địa chỉ mới, tính lại cước theo biểu phí hiện hành, cập nhật snapshot đơn và ghi nhận lịch sử vào `lich_su_don_hang` và `nhat_ky_hoat_dong`. |
| `FR-048` | Hủy đơn và xử lý hoàn tồn | `don_hang`, `lich_su_don_hang`, `bien_dong_ton_kho` | Hủy đơn bắt buộc nhập lý do; chỉ hoàn tồn đúng 1 lần cho đơn đã trừ tồn (`DANG_CHUAN_BI`). |
| `FR-049` | Xử lý giao hàng thất bại | `lan_giao_hang`, `don_hang`, `lich_su_don_hang`, `phieu_hoan_hang` | Ghi nhận thời điểm thất bại; quá 72h tự động chuyển `CHO_HOAN_HANG` (chưa cộng tồn). |
| `FR-050` | Tiếp nhận và kiểm tra hàng hoàn | `phieu_hoan_hang`, `chi_tiet_hang_hoan`, `bien_dong_ton_kho` | Kiểm tra thực tế: chỉ `so_luong_dat_chuan` mới sinh biến động `NHAP_HANG_HOAN_DAT_CHUAN` tăng tồn kho. |
| `FR-051` | Hỗ trợ cấp lại và thu hồi quyền truy cập Bill | `quyen_truy_cap_don_hang`, `nhat_ky_hoat_dong` | Thu hồi token hash cũ, cấp token hash mới sau khi nhân viên xác minh yêu cầu. |

---

## 2. MA TRẬN TRUY VẾT QUY TẮC NGHIỆP VỤ (BR-001 ĐẾN BR-023)

| Mã BR | Quy tắc nghiệp vụ | Thực thể / Ràng buộc cơ sở dữ liệu đáp ứng |
|---|---|---|
| `BR-001` | Đặt hàng không cần tài khoản | Không có bảng `khach_hang`. `don_hang` lưu trực tiếp thông tin người nhận. |
| `BR-002` | Thanh toán ban đầu là COD | `don_hang.phuong_thuc_thanh_toan` có ràng buộc `CHECK (= 'COD')`. |
| `BR-003` | Trừ tồn khi nhân viên xác nhận | `don_hang` mới ở `CHO_XAC_NHAN` chưa có bản ghi `bien_dong_ton_kho`. Chỉ trừ khi chuyển `DANG_CHUAN_BI`. |
| `BR-004` | Truy cập đơn qua liên kết hợp lệ | `quyen_truy_cap_don_hang` quản lý `token_hash`. Mã đơn không dùng làm bằng chứng cấp quyền. |
| `BR-005` | Xác thực nhân viên và Admin | `tai_khoan_noi_bo` với `mat_khau_hash`, cờ `dang_hoat_dong`. |
| `BR-006` | Phân quyền vai trò và quyền | Bảng quan hệ `tai_khoan_vai_tro`, `vai_tro_quyen`, `quyen`. |
| `BR-007` | Nhận xét đơn giao thành công | `nhan_xet_san_pham` liên kết grant được cấp khi `don_hang.delivered_at IS NOT NULL`. |
| `BR-008` | Thời hạn nhận xét 24 giờ | Ràng buộc kiểm tra server-side: `delivered_at <= created_at < delivered_at + INTERVAL '24 hours'`. |
| `BR-009` | Mỗi dòng đơn nhận xét 1 lần | `nhan_xet_san_pham.chi_tiet_don_hang_id` có ràng buộc `UNIQUE`. |
| `BR-010` | Admin duyệt nhận xét công khai | `nhan_xet_san_pham.trang_thai` (`CHO_DUYET`, `DA_DUYET`, `TU_CHOI`). |
| `BR-011` | Ngưỡng tồn: >10 Còn hàng, 0..10 Tạm hết | Tính tự động từ `bien_the_san_pham.so_luong_ton`; không lưu cột trạng thái cứng. |
| `BR-012` | Đặt hàng không vượt tồn, không giữ tồn | **Kiểm tra điều kiện tiên quyết (Precondition Check) tại thời điểm giao dịch trong Transaction**: lúc đặt kiểm tra tồn $> 10$; lúc xác nhận kiểm tra tồn $> 10$ và đủ số lượng để trừ. CSDL duy trì ràng buộc tĩnh `CHECK (so_luong_ton >= 0)` (sau khi trừ, tồn có thể giảm $\le 10$ hoàn toàn hợp lệ). |
| `BR-013` | Xác nhận đơn qua điện thoại | Ghi nhận mốc `confirmed_at` và `lich_su_don_hang` với actor nhân viên. |
| `BR-014` | Đơn quá 24h chờ xác nhận không tự hủy | Truy vấn derived: `trang_thai = 'CHO_XAC_NHAN' AND created_at < NOW() - INTERVAL '24 hours'`. |
| `BR-015` | Bill ảnh có QR & Giữ tham chiếu browser | `don_hang.ma_don_hang`, `quyen_truy_cap_don_hang.token_hash`. Tải ảnh do client xử lý. |
| `BR-016` | Xóa mềm ngừng kinh doanh sản phẩm | Cột `deleted_at` tại `danh_muc`, `san_pham`, `bien_the_san_pham`. Lịch sử đơn hàng bảo tồn trọn vẹn. |
| `BR-017` | Chỉnh sửa đơn trước bàn giao | `chi_tiet_don_hang` và `bien_dong_ton_kho` ghi nhận chênh lệch số lượng (delta). Sửa địa chỉ kích hoạt tính lại cước và cập nhật snapshot đơn hàng. |
| `BR-018` | Hủy đơn có lý do & Hoàn tồn đúng 1 lần | Trường `lich_su_don_hang.ly_do` có kiểu `text NULL` trong schema CSDL; quy tắc bắt buộc nhập lý do khi hủy đơn được thực thi bằng **Validation điều kiện ở tầng Service/Trigger**; `bien_dong_ton_kho` có khóa idempotency chống hoàn lặp. |
| `BR-019` | Giao thất bại xử lý trong 72 giờ | `lan_giao_hang.thoi_diem_ket_thuc` làm mốc tính 72 giờ chuyển `CHO_HOAN_HANG`. |
| `BR-020` | Chỉ hàng hoàn đạt chuẩn mới tăng tồn | `chi_tiet_hang_hoan.so_luong_dat_chuan` là căn cứ duy nhất sinh biến động `NHAP_HANG_HOAN_DAT_CHUAN` tăng tồn kho. |
| `BR-021` | Mô hình cước vận chuyển Hybrid | Bảng `bang_phi_van_chuyen` tích hợp cả quy tắc phân bậc bước km `KM_STEP` (Quyết định D-13/M-04: $\text{FeeRaw} = P_{\text{base}} + \lceil \max(0, \text{Distance} - d_{\text{base}})/\Delta d \rceil \times P_{\text{step}}$, làm tròn trần 1.000đ, chặn trần $P_{\text{cap}}$) và quy tắc phân vùng dự phòng `FALLBACK_ZONE` (`PHUONG_XA > TINH > VUNG`). Snapshot đầy đủ `bang_phi_van_chuyen_id`, `loai_quy_tac_phi`, `khoang_cach_km` (`numeric(8,3)`), `nguon_khoang_cach` (`'FALLBACK'` khi fallback, hoặc 3 nguồn Geoapify), `phuong_thuc_tinh_phi`, `so_ngay_giao_min/max` (`smallint`) vào bảng `don_hang`. Khóa ngoại ghép `FOREIGN KEY (bang_phi_van_chuyen_id, loai_quy_tac_phi)` chống trỏ nhầm loại quy tắc. Quản lý phiên bản cấu hình phí và bất biến tham số giá đã sử dụng. |
| `BR-022` | Vòng đời đơn hàng nội bộ | `don_hang.trang_thai` và `lan_giao_hang`; khách không xem tiến trình xử lý nội bộ. |
| `BR-023` | Nhận xét văn bản, tối đa 3 ảnh, không sao | `nhan_xet_san_pham.noi_dung`, `anh_nhan_xet.thu_tu BETWEEN 1 AND 3`; không có cột sao; dung lượng là `kich_thuoc_bytes`. |

---

## 3. MA TRẬN TRUY VẾT YÊU CẦU PHI CHỨC NĂNG (NFR-001 ĐẾN NFR-015)

| Mã NFR | Yêu cầu phi chức năng | Cơ chế Database đáp ứng | Ghi chú phạm vi |
|---|---|---|---|
| `NFR-001` | Thời gian phản hồi API p95 < 1s | Hệ thống chỉ mục B-tree tối ưu trên các cột tìm kiếm và lọc dữ liệu. | Tầng API + Database (Mục tiêu thiết kế). |
| `NFR-002` | Tối ưu LCP < 2.5s | Chỉ lưu `object_key` ảnh trong DB; dữ liệu ảnh tải từ CDN/Storage. | Tầng Frontend + Media Storage. |
| `NFR-003` | Xử lý đồng thời $\ge 20$ users | Pessimistic Lock (`FOR UPDATE`) trên biến thể khi xác nhận đơn. | Chống xung đột tồn kho. |
| `NFR-004` | Giao diện Responsive | *Không tác động trực tiếp CSDL* | Thuộc phạm vi Frontend (Vue 3 / Bootstrap 5). |
| `NFR-005` | Tính nhất quán giao diện | Lưu trữ nội dung văn bản, tiêu đề chuẩn tiếng Việt Unicode. | Thuộc phạm vi Frontend / Design System. |
| `NFR-006` | Khả năng sử dụng | Cung cấp ràng buộc toàn vẹn rõ ràng để trả lỗi có ý nghĩa. | Backend xử lý ánh xạ thông điệp lỗi. |
| `NFR-007` | Khả năng tiếp cận (Accessibility)| Cột `alt_text` trong bảng `anh_san_pham` và `banner`. | Phục vụ đọc màn hình trên giao diện. |
| `NFR-008` | Toàn vẹn dữ liệu đơn hàng | Ràng buộc ACID, `CHECK (so_luong_ton >= 0)`, FK composite/Transaction checks, Idempotency. | Trọng tâm kiểm soát tại Database. |
| `NFR-009` | Xử lý lỗi an toàn | Cấu trúc bảng không lưu thông tin rò rỉ; che giấu lỗi kỹ thuật nội bộ. | Tầng Backend Global Exception Handler. |
| `NFR-010` | Sao lưu và khôi phục | Cơ chế Point-In-Time-Recovery (PITR) và Daily Backup của Supabase. | Hạ tầng Database Supabase. |
| `NFR-011` | Khả năng bảo trì mã nguồn | Phân tách 6 phân hệ dữ liệu, 26 bảng PK identity, 2 bảng PK ghép, đặt tên `snake_case` chuẩn. | Kiến trúc CSDL rõ ràng, dễ bảo trì. |
| `NFR-012` | Quản lý thay đổi Database | Quản lý toàn bộ cấu trúc bảng thông qua migration có version bằng Flyway. | Quy trình triển khai Database. |
| `NFR-013` | Khả năng mở rộng (Scalability)| Tách biệt hoàn toàn Frontend, Backend Spring Boot và CSDL PostgreSQL. | Kiến trúc 3 tầng chuẩn. |
| `NFR-014` | Cấu hình theo môi trường | Không lưu thông tin đăng nhập/mật khẩu database trong mã nguồn. | Quản lý qua biến môi trường (.env). |
| `NFR-015` | Tương thích trình duyệt | *Không tác động trực tiếp CSDL* | Thuộc phạm vi kiểm thử Frontend. |

---

## 4. MA TRẬN TRUY VẾT YÊU CẦU BẢO MẬT (SEC-001 ĐẾN SEC-020)

| Mã SEC | Yêu cầu bảo mật | Bảng / Trường dữ liệu đảm bảo | Cơ chế kiểm soát kỹ thuật |
|---|---|---|---|
| `SEC-001` | Xác thực tại Backend | `tai_khoan_noi_bo` | Spring Security chặn truy cập trái phép API quản trị. |
| `SEC-002` | Bảo vệ mật khẩu | `tai_khoan_noi_bo.mat_khau_hash` | Băm mật khẩu bằng Argon2id hoặc BCrypt (không lưu plaintext). |
| `SEC-003` | Chống dò mật khẩu (Brute-force) | `nhat_ky_hoat_dong` | Ghi nhận sự kiện `DANG_NHAP_THAT_BAI` để kích hoạt rate limit. |
| `SEC-004` | Quản lý phiên đăng nhập | Xem xét riêng theo D-01 | Quản lý vòng đời phiên/refresh token có khả năng thu hồi. |
| `SEC-005` | Phân quyền theo vai trò (RBAC) | `vai_tro`, `quyen`, `tai_khoan_vai_tro`, `vai_tro_quyen` | Backend kiểm tra quyền trên từng endpoint quản trị. |
| `SEC-006` | Chống truy cập trái phép dữ liệu | `quyen_truy_cap_don_hang` | Kiểm tra quyền trên từng tài nguyên, không tin cậy ID từ client. |
| `SEC-007` | Ngăn chặn tự nâng quyền | `tai_khoan_vai_tro`, `nhat_ky_hoat_dong` | Chỉ Admin có quyền mới được gán vai trò; ghi nhật ký thay đổi. |
| `SEC-008` | Validation dữ liệu đầu vào | Toàn bộ 28 bảng với các ràng buộc `CHECK`, `NOT NULL`, `UNIQUE` | Rào chắn bảo vệ tầng dữ liệu cuối cùng. |
| `SEC-009` | Phòng chống SQL Injection | Sử dụng Spring Data JPA / Hibernate | Truy vấn tham số hóa (Parameterized Queries). |
| `SEC-010` | Phòng chống XSS | `bai_viet`, `nhan_xet_san_pham`, `lien_he` | Sanitize dữ liệu văn bản đầu vào trước khi lưu và hiển thị. |
| `SEC-011` | Bảo vệ CSRF và CORS | *Cấu hình tại Spring Security* | Cấu hình CORS chặt chẽ theo domain frontend được duyệt. |
| `SEC-012` | Giới hạn tần suất yêu cầu | `nhat_ky_hoat_dong` | Hạn chế spam gửi liên hệ, tạo đơn hoặc dò liên kết Bill. |
| `SEC-013` | Bảo vệ quyền truy cập Bill/QR | `quyen_truy_cap_don_hang.token_hash` | Băm SHA-256 token; QR không lộ PII nhạy cảm hay ID tuần tự. |
| `SEC-014` | Bảo vệ dữ liệu cá nhân (PII) | `don_hang.so_dien_thoai`, `dia_chi_chi_tiet`, `nhat_ky_hoat_dong` | Che bớt thông tin (masking `098***1234`) trên trang Bill/QR; băm IP người dùng bằng salt; Quote Token tự kiểm chứng không chứa PII thuần (chỉ chứa HMAC địa chỉ chuẩn hóa và ID địa bàn); khóa bí mật `server_secret` lưu độc lập tại Backend; tối thiểu hóa dữ liệu khi gọi Geoapify (chỉ truyền địa chỉ, tuyệt đối không truyền tên hay SĐT người mua, kiểm thử độc lập bởi `TC-SEC-014`). |
| `SEC-015` | Bảo vệ quyền gửi nhận xét | `nhan_xet_san_pham`, `quyen_truy_cap_don_hang` | Grant riêng gắn dòng đơn, xác minh người mua độc lập (DVC/Full phone), chỉ mở khi đơn đã giao, tiêu thụ 1 lần. |
| `SEC-016` | Bảo vệ kết nối Database | Cấu hình PostgreSQL Supabase | Mã hóa kết nối qua TLS/SSL; tài khoản ứng dụng ít quyền. |
| `SEC-017` | Quản lý thông tin bí mật | Loại trừ file cấu hình chứa mật khẩu khỏi Git | Sử dụng biến môi trường hoặc Secret Manager. |
| `SEC-018` | Nhật ký hoạt động bảo mật | `nhat_ky_hoat_dong` | Ghi nhận đăng nhập sai, đổi quyền, thu hồi token (không ghi bí mật). |
| `SEC-019` | Xử lý lỗi an toàn | Cấu trúc trả lỗi API chuẩn | Không trả stack trace hoặc tên bảng CSDL ra ngoài client. |
| `SEC-020` | Kiểm thử bảo mật trước triển khai | Toàn bộ mô hình dữ liệu | Kiểm thử thâm nhập, kiểm thử phân quyền và kiểm thử tranh chấp. |

---

## 5. MA TRẬN TRUY VẾT TIÊU CHÍ CHẤP NHẬN VÀ PHÂN QUYỀN (AC VÀ AUTH)

| Mã | Tên tiêu chí / Quyền | Thực thể DB liên quan | Cơ chế kiểm soát dữ liệu |
|---|---|---|---|
| `AC-013` | Vận chuyển Hybrid theo cự ly và phân vùng | `bang_phi_van_chuyen`, `don_hang` | Bảng cước quản lý cả `KM_STEP` và `FALLBACK_ZONE`; đơn hàng snapshot chính xác cự ly, nguồn cự ly, phương thức tính và khóa ngoại ghép ràng buộc đúng loại quy tắc. |
| `AUTH-014` | Quản lý cấu hình vận chuyển | `vai_tro`, `quyen`, `vai_tro_quyen`, `bang_phi_van_chuyen`, `nhat_ky_hoat_dong` | Quyền `QL_VAN_CHUYEN` cho phép Admin cấu hình tham số bước km và biểu phí phân vùng dự phòng; mọi thao tác thay đổi đều áp dụng chính sách quản lý phiên bản cấu hình phí và ghi sổ audit log. |
