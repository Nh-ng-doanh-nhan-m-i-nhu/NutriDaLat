# NUTRIDALAT — KHẢO SÁT & THIẾT KẾ TÍCH HỢP VẬN CHUYỂN ĐA HÃNG (MỐC 1 — ISSUE #43)

**Phân hệ:** Vận chuyển đa hãng & Điều phối giao vận (`#39` / `#43`)  
**Người phụ trách:** Nguyễn Mạnh Tùng (`@TungJob-ship-it`)  
**Nhánh làm việc:** `tinh-nang/tung-van-chuyen-da-hang`  
**Trạng thái:** Hoàn thành Mốc 1 (Làm nền triển khai Mốc 2)

---

## 1. MỤC TIÊU & KẾT QUẢ RÀ SOÁT MÃ NGUỒN HIỆN TẠI

### 1.1. Địa giới hành chính 2 cấp (`VN2-`)
- Hệ thống hiện đồng bộ danh mục địa giới từ `provinces.open-api.vn/api/v2/?depth=2` (fallback cục bộ qua `backend/src/main/resources/dia-gioi-v2.json`) trong `DanhMucDiaGioi.java`.
- Cấu trúc lưu trong `tinh_thanh` và `phuong_xa` theo mô hình **2 cấp mới sau sáp nhập**: gồm **34 Tỉnh/Thành phố** $\rightarrow$ **Phường/Xã** (mã tiền tố `VN2-`, **không có bảng Quận/Huyện**).
- `DonHangCongKhaiController` ưu tiên trả danh sách tỉnh có mã bắt đầu bằng `VN2-`.

### 1.2. Luồng tính cước & Tạo đơn hiện có
- `VanChuyenService.java` hiện chỉ hỗ trợ một kênh tính cước nội bộ (`NOI_BO`) theo mô hình Hybrid: Geoapify (`KM_STEP`) + biểu phí phân vùng 3 cấp (`FALLBACK_ZONE`), trả `BaoGiaVanChuyenResponse` với 1 mức cước duy nhất và `QuoteToken` (HMAC-SHA256, TTL 15 phút).
- `BaoGiaVanChuyenRequest` mới nhận `tinhThanhId`, `phuongXaId`, `diaChiChiTiet`, chưa nhận danh sách dòng hàng / khối lượng / kích thước kiện hàng và chưa nhận mã hãng vận chuyển / gói dịch vụ.
- `bien_the_san_pham` hiện chỉ có cột `quy_cach` dạng chữ (`"200g"`, `"500g"`), chưa có cột khối lượng (gram) và kích thước đóng gói (cm).
- `don_hang` đang gắn ràng buộc `bang_phi_van_chuyen_id NOT NULL`, `loai_quy_tac_phi IN ('KM_STEP', 'FALLBACK_ZONE')`, `phuong_thuc_tinh_phi IN ('GEOAPIFY_KM', 'FALLBACK_ZONE')`, `nguon_khoang_cach IN ('GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID', 'FALLBACK')` và ràng buộc ghép `chk_don_hang_van_chuyen_toan_ven`.
- `lan_giao_hang` mới lưu `lan_thu`, `ket_qua`, `thoi_diem_ban_giao`, `thoi_diem_ket_thuc`, `ly_do_that_bai`, chưa lưu hãng vận chuyển, mã vận đơn đối tác, trạng thái đối tác hay URL nhãn in.

---

## 2. BẢNG KHẢO SÁT CHI TIẾT CÁC HÃNG VẬN CHUYỂN VIỆT NAM (7 ĐỐI TƯỢNG)

| Tiêu chí | **GHN (Giao Hàng Nhanh)** *(Trọng tâm)* | **GHTK (Giao Hàng Tiết Kiệm)** *(Trọng tâm)* | **Viettel Post** | **VNPost / EMS** | **J&T Express** | **Ninja Van (`ninjaAPI`)** | **Cổng tổng hợp (Goship)** |
|---|---|---|---|---|---|---|---|
| **Báo phí công khai** | Có: `POST /shiip/public-api/v2/shipping-order/available-services` + `POST /shiip/public-api/v2/shipping-order/fee` | Có: `GET /services/shipment/fee` (truyền tỉnh/huyện/xã gửi-nhận, weight, value) | Có: `POST /v2/order/getPriceAll` / `getPrice` | Có (qua cổng 1CRM / MyEMS theo tài khoản hợp đồng) | Có (qua J&T Open Platform, bắt buộc map mã khu vực) | Có (Tariff API trong `ninjaAPI`, xác thực OAuth2) | Có: `POST /api/v2/rates` (báo giá và so sánh nhiều hãng cùng lúc) |
| **Thời gian giao dự kiến (ETA)** | Có: `POST /shiip/public-api/v2/shipping-order/leadtime` (trả `leadtime` timestamp) | Có ước lượng ngày giao theo gói/tuyến (`deliver_option`, `transport`: `road`/`fly`) | Có trả thời gian dự kiến theo từng mã dịch vụ (`VCN`, `VCT`, ...) | Có theo gói dịch vụ bưu chính (Nhanh EMS / Tiêu chuẩn) | Phụ thuộc cấu hình hợp đồng chi nhánh J&T VN | Có khung ETA theo service level (`STANDARD`, `NEXTDAY`) | Có trả kèm `expected` cho từng `rate` trong `/api/v2/rates` |
| **Hỗ trợ COD** | Đầy đủ (`cod_amount`, hỗ trợ quy định cho xem/đồng kiểm `required_note`) | Đầy đủ (`pick_money`, khai giá `value`) | Đầy đủ (`MONEY_COLLECTION`, `ORDER_PAYMENT`) | Đầy đủ (dịch vụ COD bưu chính) | Đầy đủ (`cod`) | Đầy đủ (`cash_on_delivery`) | Đầy đủ (`parcel.cod`, `parcel.amount`, đối soát qua `invoice`) |
| **Tạo / Hủy / Theo dõi vận đơn** | Tạo: `/v2/shipping-order/create`<br>Hủy: `/v2/shipping-order/cancel`<br>Tra cứu: `/v2/shipping-order/detail` & `detail-by-client-code` | Tạo: `POST /services/shipment/order`<br>Hủy: `POST /services/shipment/cancel/{id}` (trước khi lấy hàng)<br>Tra cứu: `GET /services/shipment/v2/{id}` | Tạo: `/v2/order/createOrder`<br>Sửa/Hủy: `UpdateOrder` (trước lấy hàng)<br>Tra cứu: `listOrder` / tracking | Đầy đủ qua Partner API sau khi ký hợp đồng doanh nghiệp | Đầy đủ trên J&T Open Platform sau khi duyệt tích hợp | Tạo đơn, tạo nhãn (`waybill`), hủy đơn, tracking qua REST API | Tạo: `POST /api/v2/shipments`<br>Hủy & Tra cứu chi tiết theo `shipment_id` |
| **Cập nhật trạng thái** | **Webhook `POST`** (retry tối đa 10 lần cách 5s nếu không trả HTTP 200) + Polling `/detail` | **Webhook `POST`** (`label_id`, `partner_id`, `status_id`, retry 1 lần) + Polling `/v2/{id}` | **Webhook `POST`** cấu hình tại Partner Portal (`STATUS_ID`) + Polling | Webhook / Polling theo hợp đồng tích hợp | Webhook qua Open Platform | Webhook theo sự kiện trạng thái đơn | **Webhook `POST`** kèm chữ ký HMAC trong header `x-goship-hmac-sha256` |
| **Điều kiện lấy tài khoản Sandbox** | **Rất mở:** Tự đăng ký miễn phí tại `https://5sao.ghn.dev` (`dev-online-gateway.ghn.vn`), lấy ngay `Token` và `ShopId` | **Mở có điều kiện:** Staging `https://services-staging.ghtklab.com`; tạo token tại trang khách hàng hoặc liên hệ kỹ thuật GHTK cấp tài khoản staging | Có portal `partner.viettelpost.vn` + `/v2/user/ownerconnect`; sản xuất yêu cầu hồ sơ đối tác/hợp đồng | **Khắt khe:** Phải ký hợp đồng doanh nghiệp / đối tác mới được cấp UAT (`donhang-uat.vnpost.vn` / `staging.ws.ems.com.vn`) | **Khắt khe:** Yêu cầu đăng ký developer & định danh/hợp tác chi nhánh J&T VN | Yêu cầu tài khoản Ninja Pro để tạo `client_id` / `client_secret` OAuth2 (`api-sandbox.ninjavan.co/vn`) | **Mở:** Tự đăng ký miễn phí tại `https://dev-shop.goship.io` (`sandbox.goship.io/api/v2`), nhận Bearer API Key |
| **Tương thích địa giới 2 cấp (`VN2-`)** | **Tốt nhất:** Đã có `/v3/master-data/province/all`, Phường/Xã mới và cờ `is_new_to_address = true` | **Trung bình – Khá:** Hỗ trợ tên địa bàn + `ward_street` / `getAddressLevel4`; một số luồng cũ vẫn kỳ vọng `district` | **Thấp:** API v2 chuẩn vẫn yêu cầu ID `PROVINCE`, `DISTRICT`, `WARD` 3 cấp | **Thấp:** Yêu cầu mã địa bàn 3 cấp nội bộ VNPost | **Thấp:** Yêu cầu mapping 3 cấp theo chuẩn J&T | **Trung bình:** Hỗ trợ cấu trúc địa chỉ + text, khuyến nghị đủ cấp | **Thấp:** Bắt buộc `city_code`, `district_code`, `ward_code` 3 cấp |

### Kết luận lựa chọn kiến trúc triển khai (Mốc 2)
1. **Triển khai trực tiếp ngay:**
   - `NOI_BO`: Giữ bộ tính cước Hybrid Geoapify / Fallback Zone sẵn có làm kênh mặc định an toàn.
   - `GHN`: Tích hợp thật với GHN API (hỗ trợ cả Sandbox `dev-online-gateway.ghn.vn` và Production `online-gateway.ghn.vn`), tận dụng chế độ địa chỉ 2 cấp mới và fallback mapping an toàn.
2. **Chuẩn bị sẵn Adapter/Cấu trúc mở rộng:**
   - `GHTK`: Xây dựng `GhtkCongVanChuyenAdapter` theo cùng interface `CongVanChuyen`, sẵn sàng bật qua cấu hình DB + ENV khi có tài khoản staging GHTK.

---

## 3. CHUẨN HÓA HỢP ĐỒNG DỮ LIỆU & PHỐI HỢP LIÊN NHÓM

### 3.1. Interface chuẩn hóa `CongVanChuyen` & Quản trị cấu hình hãng (`cau_hinh_hang_van_chuyen`)
Mỗi nhà vận chuyển triển khai chung giao diện `CongVanChuyen`:
- `ma()`: `NOI_BO`, `GHN`, `GHTK`
- `khaDung(CauHinhHangVanChuyenEntity)`: Kiểm tra trạng thái bật trong DB (`dang_bat = true`) và đủ thông tin khóa tích hợp từ ENV.
- `baoGia(...)`: Trả về danh sách dịch vụ (`LuaChonDichVu`) gồm cước phí, ETA min/max, mô tả, hoặc lý do không khả dụng.
- `taoVanDon(...)`: Tạo vận đơn phía đối tác (khi bàn giao), trả về `maVanDonDoiTac`, `phiVanChuyenThucTe`, `duongDanInNhan`, `duLieuPhanHoi`.
- `huyVanDon(...)`: Hủy vận đơn phía đối tác nếu chưa lấy hàng.
- `traCuuVanDon(...)`: Lấy trạng thái mới nhất từ đối tác.

Bảng **`cau_hinh_hang_van_chuyen`** cho phép Admin:
- Bật / tắt từng hãng (`dang_bat`).
- Cấu hình hãng mặc định (`mac_dinh`), dịch vụ mặc định (`ma_dich_vu_mac_dinh`, `ten_dich_vu_mac_dinh`), thứ tự hiển thị (`thu_tu`).
- Cấu hình hỗ trợ COD (`ho_tro_cod`), ghi chú quy tắc đồng kiểm (`ghi_chu_cau_hinh`) và chế độ sandbox (`che_do_sandbox`).
- Chọn hoặc đổi hãng xử lý trên từng đơn hàng cụ thể ở trạng thái trước khi bàn giao (`CHO_XAC_NHAN`, `DANG_CHUAN_BI`), dùng tiền cước do hãng trả cho đơn mới của hãng đã bật.

### 3.2. Thông số kiện hàng (Phối hợp với **Hoàng**)
- Bổ sung trên `bien_the_san_pham`:
  - `khoi_luong_gram` (`INTEGER NOT NULL DEFAULT 250`, `>= 1`)
  - `chieu_dai_cm` (`INTEGER NOT NULL DEFAULT 15`, `>= 1`)
  - `chieu_rong_cm` (`INTEGER NOT NULL DEFAULT 12`, `>= 1`)
  - `chieu_cao_cm` (`INTEGER NOT NULL DEFAULT 8`, `>= 1`)
- Quy đổi kiện hàng tổng của đơn (`ThongSoKienHang`):
  - `tongKhoiLuongGram` = $\sum (\text{khoiLuongGram}_i \times \text{soLuong}_i) + 100$ (bao bì tối thiểu 200g).
  - `chieuDaiCm`, `chieuRongCm`, `chieuCaoCm` tính gọn theo quy cách đóng gói chuẩn hộp NutriDaLat.
  - `giaTriKhaiGia` = `tienHang`, `tienThuHoCod` = `tongCod` (với đơn COD) hoặc `0` (nếu đã thanh toán online).

### 3.3. Hợp đồng Báo giá, Lỗi hết hạn `QuoteToken` & Đơn hàng (Phối hợp với **Cường** & **Ngân**)
- **`POST /api/v1/cong-khai/van-chuyen/bao-gia`**
  - Request nhận thêm tùy chọn: `maHangVanChuyen`, `maDichVuVanChuyen`, `phuongThucThanhToan`, `danhSachDongHang` (giữ tương thích ngược nếu frontend chỉ gửi 3 trường địa chỉ cũ).
  - Response trả về:
    - Các trường tương thích ngược cho quote đang chọn: `phiVanChuyen`, `phuongThucTinhPhi`, `khoangCachKm`, `nguonKhoangCach`, `soNgayMin`, `soNgayMax`, `quoteToken`, `thongBaoGeoapify`.
    - Trường mở rộng cho đa hãng:
      - `maHangVanChuyen`, `tenHangVanChuyen`, `maDichVuVanChuyen`, `tenDichVuVanChuyen`.
      - `danhSachLuaChon`: các phương án khả dụng của tất cả hãng đang bật và hỗ trợ tuyến đó (mỗi phương án kèm `quoteToken` ký HMAC riêng).
      - `hangKhongKhaDung`: danh sách `{ maHang, tenHang, maLyDo, lyDo }` giải thích rõ vì sao một hãng không khả dụng (VD: `CHUA_CAU_HINH_KHOA`, `DA_TAT_TRONG_QUAN_TRI`, `NGOAI_TUYEN_HO_TRO`, `LOI_KET_NOI_HANG`, `TIMEOUT_HANG`).
- **Xử lý `QuoteToken` hết hạn hoặc không hợp lệ:**
  - Nếu `quoteToken` quá 15 phút khi gọi `POST /api/v1/cong-khai/don-hang`, Backend ném ngoại lệ chuyên biệt trả về HTTP **`400 Bad Request`** (hoặc mã lỗi tường minh) với `maLoi = "QUOTE_TOKEN_HET_HAN"` và `thongDiep` yêu cầu frontend gọi lại API báo giá trước khi đặt lại.
- **Tương thích đơn cũ (kể cả đơn VietQR / nội bộ chưa có mã vận đơn):**
  - Toàn bộ các cột vận chuyển đa hãng bổ sung vào `don_hang` đều cho phép `NULL` hoặc có giá trị mặc định an toàn (`NOI_BO`), đảm bảo đơn cũ đọc từ `TraCuuBillResponse`, `DonHangQuanTriDto`, `DonHangRepository` hoạt động bình thường.

### 3.4. Phương án ánh xạ địa giới hành chính tương thích `VN2-`
- Giữ nguyên cấu trúc 2 cấp `tinh_thanh` và `phuong_xa` hiện tại cho khách hàng chọn địa chỉ.
- Tạo bảng **`anh_xa_dia_gioi_van_chuyen`** ánh xạ `(phuong_xa_id, ma_hang)` $\rightarrow$ `(ma_tinh_doi_tac, ten_tinh_doi_tac, ma_huyen_doi_tac, ten_huyen_doi_tac, ma_xa_doi_tac, ten_xa_doi_tac, du_lieu_goc)`.
- Với **GHN**: đồng bộ hoặc tra cứu theo API 2 cấp mới (`/v3/master-data/province/all` & phường/xã mới, truyền `is_new_to_address = true`, `to_province_name`, `to_ward_id_v2`, `to_address_v2`), hoặc dùng bảng ánh xạ khi dùng mã 3 cấp truyền thống.
- Với **GHTK**: truyền `province`, `ward`, `address` (và `district` nếu có trong bảng ánh xạ).

---

## 4. DANH SÁCH BIẾN MÔI TRƯỜNG (ENV)

Tuyệt đối không hardcode secret/token trong mã nguồn hoặc file migration; toàn bộ cấu hình nhạy cảm đọc từ ENV qua `application.yml` / `.env`:

| Biến môi trường | Ý nghĩa |
|---|---|
| `NUTRIDALAT_KHO_TEN` | Tên kho/người gửi hàng mặc định |
| `NUTRIDALAT_KHO_SDT` | Số điện thoại liên hệ của kho lấy hàng |
| `NUTRIDALAT_KHO_DIA_CHI` | Địa chỉ chi tiết kho lấy hàng |
| `NUTRIDALAT_KHO_TINH_TEN` | Tên tỉnh/thành phố kho lấy hàng (mặc định `Lâm Đồng`) |
| `NUTRIDALAT_KHO_HUYEN_TEN` | Tên quận/huyện kho lấy hàng cho đối tác 3 cấp (mặc định `Đà Lạt`) |
| `NUTRIDALAT_KHO_PHUONG_TEN` | Tên phường/xã kho lấy hàng (mặc định `Phường 1`) |
| `NUTRIDALAT_VAN_CHUYEN_TIMEOUT_MS` | Thời gian chờ tối đa (ms) khi gọi API hãng vận chuyển |
| `NUTRIDALAT_NOI_BO_WEBHOOK_SECRET` | Secret xác thực webhook cho kênh `NOI_BO` (tùy chọn) |
| `NUTRIDALAT_GHN_ENABLED` | Cho phép kích hoạt kết nối GHN (`true`/`false`) |
| `NUTRIDALAT_GHN_SANDBOX` | Chọn môi trường GHN Sandbox (`true`) hoặc Production (`false`) |
| `NUTRIDALAT_GHN_TOKEN` | Token xác thực API GHN (bảo mật) |
| `NUTRIDALAT_GHN_SHOP_ID` | Mã ShopId của NutriDaLat trên GHN (bảo mật) |
| `NUTRIDALAT_GHN_FROM_PROVINCE_NAME` | Tên tỉnh lấy hàng chuẩn GHN 2 cấp |
| `NUTRIDALAT_GHN_FROM_WARD_ID_V2` | Mã phường/xã v2 lấy hàng trên GHN |
| `NUTRIDALAT_GHN_FROM_DISTRICT_ID` | Mã quận/huyện lấy hàng GHN (tương thích chế độ 3 cấp) |
| `NUTRIDALAT_GHN_FROM_WARD_CODE` | Mã phường/xã lấy hàng GHN (tương thích chế độ 3 cấp) |
| `NUTRIDALAT_GHN_WEBHOOK_SECRET` | Secret xác thực webhook GHN gửi về (`X-Webhook-Secret` / HMAC `X-Webhook-Signature`) |
| `NUTRIDALAT_GHN_API_BASE_URL` | URL gốc ghi đè cho GHN API (rỗng thì tự chọn Sandbox/Production, dùng khi chạy mock nội bộ) |
| `NUTRIDALAT_GHTK_ENABLED` | Cho phép kích hoạt kết nối GHTK (`true`/`false`) |
| `NUTRIDALAT_GHTK_SANDBOX` | Chọn môi trường GHTK Staging/Sandbox (`true`) hay Production (`false`) |
| `NUTRIDALAT_GHTK_TOKEN` | Token xác thực API GHTK (bảo mật) |
| `NUTRIDALAT_GHTK_PARTNER_CODE` | Mã `X-Client-Source` của GHTK (bảo mật) |
| `NUTRIDALAT_GHTK_PICK_ADDRESS_ID` | Mã điểm lấy hàng cố định trên GHTK (tùy chọn) |
| `NUTRIDALAT_GHTK_WEBHOOK_SECRET` | Secret xác thực webhook GHTK gửi về |
| `NUTRIDALAT_GHTK_API_BASE_URL` | URL gốc ghi đè cho GHTK API (rỗng thì tự chọn Staging/Production) |

> Xem thêm đối chiếu chi tiết cấu hình GHN, kiểm thử giả lập và hướng dẫn thao tác UI quản trị tại [van-chuyen-da-hang-moc-2.md](van-chuyen-da-hang-moc-2.md).

---

## 5. QUY ƯỚC FLYWAY MIGRATION
- Để tránh xung đột số thứ tự với các nhánh song song `V5..V9` của Cường, Hiếu, Ngân, migration mới tạm đặt tại **`V20__van_chuyen_da_hang.sql`** (có thể đánh lại thứ tự khi hợp nhất vào `main`).
