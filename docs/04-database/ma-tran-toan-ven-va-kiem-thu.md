# NUTRIDALAT | MA TRẬN TOÀN VẸN DỮ LIỆU VÀ KỊCH BẢN KIỂM THỬ (DB-T)

**Trạng thái tài liệu:** DRAFT – ĐÃ HIỆU CHỈNH THEO REVIEW CHAT 00 (CHỜ NGHIỆM THU)  
**Phiên bản thiết kế:** DB-01-V1.3 (Tích hợp mô hình vận chuyển Hybrid Geoapify, cước phân bậc theo bước km D-13/M-04, DB-D13, DB-D14, DB-D15)  
**Ngày cập nhật:** 14/11/2026  
**Căn cứ tài liệu:** SRS V2.1 REV2 ([srs-nutridalat.md](../02-yeu-cau/srs-nutridalat.md)), Quy trình bán hàng & tồn kho V2.1 REV2 ([quy-trinh-don-hang-va-ton-kho.md](../02-yeu-cau/quy-trinh-don-hang-va-ton-kho.md)), Quyết định D-13/M-04 (13/11/2026), ERD V1.3 ([erd-nutridalat.md](erd-nutridalat.md)), Từ điển dữ liệu V1.3 ([tu-dien-du-lieu-v1.md](tu-dien-du-lieu-v1.md)), Quyết định thiết kế CSDL V1.3 ([quyet-dinh-thiet-ke-db.md](quyet-dinh-thiet-ke-db.md)), Ý kiến chỉ đạo Chat 00 (13/11/2026 và 14/11/2026)  
**Tài liệu đối chiếu gốc:** `DB01_Buoc4_Ma_tran_toan_ven_va_bao_cao_review.md` (03/11/2026)

---

> [!IMPORTANT]
> **Cam kết tính liên tục và bảo toàn mã kiểm thử:**
> - Tài liệu này **bảo toàn nguyên vẹn 100% ý nghĩa nghiệp vụ của các mã `DB-T01` đến `DB-T10`** theo đúng bản gốc `DB01_Buoc4_Ma_tran_toan_ven_va_bao_cao_review.md` ngày 03/11/2026.
> - Toàn bộ các kịch bản kiểm tra bổ sung từ bản V1.0 được bảo toàn và đánh số tiếp nối từ **`DB-T11` đến `DB-T20`**.
> - Các kịch bản giải quyết triệt để các phát hiện review của Chat 00 (BLOCK-01 đến BLOCK-05) được bảo toàn từ **`DB-T21` đến `DB-T25`**.
> - Bổ sung các kịch bản kiểm thử mới phục vụ mô hình cước vận chuyển Hybrid (SRS V2.1 REV2, Quyết định D-13/M-04, DB-D13, DB-D14, DB-D15 và hiệu chỉnh BLOCK-V13-01..04) từ **`DB-T26` đến `DB-T29`**.
> - **Ghi chú về kiểm thử:** Toàn bộ các kịch bản dưới đây là **đặc tả thiết kế kịch bản kiểm thử logic**, chưa phải là kết quả đã chạy thực thi trên PostgreSQL/Supabase (chưa triển khai schema vật lý).

---

## 1. BẢNG ĐỐI CHIẾU MÃ KIỂM THỬ (CŨ VS MỚI VS THAY ĐỔI THỰC TẾ)

| Mã chuẩn hóa V1.3 | Tên kịch bản kiểm thử | Đối chiếu với Bản gốc Bước 4 (`DB01_Buoc4...`) | Đối chiếu với Bản dự thảo V1.0 trước | Phân tích thay đổi thực tế |
|:---:|---|---|---|---|
| **`DB-T01`** | Hai nhân viên xác nhận cùng đơn | Khôi phục đúng ý nghĩa gốc `DB-T01` | Trước đây gán nhầm thành "Tạo đơn hàng mới CHO_XAC_NHAN" | **Khôi phục đúng ý nghĩa:** Khóa dòng đơn `don_hang` (`FOR UPDATE`) + row lock biến thể, ngăn chặn xác nhận lặp và trừ tồn 2 lần cho cùng một đơn hàng. |
| **`DB-T02`** | Hai đơn tranh cùng biến thể | Khôi phục đúng ý nghĩa gốc `DB-T02` | Trước đây gán nhầm thành "Chống gửi trùng idempotency" | **Khôi phục đúng ý nghĩa:** Hai đơn hàng khác nhau tranh chấp tồn kho biến thể; row lock theo ID tăng dần; ngăn chặn oversell và âm kho. |
| **`DB-T03`** | Một dòng trong đơn thiếu tồn | Khôi phục đúng ý nghĩa gốc `DB-T03` | Trước đây gán nhầm thành "Kiểm tra biên tồn 10/11" | **Khôi phục đúng ý nghĩa:** Đơn hàng gồm nhiều dòng sản phẩm, nếu có 1 dòng thiếu tồn thì rollback toàn bộ, không trừ tồn một phần. |
| **`DB-T04`** | Hủy đơn chưa xác nhận | Khôi phục đúng ý nghĩa gốc `DB-T04` | Trước đây gán nhầm thành "Xác nhận đơn trừ tồn" | **Khôi phục đúng ý nghĩa:** Đơn ở `CHO_XAC_NHAN` hủy thì chỉ đổi trạng thái sang `DA_HUY`, tuyệt đối không phát sinh giao dịch hoàn tồn. |
| **`DB-T05`** | Hủy đơn đã trừ tồn lặp | Khôi phục đúng ý nghĩa gốc `DB-T05` | Trước đây gán nhầm thành "Xung đột xác nhận đồng thời" | **Khôi phục đúng ý nghĩa:** Đơn ở `DANG_CHUAN_BI` khi hủy chỉ được hoàn tồn đúng một lần; khóa idempotency chặn request hoàn tồn lặp. |
| **`DB-T06`** | Sửa số lượng đơn đã xác nhận | Khôi phục đúng ý nghĩa gốc `DB-T06` | Trước đây gán nhầm thành "Xác nhận đơn khi tồn <= 10" | **Khôi phục đúng ý nghĩa:** Sửa đơn khi đang chuẩn bị: tính toán delta chênh lệch, kiểm tra tồn kho, cập nhật tiền và tồn đồng bộ. |
| **`DB-T07`** | Nhận hoàn có hàng không đạt | Khôi phục đúng ý nghĩa gốc `DB-T07` | Trước đây gán nhầm thành "Hủy đơn các trạng thái" | **Khôi phục đúng ý nghĩa:** Kiện hàng hoàn về kho phân loại đạt chuẩn và không đạt; chỉ số lượng đạt chuẩn (`so_luong_dat_chuan`) mới được cộng tồn. |
| **`DB-T08`** | Hai yêu cầu nhận xét đồng thời | Khôi phục đúng ý nghĩa gốc `DB-T08` | Trước đây gán nhầm thành "Xử lý giao thất bại 72h" | **Khôi phục đúng ý nghĩa:** Hai request review gửi đồng thời cho 1 dòng đơn; ràng buộc `UNIQUE` đảm bảo tối đa 1 review được lưu, grant tiêu thụ 1 lần. |
| **`DB-T09`** | Bill/QR hết hạn/thu hồi | Khôi phục đúng ý nghĩa gốc `DB-T09` | Trùng khớp ý nghĩa với bản trước | **Giữ nguyên ý nghĩa:** Kiểm tra `token_hash`, thời hạn `expires_at`, trạng thái `revoked_at`; token đơn A không xem được đơn B. |
| **`DB-T10`** | Nhân viên thiếu quyền | Khôi phục đúng ý nghĩa gốc `DB-T10` | Trước đây gán nhầm thành "Ràng buộc nhận xét 24h" | **Khôi phục đúng ý nghĩa:** Spring Security kết hợp RBAC chặn nhân viên thực hiện thao tác vượt quyền; ghi sổ audit log an toàn. |
| **`DB-T11`** | Tạo đơn hàng mới `CHO_XAC_NHAN` | Kịch bản mở rộng | Trước đây là `DB-T01` | Bảo toàn ca kiểm thử V1.0: Kiểm tra đơn tạo thành công không làm biến động tồn kho. |
| **`DB-T12`** | Chống tạo đơn trùng (Idempotency) | Kịch bản mở rộng | Trước đây là `DB-T02` | Bảo toàn ca kiểm thử V1.0: Kiểm tra `khoa_idempotency` và `hash_yeu_cau`. |
| **`DB-T13`** | Kiểm tra biên tồn kho lúc đặt hàng | Kịch bản mở rộng | Trước đây là `DB-T03` | Bảo toàn ca kiểm thử V1.0: Tồn = 10 (chặn đặt), Tồn = 11 (cho đặt). |
| **`DB-T14`** | Xác nhận đơn khi tồn đã giảm $\le 10$ | Kịch bản mở rộng | Trước đây là `DB-T06` | Bảo toàn ca kiểm thử V1.0: Từ chối xác nhận theo TC-SALE-008 nếu lúc xác nhận tồn $\le 10$. |
| **`DB-T15`** | Toàn vẹn địa giới hành chính | Kịch bản mở rộng | Trước đây là `DB-T11` | Bảo toàn ca kiểm thử V1.0: Khóa ngoại ghép `(phuong_xa_id, tinh_thanh_id)`. |
| **`DB-T16`** | Toàn vẹn thành tiền dòng đơn | Kịch bản mở rộng | Trước đây là `DB-T12` | Bảo toàn ca kiểm thử V1.0: `CHECK (thanh_tien = so_luong * don_gia)`. |
| **`DB-T17`** | Toàn vẹn tổng tiền đơn hàng COD | Kịch bản mở rộng | Bổ sung theo review Chat 00 | Từ Flyway V3, `CHECK (tong_cod = tien_hang - tien_giam_gia + phi_van_chuyen)`. Đơn từ V2 nâng cấp có tiền giảm mặc định bằng 0. |
| **`DB-T18`** | Giới hạn số lượng ảnh nhận xét | Kịch bản mở rộng | Trước đây là `DB-T15` | Bảo toàn ca kiểm thử V1.0: `CHECK (thu_tu BETWEEN 1 AND 3)`. |
| **`DB-T19`** | Kiểm tra thời hạn nhận xét ngoài 24h | Kịch bản mở rộng | Trước đây là `DB-T16` | Bảo toàn ca kiểm thử V1.0: Chặn gửi nhận xét khi `now >= delivered_at + 24h`. |
| **`DB-T20`** | Bảo toàn lịch sử khi xóa mềm sản phẩm | Kịch bản mở rộng | Trước đây là `DB-T17` | Bảo toàn ca kiểm thử V1.0: Xóa mềm sản phẩm không làm ảnh hưởng việc đọc lịch sử đơn hàng cũ. |
| **`DB-T21`** | Vi phạm đơn chéo hàng hoàn (BLOCK-01) | Bổ sung theo review Chat 00 | Chưa có | Chặn đứng việc gán dòng đơn của Đơn A vào Phiếu hoàn của Đơn B. |
| **`DB-T22`** | Vi phạm dùng grant nhận xét chéo dòng đơn | Bổ sung theo review Chat 00 | Chưa có | Chặn đứng việc dùng grant của dòng $D_1$ để nhận xét cho dòng $D_2$. |
| **`DB-T23`** | Kiểm tra toàn vẹn Composite FK khi có NULL | Bổ sung theo review Chat 00 | Chưa có | Đảm bảo cột tham chiếu `don_hang_id` NOT NULL để ngăn cơ chế MATCH SIMPLE bỏ qua kiểm tra FK. |
| **`DB-T24`** | Chống chồng lấn thời gian hiệu lực biểu phí | Bổ sung theo review Chat 00 | Chưa có | Kiểm tra Exclusion Constraint hoặc Transaction lock từ chối 2 rule phí cùng địa bàn có thời gian giao nhau. |
| **`DB-T25`** | Toàn vẹn loại biến động, dấu delta và nguồn sổ kho | Bổ sung theo review Chat 00 | Chưa có | Kiểm tra ràng buộc CHECK đảm bảo loại biến động, dấu số lượng và nguồn liên kết hoàn toàn tương thích. |
| **`DB-T26`** | Toàn vẹn tham số công thức bước km (DB-D13, D-13/M-04) | Mới (DB-D13, Hiệu chỉnh 14/11) | Chưa có | Kiểm tra ràng buộc CHECK phân nhánh: tham số km NOT NULL và hợp lệ khi `KM_STEP`, bắt buộc NULL khi `FALLBACK_ZONE`; kiểm tra `hieu_luc_den > hieu_luc_tu`; cho phép cước = 0 nếu Freeship hợp lệ. |
| **`DB-T27`** | Toàn vẹn snapshot vận chuyển Hybrid trong `don_hang` | Mới (DB-D15, BLOCK-V13-01) | Chưa có | Kiểm tra CHECK NULL-safe đồng bộ giữa `phuong_thuc_tinh_phi`, `loai_quy_tac_phi`, `khoang_cach_km` và `nguon_khoang_cach` (`nguon_khoang_cach = 'FALLBACK'` khi fallback, không được NULL). |
| **`DB-T28`** | Chặn tạo đơn COD khi cước không xác định / tổng COD tăng | Mới (DB-D14, TC-SHIP-07, TC-SHIP-08, BLOCK-V13-02) | Chưa có | Thẩm định Quote Token TTL 15 phút (TC-SHIP-07); nếu đổi biểu phí làm tổng COD mới tăng $\implies$ trả lỗi `HTTP 409 Conflict` (TC-SHIP-08); chặn đơn khi cước không xác định; phân biệt với cước = 0 hợp lệ (Freeship). |
| **`DB-T29`** | Chống chồng lấn thời gian hiệu lực quy tắc `KM_STEP` | Mới (DB-D13, BLOCK-03) | Chưa có | Exclusion Constraint `excl_phi_km_step` nửa khoảng mở cận trên `[hieu_luc_tu, hieu_luc_den)` kết hợp `WHERE (dang_ap_dung = true)` bảo đảm tính nhất quán khi chuyển phiên bản. |

---

## 2. MA TRẬN KỊCH BẢN GỐC TÁI DỰNG (DB-T01 ĐẾN DB-T10)

Bảng dưới đây tái dựng đúng ý nghĩa các kịch bản kỹ thuật theo cấu trúc tài liệu gốc `DB01_Buoc4_Ma_tran_toan_ven_va_bao_cao_review.md`:

| ID & Tên kịch bản | Bảng tham gia | PostgreSQL: Ràng buộc / Khóa đề xuất | Spring Boot: Xử lý nghiệp vụ trong Transaction | Điều kiện kiểm thử sau khi triển khai |
|---|---|---|---|---|
| **DB-T01**<br>Hai nhân viên xác nhận cùng đơn | `don_hang`, `chi_tiet_don_hang`, `bien_the_san_pham`, `bien_dong_ton_kho`, `lich_su_don_hang` | Khóa dòng `don_hang` (`FOR UPDATE`); FK; `UNIQUE (khoa_idempotency)` trên sổ biến động kho | `@Transactional`, kiểm tra chuyển `CHO_XAC_NHAN` $\to$ `DANG_CHUAN_BI` đúng một lần, khóa các biến thể theo thứ tự ID tăng dần (`ORDER BY id ASC`) | Đúng một lần trừ tồn; một trạng thái và lịch sử hợp lệ; yêu cầu xác nhận còn lại bị từ chối/không xử lý lặp. |
| **DB-T02**<br>Hai đơn tranh cùng biến thể | `bien_the_san_pham`, `chi_tiet_don_hang`, `bien_dong_ton_kho` | `CHECK (so_luong_ton >= 0)`, row lock `SELECT ... FOR UPDATE` trên dòng biến thể | Khóa biến thể, kiểm tra tồn tại thời điểm xác nhận ($S > 10$ và $S \ge Q$); cập nhật tồn và ghi movement nguyên tử | Không âm tồn, không oversell; giao dịch nào đến sau bị rollback/từ chối khi tồn không còn thỏa mãn. |
| **DB-T03**<br>Một dòng trong đơn thiếu tồn | `don_hang`, `chi_tiet_don_hang`, `bien_the_san_pham`, `bien_dong_ton_kho` | FK, CHECK, row lock; transaction rollback | Xác nhận tất cả dòng hàng trước khi commit; không xử lý một phần (All-or-Nothing) | Không có dòng hàng nào bị trừ tồn; đơn giữ nguyên `CHO_XAC_NHAN` nếu có ít nhất 1 dòng không đủ hàng. |
| **DB-T04**<br>Hủy đơn chưa xác nhận | `don_hang`, `lich_su_don_hang` | FK, kiểm tra trạng thái và actor | Chuyển trạng thái sang `DA_HUY` hợp lệ; không phát sinh movement hoàn tồn kho | Tồn kho giữ nguyên 100%; phát sinh bản ghi lịch sử ghi rõ lý do hủy của khách/nhân viên. |
| **DB-T05**<br>Hủy đơn đã trừ tồn lặp | `don_hang`, `bien_dong_ton_kho`, `lich_su_don_hang` | `UNIQUE (khoa_idempotency)` của sự kiện hoàn; khóa dòng đơn `FOR UPDATE` | Kiểm tra đơn đã trừ tồn (`DANG_CHUAN_BI`), chưa bàn giao; ghi hoàn tồn đúng một lần trong transaction | Hai request hủy đồng thời chỉ có đúng một lần cộng lại tồn kho; request thứ hai bị chặn bởi khóa idempotency. |
| **DB-T06**<br>Sửa số lượng đơn đã xác nhận | `don_hang`, `chi_tiet_don_hang`, `bien_the_san_pham`, `bien_dong_ton_kho`, `lich_su_don_hang` | FK đúng biến thể (INT-02), CHECK tồn/tổng dòng, khóa dòng `FOR UPDATE` | Nhân viên xác nhận khách đồng ý; tính delta; tính lại tiền hàng/phí giao; commit đồng bộ | Snapshot, tổng tiền, delta tồn cập nhật chính xác; rollback toàn bộ và giữ nguyên đơn cũ nếu thiếu tồn kho. |
| **DB-T07**<br>Nhận hoàn có hàng không đạt | `phieu_hoan_hang`, `chi_tiet_hang_hoan`, `bien_dong_ton_kho`, `bien_the_san_pham` | `UNIQUE (phieu_hoan_hang.don_hang_id)`; `CHECK (dat_chuan + khong_dat = thuc_nhan)`, idempotency | Đối chiếu đúng dòng đơn gốc; lượng nhận không vượt lượng đã xuất; chỉ cộng tồn phần `so_luong_dat_chuan` sau thực nhận | Tăng tồn đúng phần đạt chuẩn; kiện hàng nhận lại không bị cộng trùng; hàng hỏng ghi rõ lý do loại bỏ. |
| **DB-T08**<br>Hai yêu cầu nhận xét đồng thời | `don_hang`, `chi_tiet_don_hang`, `quyen_truy_cap_don_hang`, `nhan_xet_san_pham` | `UNIQUE (nhan_xet_san_pham.chi_tiet_don_hang_id)`; `UNIQUE (quyen_truy_cap_don_hang_id)` | Kiểm tra grant chưa tiêu thụ/thu hồi, đúng dòng đơn, xác minh người mua độc lập, `delivered_at <= now < delivered_at + 24h`; consume grant cùng transaction | Tối đa một nhận xét được ghi nhận; yêu cầu thứ hai thất bại do vi phạm khóa UNIQUE, không tạo rác CSDL. |
| **DB-T09**<br>Bill/QR hết hạn/thu hồi | `quyen_truy_cap_don_hang`, `don_hang` | `token_hash UNIQUE`; `expires_at`, `revoked_at`, index theo hash | So khớp SHA-256 hash, mục đích `XEM_DON`, kiểm tra hạn dùng, thu hồi; áp dụng rate limit; không lộ thông tin khi sai | Token hết hạn hoặc đã thu hồi trả về lỗi an toàn (404/403); token của đơn A tuyệt đối không xem được dữ liệu đơn B. |
| **DB-T10**<br>Nhân viên thiếu quyền | `tai_khoan_noi_bo`, `vai_tro`, `quyen`, `tai_khoan_vai_tro`, `vai_tro_quyen`, `nhat_ky_hoat_dong` | FK/PK ghép RBAC, `UNIQUE` mã quyền | Spring Security kiểm quyền chức năng + resource; ghi nhật ký từ chối có kiểm soát vào `nhat_ky_hoat_dong` | Yêu cầu bị từ chối (HTTP 403); dữ liệu hệ thống không bị thay đổi; nhật ký audit không làm lộ PII/token. |

---

## 3. NHÓM KỊCH BẢN MỞ RỘNG (DB-T11 ĐẾN DB-T20)

| ID & Tên kịch bản | Bảng tham gia | Ràng buộc / Kiểm tra kỹ thuật đề xuất | Kết quả mong đợi |
|---|---|---|---|
| **DB-T11**<br>Tạo đơn mới `CHO_XAC_NHAN` | `don_hang`, `chi_tiet_don_hang`, `bien_the_san_pham` | Kiểm tra tồn $> 10$ lúc đặt, chèn đơn snapshot, **không có lệnh UPDATE tồn** | Đơn được tạo; `so_luong_ton` không đổi; không phát sinh bản ghi sổ kho (BR-003). |
| **DB-T12**<br>Chống gửi trùng tạo đơn | `don_hang` | `UNIQUE (khoa_idempotency)` kết hợp đối chiếu `hash_yeu_cau` | Gửi lặp cùng khóa và cùng hash trả về đơn cũ; khác hash trả về HTTP 409 Conflict. |
| **DB-T13**<br>Kiểm tra biên tồn 10/11 | `bien_the_san_pham`, `don_hang` | Kiểm tra điều kiện mua tại tầng Application Service | Biến thể tồn = 10 bị chặn mua; biến thể tồn = 11 cho phép đặt hàng bình thường (BR-011). |
| **DB-T14**<br>Xác nhận đơn khi tồn $\le 10$ | `don_hang`, `bien_the_san_pham` | Kiểm tra tồn tại thời điểm xác nhận: bắt buộc phải $> 10$ | Nếu tồn thực tế đã giảm còn $\le 10 \implies$ từ chối xác nhận theo TC-SALE-008, giữ đơn chờ. |
| **DB-T15**<br>Toàn vẹn địa giới hành chính | `don_hang`, `phuong_xa` | Khóa ngoại ghép `FOREIGN KEY (phuong_xa_id, tinh_thanh_id)` (INT-01) | Chặn đứng việc chèn đơn hàng có phường/xã không thuộc tỉnh/thành đã chọn. |
| **DB-T16**<br>Toàn vẹn thành tiền dòng đơn | `chi_tiet_don_hang` | `CHECK (thanh_tien = so_luong * don_gia)` | CSDL từ chối ghi nhận dòng đơn nếu thành tiền không khớp tích số lượng nhân đơn giá. |
| **DB-T17**<br>Toàn vẹn tổng tiền đơn COD | `don_hang` | `CHECK (tong_cod = tien_hang - tien_giam_gia + phi_van_chuyen)` và `CHECK (tien_giam_gia BETWEEN 0 AND tien_hang)` từ V3 | Tổng COD bằng tiền hàng sau giảm cộng phí giao. Chặn tổng sai, giảm âm và giảm vượt tiền hàng. |
| **DB-T18**<br>Giới hạn số ảnh nhận xét | `anh_nhan_xet` | `CHECK (thu_tu BETWEEN 1 AND 3)` và `UNIQUE (nhan_xet_id, thu_tu)` | Ngăn chặn lưu quá 3 ảnh cho một nhận xét và không cho trùng lặp thứ tự ảnh. |
| **DB-T19**<br>Kiểm tra thời hạn nhận xét | `nhan_xet_san_pham`, `don_hang` | Server-side validation: `delivered_at <= now < delivered_at + 24h` | Từ chối tiếp nhận nhận xét gửi sau mốc 24 giờ kể từ thời điểm giao hàng thành công. |
| **DB-T20**<br>Bảo toàn lịch sử khi xóa mềm | `san_pham`, `bien_the_san_pham`, `chi_tiet_don_hang` | Soft delete (`deleted_at IS NOT NULL`) và snapshot độc lập | Xóa mềm sản phẩm ngừng kinh doanh không làm ảnh hưởng việc đọc lịch sử đơn hàng cũ. |

---

## 4. NHÓM KỊCH BẢN NÂNG CAO VÀ HYBRID (DB-T21 ĐẾN DB-T29)

| ID & Tên kịch bản | Bảng tham gia | Ràng buộc / Cơ chế kiểm tra kỹ thuật | Kịch bản vi phạm & Kết quả mong đợi |
|---|---|---|---|
| **DB-T21**<br>Vi phạm đơn chéo hàng hoàn (BLOCK-01) | `phieu_hoan_hang`, `chi_tiet_hang_hoan`, `chi_tiet_don_hang` | **Phương án A:** Composite FK `(chi_tiet_don_hang_id, don_hang_id)`.<br>**Phương án B:** Transaction kiểm tra `ctdh.don_hang_id == phhh.don_hang_id`. | **Kịch bản:** Đơn A có dòng $D_A$, Đơn B có phiếu hoàn $P_B$. Thử thêm dòng hàng hoàn gắn $P_B$ nhưng trỏ tới $D_A$.<br>**Kết quả:** CSDL (Phương án A) hoặc Service (Phương án B) ném ngoại lệ từ chối, rollback ngay lập tức. |
| **DB-T22**<br>Vi phạm dùng grant chéo dòng đơn (BLOCK-02) | `quyen_truy_cap_don_hang`, `nhan_xet_san_pham`, `chi_tiet_don_hang` | **Phương án A:** Composite FK `(quyen_truy_cap_don_hang_id, chi_tiet_don_hang_id)`.<br>**Phương án B:** Transaction kiểm tra `grant.chi_tiet_don_hang_id == request.chi_tiet_don_hang_id`. | **Kịch bản:** Khách có grant hợp lệ $G_1$ cấp cho dòng $D_1$, gửi request nhận xét cho dòng $D_2$.<br>**Kết quả:** Bị từ chối ngay lập tức (HTTP 403 Forbidden), $G_1$ không bị tiêu thụ, không tạo bản ghi nhận xét rác. |
| **DB-T23**<br>Kiểm tra toàn vẹn Composite FK khi có NULL (BLOCK-01) | `chi_tiet_hang_hoan` | Ràng buộc `don_hang_id NOT NULL` tại `chi_tiet_hang_hoan` (khi áp dụng Composite FK). | **Kịch bản:** Thử chèn bản ghi `chi_tiet_hang_hoan` với `don_hang_id = NULL` để lách cơ chế `MATCH SIMPLE` của PostgreSQL.<br>**Kết quả:** Vi phạm ràng buộc `NOT NULL`, CSDL từ chối chèn bản ghi. |
| **DB-T24**<br>Chống chồng lấn biểu phí phân vùng (BLOCK-03) | `bang_phi_van_chuyen` | PostgreSQL Exclusion Constraint (`tstzrange` + `btree_gist`) trên từng phạm vi (`PHUONG_XA`, `TINH`, `VUNG`). | **Kịch bản:** Tạo rule fallback mới cho cùng Phường X có thời gian hiệu lực `[15/01, 15/02]` đè lên rule fallback đang áp dụng `[01/01, 31/01]`.<br>**Kết quả:** Exclusion Constraint từ chối giao dịch, báo lỗi xung đột thời gian hiệu lực. |
| **DB-T25**<br>Toàn vẹn loại biến động, dấu delta và nguồn sổ kho (BLOCK-05) | `bien_dong_ton_kho` | Mệnh đề `CHECK` tương thích toàn diện giữa `loai_bien_dong`, dấu `so_luong_thay_doi` và nguồn tham chiếu. | **Kịch bản:** (1) Thử ghi `XUAT_BAN_DON` với delta dương, (2) Ghi `NHAP_HANG_HOAN_DAT_CHUAN` nhưng gắn `chi_tiet_don_hang_id`, (3) Gắn đồng thời cả 2 nguồn.<br>**Kết quả:** Vi phạm ràng buộc `CHECK`, CSDL từ chối toàn bộ. |
| **DB-T26**<br>Toàn vẹn tham số công thức bước km (DB-D13, D-13/M-04) | `bang_phi_van_chuyen` | Mệnh đề `CHECK (chk_loai_quy_tac_toan_ven)` đối xứng phân nhánh: kiểm tra $d_{\text{base}} \ge 0$, $\Delta d > 0$, $P_{\text{base}} \ge 0$, $P_{\text{step}} \ge 0$, $P_{\text{cap}} \ge P_{\text{base}}$, $P_{\text{cap}} \pmod{1000} = 0$, $hieu\_luc\_den > hieu\_luc\_tu$, `so_ngay_min/max` kiểu `smallint`. | **Kịch bản:** (1) Tạo rule `KM_STEP` nhưng để $\Delta d = 0$ hoặc $P_{\text{cap}} < P_{\text{base}}$, (2) Tạo rule `KM_STEP` với $P_{\text{cap}} = 45500$ (không chia hết 1000), (3) Tạo rule `KM_STEP` nhưng để `cuc_ly_co_so_km = NULL`, (4) Tạo rule `FALLBACK_ZONE` nhưng lại điền tham số km, (5) Tạo rule có `hieu_luc_den <= hieu_luc_tu`.<br>**Kết quả:** Toàn bộ đều vi phạm ràng buộc CHECK, CSDL từ chối chèn bản ghi. |
| **DB-T27**<br>Toàn vẹn snapshot vận chuyển Hybrid trong `don_hang` (DB-D15, BLOCK-V13-01) | `don_hang`, `bang_phi_van_chuyen` | Khóa ngoại ghép `FOREIGN KEY (bang_phi_van_chuyen_id, loai_quy_tac_phi)` kết hợp `CHECK (chk_don_hang_van_chuyen_toan_ven)`. | **Kịch bản:** (1) Đơn hàng có `phuong_thuc_tinh_phi = 'GEOAPIFY_KM'` nhưng lưu `khoang_cach_km = NULL`, (2) Đơn có `phuong_thuc_tinh_phi = 'FALLBACK_ZONE'` nhưng lại lưu `khoang_cach_km = 15.5` hoặc lưu `nguon_khoang_cach = NULL` (vi phạm BLOCK-V13-01), (3) Đơn tính cước km nhưng lại trỏ `bang_phi_van_chuyen_id` sang rule có `loai_quy_tac = 'FALLBACK_ZONE'`.<br>**Kết quả:** CSDL từ chối chèn/cập nhật đơn hàng do vi phạm ràng buộc CHECK hoặc Composite FK. |
| **DB-T28**<br>Chặn tạo đơn COD khi cước không xác định / tổng COD tăng (DB-D14, FR-013, TC-SHIP-07, TC-SHIP-08, BLOCK-V13-02) | `don_hang`, `bang_phi_van_chuyen` | Backend thẩm định Quote Token TTL 15 phút (TC-SHIP-07), tính lại cước độc lập; nếu đổi biểu phí làm tổng COD mới tăng $\implies$ trả lỗi `HTTP 409 Conflict` (TC-SHIP-08); chặn đơn khi cước không xác định; phân biệt với cước = 0 hợp lệ (Freeship). | **Kịch bản:** (1) Submit đơn với Quote Token đã quá 15 phút (TC-SHIP-07), (2) Khách có Quote Token còn hạn nhưng Admin vừa đổi biểu phí làm tổng COD tăng lên (TC-SHIP-08: cước tăng từ 25k lên 35k), (3) Sửa đổi giá cước từ 30.000đ thành 0đ trong payload mà không có rule Freeship, (4) Tổng COD không khớp tiền hàng trừ tiền giảm cộng phí giao.<br>**Kết quả:** Backend từ chối với lỗi HTTP 400/409, CSDL chặn vi phạm CHECK, không tạo đơn rác. |
| **DB-T29**<br>Chống chồng lấn thời gian hiệu lực quy tắc `KM_STEP` (DB-D13, BLOCK-03) | `bang_phi_van_chuyen` | PostgreSQL Exclusion Constraint `excl_phi_km_step` trên `tstzrange` qua extension `btree_gist`: nửa khoảng mở cận trên `[hieu_luc_tu, hieu_luc_den)` kết hợp `WHERE (dang_ap_dung = true)`. | **Kịch bản:** Tạo rule `KM_STEP` mới có thời gian hiệu lực giao thoa với rule `KM_STEP` đang áp dụng mà không đóng hiệu lực rule cũ.<br>**Kết quả:** PostgreSQL ném lỗi vi phạm Exclusion Constraint, giao dịch bị rollback. |

---

## 5. CHI TIẾT CÁC RÀNG BUỘC TOÀN VẸN LIÊN BẢNG VÀ PHÂN TÍCH GIẢI PHÁP

### 5.1. Dòng hàng hoàn phải thuộc đúng đơn của phiếu hoàn (BLOCK-01)
- **Vấn đề toàn vẹn:** Bảng `chi_tiet_hang_hoan` có FK tới `phieu_hoan_hang` và FK tới `chi_tiet_don_hang`. Nếu chỉ dùng FK đơn thông thường, CSDL không thể tự phát hiện trường hợp dòng đơn của Đơn A bị đưa nhầm vào Phiếu hoàn của Đơn B.
- **Phân tích 2 phương án kỹ thuật:**
  - **Phương án A (Composite FK ở CSDL):**
    - Bổ sung cột `chi_tiet_hang_hoan.don_hang_id bigint NOT NULL`.
    - **Lưu ý kỹ thuật quan trọng:** Trong PostgreSQL, composite FK mặc định là `MATCH SIMPLE`. Nếu cột `don_hang_id` là nullable và bị để trống (NULL), toàn bộ việc kiểm tra khóa ngoại ghép sẽ bị bỏ qua! Do đó, `don_hang_id` bắt buộc phải là **`NOT NULL`**.
    - Thiết lập 2 khóa ngoại ghép:
      - `FOREIGN KEY (phieu_hoan_hang_id, don_hang_id) REFERENCES phieu_hoan_hang(id, don_hang_id) ON DELETE CASCADE`
      - `FOREIGN KEY (chi_tiet_don_hang_id, don_hang_id) REFERENCES chi_tiet_don_hang(id, don_hang_id) ON DELETE RESTRICT`
    - *Ưu điểm:* CSDL cưỡng chế toàn vẹn 100%, không phụ thuộc code ứng dụng.
    - *Hạn chế:* Dữ liệu `don_hang_id` bị lặp dư thừa (denormalization nhẹ).
  - **Phương án B (Lược đồ 3NF tinh gọn + Transaction Service Validation):**
    - Không thêm cột `don_hang_id` vào `chi_tiet_hang_hoan`.
    - Khi nhân viên kho lập phiếu hoàn, tầng Service khóa bi quan và truy vấn đối chiếu:
      ```sql
      SELECT ctdh.don_hang_id FROM chi_tiet_don_hang ctdh WHERE ctdh.id = :chi_tiet_don_hang_id;
      ```
      so khớp với `phieu_hoan_hang.don_hang_id`. Nếu không trùng khớp, rollback ngay lập tức.
    - *Ưu điểm:* Schema tinh gọn, chuẩn hóa 3NF không lặp cột.
    - *Hạn chế:* Phụ thuộc hoàn toàn vào code logic tầng ứng dụng, không có rào chắn cứng ở DB.
  - **Kết luận:** Tài liệu ghi nhận cả 2 phương án dưới dạng đề xuất kiến trúc để Chat 00 quyết định trước khi sinh migration DDL.

---

### 5.2. Lần giao tham chiếu trong phiếu hoàn phải thuộc đúng đơn (BLOCK-01 & D-06)
- **Nguyên tắc nghiệp vụ:** Bảng `phieu_hoan_hang` có `don_hang_id UNIQUE` (D-06 đã chốt).
- **Làm rõ tính linh hoạt:** Cột `lan_giao_hang_id` trong `phieu_hoan_hang` là **`bigint NULL UNIQUE`**. Phiếu hoàn không ép buộc mọi trường hợp đều phải gắn với một lần giao thất bại (cho phép hoàn hàng trực tiếp tại kho hoặc xử lý đổi trả tại chỗ).
- **Ràng buộc an toàn:** Khi `lan_giao_hang_id IS NOT NULL`, hệ thống bảo đảm lần giao đó bắt buộc phải thuộc cùng `don_hang_id` thông qua:
  - FK ghép `FOREIGN KEY (lan_giao_hang_id, don_hang_id) REFERENCES lan_giao_hang(id, don_hang_id)` (yêu cầu `lan_giao_hang` có `UNIQUE (id, don_hang_id)`), hoặc:
  - Kiểm tra tính trùng khớp trong transaction ở tầng Service có khóa bi quan.

---

### 5.3. Grant nhận xét phải thuộc đúng đơn, đúng dòng hàng và đúng mục đích (BLOCK-02)
- **Ràng buộc bảo vệ:** Bảng `quyen_truy_cap_don_hang` có cột `don_hang_id` và `chi_tiet_don_hang_id`.
- **Ràng buộc phạm vi:**
  - `CHECK ((muc_dich = 'GUI_NHAN_XET' AND chi_tiet_don_hang_id IS NOT NULL) OR (muc_dich = 'XEM_DON'))`.
  - Khóa ngoại ghép: `FOREIGN KEY (chi_tiet_don_hang_id, don_hang_id) REFERENCES chi_tiet_don_hang(id, don_hang_id)` ngăn chặn grant nhận xét bị gán nhầm dòng hàng của đơn khác.
- **Cưỡng chế dùng đúng grant cho đúng dòng đơn:**
  - Áp dụng Composite FK `FOREIGN KEY (quyen_truy_cap_don_hang_id, chi_tiet_don_hang_id) REFERENCES quyen_truy_cap_don_hang(id, chi_tiet_don_hang_id)` tại bảng `nhan_xet_san_pham`.
  - Hoặc Transaction Service xác minh `grant.chi_tiet_don_hang_id == request.chi_tiet_don_hang_id`, kiểm tra grant chưa tiêu thụ/thu hồi, đơn đã giao thành công và trong vòng 24 giờ.

---

### 5.4. Chống chồng lấn biểu phí vận chuyển (BLOCK-03)
- Không dùng Partial Unique Index vì không thể kiểm tra toán tử giao nhau (overlap) của các khoảng thời gian.
- **Phương án CSDL đề xuất:** PostgreSQL Exclusion Constraint trên kiểu `tstzrange` với extension `btree_gist`:
  - Cho biểu phí phân vùng:
    ```sql
    ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_phuong_xa
    EXCLUDE USING gist (phuong_xa_id WITH =, tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
    WHERE (loai_quy_tac = 'FALLBACK_ZONE' AND pham_vi = 'PHUONG_XA' AND dang_ap_dung = true);
    ```
  - Cho biểu phí bước km:
    ```sql
    ALTER TABLE bang_phi_van_chuyen ADD CONSTRAINT excl_phi_km_step
    EXCLUDE USING gist (tstzrange(hieu_luc_tu, COALESCE(hieu_luc_den, 'infinity'::timestamptz), '[)') WITH &&)
    WHERE (loai_quy_tac = 'KM_STEP' AND dang_ap_dung = true);
    ```
- **Chính sách kiểm soát chồng lấn khi chuyển phiên bản cấu hình:**
  * Sử dụng nửa khoảng mở ở cận trên `[hieu_luc_tu, hieu_luc_den)` (toán tử `'[)'`) kết hợp mệnh đề `WHERE (dang_ap_dung = true)`.
  * Khi cập nhật: bản ghi cũ đóng hiệu lực (`hieu_luc_den = CURRENT_TIMESTAMP, dang_ap_dung = false`), bản ghi mới kích hoạt (`hieu_luc_tu = CURRENT_TIMESTAMP, dang_ap_dung = true`).
  * Vì cận trên của khoảng cũ là mở `)` (không chứa điểm `CURRENT_TIMESTAMP`), và bản ghi cũ có `dang_ap_dung = false`, nên hai khoảng thời gian này tuyệt đối không giao nhau (`&&`), ngăn ngừa hoàn toàn lỗi vi phạm Exclusion Constraint trong quá trình chuyển đổi nguyên tử.

---

### 5.5. Biến động tồn kho tham chiếu đúng biến thể và nguồn (BLOCK-05)
- Bảng `bien_dong_ton_kho`:
  - `FOREIGN KEY (chi_tiet_don_hang_id, bien_the_san_pham_id) REFERENCES chi_tiet_don_hang(id, bien_the_san_pham_id)` (INT-02).
  - `FOREIGN KEY (chi_tiet_hang_hoan_id, bien_the_san_pham_id) REFERENCES chi_tiet_hang_hoan(id, bien_the_san_pham_id)` (INT-03).
  - Ràng buộc toàn vẹn số học: `CHECK (ton_sau = ton_truoc + so_luong_thay_doi)`.
  - Ràng buộc bao phủ tương thích giữa loại biến động, dấu của delta và nguồn tham chiếu theo đúng đặc tả tại Từ điển dữ liệu.

---

### 5.6. Toàn vẹn cước vận chuyển Hybrid và khóa ngoại ghép (DB-D13, DB-D14, DB-D15, BLOCK-V13-01)
- **Vấn đề toàn vẹn:**
  1. Quy tắc tính cước trong `bang_phi_van_chuyen` có hai nhánh hoàn toàn tách biệt: `KM_STEP` và `FALLBACK_ZONE`. Ràng buộc CHECK bắt buộc phải kiểm tra đối xứng cả hai nhánh để tránh lỗi NULL semantics của PostgreSQL.
  2. Bảng `don_hang` bắt buộc tham chiếu chính xác đến loại quy tắc tương ứng: đơn `GEOAPIFY_KM` không được trỏ sang `FALLBACK_ZONE`.
  3. **Đồng bộ nguồn cự ly fallback (BLOCK-V13-01):** Khi `phuong_thuc_tinh_phi = 'FALLBACK_ZONE'`, `khoang_cach_km` bắt buộc là `NULL` và `nguon_khoang_cach` bắt buộc mang giá trị chuỗi `'FALLBACK'`. Tuyệt đối không để `nguon_khoang_cach` là NULL khi fallback.
- **Ràng buộc CSDL chi tiết:**
  - **Khóa duy nhất hỗ trợ FK ghép tại `bang_phi_van_chuyen`:**
    ```sql
    CONSTRAINT uq_bang_phi_id_loai UNIQUE (id, loai_quy_tac)
    ```
  - **Khóa ngoại ghép tại `don_hang`:**
    ```sql
    CONSTRAINT fk_don_hang_bang_phi_loai
    FOREIGN KEY (bang_phi_van_chuyen_id, loai_quy_tac_phi)
    REFERENCES bang_phi_van_chuyen(id, loai_quy_tac)
    ON DELETE RESTRICT
    ```
  - **Ràng buộc CHECK đồng bộ phương thức tính cước tại `don_hang` (BLOCK-V13-01):**
    ```sql
    CONSTRAINT chk_don_hang_van_chuyen_toan_ven CHECK (
        (phuong_thuc_tinh_phi = 'GEOAPIFY_KM'
            AND loai_quy_tac_phi = 'KM_STEP'
            AND khoang_cach_km IS NOT NULL
            AND khoang_cach_km >= 0
            AND nguon_khoang_cach IN ('GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID'))
        OR
        (phuong_thuc_tinh_phi = 'FALLBACK_ZONE'
            AND loai_quy_tac_phi = 'FALLBACK_ZONE'
            AND khoang_cach_km IS NULL
            AND nguon_khoang_cach = 'FALLBACK')
    )
    ```

---

## 6. KỊCH BẢN KIỂM THỬ BIÊN CHI TIẾT (BOUNDARY EDGE CASES)

### 6.1. Kiểm thử biên cự ly 3 chữ số thập phân (`numeric(8,3)`) và chính sách chuẩn hóa
- **Mục đích:** Đảm bảo độ chính xác đến từng mét (1m = 0.001 km) theo SRS V2.1 REV2 và DB-D13, không xảy ra sai số làm tròn số học (floating-point error).
- **Ca kiểm thử 1 (Cự ly bằng 0):** Khoảng cách giữa kho hàng và điểm giao nhận là $0.000$ km. Hệ thống lưu `khoang_cach_km = 0.000`, phí vận chuyển tính bằng $P_{\text{base}}$.
- **Ca kiểm thử 2 (Cự ly bước nhảy nhỏ nhất):** Điểm giao nhận cách $0.001$ km (1 mét). CSDL lưu chính xác `0.001`, không bị cắt thành `0.00` hay `0`.
- **Ca kiểm thử 3 (Cự ly lớn):** Khoảng cách $1850.750$ km. CSDL lưu chính xác `1850.750`, phí tính ra vượt trần và bị chặn ở $P_{\text{cap}}$.
- **Chính sách chuẩn hóa cự ly đầu vào:** Cự ly từ Geoapify Routing API được giữ nguyên 3 chữ số thập phân (`numeric(8,3)`). Tuyệt đối **không được làm tròn thô cự ly trước khi đưa vào công thức phân bậc bước km**, vì nếu làm tròn thô (ví dụ $5.001\text{ km}$ bị làm tròn thành $5.000\text{ km}$) sẽ khiến cự ly vượt ranh giới bước bị tính thiếu cước (bước nhảy giảm từ 1 xuống 0, làm thất thoát doanh thu cước vận chuyển). Công thức chỉ áp dụng phép trần $\lceil \dots \rceil$ trên số bước nhảy:
  $$\text{Steps} = \left\lceil \frac{\max(0, \text{Distance} - d_{\text{base}})}{\Delta d} \right\rceil$$

### 6.2. Kiểm thử biên bước nhảy $\Delta d$ theo Quyết định D-13/M-04
Giả sử cấu hình cước đang áp dụng: $d_{\text{base}} = 5.000\text{ km}$, $\Delta d = 2.000\text{ km}$, $P_{\text{base}} = 15.000\text{ VND}$, $P_{\text{step}} = 5.000\text{ VND}$, $P_{\text{cap}} = 80.000\text{ VND}$.
- **Biên 1 ($d = 5.000$ km):** $\text{Distance} - d_{\text{base}} = 0 \implies \text{Steps} = 0 \implies \text{Fee} = 15.000$ VND.
- **Biên 2 ($d = 5.001$ km):** Vượt mốc cơ sở đúng 1 mét $\implies \frac{0.001}{2.0} = 0.0005 \implies \lceil 0.0005 \rceil = 1 \implies \text{Fee} = 15.000 + 1 \times 5.000 = 20.000$ VND.
- **Biên 3 ($d = 7.000$ km):** Đúng trọn vẹn 1 bước nhảy $\implies \frac{2.000}{2.0} = 1 \implies \lceil 1 \rceil = 1 \implies \text{Fee} = 20.000$ VND.
- **Biên 4 ($d = 7.001$ km):** Bước sang bước nhảy thứ 2 $\implies \frac{2.001}{2.0} = 1.0005 \implies \lceil 1.0005 \rceil = 2 \implies \text{Fee} = 15.000 + 2 \times 5.000 = 25.000$ VND.

### 6.3. Kiểm thử biên mức cước trần $P_{\text{cap}}$
- Với cấu hình trên, khoảng cách $40.000$ km: $\text{Steps} = \lceil 35.0 / 2.0 \rceil = 18 \implies \text{FeeRaw} = 15.000 + 18 \times 5.000 = 105.000$ VND.
- Vì $105.000 > P_{\text{cap}} (80.000) \implies \text{FeeFinal} = \min(105.000, 80.000) = 80.000$ VND.
- Ràng buộc CSDL: Bảng phí vận chuyển có `CHECK (phi_tran >= phi_co_so AND phi_tran % 1000 = 0)` bảo đảm $P_{\text{cap}}$ luôn là chặn trên hợp lệ và là bội số của 1.000 VND.

### 6.4. Kiểm thử chặn trỏ chéo loại quy tắc bằng Composite FK
- **Kịch bản:** Kẻ tấn công hoặc lỗi lập trình cố tình lưu bản ghi `don_hang` có `phuong_thuc_tinh_phi = 'GEOAPIFY_KM'`, `loai_quy_tac_phi = 'KM_STEP'`, nhưng giá trị `bang_phi_van_chuyen_id` lại trỏ tới ID của một bản ghi có `loai_quy_tac = 'FALLBACK_ZONE'`.
- **Cơ chế chặn:**
  - Khóa ngoại ghép `FOREIGN KEY (bang_phi_van_chuyen_id, loai_quy_tac_phi) REFERENCES bang_phi_van_chuyen(id, loai_quy_tac)` sẽ tìm kiếm cặp `(id, 'KM_STEP')` trong bảng `bang_phi_van_chuyen`.
  - Vì bản ghi mang ID đó có `loai_quy_tac = 'FALLBACK_ZONE'`, cặp này không tồn tại trong CSDL.
  - PostgreSQL ném lỗi `foreign key violation` ngay lập tức, ngăn chặn dữ liệu không nhất quán.

### 6.5. Kiểm thử thay đổi cấu hình cước khi Quote Token đang mở (TC-SHIP-08, BLOCK-V13-02)
- **Kịch bản:**
  1. Lúc $T_0$, khách hàng A nhận được Quote Token cho cự ly 10 km với cước 25.000 VND từ Rule ID = 1 (`KM_STEP`, đang áp dụng), tổng COD báo là 375.000 VND.
  2. Lúc $T_1 = T_0 + 2\text{ phút}$, Admin đổi biểu phí mới: Rule ID = 1 bị đóng (`dang_ap_dung = false`, `hieu_luc_den = NOW()`), Rule ID = 2 được tạo (`KM_STEP`, cước mới tăng lên 35.000 VND, `dang_ap_dung = true`).
  3. Lúc $T_2 = T_0 + 5\text{ phút}$ (vẫn trong hạn 15 phút), khách hàng A bấm Đặt hàng kèm Quote Token sinh lúc $T_0$.
- **Xử lý kỹ thuật tại Backend:**
  - Backend kiểm tra Quote Token còn hạn ($T_2 - T_0 = 5\text{ phút} < 15\text{ phút}$), chữ ký HMAC hợp lệ.
  - Backend tính toán lại cước vận chuyển theo biểu phí hiện hành (Rule ID = 2): Cước mới là 35.000 VND, tổng COD mới là 385.000 VND.
  - Backend so sánh: Tổng COD mới (385.000 VND) **TĂNG LÊN** so với tổng COD đã cam kết trong token (375.000 VND).
  - **Kết quả:** Backend ném ngoại lệ `HTTP 409 Conflict`, từ chối tạo đơn tự động, thông báo biểu phí đã thay đổi và yêu cầu khách hàng xác nhận lại tổng tiền mới.
  - **Quy tắc:** Tuyệt đối không dùng việc khóa ngoại cũ (Rule ID = 1) vẫn tồn tại để tự động tạo đơn theo mức giá cũ mà bỏ qua bước tính toán lại giá. Bản ghi cũ được giữ lại chỉ nhằm bảo toàn tham chiếu lịch sử cho các đơn hàng đã tạo trước thời điểm $T_1$.

### 6.6. Kiểm thử sửa đơn trước bàn giao có thay đổi địa chỉ giao hàng (BLOCK-V13-04)
- **Kịch bản:**
  1. Đơn hàng #DH1001 ở trạng thái `DANG_CHUAN_BI`. Địa chỉ ban đầu tại Quận A (Hải Phòng) với cước 15.000 VND, phương thức `GEOAPIFY_KM`.
  2. Khách hàng gọi điện cho cửa hàng đề nghị đổi địa chỉ nhận hàng sang Quận B (cách xa hơn) hoặc tỉnh khác.
  3. Nhân viên bán hàng (`AUTH-010`) thao tác sửa địa chỉ trên màn hình quản trị sau khi xác nhận khách đồng ý.
- **Xử lý kỹ thuật tại Backend:**
  - Backend gọi Geoapify Routing API với địa chỉ mới để tính lại cự ly và cước phí theo biểu phí `bang_phi_van_chuyen` đang áp dụng (hoặc fallback nếu không định vị được).
  - Backend tính lại cước (ví dụ tăng lên 25.000 VND), tính lại tổng COD và cập nhật ETA mới (`so_ngay_giao_min/max`).
  - Cập nhật snapshot mới vào `don_hang` trong cùng một transaction an toàn.
  - Ghi nhận chi tiết vào `lich_su_don_hang`: ghi nhận vào cột `ly_do` (lý do khách hàng yêu cầu đổi địa chỉ) và cột `metadata` (lưu trữ payload JSON đã lọc thông tin nhạy cảm: cước cũ, cước mới, cự ly mới, cờ `customer_confirmed: true`); tuyệt đối không sử dụng cột vật lý `ghi_chu` (không tồn tại trong schema CSDL).
  - Ghi sổ kiểm toán vào `nhat_ky_hoat_dong`.
  - **Kiểm tra phân quyền và chặn sửa sau bàn giao (FR-047, TC-AUTH-012):** Nếu đơn hàng đã chuyển sang `DANG_GIAO`, `GIAO_THANH_CONG`, `GIAO_THAT_BAI`, `CHO_HOAN_HANG`, `DA_HOAN_HANG` hoặc `DA_HUY` $\implies$ Backend từ chối triệt để thao tác sửa địa chỉ (HTTP 400/403). Tuyệt đối chỉ cho phép sửa khi đơn ở `CHO_XAC_NHAN` hoặc `DANG_CHUAN_BI`; tuân thủ đúng 8 trạng thái chuẩn của SRS V2.1, không tồn tại trạng thái `HOAN_THANH`.
- **Kết quả mong đợi:** Snapshot đơn hàng được cập nhật chính xác theo địa chỉ mới; dữ liệu lịch sử được bảo toàn đầy đủ phục vụ đối soát, không làm mất tính toàn vẹn CSDL.

### 6.7. Kiểm thử phân biệt cước = 0 hợp lệ (Freeship) với lỗi cước không xác định
- **Kịch bản A (Cấu hình miễn phí vận chuyển hợp lệ):**
  - Admin cấu hình quy tắc `KM_STEP` với chính sách ưu đãi Freeship: `phi_co_so = 0`, `phi_buoc_nhay = 0`, `phi_tran = 0`. Ràng buộc CHECK `phi_co_so >= 0` và `phi_buoc_nhay >= 0` cho phép chèn bản ghi này hợp lệ.
  - Khi khách đặt hàng: cước tính ra = 0 VND, `tong_cod = tien_hang - tien_giam_gia`. Đơn hàng được tạo thành công hợp lệ với `phi_van_chuyen = 0`.
- **Kịch bản B (Lỗi không xác định được quy tắc cước):**
  - Địa chỉ nhận hàng ở khu vực không thuộc bất kỳ phân vùng fallback nào và API Geoapify bị lỗi kết nối, hệ thống không tìm thấy bất kỳ rule nào thỏa mãn trong `bang_phi_van_chuyen`.
  - Backend từ chối tạo đơn, trả về lỗi HTTP 422/400 thông báo không xác định được cước vận chuyển cho địa bàn này, yêu cầu khách liên hệ CSKH. Tuyệt đối không gán cước = 0 tùy tiện khi chưa có quy tắc phí hợp lệ.

## 7. Cách chạy kiểm thử DB-02 trên PostgreSQL

Dùng PostgreSQL 16 và một database trống hoặc dành riêng cho kiểm thử. Lệnh dưới chạy cả bộ kiểm thử backend, để Flyway quản lý schema và Hibernate kiểm tra ánh xạ.

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://127.0.0.1:55439/nutridalat_db02_kiem_thu'
$env:SPRING_DATASOURCE_DRIVER_CLASS_NAME = 'org.postgresql.Driver'
$env:SPRING_DATASOURCE_USERNAME = 'nutridalat_test'
$env:SPRING_DATASOURCE_PASSWORD = '<mật khẩu database kiểm thử>'
$env:SPRING_JPA_HIBERNATE_DDL_AUTO = 'validate'
$env:SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT = 'org.hibernate.dialect.PostgreSQLDialect'
$env:SPRING_FLYWAY_ENABLED = 'true'
$env:NUTRIDALAT_TEST_POSTGRES = 'true'
mvn -q -f backend/pom.xml test
```

- `FlywayPostgreSqlIntegrationTest` kiểm tra V1–V3 và các ràng buộc DB-T15–18, DB-T21–27 và DB-T29. DB-T22 tại đây chỉ xác nhận khóa ngoại từ chối grant chéo ở tầng SQL.
- DB-T01, DB-T02 và DB-T05 mở hai giao dịch Spring trên hai kết nối PostgreSQL riêng rồi gọi nghiệp vụ xác nhận hoặc hủy đơn cùng lúc. Các ca kiểm tra số dư kho, số bản ghi sổ kho và lịch sử đơn. DB-T03 kiểm tra đơn nhiều dòng giữ nguyên trạng thái và số dư của mọi biến thể khi có dòng thiếu tồn. Dữ liệu mẫu của các ca này được commit để giao dịch khác đọc được, rồi được dọn theo mã kiểm thử ở cuối mỗi ca. Các ca SQL còn lại rollback dữ liệu mẫu.
- `DonHangIntegrationTest` kiểm tra hủy đơn chưa xác nhận, Bill hết hạn hoặc thu hồi, gửi lại yêu cầu đặt đơn, ngưỡng tồn lúc đặt và xác nhận, tổng COD khi phí hoặc mức ưu đãi đổi, cước 0 hợp lệ và lỗi khi thiếu biểu phí. Các ca này không thay thế kiểm thử tranh chấp tồn kho bằng nhiều giao dịch thật.
- Báo cáo Maven nằm trong `backend/target/surefire-reports`. Các ca PostgreSQL trực tiếp được bỏ qua khi chạy profile H2 mặc định.
