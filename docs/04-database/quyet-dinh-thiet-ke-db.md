# NUTRIDALAT | CÁC QUYẾT ĐỊNH THIẾT KẾ DATABASE (D-01 ĐẾN DB-D15)

**Trạng thái tài liệu:** ĐÃ PHÊ DUYỆT CHÍNH THỨC BỞI CHỦ DỰ ÁN (BẢN BASELINE PHÁT TRIỂN LẠI HOÀN TOÀN)  
**Phiên bản thiết kế:** DB-01-V1.3 (Tích hợp mô hình vận chuyển Hybrid Geoapify, cước phân bậc theo bước km D-13/M-04, DB-D13, DB-D14, DB-D15, D-01 đến D-12)  
**Ngày cập nhật:** 19/11/2026  
**Căn cứ tài liệu:** SRS V2.1 REV2 ([srs-nutridalat.md](../02-yeu-cau/srs-nutridalat.md)), Quy trình bán hàng & tồn kho V2.1 REV2 ([quy-trinh-don-hang-va-ton-kho.md](../02-yeu-cau/quy-trinh-don-hang-va-ton-kho.md)), Quyết định D-13/M-04 (13/11/2026), Báo cáo khởi tạo và lộ trình ([bao-cao-khoi-tao-va-lo-trinh-nutridalat.md](../../.gemini/antigravity/brain/5cd6233d-3415-4223-bbfb-179a0b8c7b55/bao-cao-khoi-tao-va-lo-trinh-nutridalat.md)) đã được chủ dự án phê duyệt ngày 19/11/2026.  
**Phạm vi áp dụng:** Bộ tài liệu thiết kế cơ sở dữ liệu V1.3 (Duy trì chuẩn xác đúng 28 bảng nghiệp vụ)

---

> [!IMPORTANT]
> **Quy chế phê duyệt và quản lý quyết định thiết kế CSDL (ĐÃ HOÀN TẤT PHÊ DUYỆT TOÀN BỘ 15 QUYẾT ĐỊNH):**
> - Toàn bộ **15 quyết định thiết kế (D-01 đến DB-D15) đã được chủ dự án chính thức phê duyệt** làm căn cứ sinh schema Flyway và phát triển Backend:
>   * **D-01 (ĐÃ DUYỆT):** Quản lý phiên bằng Spring Security / Stateless Token, giữ CSDL đúng 28 bảng.
>   * **D-02 (ĐÃ DUYỆT):** Token 32 bytes ngẫu nhiên, SHA-256 `token_hash` trong CSDL, mask SĐT `098***1234`.
>   * **D-03 (ĐÃ DUYỆT PHƯƠNG ÁN 2):** Xác minh người mua bằng cách nhập đủ 10 số SĐT đặt hàng; Composite FK `(quyen_truy_cap_don_hang_id, chi_tiet_don_hang_id)` chống dùng grant chéo dòng; cửa sổ 24 giờ sau giao; tiêu thụ 1 lần.
>   * **D-04 (ĐÃ DUYỆT):** CHECK constraint theo phạm vi (`PHUONG_XA > TINH > VUNG`), Exclusion Constraints (`btree_gist`) chống chồng lấn thời gian.
>   * **D-05 (ĐÃ DUYỆT):** Quản lý danh mục hành chính nội bộ trong PostgreSQL; cờ `dang_hieu_luc`; snapshot tên địa bàn và địa chỉ chi tiết.
>   * **D-06 (ĐÃ DUYỆT NGUYÊN TẮC):** Mỗi đơn tối đa một phiếu hoàn tổng hợp (`phieu_hoan_hang.don_hang_id UNIQUE`); `lan_giao_hang_id` nullable unique; chỉ `so_luong_dat_chuan` mới tăng tồn kho qua `NHAP_HANG_HOAN_DAT_CHUAN`.
>   * **BLOCK-01 (ĐÃ DUYỆT PHƯƠNG ÁN A):** Cột `chi_tiet_hang_hoan.don_hang_id bigint NOT NULL` + Composite FK cưỡng chế dòng hàng hoàn thuộc đúng đơn của phiếu hoàn.
>   * **D-07 (ĐÃ DUYỆT):** UUID v4 `khoa_idempotency` + SHA-256 `hash_yeu_cau`.
>   * **D-08 (ĐÃ DUYỆT):** 26 bảng dùng PK đơn `bigint generated always as identity`; 2 bảng trung gian N-N dùng Composite PK.
>   * **D-09 (ĐÃ DUYỆT):** Allowlist audit metadata, mask SĐT trên Bill, băm IP.
>   * **D-10 (ĐÃ DUYỆT):** Object Storage lưu ảnh review (tối đa 3 ảnh, ≤ 5MB/ảnh), CSDL chỉ lưu metadata và `kich_thuoc_bytes`.
>   * **D-11 (ĐÃ DUYỆT):** Chưa tạo bảng lịch sử giá riêng; snapshot đơn giá tại `chi_tiet_don_hang`; audit log ghi nhận thay đổi giá.
>   * **D-12 (ĐÃ DUYỆT):** Mốc 72 giờ tính từ `thoi_diem_ket_thuc` của lần giao thất bại gần nhất trong `lan_giao_hang`.
>   * **DB-D13 (ĐÃ DUYỆT KIẾN TRÚC):** Cột `loai_quy_tac` (`KM_STEP`, `FALLBACK_ZONE`) trong `bang_phi_van_chuyen`; 5 tham số km; giữ đúng 28 bảng.
>   * **DB-D14 (ĐÃ DUYỆT CÓ ĐIỀU KIỆN):** Stateless Signed Quote Token (HMAC-SHA256, TTL 15 phút); Backend tính lại và trả `HTTP 409 Conflict` nếu tổng COD tăng.
>   * **DB-D15 (ĐÃ DUYỆT CÓ ĐIỀU KIỆN):** Composite FK `(bang_phi_van_chuyen_id, loai_quy_tac_phi)`; nguyên tắc bất biến phiên bản bảng phí.

---

## BẢNG TỔNG HỢP TRẠNG THÁI 15 QUYẾT ĐỊNH THIẾT KẾ

| Mã | Tên quyết định thiết kế | Vấn đề kỹ thuật cốt lõi | Trạng thái hiện tại | Phương án lựa chọn / phê duyệt |
|:---:|---|---|:---:|---|
| **D-01** | Mô hình quản lý phiên đăng nhập nội bộ | Quản lý phiên/refresh token trong CSDL PostgreSQL hay qua Session Store độc lập | **ĐÃ PHÊ DUYỆT** | Không tạo bảng `phien_dang_nhap` trong DB nghiệp vụ; để Spring Security / Session Store quản lý; giữ CSDL chuẩn xác ở mức 28 bảng. |
| **D-02** | Quyền truy cập Bill/QR không tài khoản | Cách thức lưu trữ và xác thực token truy cập đơn hàng an toàn | **ĐÃ PHÊ DUYỆT** | Client nhận token ngẫu nhiên entropy cao; Database chỉ lưu SHA-256 `token_hash`; không dùng mã đơn làm bí mật xác thực. Trang Bill che SĐT dạng `098***1234`. |
| **D-03** | Cơ chế cấp quyền nhận xét không tài khoản | Xác minh người mua thực tế khi không có tài khoản và không dùng OTP SMS | **ĐÃ PHÊ DUYỆT (Phương án 2)** | Xác minh độc lập bằng cách nhập đủ 10 số SĐT đặt hàng; cấp Grant `GUI_NHAN_XET` riêng gắn dòng đơn; Composite FK chặn dùng grant chéo dòng đơn; cửa sổ 24h sau giao; tiêu thụ 1 lần. |
| **D-04** | Phân vùng vận chuyển & Chống chồng lấn biểu phí | Cơ chế chọn quy tắc phí và ngăn chặn chồng lấn khoảng thời gian hiệu lực | **ĐÃ PHÊ DUYỆT** | Ràng buộc CHECK theo phạm vi; thứ tự ưu tiên `PHUONG_XA` > `TINH` > `VUNG`; chống chồng lấn thời gian bằng PostgreSQL Exclusion Constraint (`tstzrange` + `btree_gist`) và Transaction lock. |
| **D-05** | Nguồn và lịch sử địa giới hành chính | Quản lý dữ liệu đơn vị hành chính và bảo toàn tham chiếu đơn hàng cũ | **ĐÃ PHÊ DUYỆT** | Quản lý danh mục hành chính nội bộ trong PostgreSQL; cờ `dang_hieu_luc`; snapshot tên địa bàn; cột `dia_chi_chi_tiet` là snapshot người nhận nhập lúc đặt. |
| **D-06** | Nhận hoàn hàng một đợt hay nhiều đợt | Cấu trúc quan hệ hồ sơ hoàn hàng với đơn hàng | **ĐÃ PHÊ DUYỆT NGUYÊN TẮC** | **Mỗi đơn tối đa 1 phiếu hoàn tổng hợp (`phieu_hoan_hang`)**; `lan_giao_hang_id` nullable unique; chỉ `so_luong_dat_chuan` mới sinh biến động `NHAP_HANG_HOAN_DAT_CHUAN` tăng tồn kho. Áp dụng **Phương án A (BLOCK-01)**: `chi_tiet_hang_hoan.don_hang_id NOT NULL` + Composite FK. |
| **D-07** | Cơ chế Idempotency khi tạo đơn hàng | Ngăn chặn tạo đơn hàng trùng lặp do gửi lặp request | **ĐÃ PHÊ DUYỆT** | Client sinh UUID v4 làm `khoa_idempotency`; Backend kết hợp tính SHA-256 `hash_yeu_cau` của request body; chống trùng lặp tuyệt đối. |
| **D-08** | Chiến lược Khóa chính (PK) thống nhất | Lựa chọn kiểu dữ liệu khóa chính và cấu trúc PK toàn hệ thống | **ĐÃ PHÊ DUYỆT** | 26 bảng dùng PK đơn `bigint generated always as identity`; 2 bảng trung gian nhiều - nhiều dùng PK ghép (Composite PK); mã nghiệp vụ và token độc lập. |
| **D-09** | Quản lý dữ liệu PII và Audit Logging | Bảo vệ dữ liệu cá nhân khách hàng và giới hạn dữ liệu log | **ĐÃ PHÊ DUYỆT** | Allowlist metadata audit; che bớt số điện thoại khi hiển thị Bill; không ghi token thô hoặc mật khẩu vào log; băm địa chỉ IP. |
| **D-10** | Cơ chế lưu trữ và kiểm soát ảnh nhận xét | Phương án lưu trữ hình ảnh tải lên từ khách hàng | **ĐÃ PHÊ DUYỆT** | Database chỉ lưu `object_key` và metadata; trường dung lượng là `kich_thuoc_bytes`; lưu trên Cloud Object Storage; tối đa 3 ảnh/review (`thu_tu BETWEEN 1 AND 3`). |
| **D-11** | Lịch sử giá bán biến thể sản phẩm | Quyết định có tạo bảng theo dõi lịch sử giá hay không | **ĐÃ PHÊ DUYỆT** | Chưa tạo bảng lịch sử giá riêng; snapshot đơn giá tại `chi_tiet_don_hang` đã bảo toàn lịch sử; audit log ghi nhận thay đổi giá. |
| **D-12** | Cách xác định mốc 72 giờ khi giao thất bại | Căn cứ mốc thời gian để tự động chuyển đơn sang `CHO_HOAN_HANG` | **ĐÃ PHÊ DUYỆT** | Mốc 72 giờ tính từ `thoi_diem_ket_thuc` của bản ghi giao thất bại gần nhất trong bảng `lan_giao_hang`. |
| **DB-D13** | Phân loại quy tắc trong bảng phí vận chuyển | Mô hình lưu trữ tham số cước bước km và cước phân vùng dự phòng | **ĐÃ PHÊ DUYỆT KIẾN TRÚC** | **Phương án A:** Thêm cột `loai_quy_tac` (`KM_STEP`, `FALLBACK_ZONE`) trong `bang_phi_van_chuyen`; 5 tham số km; giữ nguyên đúng 28 bảng; cho phép cước = 0 nếu có chính sách Freeship hợp lệ. |
| **DB-D14** | Cơ chế quản lý Quote Token 15 phút | Cơ chế xác thực báo giá tạm tính COD và bảo vệ dữ liệu cá nhân | **ĐÃ PHÊ DUYỆT CÓ ĐIỀU KIỆN** | **Phương án A:** Stateless Signed Quote Token (HMAC-SHA256), TTL 15 phút; ràng buộc tổng COD, hash giỏ hàng và hash địa chỉ chuẩn hóa; bảo vệ PII; Backend tính lại toàn bộ và trả `HTTP 409 Conflict` nếu tổng COD mới tăng; không tạo bảng báo giá rác; không lưu hash vào đơn. |
| **DB-D15** | Khóa ngoại ghép và bảo toàn lịch sử biểu phí | Ràng buộc liên kết biểu phí đơn hàng và xử lý thay đổi cấu hình cước | **ĐÃ PHÊ DUYỆT CÓ ĐIỀU KIỆN** | **Phương án A:** Khóa ngoại ghép `(bang_phi_van_chuyen_id, loai_quy_tac_phi)` liên kết `bang_phi_van_chuyen(id, loai_quy_tac)`; nguyên tắc quản lý phiên bản cấu hình phí và bất biến tham số giá đã sử dụng; phân biệt snapshot bảo vệ đơn cũ với quy trình sửa đơn hợp lệ theo FR-047. |

---

## CHI TIẾT PHÂN TÍCH TỪNG QUYẾT ĐỊNH THIẾT KẾ

### D-01 | Mô hình quản lý phiên đăng nhập nội bộ (SEC-004)
- **Vấn đề kỹ thuật:** SRS SEC-004 yêu cầu quản lý phiên đăng nhập có thời hạn, có khả năng vô hiệu hóa tức thì khi logout, đổi mật khẩu hoặc khóa tài khoản. Cần quyết định lưu trữ phiên trong CSDL quan hệ hay ở tầng ứng dụng/cache.
- **Phương án A:** Tạo bảng nghiệp vụ `phien_dang_nhap` trong PostgreSQL (tăng số lượng bảng lên 29 bảng). Bảng này lưu refresh token, thời điểm hết hạn và trạng thái thu hồi.
- **Phương án B (Khuyến nghị):** Quản lý phiên làm việc ở tầng ứng dụng/framework (Spring Security Session Management, Redis hoặc InMemory Token Store). PostgreSQL không tạo bảng phiên nghiệp vụ.
- **Lý do khuyến nghị:**
  1. Giữ CSDL tập trung vào dữ liệu nghiệp vụ cốt lõi, tránh gánh nặng I/O liên tục khi xác thực request trên từng phiên truy cập.
  2. Số lượng bảng nghiệp vụ được duy trì chuẩn xác ở mức **28 bảng**.
  3. Dễ dàng chuyển đổi sang cụm Redis hoặc Spring Session khi mở rộng hệ thống mà không phải sửa schema database.
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ Chat 00 định hướng hạ tầng phiên làm việc.

---

### D-02 | Quyền truy cập Bill/QR không tài khoản (SEC-013, FR-015–017, FR-051)
- **Vấn đề kỹ thuật:** Khách hàng không có tài khoản cần tra cứu đơn hàng qua liên kết Bill hoặc quét mã QR. Phải đảm bảo không lộ thông tin cá nhân và ngăn chặn kẻ tấn công dò quét mã đơn hàng (ID enumeration attack).
- **Phương án khuyến nghị:**
  1. **Sinh token:** Khi tạo đơn thành công, Backend sinh chuỗi token ngẫu nhiên 32 bytes (Cryptographically Secure Random, biểu diễn URL-safe Base64).
  2. **Phân phối:** Token thô chỉ trả về client đúng một lần trong payload phản hồi để nhúng vào URL QR Code (`https://nutridalat.vn/don-hang?token=...`).
  3. **Lưu trữ CSDL:** Database tại bảng `quyen_truy_cap_don_hang` chỉ lưu trữ chuỗi băm `token_hash = SHA-256(token)`. Kể cả khi CSDL bị lộ, kẻ tấn công không thể giải mã ngược để lấy token thô.
  4. **Xác thực:** Khi client truy cập URL có token, Backend thực hiện băm token nhận được và truy vấn theo `token_hash`.
  5. **Bảo vệ PII:** API xem đơn qua token chỉ trả về thông tin đã che bớt PII (SĐT: `098***1234`), không trả về các ghi chú điều phối nội bộ và không cho phép thực hiện thao tác sửa đổi hay hủy đơn.
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ phê duyệt.

---

### D-03 | Cơ chế cấp quyền nhận xét không tài khoản (SEC-015, FR-020–021, BLOCK-02)
- **Vấn đề kỹ thuật:**
  1. Khách hàng mua sắm không tài khoản, hệ thống không dùng OTP SMS.
  2. Nếu trang Bill hiển thị số điện thoại dạng che bớt `098***1234` theo D-02, thì "4 số cuối SĐT" đã bị công khai cho bất kỳ ai cầm link Bill hoặc quét mã QR. Do đó, việc dùng 4 số cuối SĐT **không phải là bằng chứng xác minh độc lập**.
  3. Cần cơ chế xác minh người mua thực tế không dựa vào thông tin đã lộ trên trang Bill, đồng thời cưỡng chế không cho phép dùng grant nhận xét của dòng hàng này để đánh giá cho dòng hàng khác (Cross-grant).
- **Phương án khuyến nghị chi tiết:**
  1. **Cơ chế xác minh người mua độc lập (Đề xuất 3 phương án để lựa chọn):**
     - **Phương án 1 (Khuyến nghị - Delivery Verification Code / DVC):** Trên kiện hàng vật lý được shipper giao tận nơi có dán tem in mã PIN bảo mật 6 ký tự ngẫu nhiên (chỉ người bóc kiện hàng mới nhìn thấy). Mã này **hoàn toàn không hiển thị trên trang web Bill trực tuyến**. Khi quét QR để gửi nhận xét, khách hàng nhập mã DVC này để kích hoạt form nhận xét.
     - **Phương án 2 (Xác thực bằng số điện thoại đầy đủ):** Yêu cầu khách hàng nhập chính xác toàn bộ 10 chữ số của Số điện thoại đặt hàng. Vì trang Bill chỉ hiển thị 4 số cuối dạng `098***1234`, kẻ nhặt được mã QR không thể biết 6 số đầu để vượt qua bước xác thực này.
     - **Phương án 3 (Device Secret Token):** Trình duyệt của người mua lúc hoàn tất đặt hàng được lưu một secret token an toàn vào `localStorage` / HTTP-only cookie. Khi truy cập lại để nhận xét, token này được tự động đối chiếu.
  2. **Mô hình cấp quyền (Review Grant):**
     - Quyền gửi nhận xét là một bản ghi cấp quyền riêng biệt (`quyen_truy_cap_don_hang` với `muc_dich = 'GUI_NHAN_XET'`) gắn đích danh với từng dòng hàng (`chi_tiet_don_hang_id`).
     - Grant chỉ được sinh ra và kích hoạt khi đơn hàng đã đạt trạng thái `GIAO_THANH_CONG`.
  3. **Cưỡng chế chống sử dụng grant chéo dòng hàng (Cross-grant):**
     - *Phương án CSDL (Composite FK):* Bảng `nhan_xet_san_pham` thiết lập Foreign Key ghép:
       `FOREIGN KEY (quyen_truy_cap_don_hang_id, chi_tiet_don_hang_id) REFERENCES quyen_truy_cap_don_hang(id, chi_tiet_don_hang_id)`. Ràng buộc này bắt buộc grant và dòng đơn phải cùng một cặp định danh hợp lệ.
     - *Phương án Transaction Service:* Khóa bi quan bản ghi grant (`FOR UPDATE`), kiểm tra:
       `assert grant.chi_tiet_don_hang_id == request.chi_tiet_don_hang_id`.
  4. **Cửa sổ thời gian hiệu lực và Tiêu thụ một lần:**
     - Nhận xét chỉ được phép gửi trong vòng 24 giờ kể từ thời điểm giao hàng thành công:
       $$\text{delivered\_at} \le \text{CURRENT\_TIMESTAMP} < \text{delivered\_at} + \text{INTERVAL '24 hours'}$$
     - Grant được đánh dấu `consumed_at = CURRENT_TIMESTAMP` ngay trong cùng transaction lưu nhận xét.
     - Ràng buộc `UNIQUE (chi_tiet_don_hang_id)` tại bảng `nhan_xet_san_pham` đảm bảo mỗi dòng sản phẩm đã mua chỉ có tối đa một đánh giá duy nhất.
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ Chat 00 và nhóm dự án thảo luận thống nhất.

---

### D-04 | Phân vùng vận chuyển & Chống chồng lấn biểu phí (BR-021, FR-044–045, BLOCK-03)
- **Vấn đề kỹ thuật:**
  1. Cấu hình bảng phí theo các cấp độ phân vùng dự phòng: Phường/Xã, Tỉnh/Thành, Phân vùng cơ sở.
  2. Ràng buộc `UNIQUE` thông thường không thể ngăn chặn hai quy tắc có khoảng thời gian `[hieu_luc_tu, hieu_luc_den]` giao thoa nhau (overlap).
  3. Cần làm rõ chính sách giải quyết quy tắc phí cho từng địa bàn và tính toàn vẹn của các cột địa bàn theo phạm vi.
- **Phương án khuyến nghị chi tiết:**
  1. **Ràng buộc toàn vẹn đối tượng theo phạm vi (CHECK constraint):**
     - Bảng `bang_phi_van_chuyen` bắt buộc áp dụng ràng buộc phân nhánh đối xứng:
       ```sql
       CHECK (
           (pham_vi = 'PHUONG_XA' AND phuong_xa_id IS NOT NULL AND tinh_thanh_id IS NULL AND khu_vuc_van_chuyen_id IS NULL) OR
           (pham_vi = 'TINH' AND tinh_thanh_id IS NOT NULL AND phuong_xa_id IS NULL AND khu_vuc_van_chuyen_id IS NULL) OR
           (pham_vi = 'VUNG' AND khu_vuc_van_chuyen_id IS NOT NULL AND tinh_thanh_id IS NULL AND phuong_xa_id IS NULL)
       )
       ```
  2. **Chính sách lựa chọn quy tắc phí theo địa bàn (Resolution Order):**
     - Khi fallback được kích hoạt, hệ thống xác định `phuong_xa_id`, từ đó truy ra `tinh_thanh_id` và `khu_vuc_van_chuyen_id` tương ứng từ bảng `phuong_xa`.
     - Thứ tự tìm kiếm mức phí và ETA đang áp dụng (`dang_ap_dung = true`):
       $$\text{Rule cấp Phường/Xã} \implies \text{Rule cấp Tỉnh/Thành} \implies \text{Rule cấp Phân vùng cơ sở}$$
     - Nhờ đó, mỗi địa bàn luôn giải quyết đúng một quy tắc phí có độ ưu tiên cao nhất.
  3. **Cơ chế chống chồng lấn thời gian hiệu lực:**
     - *Phương án CSDL (PostgreSQL Exclusion Constraint trên `tstzrange` qua extension `btree_gist`):*
       Tạo Exclusion Constraints riêng biệt cho các phạm vi ngăn chặn hai rule cùng địa bàn có khoảng thời gian giao nhau (`&&`). Sử dụng nửa khoảng mở cận trên `[hieu_luc_tu, hieu_luc_den)` kết hợp `WHERE (dang_ap_dung = true)` bảo đảm tính nhất quán khi chuyển phiên bản.
     - *Phương án Transaction tầng Backend:*
       Khi Admin thêm hoặc sửa quy tắc phí, Service thực hiện khóa bi quan và sử dụng toán tử SQL `OVERLAPS` để kiểm tra xung đột thời gian trước khi commit.
  4. **Bảo toàn dữ liệu lịch sử:** Mức phí vận chuyển và thời gian giao dự kiến (ETA) được snapshot cố định vào bản ghi `don_hang` lúc khách đặt hàng; việc Admin thay đổi biểu phí sau đó không làm sai lệch đơn cũ.
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ phê duyệt.

---

### D-05 | Nguồn và lịch sử địa giới hành chính (FR-012, BR-021, BLOCK-04)
- **Vấn đề kỹ thuật:** Thay đổi địa giới hành chính (sáp nhập, chia tách, đổi tên xã/phường) có thể phá vỡ khóa ngoại và làm mất tính toàn vẹn của địa chỉ trên các đơn hàng đã đặt trong quá khứ.
- **Phương án khuyến nghị:**
  1. Quản lý toàn bộ danh mục tỉnh/thành và phường/xã nội bộ trong PostgreSQL (2 bảng `tinh_thanh` và `phuong_xa`).
  2. Bổ sung cờ `dang_hieu_luc` (boolean) và các trường thời gian hiệu lực. Khi sáp nhập địa bàn, chỉ cập nhật `dang_hieu_luc = false`, tuyệt đối **không xóa cứng bản ghi cũ**.
  3. Bảng `don_hang` snapshot đầy đủ `ma_tinh_snapshot`, `ten_tinh_snapshot`, `ma_phuong_xa_snapshot`, `ten_phuong_xa_snapshot` dạng văn bản độc lập.
  4. **Làm rõ trường địa chỉ chi tiết:** Cột `dia_chi_chi_tiet` trong bảng `don_hang` vốn dĩ là **dữ liệu snapshot** do người mua nhập tại thời điểm đặt hàng (số nhà, tên đường), không tham chiếu khóa ngoại tới danh mục, do đó bảo đảm hiển thị bất biến theo thời gian.
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ phê duyệt.

---

### D-06 | Nhận hoàn hàng một đợt hay nhiều đợt (BR-018–020, BLOCK-01, BLOCK-04)
- **Vấn đề kỹ thuật:** Xác định quan hệ giữa hồ sơ hoàn hàng với đơn hàng và các lần giao vận chuyển.
- **Quyết định đã chốt nguyên tắc:**
  - **Mỗi đơn hàng có tối đa một phiếu hoàn tổng hợp (`phieu_hoan_hang`)**, thể hiện qua ràng buộc `UNIQUE (don_hang_id)`.
  - Phiếu hoàn giải quyết việc xử lý hàng hoàn của toàn bộ đơn hàng sau khi giao thất bại hoặc khách từ chối nhận.
- **Đặc tả kỹ thuật và thống nhất danh pháp:**
  - Cột `lan_giao_hang_id` được thiết kế dạng **`bigint NULL UNIQUE`**. Phiếu hoàn không ép buộc mọi trường hợp đều phải gắn với một lần giao thất bại cụ thể (cho phép hoàn trả trực tiếp tại kho hoặc xử lý đổi trả tại chỗ). Nếu có gắn lần giao, ràng buộc `UNIQUE` đảm bảo mỗi lần giao tối đa chỉ gắn với một phiếu hoàn, đồng thời phải thuộc cùng `don_hang_id`.
  - Thống nhất tên cột chi tiết hoàn: `so_luong_dat_chuan` (số lượng đạt chuẩn bán lại) và `so_luong_khong_dat` (số lượng hư hỏng loại bỏ).
  - Thống nhất loại biến động tồn kho: Chỉ số lượng đạt chuẩn (`so_luong_dat_chuan`) mới sinh giao dịch nhập kho loại **`NHAP_HANG_HOAN_DAT_CHUAN`** làm tăng tồn khả dụng; hàng không đạt chuẩn được lưu kho phế phẩm và không làm tăng tồn bán.
- **Trạng thái:** **ĐÃ CHỐT NGUYÊN TẮC BỞI ĐIỀU PHỐI TỔNG (Kèm hiệu chỉnh kỹ thuật nullable `lan_giao_hang_id` và thống nhất danh pháp)**.

---

### D-07 | Cơ chế Idempotency khi tạo đơn hàng (FR-013, NFR-008)
- **Vấn đề kỹ thuật:** Khách hàng bấm nút đặt hàng nhiều lần hoặc kết nối mạng chập chờn gửi lại request có thể gây tạo trùng lặp đơn hàng.
- **Phương án khuyến nghị:**
  1. Frontend sinh một chuỗi UUID v4 làm `khoa_idempotency` gắn vào header của HTTP POST request.
  2. Backend chuẩn hóa payload đặt hàng và tính toán mã băm SHA-256 (`hash_yeu_cau`).
  3. Cột `khoa_idempotency` trong bảng `don_hang` được gán chỉ mục `UNIQUE`.
  4. Cơ chế xử lý tại Backend:
     - Nếu trùng `khoa_idempotency` và trùng `hash_yeu_cau` $\implies$ hệ thống trả về kết quả đơn hàng đã tạo trước đó (Idempotent replay), không tạo đơn mới, không trừ tồn kho thêm.
     - Nếu trùng `khoa_idempotency` nhưng khác `hash_yeu_cau` $\implies$ hệ thống từ chối và trả về lỗi xung đột HTTP 409 Conflict.
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ phê duyệt.

---

### D-08 | Chiến lược Khóa chính (PK) thống nhất (NFR-011)
- **Vấn đề kỹ thuật:** Lựa chọn giữa kiểu khóa chính tự tăng tuần tự (`bigint identity`) và kiểu định danh ngẫu nhiên (`UUID v4`).
- **Đánh giá tác động kỹ thuật:**
  - **Khóa chính tự tăng tuần tự (`bigint identity`):**
     - *Ưu điểm:* Kích thước lưu trữ nhỏ (8 bytes so với 16 bytes của UUID), hiệu năng B-tree index cực cao, giảm thiểu phân mảnh dữ liệu (fragmentation) khi chèn mới, tối ưu bộ nhớ đệm Buffer Pool của PostgreSQL, tốc độ JOIN giữa các bảng nhanh nhất. Phù hợp tuyệt đối với quy mô hệ thống thương mại điện tử đặc sản Đà Lạt.
     - *Nhược điểm:* Có thể bị kẻ xấu đoán số lượng bản ghi nếu để lộ ra ngoài giao diện công khai (public API).
  - **Khóa chính ngẫu nhiên (`UUID v4`):**
     - *Ưu điểm:* Không lộ số lượng bản ghi, sinh khóa độc lập không cần tập trung.
     - *Nhược điểm:* Kích thước lớn (16 bytes), chèn ngẫu nhiên gây phân mảnh chỉ mục B-tree (index page splits), suy giảm thông lượng ghi khi dữ liệu tăng lên, tốn RAM cache.
- **Phương án đề xuất phân định rõ ràng:**
  1. **26 bảng thực thể và bảng chi tiết nghiệp vụ:** Sử dụng khóa chính đơn nhất kiểu `bigint generated always as identity` để đảm bảo tối đa hiệu năng tính toán và truy vấn.
  2. **2 bảng quan hệ nhiều - nhiều (bảng trung gian):** Sử dụng **khóa chính ghép (Composite Primary Key)**:
     - `tai_khoan_vai_tro`: Khóa chính là cặp `(tai_khoan_id, vai_tro_id)`.
     - `vai_tro_quyen`: Khóa chính là cặp `(vai_tro_id, quyen_id)`.
     *(Việc sử dụng PK ghép giúp đảm bảo tính duy nhất tự nhiên của mối quan hệ, không tốn thêm cột ID nhân tạo và không tốn thêm chỉ mục phụ).*
  3. **Giải pháp bảo mật và hiển thị công khai:** Các định danh hiển thị ra ngoài khách hàng (mã đơn hàng `DH...`, mã sản phẩm, token Bill/QR) sử dụng chuỗi định danh nghiệp vụ và mã băm SHA-256 ngẫu nhiên độc lập; tuyệt đối không để lộ ID tự tăng ra ngoài giao diện công khai.
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ phê duyệt.

---

### D-09 | Quản lý dữ liệu PII và Audit Logging (SEC-014, SEC-018)
- **Vấn đề kỹ thuật:** Ghi log kiểm toán quá chi tiết có thể làm rò rỉ thông tin cá nhân (PII), token truy cập hoặc mật khẩu của người dùng.
- **Phương án khuyến nghị:**
  1. Bảng `nhat_ky_hoat_dong` áp dụng cơ chế **Allowlist (Danh sách trắng)** cho cột `metadata jsonb`. Chỉ ghi các trường cần thiết phục vụ điều tra (ví dụ: `ma_don_hang`, `trang_thai_cu`, `trang_thai_moi`, `ly_do`). Tuyệt đối không ghi mật khẩu thô, token truy cập thô, hoặc payload request đầy đủ.
  2. Địa chỉ IP của người dùng/nhân viên được băm an toàn (`ip_hash = SHA-256(ip + salt)`) trước khi lưu vào CSDL để tuân thủ quyền riêng tư.
  3. Dữ liệu số điện thoại khách hàng trên trang Bill/QR phải được che bớt (masking, e.g. `098***1234`) trước khi trả về trình duyệt.
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ phê duyệt.

---

### D-10 | Cơ chế lưu trữ và kiểm soát ảnh nhận xét (BR-023, SEC-015, BLOCK-04)
- **Vấn đề kỹ thuật:** Khách hàng tải ảnh nhận xét sản phẩm có thể làm phình to dung lượng CSDL nếu lưu dạng BLOB, hoặc gây rủi ro an toàn tệp tin.
- **Phương án khuyến nghị:**
  1. Tệp tin hình ảnh được lưu trữ trên Cloud Object Storage (Supabase Storage / Amazon S3 / MinIO). CSDL PostgreSQL tuyệt đối không lưu dữ liệu nhị phân của ảnh.
  2. Bảng `anh_nhan_xet` chỉ lưu `object_key`, MIME type, dung lượng tệp (`kich_thuoc_bytes`) và thứ tự hiển thị (thống nhất tên cột với Từ điển dữ liệu).
  3. Ràng buộc toàn vẹn CSDL: `CHECK (thu_tu BETWEEN 1 AND 3)` đảm bảo mỗi nhận xét có tối đa 3 ảnh minh chứng.
  4. Tầng Backend kiểm soát chặt chẽ MIME type (chỉ nhận `image/jpeg`, `image/png`, `image/webp`), giới hạn dung lượng tối đa 5MB/ảnh và quét mã độc trước khi đẩy lên Object Storage.
  5. Ảnh chỉ được sinh public URL và phân phối qua CDN sau khi nhận xét được nhân viên kiểm duyệt sang trạng thái `DA_DUYET`.
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ phê duyệt.

---

### D-11 | Lịch sử giá bán biến thể sản phẩm (FR-029)
- **Vấn đề kỹ thuật:** Có cần thiết phải tạo một bảng riêng `lich_su_gia_bien_the` để lưu lại toàn bộ các lần thay đổi giá bán hay không?
- **Phương án khuyến nghị:**
  1. Chưa tạo bảng lịch sử giá riêng trong CSDL V1.2/V1.3 nhằm giữ kiến trúc tinh gọn ở mức 28 bảng nghiệp vụ.
  2. Cơ chế bảo toàn lịch sử bán hàng: Bảng `chi_tiet_don_hang` bắt buộc snapshot đơn giá bán tại thời điểm đặt hàng (`don_gia`). Do đó, doanh thu và báo cáo đơn hàng cũ không bao giờ bị ảnh hưởng khi giá sản phẩm thay đổi trong tương lai.
  3. Kiểm soát thay đổi giá: Mọi thao tác cập nhật giá của Admin đều được ghi nhận chi tiết vào bảng `nhat_ky_hoat_dong` (gồm giá cũ, giá mới, người sửa, thời điểm sửa).
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ phê duyệt.

---

### D-12 | Cách xác định mốc 72 giờ khi giao thất bại (BR-019, FR-049)
- **Vấn đề kỹ thuật:** Mốc 72 giờ để hệ thống tự động chuyển đơn hàng từ trạng thái `GIAO_THAT_BAI` sang `CHO_HOAN_HANG` được tính căn cứ từ thời điểm nào?
- **Phương án khuyến nghị:**
  1. Không tạo thêm cột timestamp dư thừa trong bảng `don_hang`.
  2. Căn cứ tính toán: Mốc 72 giờ được tính chính xác dựa vào thời điểm kết thúc (`thoi_diem_ket_thuc`) của lần giao hàng có kết quả thất bại gần nhất trong bảng `lan_giao_hang`:
     $$\text{thoi\_diem\_ket\_thuc} + \text{INTERVAL '72 hours'} \le \text{CURRENT\_TIMESTAMP}$$
  3. Tác vụ ngầm định kỳ (Scheduled Job): Quét các đơn hàng đang ở trạng thái `GIAO_THAT_BAI` thỏa mãn điều kiện thời gian trên để cập nhật trạng thái đơn sang `CHO_HOAN_HANG`. Tác vụ ghi nhận actor hệ thống (`SYSTEM_SCHEDULER`) và tuyệt đối **không tự ý tăng tồn kho** (tồn kho chỉ được xem xét tăng khi nhân viên kho lập phiếu hoàn và kiểm định chất lượng thực tế).
- **Trạng thái:** **CHƯA CHỐT (ĐỀ XUẤT)**, chờ phê duyệt.

---

### DB-D13 | Phân loại quy tắc tính phí trong bảng phí vận chuyển (SRS V2.1 REV2, CR-SHIP-01, Quyết định D-13/M-04)
- **Vấn đề kỹ thuật:**
  1. SRS V2.1 REV2 và Quyết định D-13/M-04 yêu cầu mô hình tính phí vận chuyển Hybrid:
     - Phương thức chính: Tính theo cự ly thực tế qua Geoapify Routing API với công thức phân bậc theo bước km:
       $$\text{FeeRaw} = P_{\text{base}} + \left\lceil \frac{\max(0, \text{Distance} - d_{\text{base}})}{\Delta d} \right\rceil \times P_{\text{step}}$$
       $$\text{FeeFinal} = \min\left(\left\lceil \frac{\text{FeeRaw}}{1000} \right\rceil \times 1000, P_{\text{cap}}\right)$$
     - Phương thức dự phòng (Fallback): Áp dụng cước cố định phân vùng (`PHUONG_XA > TINH > VUNG`) khi Geocoding/Routing thất bại, timeout > 3000ms, cạn hạn ngạch (3.000 credits/ngày) hoặc địa bàn hải đảo không có đường bộ.
  2. Cần quyết định cấu trúc lưu trữ các tham số cước km: Tạo thêm bảng cấu hình mới (tăng số bảng lên 29 bảng) hay mở rộng bảng `bang_phi_van_chuyen` hiện có.
- **So sánh các phương án:**
  - **Phương án B (Tách bảng riêng `cau_hinh_phi_km`):**
    - *Ưu điểm:* Mỗi bảng chỉ có các cột đặc thù cho phương thức đó, không có cột NULL xen kẽ.
    - *Nhược điểm:* Phá vỡ cam kết giới hạn 28 bảng nghiệp vụ; bảng `don_hang` phải quản lý 2 khóa ngoại nullable trỏ tới 2 bảng cấu hình khác nhau, gây phức tạp hóa truy vấn JOIN và báo cáo đối soát.
  - **Phương án A (Tích hợp cột `loai_quy_tac` vào `bang_phi_van_chuyen` - ĐƯỢC PHÊ DUYỆT):**
    - *Ưu điểm:* Duy trì chuẩn xác **đúng 28 bảng nghiệp vụ**; quản lý toàn bộ chính sách cước vận chuyển (cả km lẫn fallback) tại một điểm duy nhất; bảng `don_hang` chỉ cần duy nhất một khóa ngoại trỏ về `bang_phi_van_chuyen`.
    - *Xử lý kỹ thuật:* Sử dụng cột `loai_quy_tac varchar(16) NOT NULL CHECK (loai_quy_tac IN ('KM_STEP', 'FALLBACK_ZONE'))`.
      - Khi `loai_quy_tac = 'KM_STEP'`: `pham_vi`, `khu_vuc_van_chuyen_id`, `tinh_thanh_id`, `phuong_xa_id`, `phi` bắt buộc `NULL`; 5 tham số km (`cuc_ly_co_so_km`, `buoc_nhay_km`, `phi_co_so`, `phi_buoc_nhay`, `phi_tran`) bắt buộc `NOT NULL`.
      - Khi `loai_quy_tac = 'FALLBACK_ZONE'`: 5 tham số km bắt buộc `NULL`; `pham_vi` và `phi` bắt buộc `NOT NULL`.
      - Các cột cự ly dùng kiểu **`numeric(8,3)`** bảo đảm độ chính xác đến mét (1m = 0.001 km).
      - Ràng buộc CHECK được viết tường minh hai chiều đối xứng (`IS NOT NULL` cho nhánh hiện tại và `IS NULL` cho nhánh đối diện) nhằm triệt tiêu hoàn toàn rủi ro ngữ nghĩa ba giá trị của logic NULL trong SQL PostgreSQL.
      - **Phân biệt phí = 0 hợp lệ:** Ràng buộc `phi >= 0`, `phi_co_so >= 0`, `phi_buoc_nhay >= 0` công nhận mức phí bằng 0 là hợp lệ khi Admin chủ động cấu hình chính sách miễn phí vận chuyển (Freeship), hoàn toàn phân biệt với lỗi không xác định được quy tắc cước.
- **Trạng thái:** **ĐÃ PHÊ DUYỆT KIẾN TRÚC BỞI ĐIỀU PHỐI TỔNG (13/11/2026)**.

---

### DB-D14 | Cơ chế quản lý Quote Token 15 phút (FR-013, FR-045, BR-021, SEC-014, BLOCK-V13-03)
- **Vấn đề kỹ thuật:**
  1. Khi người mua nhập địa chỉ tại màn hình Checkout, hệ thống tính cước và trả về báo giá tạm tính (Quote) có hiệu lực trong 15 phút (TTL 15 phút).
  2. Đơn hàng chưa tồn tại trong CSDL tại thời điểm báo giá. Cần cơ chế ngăn chặn người mua sửa đổi giá cước, đổi địa chỉ, thay đổi giỏ hàng hoặc gửi lại yêu cầu khi báo giá đã hết hạn.
  3. Cần quyết định lưu trữ quote token trong CSDL quan hệ hay sử dụng token tự kiểm chứng (Stateless Signed Token), đồng thời đảm bảo không vi phạm quy định bảo vệ thông tin cá nhân (PII).
- **So sánh các phương án:**
  - **Phương án B (Lưu trạng thái báo giá vào CSDL):**
    - Thêm cột `quote_token_hash` vào bảng `don_hang`, hoặc tạo bảng mới `bao_gia_van_chuyen` trong PostgreSQL.
    - *Nhược điểm:* Phát sinh lượng lớn bản ghi rác từ các phiên checkout bị khách hàng bỏ dở (abandoned carts); tăng tải I/O ghi liên tục vào CSDL chính; nếu tạo bảng mới sẽ vi phạm giới hạn 28 bảng.
  - **Phương án A (Cryptographically Signed Stateless Quote Token - ĐƯỢC PHÊ DUYỆT CÓ ĐIỀU KIỆN):**
    - Backend sinh Quote Token có chữ ký số HMAC-SHA256 với khóa bí mật (`server_secret`) được lưu độc lập tại Backend (biến môi trường / Secret Manager), **tuyệt đối không lưu khóa bí mật trong token**.
    - **Phân biệt ký số và mã hóa:** Cơ chế cốt lõi là **ký số HMAC-SHA256** bảo đảm tính toàn vẹn (integrity) và chống giả mạo (tampering). Payload dạng JSON được mã hóa Base64URL. Nếu cần giấu chi tiết cước khỏi client, Backend có thể áp dụng thêm mã hóa đối xứng (JWE/AES-GCM).
    - **Payload của Quote Token ràng buộc chặt chẽ các dữ liệu then chốt:**
      ```json
      {
        "cart_items_hash": "HMAC-SHA256(biến thể ID + số lượng + đơn giá, server_secret)",
        "shipping_address_hash": "HMAC-SHA256(địa chỉ chuẩn hóa + phường/xã ID + tỉnh/thành ID, server_secret)",
        "tinh_thanh_id": 1,
        "phuong_xa_id": 42,
        "rule_id": 1,
        "rule_version": "20261114-01",
        "calc_method": "GEOAPIFY_KM",
        "distance_km": 12.350,
        "shipping_fee_quoted": 25000,
        "items_total_amount": 350000,
        "quoted_total_cod": 375000,
        "eta_min_days": 1,
        "eta_max_days": 2,
        "issued_at": 1794567890,
        "expires_at": 1794568790
      }
      ```
    - **Nguồn gốc và bản chất của thuộc tính `rule_version` trong Quote Token:**
      * Khóa chính `id` (tương ứng trường `rule_id` trong payload) của bản ghi trong bảng `bang_phi_van_chuyen` đã đại diện đầy đủ cho một phiên bản cấu hình cước bất biến duy nhất. Điều này tuân thủ triệt để nguyên tắc quản lý phiên bản và bất biến tham số giá đã sử dụng: khi cần điều chỉnh bất kỳ tham số cước nào, hệ thống không UPDATE đè lên bản ghi cũ mà đóng hiệu lực bản ghi cũ và INSERT một bản ghi mới với `id` mới.
      * Thuộc tính `rule_version` trong Quote Token chỉ là chuỗi nhận diện phiên bản dẫn xuất từ `rule_id` và ngày bắt đầu hiệu lực `hieu_luc_tu` (ví dụ: chuỗi nhận diện có định dạng `RULE-{rule_id}-{hieu_luc_tu:yyyyMMdd}` hoặc chuỗi ngày hiệu lực `20261114-01`) phục vụ hiển thị trên giao diện, truy vết nghiệp vụ và ghi log kiểm toán; hoàn toàn **không phát sinh thêm cột `rule_version` hay bảng quản lý phiên bản mới trong CSDL quan hệ**.
    - **Nguyên tắc bảo vệ PII:** Quote Token **tuyệt đối không chứa PII thuần** (không chứa họ tên, số điện thoại, số nhà cụ thể). Địa chỉ nhận hàng chỉ được lưu dưới dạng mã băm kiểm chứng (`shipping_address_hash`) kết hợp mã địa bàn nội bộ. Không công khai tọa độ chi tiết nếu không cần thiết.
    - **Quy trình thẩm định khi Submit đơn hàng (FR-013, TC-SALE-001, TC-SHIP-07, TC-SHIP-08, BLOCK-V13-02, BLOCK-V13-03):**
      1. Khách hàng gửi kèm Quote Token trong HTTP POST tạo đơn.
      2. Backend giải mã và xác thực chữ ký số HMAC-SHA256 bằng `server_secret`. Nếu chữ ký không hợp lệ $\implies$ Từ chối ngay lập tức (HTTP 400 Bad Request).
      3. **Kiểm tra thời hạn hiệu lực của Quote Token tại Backend (TC-SHIP-07):** Nếu $\text{CURRENT\_TIMESTAMP} \ge \text{expires\_at}$ (token hết hiệu lực ngay tại thời điểm `expires_at`, TTL mặc định 15 phút) $\implies$ Từ chối tạo đơn và yêu cầu client làm mới báo giá cước.
      4. Backend tính toán lại độc lập `cart_items_hash` từ giỏ hàng hiện tại và `shipping_address_hash` từ địa chỉ khách gửi lên. Nếu không khớp $\implies$ Báo giá không còn hợp lệ, từ chối tạo đơn.
      5. **Thẩm định lại cước và tổng COD độc lập:** Backend tính toán lại tiền hàng, cước vận chuyển (theo quy tắc phí đang áp dụng) và tổng COD. Tuyệt đối không tin cước hay tổng tiền do Frontend tự khai báo.
      6. **Xử lý khi biểu phí thay đổi làm tăng tổng COD (TC-SHIP-08, BLOCK-V13-02):** Nếu biểu phí hệ thống vừa thay đổi làm tổng COD mới **TĂNG LÊN** so với `quoted_total_cod` mà khách đã xác nhận $\implies$ Backend trả về lỗi **`HTTP 409 Conflict`**, hiển thị bảng chi tiết mức tiền mới và yêu cầu khách hàng xác nhận lại; tuyệt đối không tự động tạo đơn giá cũ.
    - **Phân biệt Quote Token và Idempotency Key:**
      * *Quote Token:* Ràng buộc cam kết báo giá tạm tính (15 phút) trước khi đơn tồn tại.
      * *Idempotency Key (`khoa_idempotency`):* Chống gửi trùng lặp request HTTP tạo đơn do mạng chập chờn (D-07).
- **Trạng thái:** **ĐÃ PHÊ DUYỆT KIẾN TRÚC CÓ ĐIỀU KIỆN BỞI ĐIỀU PHỐI TỔNG (13/11/2026, Hiệu chỉnh 14/11/2026)**.

---

### DB-D15 | Khóa ngoại ghép và bảo toàn lịch sử biểu phí (FR-013, FR-044, BR-021, BLOCK-V13-01, BLOCK-V13-02, BLOCK-V13-04)
- **Vấn đề kỹ thuật:**
  1. Đảm bảo tính toàn vẹn tham chiếu giữa `don_hang` và `bang_phi_van_chuyen`: Đơn hàng tính cước bằng `GEOAPIFY_KM` bắt buộc phải tham chiếu đến quy tắc cước `KM_STEP`, không được phép trỏ nhầm sang quy tắc `FALLBACK_ZONE` và ngược lại.
  2. Xử lý kịch bản Admin thay đổi cấu hình cước phí trong lúc khách hàng đang giữ Quote Token 15 phút: Làm sao để bảo toàn lịch sử tham chiếu cho các đơn cũ mà không để lọt việc bỏ qua tính toán lại giá.
  3. Phân định rõ ràng giữa cơ chế snapshot bảo vệ đơn cũ và quy trình nghiệp vụ sửa đơn hợp lệ trước bàn giao theo FR-047.
- **Phương án giải quyết kỹ thuật:**
  1. **Khóa ngoại ghép (Composite Foreign Key):**
     - Bảng `bang_phi_van_chuyen` thiết lập ràng buộc duy nhất: `UNIQUE (id, loai_quy_tac)`.
     - Bảng `don_hang` lưu 2 cột: `bang_phi_van_chuyen_id bigint NOT NULL` và `loai_quy_tac_phi varchar(16) NOT NULL`.
     - Thiết lập khóa ngoại ghép:
       ```sql
       FOREIGN KEY (bang_phi_van_chuyen_id, loai_quy_tac_phi)
       REFERENCES bang_phi_van_chuyen(id, loai_quy_tac)
       ON DELETE RESTRICT
       ```
     - Ràng buộc CHECK đồng bộ phương thức tính phí và loại quy tắc (BLOCK-V13-01):
       ```sql
       CHECK (
           (phuong_thuc_tinh_phi = 'GEOAPIFY_KM'
               AND loai_quy_tac_phi = 'KM_STEP'
               AND khoang_cach_km IS NOT NULL AND khoang_cach_km >= 0
               AND nguon_khoang_cach IN ('GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID'))
           OR
           (phuong_thuc_tinh_phi = 'FALLBACK_ZONE'
               AND loai_quy_tac_phi = 'FALLBACK_ZONE'
               AND khoang_cach_km IS NULL
               AND nguon_khoang_cach = 'FALLBACK')
       )
       ```
  2. **Nguyên tắc quản lý phiên bản cấu hình phí và bất biến tham số giá đã sử dụng:**
     - Khi Admin hiệu chỉnh bảng phí (thay đổi bước km, đổi giá cước, đổi ETA), hệ thống **tuyệt đối không chạy lệnh `UPDATE` sửa đè tham số của bản ghi cũ**.
     - Quy trình chuyển đổi phiên bản nguyên tử (Atomic Transition) trong cùng một Transaction:
       ```sql
       BEGIN;
       -- Bước 1: Đóng hiệu lực bản ghi cấu hình cũ
       UPDATE bang_phi_van_chuyen
       SET hieu_luc_den = CURRENT_TIMESTAMP, dang_ap_dung = false, updated_at = CURRENT_TIMESTAMP
       WHERE id = :old_rule_id AND dang_ap_dung = true;

       -- Bước 2: Chèn bản ghi cấu hình mới với ID mới
       -- Ghi chú: Các giá trị số liệu dưới đây là dữ liệu minh họa giả định phục vụ kiểm tra cú pháp thiết kế, không phải biểu phí thương mại chính thức đã chốt
       INSERT INTO bang_phi_van_chuyen (
           loai_quy_tac, pham_vi, khu_vuc_van_chuyen_id, tinh_thanh_id, phuong_xa_id,
           phi, cuc_ly_co_so_km, buoc_nhay_km, phi_co_so, phi_buoc_nhay, phi_tran,
           so_ngay_min, so_ngay_max, hieu_luc_tu, hieu_luc_den, dang_ap_dung, actor_cap_nhat_id
       ) VALUES (
           'KM_STEP', NULL, NULL, NULL, NULL,
           NULL, 5.000, 2.000, 15000, 5000, 80000,
           1, 3, CURRENT_TIMESTAMP, NULL, true, :admin_id
       );
       COMMIT;
       ```
  3. **Xử lý Quote Token khi cấu hình cước thay đổi (BLOCK-V13-02):**
     - Bản ghi cấu hình cũ (`:old_rule_id`) vẫn tồn tại vĩnh viễn trong CSDL với `dang_ap_dung = false` và `hieu_luc_den <= NOW()`. Khóa chính `id` của nó được bảo toàn để **các đơn hàng ĐÃ TẠO TRONG QUÁ KHỨ không bao giờ bị đứt gãy tham chiếu lịch sử**.
     - **Tuyệt đối không dùng việc khóa ngoại cũ vẫn hợp lệ để tự động tạo đơn mới theo mức giá cũ:** Khi khách hàng nộp Quote Token trong hạn 15 phút nhưng biểu phí hệ thống đã đổi, Backend bắt buộc phải tính toán lại cước theo quy tắc mới. Nếu tổng COD mới tăng $\implies$ ném lỗi `HTTP 409 Conflict`, buộc khách hàng xác nhận lại tổng tiền mới.
  4. **Phân định cơ chế Snapshot và Quy trình sửa đơn hợp lệ (BLOCK-V13-04):**
     - **Snapshot bảo vệ đơn cũ:** Thay đổi cấu hình giá/phí của Admin không làm thay đổi các đơn hàng đã tạo trước đó.
     - **Sửa đơn hợp lệ trước bàn giao (FR-047, AUTH-010, TC-AUTH-012, DB-T06, Mục 6.6 ma trận kiểm thử Database):** Khi đơn ở `CHO_XAC_NHAN` hoặc `DANG_CHUAN_BI`, nhân viên có quyền (`AUTH-010`) được phép sửa đơn **khi khách hàng đồng ý**. Nếu khách đổi địa chỉ giao hàng: Backend gọi Geocoding/Routing lại địa chỉ mới, tính lại cước theo biểu phí hiện hành, cập nhật snapshot đơn; ghi nhận lịch sử vào `lich_su_don_hang` qua cột `ly_do` và cột `metadata` (lưu trữ payload JSON đã lọc PII: cước cũ/mới, cự ly, cờ xác nhận khách đồng ý; không sử dụng cột vật lý `ghi_chu`); ghi sổ kiểm toán vào `nhat_ky_hoat_dong`. Nếu đơn đã ở `DANG_GIAO` hoặc các trạng thái sau bàn giao, từ chối sửa đơn triệt để. Tuyệt đối tuân thủ 8 trạng thái chuẩn của SRS V2.1, không thêm trạng thái `HOAN_THANH`.
- **Trạng thái:** **ĐÃ PHÊ DUYỆT KIẾN TRÚC CÓ ĐIỀU KIỆN BỞI ĐIỀU PHỐI TỔNG (13/11/2026, Hiệu chỉnh 14/11/2026)**.
