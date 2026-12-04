# NUTRIDALAT — NGHIỆM THU MỐC 2: QUẢN TRỊ VẬN CHUYỂN & ĐỐI CHIẾU GHN (ISSUE #43)

**Phân hệ:** Vận chuyển đa hãng & Điều phối giao vận (`#39` / `#43`)  
**Người phụ trách:** Nguyễn Mạnh Tùng (`@TungJob-ship-it`)  
**Nhánh làm việc:** `tinh-nang/tung-van-chuyen-da-hang`  
**Tài liệu liên quan:** [van-chuyen-da-hang-moc-1.md](van-chuyen-da-hang-moc-1.md), [api-nutridalat.md](05-api/api-nutridalat.md)

---

## 1. ĐỐI CHIẾU CHÍNH XÁC BIẾN MÔI TRƯỜNG CẤU HÌNH GHN

Toàn bộ cấu hình kết nối GHN được đọc từ `ENV` qua `backend/src/main/resources/application.yml` vào `VanChuyenDaHangProperties` (`prefix = "nutridalat.van-chuyen"`), sử dụng trong `GhnCongVanChuyen` và `VanChuyenWebhookController`. Không hardcode khóa thật trong mã nguồn hay mẫu `.env.example`.

| Biến môi trường (`ENV`) | Đường dẫn `application.yml` | Thuộc tính Java (`VanChuyenDaHangProperties`) | Mặc định | Mục đích sử dụng trong code |
|---|---|---|---|---|
| `NUTRIDALAT_VAN_CHUYEN_TIMEOUT_MS` | `nutridalat.van-chuyen.timeout-ms` | `timeoutMs` | `5000` | Timeout (ms) cho `HttpClient` khi gọi API GHN/GHTK |
| `NUTRIDALAT_KHO_TEN` | `nutridalat.van-chuyen.kho.ten` | `kho.ten` | `NutriDaLat` | `from_name` khi tạo vận đơn GHN |
| `NUTRIDALAT_KHO_SDT` | `nutridalat.van-chuyen.kho.sdt` | `kho.sdt` | `""` | `from_phone` khi tạo vận đơn GHN |
| `NUTRIDALAT_KHO_DIA_CHI` | `nutridalat.van-chuyen.kho.dia-chi` | `kho.diaChi` | `Số 1 Lê Đại Hành` | `from_address` / `from_address_v2` khi tạo & báo giá GHN |
| `NUTRIDALAT_KHO_TINH_TEN` | `nutridalat.van-chuyen.kho.tinh-thanh-ten` | `kho.tinhThanhTen` | `Lâm Đồng` | `from_province_name` dự phòng khi tạo vận đơn GHN |
| `NUTRIDALAT_KHO_HUYEN_TEN` | `nutridalat.van-chuyen.kho.quan-huyen-ten` | `kho.quanHuyenTen` | `Đà Lạt` | `from_district_name` khi tạo vận đơn GHN |
| `NUTRIDALAT_KHO_PHUONG_TEN` | `nutridalat.van-chuyen.kho.phuong-xa-ten` | `kho.phuongXaTen` | `Phường 1` | `from_ward_name` và ghép `from_address_v2` |
| `NUTRIDALAT_GHN_ENABLED` | `nutridalat.van-chuyen.ghn.enabled` | `ghn.enabled` | `false` | Bật/tắt adapter GHN ở tầng môi trường máy chủ |
| `NUTRIDALAT_GHN_SANDBOX` | `nutridalat.van-chuyen.ghn.sandbox` | `ghn.sandbox` | `true` | Tham chiếu cấu hình chế độ Sandbox; URL thực tế chọn theo `cauHinh.getCheDoSandbox()` khi `api-base-url` rỗng |
| `NUTRIDALAT_GHN_TOKEN` | `nutridalat.van-chuyen.ghn.token` | `ghn.token` | `""` | Header `Token` gửi tới các API GHN |
| `NUTRIDALAT_GHN_SHOP_ID` | `nutridalat.van-chuyen.ghn.shop-id` | `ghn.shopId` | `""` | Header `ShopId` gửi tới các API GHN |
| `NUTRIDALAT_GHN_FROM_PROVINCE_NAME` | `nutridalat.van-chuyen.ghn.from-province-name` | `ghn.fromProvinceName` | `Lâm Đồng` | `from_province_name` cho payload địa chỉ 2 cấp GHN |
| `NUTRIDALAT_GHN_FROM_WARD_ID_V2` | `nutridalat.van-chuyen.ghn.from-ward-id-v2` | `ghn.fromWardIdV2` | `""` | `from_ward_id_v2` kích hoạt `is_new_from_address = true` |
| `NUTRIDALAT_GHN_FROM_DISTRICT_ID` | `nutridalat.van-chuyen.ghn.from-district-id` | `ghn.fromDistrictId` | `""` | `from_district_id` tương thích chế độ địa giới 3 cấp |
| `NUTRIDALAT_GHN_FROM_WARD_CODE` | `nutridalat.van-chuyen.ghn.from-ward-code` | `ghn.fromWardCode` | `""` | `from_ward_code` tương thích chế độ địa giới 3 cấp |
| `NUTRIDALAT_GHN_WEBHOOK_SECRET` | `nutridalat.van-chuyen.ghn.webhook-secret` | `ghn.webhookSecret` | `""` | Bắt buộc để xác thực `POST /api/v1/cong-khai/van-chuyen/webhook/GHN` qua header `X-Webhook-Secret` / `X-Webhook-Token` / `Token` / `Authorization: Bearer` hoặc chữ ký HMAC-SHA256 (`X-Webhook-Signature` / `X-Hub-Signature-256`) |
| `NUTRIDALAT_GHN_API_BASE_URL` | `nutridalat.van-chuyen.ghn.api-base-url` | `ghn.apiBaseUrl` | `""` | Ghi đè base URL GHN (để trống sẽ tự dùng `https://dev-online-gateway.ghn.vn` khi sandbox và `https://online-gateway.ghn.vn` khi production) |

> Ngoài GHN, hệ thống còn khai báo các biến tương ứng cho GHTK (`NUTRIDALAT_GHTK_ENABLED`, `NUTRIDALAT_GHTK_SANDBOX`, `NUTRIDALAT_GHTK_TOKEN`, `NUTRIDALAT_GHTK_PARTNER_CODE`, `NUTRIDALAT_GHTK_PICK_ADDRESS_ID`, `NUTRIDALAT_GHTK_WEBHOOK_SECRET`, `NUTRIDALAT_GHTK_API_BASE_URL`) và `NUTRIDALAT_NOI_BO_WEBHOOK_SECRET` trong `application.yml` và `backend/.env.example`.

---

## 2. PHÂN ĐỊNH CA KIỂM THỬ GIẢ LẬP VS ĐIỀU KIỆN GHN SANDBOX THẬT

### 2.1. Các ca kiểm thử tự động trong `VanChuyenDaHangIntegrationTest`
| Ca kiểm thử | Nguồn dữ liệu GHN | Phạm vi xác minh |
|---|---|---|
| `baoGiaDaHangTraVeLuaChonGhnVaLyDoKhongKhaDung` | **GHN giả lập** (`HttpServer` nội bộ qua `nutridalat.van-chuyen.ghn.api-base-url`) | Gọi `/shiip/public-api/v2/shipping-order/fee` & `/leadtime` giả lập; xác nhận `danhSachLuaChon` có cả `NOI_BO` và `GHN`, đồng thời `GHTK` trả lý do `CHUA_CAU_HINH_KHOA`. |
| `quanTriBatTatHangVaTaoVanDonGhnVaWebhookIdempotent` | **GHN giả lập** (`HttpServer` nội bộ) | Bật cấu hình `GHN`, đổi hãng trên đơn sang `GHN` (tính lại phí `32.000₫`), bàn giao gọi `/create` giả lập nhận `GHN-MOCK-999`, đồng bộ `/detail` giả lập, nhận webhook `delivered` (có `X-Webhook-Secret`), chống lặp và chặn lùi trạng thái khi đồng bộ lại `delivering`. |
| `webhookTuChoiKhiThieuHoacSaiXacThucVaSaiPhamViHang` | **Nội bộ Spring Boot + H2** (không gọi mạng ngoài) | Kiểm tra `401` khi thiếu/sai token hoặc HMAC, `403` khi chưa cấu hình secret cho hãng (`NOI_BO`), từ chối khi webhook `GHTK` gửi mã vận đơn thuộc `GHN`, chấp nhận chữ ký HMAC hợp lệ. |
| `webhookGuiLapVaGuiDongThoiKhongGhiTrung` | **Nội bộ Spring Boot + H2** (2 luồng đồng thời) | Đảm bảo gửi đồng thời và gửi lặp cùng `maSuKien` chỉ ghi đúng 1 bản ghi trong `nhat_ky_webhook_van_chuyen` nhờ khóa bi quan + unique index `uq_nkwh_su_kien`. |
| `webhookKhongLamLuiTrangThaiVanDon` | **Nội bộ Spring Boot + H2** | Chặn sự kiện trễ (`ready_to_pick` sau `picked`, `delivering`/`cancel` sau `delivered`). |
| `donCuNoiBoVietQrKhongCoMaVanDonVanDocBinhThuong` | **Nội bộ Spring Boot + H2** | Tương thích ngược đơn `NOI_BO` / `VIETQR` có `maVanDonDoiTac = null`. |

### 2.2. Điều kiện để gọi trực tiếp GHN Sandbox thật (`dev-online-gateway.ghn.vn`)
Khi chuyển từ kiểm thử giả lập sang gọi API GHN Sandbox thật từ backend local:
1. Đăng ký tài khoản cửa hàng Sandbox miễn phí tại `https://5sao.ghn.dev` để lấy **`Token`** và **`ShopId`** thật.
2. Cấu hình biến môi trường cục bộ (trong `.env` không commit lên Git):
   - `NUTRIDALAT_GHN_ENABLED=true`
   - `NUTRIDALAT_GHN_SANDBOX=true`
   - `NUTRIDALAT_GHN_TOKEN=<token_sandbox_cua_ban>`
   - `NUTRIDALAT_GHN_SHOP_ID=<shop_id_sandbox_cua_ban>`
   - `NUTRIDALAT_GHN_API_BASE_URL=` *(để trống để tự trỏ `https://dev-online-gateway.ghn.vn`)*
   - `NUTRIDALAT_GHN_FROM_WARD_ID_V2=<ma_phuong_xa_v2_cua_kho>` *(hoặc dùng bộ 3 cấp `NUTRIDALAT_GHN_FROM_DISTRICT_ID` và `NUTRIDALAT_GHN_FROM_WARD_CODE`)*
   - `NUTRIDALAT_GHN_WEBHOOK_SECRET=<chuoi_bi_mat_webhook>` *(nếu test nhận webhook GHN gửi về)*
   - Bổ sung `NUTRIDALAT_KHO_SDT` hợp lệ (10 chữ số Việt Nam) vì API `/create` của GHN kiểm tra `from_phone`.
3. Trong giao diện Quản trị (hoặc bảng `cau_hinh_hang_van_chuyen`), bật `GHN` (`dangBat = true`) và giữ `cheDoSandbox = true`.
4. Nếu địa bàn nhận hàng chưa có dòng trong `anh_xa_dia_gioi_van_chuyen`, `GhnCongVanChuyen.timHoacDongBoAnhXa` sẽ tự gọi `/v3/master-data/province/all` và `/v3/master-data/ward` để đối chiếu theo tên và lưu cache vào DB.

---

## 3. HƯỚNG DẪN THAO TÁC TRÊN MÀN HÌNH QUẢN TRỊ (`http://localhost:1573`)

> **Lưu ý cấu hình cổng:** `frontend/vite.config.js` chạy Vite ở `http://localhost:1573` và proxy `/api` tới backend (`NUTRI_API_TARGET` hoặc mặc định `http://localhost:8085`; nếu backend chạy ở cổng `8080`, chạy frontend với `NUTRI_API_TARGET=http://localhost:8080` hoặc cấu hình `SERVER_PORT=8085`).

### 3.1. Quản trị hãng vận chuyển & Báo giá thử (`?tab=phi-van-chuyen`)
1. Đăng nhập tại `http://localhost:1573/login` bằng tài khoản Admin (ví dụ profile `local`), sau đó vào `http://localhost:1573/admin`.
2. Trên thanh điều hướng bên trái, chọn mục **Giao hàng** (`?tab=phi-van-chuyen`).
3. Tại khối **Cấu hình hãng vận chuyển đa kênh** (`QuanLyHangVanChuyenPanel.vue`):
   - Xem danh sách các hãng (`NOI_BO`, `GHN`, `GHTK`), trạng thái bật/tắt, chế độ `Sandbox`/`Production`, hỗ trợ COD.
   - Đánh dấu/bỏ đánh dấu checkbox **Đang bật / Đang tắt** cho từng hãng.
   - Chọn **Dịch vụ mặc định** (ví dụ `2 - Hàng nhẹ (Chuẩn GHN)`, `5 - Hàng nặng (GHN)`, `ROAD`/`FLY` cho GHTK, `TIEU_CHUAN` cho Nội bộ), chỉnh thứ tự ưu tiên hoặc ghi chú.
   - Bấm **Lưu cấu hình hãng** (gọi `PUT /api/v1/quan-tri/van-chuyen/hang/{maHang}`).
4. Tại khối **Thử báo giá đa hãng theo tuyến**:
   - Chọn **Tỉnh / thành phố**, **Phường / xã**, nhập **Địa chỉ chi tiết**, chọn **COD** hoặc **ONLINE / VietQR** rồi bấm **Báo giá thử**.
   - Đối chiếu kết quả cột **Phương án khả dụng** (phí, ETA, phương thức tính phí) và cột **Hãng không khả dụng** (mã lý do `CHUA_CAU_HINH_KHOA` nếu thiếu ENV GHN, hoặc `DA_TAT_TRONG_QUAN_TRI` nếu hãng đang tắt).
5. Phía dưới vẫn giữ nguyên phần **Biểu phí đang áp dụng** và **Điều chỉnh phí theo địa bàn** (`BieuPhiVanChuyenTab.vue`) cho kênh nội bộ.

### 3.2. Chọn / đổi hãng xử lý theo từng đơn & Tạo/tra vận đơn (`?tab=don-hang`)
1. Mở mục **Đơn hàng** trên sidebar. Mỗi dòng đơn hàng hiển thị thêm mã hãng và mã vận đơn đối tác (nếu đã tạo).
2. Bấm mã đơn hoặc nút **Chi tiết** để mở khung **Chi tiết đơn hàng**.
3. Tại khối **Điều phối hãng vận chuyển & Vận đơn**:
   - **Đổi hãng cho đơn:** Khi đơn đang ở trạng thái `CHO_XAC_NHAN` hoặc `DANG_CHUAN_BI` và chưa có mã vận đơn đối tác, chọn hãng đang bật trong ô **Chọn hãng xử lý**, chọn gói **Dịch vụ**, giữ hoặc bỏ tùy chọn *Tính lại phí vận chuyển & tổng thu COD theo hãng mới*, rồi bấm **Đổi hãng cho đơn** (`PUT /api/v1/quan-tri/don-hang/{id}/doi-hang-van-chuyen`).
   - **Tạo vận đơn & Bàn giao:** Khi đơn ở trạng thái `DANG_CHUAN_BI`, bấm **Tạo vận đơn & Bàn giao** (`PUT /api/v1/quan-tri/don-hang/{id}/ban-giao`) để sinh `maVanDonDoiTac` từ hãng đã chọn và chuyển đơn sang `DANG_GIAO`.
   - **Tra / Đồng bộ vận đơn:** Khi đơn đã có `maVanDonDoiTac`, bấm **Tra / Đồng bộ vận đơn** (`POST /api/v1/quan-tri/don-hang/{id}/dong-bo-van-don`) để cập nhật trạng thái đối tác mới nhất (hệ thống tự chặn nếu phản hồi làm lùi trạng thái).
