# NUTRIDALAT — NGHIỆM THU MỐC 3: HỢP ĐỒNG BÁO GIÁ ĐA TÌNH HUỐNG & BÀN GIAO (#40 / #42 / #44)

**Phân hệ:** Vận chuyển đa hãng & Điều phối giao vận (`#39` / `#43`)  
**Người phụ trách:** Nguyễn Mạnh Tùng (`@TungJob-ship-it`)  
**Nhánh làm việc:** `tinh-nang/tung-van-chuyen-da-hang`  
**Tài liệu liên quan:** [api-nutridalat.md](05-api/api-nutridalat.md), [van-chuyen-da-hang-moc-1.md](van-chuyen-da-hang-moc-1.md), [van-chuyen-da-hang-moc-2.md](van-chuyen-da-hang-moc-2.md)

---

## 1. TỔNG HỢP CA KIỂM THỬ HỢP ĐỒNG TRONG `VanChuyenDaHangIntegrationTest`

| Tình huống kiểm thử | Phương thức kiểm thử | Kết quả xác minh |
|---|---|---|
| Báo giá đa hãng có SKU, số lượng, `COD` vs `ONLINE`, phí, ETA, `quoteToken` | `baoGiaDaHangTheoSkuSoLuongVaPhuongThucCodOnline` | `khoiLuongGram = 1000`, trả đầy đủ `danhSachLuaChon` (`NOI_BO`, `GHN`), `thoiGianGiaoDuKien`, `quoteToken`; `COD` trả `32.000₫`, `ONLINE` trả `29.000₫` và `quoteToken` khác nhau. |
| Đổi giỏ hàng (SKU/số lượng) hoặc đổi `COD` <-> `ONLINE` làm đổi báo giá | `doiGioHangHoacPhuongThucThanhToanLamThayDoiBaoGia` | Giỏ 400g (`32.000₫`) → thêm SKU nặng lên 1.200g (`42.000₫`) → đổi sang `ONLINE` (`39.000₫`), mỗi lần đều đổi `phiVanChuyen` và `quoteToken`. |
| `quoteToken` hết TTL (> 15 phút) khi đặt đơn | `datHangVoiQuoteTokenHetHanTraVeMaLoiRoRang` | `POST /api/v1/cong-khai/don-hang` trả HTTP `400`, `thanhCong = false`, `maLoi = "QUOTE_TOKEN_HET_HAN"`, `duLieu.yeuCauBaoGiaLai = true`. |
| Hãng không khả dụng kèm lý do cụ thể | `baoGiaTraVeHangKhongKhaDungKemLyDoCuThe` | `GHN` tắt trong DB → `DA_TAT_TRONG_QUAN_TRI`; `GHTK` không hỗ trợ COD khi chọn `COD` → `KHONG_HO_TRO_COD`; đổi sang `ONLINE` nhưng thiếu ENV → `CHUA_CAU_HINH_KHOA`. |
| Đơn cũ `NOI_BO` / `VIETQR` có `maVanDonDoiTac = null`, `thoiGianGiaoDuKien = null` | `donCuNoiBoVietQrKhongCoMaVanDonVanDocBinhThuong` | Đọc bình thường ở cả `GET /api/v1/quan-tri/don-hang/{id}` và `GET /api/v1/cong-khai/don-hang/tra-cuu?token=...`. |

---

## 2. GHI CHÚ BÀN GIAO CHO CÁC NHÁNH LIÊN QUAN (`#40` / `#42` / `#44`)

1. **Cho luồng Thanh toán Online / VietQR (`#40`):**
   - Gọi `POST /api/v1/cong-khai/van-chuyen/bao-gia` với `phuongThucThanhToan: "ONLINE"` và `danhSachDongHang` để nhận danh sách hãng hỗ trợ thanh toán trực tuyến và `quoteToken` tương ứng.
   - Các đơn `VIETQR` / `NOI_BO` cũ chưa có `maVanDonDoiTac` hoặc `thoiGianGiaoDuKien` vẫn truy xuất an toàn qua `TraCuuBillResponse` và `DonHangQuanTriDto`.
2. **Cho luồng Checkout & Đơn hàng (`#42`):**
   - Khi người dùng thay đổi số lượng/SKU trong giỏ hàng hoặc đổi phương thức thanh toán, frontend cần gọi lại `POST /api/v1/cong-khai/van-chuyen/bao-gia` để lấy `quoteToken` và phí mới nhất.
   - Khi `POST /api/v1/cong-khai/don-hang` trả HTTP `400` với `maLoi = "QUOTE_TOKEN_HET_HAN"` (`duLieu.yeuCauBaoGiaLai = true`), frontend tự gọi lại báo giá rồi cho phép khách xác nhận đặt lại.
   - Khi `POST /api/v1/cong-khai/don-hang` trả HTTP `409` (`XUNG_DOT_GIA_CUOC`), cập nhật lại tổng tiền mới từ phản hồi để khách xác nhận.
3. **Cho luồng Giao diện / Chọn hãng vận chuyển (`#44`):**
   - Dùng `danhSachLuaChon` để hiển thị các phương án khả dụng (mỗi phương án kèm `quoteToken`, `phiVanChuyen`, `soNgayMin`, `soNgayMax`, `thoiGianGiaoDuKien`) và `hangKhongKhaDung` (`maHang`, `tenHang`, `maLyDo`, `lyDo`) nếu cần giải thích lý do ẩn/khóa hãng.

---

## 3. KIỂM TRA AN TOÀN & TƯƠNG THÍCH NGƯỢC

- **Luồng checkout COD hiện có:** `DonHangService.taoDonHangCod` giữ nguyên kiểm tra `phuongThucThanhToan = COD`, kiểm tra tồn `> 10`, idempotency key và đối chiếu `tongCodXacNhan`; bộ kiểm thử `DonHangIntegrationTest` không bị thay đổi nghiệp vụ.
- **Không bật dịch vụ thật mặc định:** Trong `backend/src/main/resources/application.yml` và `backend/.env.example`, `NUTRIDALAT_GHN_ENABLED` và `NUTRIDALAT_GHTK_ENABLED` đều mặc định `false`, toàn bộ secret mặc định rỗng; trong migration `V20__van_chuyen_da_hang.sql`, chỉ `NOI_BO` mặc định `dang_bat = TRUE, mac_dinh = TRUE`, còn `GHN` và `GHTK` mặc định `dang_bat = FALSE`.
