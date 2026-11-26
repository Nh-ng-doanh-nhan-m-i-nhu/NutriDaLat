
# NUTRIDALAT - QUY TRÌNH BÁN HÀNG VÀ QUẢN LÝ TỒN KHO

**Phiên bản nghiệp vụ:** 2.1 (REV2)
**Trạng thái:** DRAFT – Cập nhật CR-SHIP-01 (Mô hình vận chuyển Hybrid Geoapify - Hiệu chỉnh REV2)
**Ngày cập nhật:** 13/11/2026
**Căn cứ phê duyệt:** Quyết định phê duyệt có điều kiện CR-SHIP-01 và yêu cầu hiệu chỉnh REV2 từ Điều phối tổng (Chat 00)
**Dự án:** Website thương mại điện tử NutriDaLat
**Thương hiệu:** NutriDaLat
**Slogan:** Tinh hoa Đà Lạt trong từng món quà
**Phương thức thanh toán:** COD
**Tài liệu liên quan:** SRS V2.1, ma trận chức năng và phân quyền

---

## 1. Mục đích và phạm vi

Tài liệu mô tả các quy tắc nghiệp vụ bán hàng của
NutriDaLat, từ khi khách chọn sản phẩm đến khi
đơn hàng được giao thành công, hủy hoặc hoàn hàng.

Tài liệu là cơ sở cho:

- Thiết kế cơ sở dữ liệu PostgreSQL.
- Xây dựng REST API bằng Spring Boot.
- Phát triển giao diện Vue 3.
- Thiết kế phân quyền nhân viên và Admin.
- Xây dựng test case nghiệp vụ.
- Kiểm tra tính nhất quán với tài liệu SRS.

Tài liệu tập trung vào nghiệp vụ bán hàng, không
đặc tả chi tiết chức năng quản lý banner, bài viết
hoặc các chức năng quản trị nội dung khác.

### 1.1. Nguyên tắc chung

- Khách mua hàng không cần tài khoản.
- Thanh toán COD trong phiên bản đầu.
- Khách phải xem lại thông tin trước khi đặt hàng.
- Nhân viên gọi điện xác nhận trước khi chuẩn bị hàng.
- Tồn kho chỉ trừ khi nhân viên xác nhận thành công.
- Khách không trực tiếp sửa hoặc hủy đơn trên website.
- Backend chịu trách nhiệm kiểm tra nghiệp vụ.
- Mọi thay đổi quan trọng phải được ghi lịch sử.
- Dữ liệu khách hàng phải được bảo vệ phù hợp.

---

## 2. Nhóm người sử dụng

### 2.1. Khách hàng

Khách hàng có thể:

- Xem, tìm kiếm và lọc sản phẩm.
- Chọn biến thể và số lượng.
- Thêm, sửa, xóa sản phẩm trong giỏ hàng.
- Nhập thông tin nhận hàng.
- Xem phí vận chuyển và tổng tiền COD.
- Xác nhận đặt hàng.
- Xem Bill điện tử sau khi đặt.
- Tùy chọn lưu ảnh Bill về thiết bị.
- Truy cập chi tiết đơn qua liên kết hợp lệ.
- Gửi nhận xét sản phẩm khi đủ điều kiện.
- Liên hệ cửa hàng để yêu cầu hỗ trợ.

Khách hàng không được truy cập chức năng quản trị
và không cần đăng nhập để thực hiện mua hàng.

### 2.2. Nhân viên

Nhân viên phải đăng nhập và được cấp quyền
nghiệp vụ tương ứng trước khi thao tác.

Các nghiệp vụ dự kiến:

- Xem và tiếp nhận đơn mới.
- Gọi điện xác nhận đơn.
- Chỉnh sửa thông tin đơn theo quyền.
- Chuyển trạng thái xử lý đơn.
- Hủy đơn theo điều kiện.
- Xử lý giao thất bại và hoàn hàng.
- Cập nhật tồn kho theo quyền.
- Hỗ trợ khách mất Bill theo quy trình xác minh.

### 2.3. Admin

Admin quản lý tài khoản nội bộ, phân quyền
và các chức năng quản trị theo thiết kế hệ thống.

Admin có quyền:

- Cấu hình vận chuyển.
- Giám sát nghiệp vụ bán hàng.
- Quản lý sản phẩm và tồn kho.
- Kiểm duyệt nhận xét.
- Theo dõi lịch sử và nhật ký hoạt động.

---

## 3. Quy trình đặt hàng COD

### 3.1. Luồng chính

1. Khách chọn sản phẩm và biến thể.
2. Khách nhập số lượng cần mua.
3. Khách thêm sản phẩm vào giỏ hàng.
4. Khách xem và điều chỉnh giỏ hàng.
5. Khách nhập thông tin giao hàng (họ tên người nhận, SĐT, tỉnh/thành phố, phường/xã, địa chỉ chi tiết, ghi chú).
6. Thông báo xử lý địa chỉ và ghi nhận bản quyền: Giao diện Checkout hiển thị thông báo minh bạch cho khách hàng về việc địa chỉ giao hàng được chuyển tiếp đến dịch vụ bản đồ bên thứ ba để xác định khoảng cách và tính cước vận chuyển, kèm thông tin attribution hợp lệ (Powered by Geoapify, dữ liệu bản đồ © OpenStreetMap contributors).
7. Khách kích hoạt bước tính cước (hoặc hệ thống tự động gọi khi nhập đủ địa chỉ hợp lệ):
   - Backend gọi Geoapify (Geocoding & Routing) tính cự ly đường bộ từ kho Hải Phòng (hoặc áp dụng Biểu phí phân vùng dự phòng 3 cấp `PHUONG_XA > TINH > VUNG`).
   - Nếu địa chỉ không xác định được và không có biểu phí fallback hợp lệ: Hệ thống chặn quy trình đặt đơn COD (`don_hang.tong_cod` không được NULL), hiển thị hướng dẫn khách gửi form "Yêu cầu liên hệ" để nhân viên hỗ trợ khảo sát tuyến.
   - Nếu tính được cước phí hợp lệ: Backend sinh mã `Quote Token` kèm thời hạn hiệu lực (TTL 15 phút, cấu hình được), ràng buộc chặt chẽ với địa chỉ nhận hàng và cấu hình biểu phí tại thời điểm báo giá.
8. Frontend hiển thị bảng tóm tắt đơn hàng: Tiền hàng, Phí vận chuyển, Cự ly (km), Nguồn cự ly, Thời gian giao hàng dự kiến (ETA) và Tổng tiền COD.
9. Khách kiểm tra lại toàn bộ thông tin đơn hàng và nhấn nút xác nhận đặt hàng, gửi kèm Quote Token lên Backend.
10. Backend kiểm tra tính hợp lệ của Quote Token (chưa hết hạn TTL 15 phút, khớp chính xác địa chỉ nhận hàng). Nếu Quote Token hết hạn hoặc không khớp: Backend từ chối tạo đơn và yêu cầu khách tính toán lại cước phí.
11. Backend kiểm tra tính hợp lệ của sản phẩm, biến thể, ngưỡng tồn kho khả dụng `> 10` và số lượng đặt.
12. Backend tính toán lại toàn bộ đơn giá sản phẩm, thành tiền và cước phí vận chuyển để xác định lại tổng tiền COD thực tế:
    - Nếu tổng tiền COD tính lại (do biến động giá sản phẩm hoặc cước phí) cao hơn mức tổng COD mà khách đã xác nhận trên màn hình Checkout: Backend từ chối tạo đơn (HTTP 409 Conflict), trả về bảng chi tiết số tiền mới và yêu cầu khách hàng xác nhận lại; tuyệt đối không tự ý âm thầm tăng tổng COD của đơn hàng.
    - Nếu tổng tiền COD hợp lệ và khớp (hoặc khách đã đồng ý mức mới): Backend tạo đơn hàng ở trạng thái `CHO_XAC_NHAN`.
13. Backend snapshot cố định toàn bộ thông tin vận chuyển vào đơn hàng: `phi_van_chuyen`, `khoang_cach_km` (NULL nếu dùng biểu phí fallback), `phuong_thuc_tinh_phi` (`GEOAPIFY_KM` hoặc `FALLBACK_ZONE`), `nguon_khoang_cach` (`GEOAPIFY_PRECISE`, `GEOAPIFY_STREET`, `GEOAPIFY_CENTROID`, hoặc `FALLBACK`), `so_ngay_giao_du_kien`.
14. Backend lưu chi tiết các dòng đơn hàng và số tiền tại thời điểm đặt; chưa trừ hay giữ tồn kho.
15. Hệ thống hiển thị đặt hàng thành công.
16. Hệ thống hiển thị Bill điện tử.
17. Khách chọn Lưu hoặc Không lưu ảnh Bill.
18. Nhân viên tiếp nhận và gọi điện xác nhận đơn.
19. Nếu hợp lệ, nhân viên chuyển sang DANG_CHUAN_BI.
20. Backend kiểm tra lại tồn kho và trừ tồn.
21. Nhân viên tiếp tục quy trình giao hàng.

Việc tạo đơn thành công không đồng nghĩa với
việc cửa hàng đã xác nhận hoặc giữ hàng.

### 3.2. Điều kiện tạo đơn

- Giỏ hàng không rỗng.
- Sản phẩm và biến thể còn tồn tại hợp lệ.
- Sản phẩm không bị xóa mềm.
- Tồn kho biến thể lớn hơn 10 tại thời điểm kiểm tra.
- Số lượng đặt là số nguyên dương và không vượt tồn kho hiện tại.
- Thông tin giao hàng hợp lệ (đầy đủ họ tên, SĐT, địa chỉ hành chính nội bộ).
- Có Quote Token hợp lệ và còn trong thời hạn hiệu lực (TTL 15 phút).
- Có phí vận chuyển xác định được hợp lệ (`don_hang.tong_cod` tuyệt đối không được nhận giá trị `NULL`).
- Tổng tiền COD tính toán lại tại Backend không vượt quá mức tổng tiền khách đã xem và xác nhận trên màn hình Checkout (nếu tăng phải qua bước xác nhận lại mã lỗi HTTP 409 Conflict).
- Khách đã xác nhận tổng tiền COD.
- Snapshot đầy đủ các thuộc tính vận chuyển và chi tiết đơn hàng.

Backend bắt buộc phải thẩm định Quote Token, tính toán lại giá sản phẩm, số lượng hợp lệ, phí vận chuyển và tổng tiền COD thực tế trước khi lưu đơn.

### 3.3. Chống tạo đơn trùng

Hệ thống cần có cơ chế xử lý yêu cầu lặp
khi khách nhấn đặt hàng nhiều lần hoặc
Frontend gửi lại request do lỗi mạng.

Một yêu cầu đặt hàng hợp lệ không được vô tình
tạo nhiều đơn chỉ vì gửi lại cùng request.

Cơ chế idempotency cụ thể sẽ được thiết kế
trong tài liệu API.

---

## 4. Thông tin giao hàng

### 4.1. Các trường dữ liệu

| Trường | Yêu cầu |
|---|---|
| Họ tên người nhận | Bắt buộc |
| Số điện thoại liên hệ | Bắt buộc |
| Tỉnh/thành phố | Bắt buộc |
| Phường/xã | Bắt buộc |
| Địa chỉ chi tiết | Bắt buộc |
| Ghi chú giao hàng | Không bắt buộc |

Khách được phép đặt hàng cho người khác.

Một số điện thoại có thể xuất hiện trong
nhiều đơn với tên người nhận khác nhau.

Thông tin người nhận được lưu theo từng đơn.

### 4.2. Không lưu thông tin cho lần mua sau

Hệ thống không có chức năng:

"Lưu thông tin giao hàng cho lần mua sau".

Không tự động lưu họ tên, số điện thoại hoặc
địa chỉ vào localStorage để điền cho đơn tiếp theo.

Việc lưu liên kết truy cập đơn hàng là
một chức năng riêng, không phải lưu lại biểu mẫu.

---

## 5. Sản phẩm, biến thể và tồn kho

### 5.1. Quản lý tồn theo biến thể

Mỗi biến thể sản phẩm có số lượng tồn kho riêng.

Ví dụ:

- Trà Atiso 100g.
- Trà Atiso 200g.

Hai biến thể trên có thể có tình trạng hàng
khác nhau.

### 5.2. Hai trạng thái hàng hóa

| Tồn kho | Trạng thái | Đặt mua |
|---|---|---|
| Lớn hơn 10 | Còn hàng | Cho phép |
| Từ 0 đến 10 | Tạm hết hàng | Không cho phép |

Trạng thái được tính tự động theo số lượng tồn kho.

Không có thao tác thủ công chuyển qua lại
giữa Đang bán và Tạm ngừng bán.

Khi nhập hàng làm tồn kho lớn hơn 10,
biến thể tự trở về trạng thái Còn hàng.

### 5.3. Quy tắc số lượng được đặt

Khi tồn kho hiện tại lớn hơn 10, khách
được phép đặt số lượng không vượt tồn thực tế.

Không bắt buộc giữ lại tối thiểu 10 sản phẩm
sau khi đơn được xác nhận.

Ví dụ:

- Tồn ban đầu: 15 hộp.
- Khách đặt: 8 hộp.
- Tồn sau khi nhân viên xác nhận: 7 hộp.
- Biến thể chuyển thành Tạm hết hàng.

### 5.4. Thời điểm trừ tồn

Khi khách tạo đơn CHO_XAC_NHAN:

- Chưa trừ tồn.
- Chưa giữ trước số lượng hàng.
- Chưa bảo đảm hàng vẫn còn khi nhân viên gọi.

Khi nhân viên xác nhận và chuyển đơn
sang DANG_CHUAN_BI:

1. Backend kiểm tra trạng thái đơn.
2. Backend kiểm tra tồn của các biến thể.
3. Mọi biến thể phải còn tồn lớn hơn 10.
4. Số lượng trong đơn không vượt tồn hiện tại.
5. Backend trừ tồn và chuyển trạng thái.
6. Giao dịch chỉ thành công khi toàn bộ
   thao tác hợp lệ.

Không được trừ tồn một phần rồi để đơn
ở trạng thái không nhất quán.

### 5.5. Tồn kho thay đổi khi đang chờ xác nhận

Ví dụ:

- Khách đặt lúc biến thể còn 15 hộp.
- Đơn chuyển sang CHO_XAC_NHAN.
- Trước khi nhân viên gọi, tồn giảm còn 8 hộp.

Cách xử lý:

- Không xác nhận đơn.
- Không chuyển sang DANG_CHUAN_BI.
- Không trừ tồn.
- Giữ nguyên đơn CHO_XAC_NHAN.
- Hiển thị cảnh báo cho nhân viên.
- Nhân viên liên hệ khách để thống nhất
  chờ nhập hàng, đổi sản phẩm hoặc hủy đơn.

### 5.6. Kiểm soát đồng thời

Backend phải ngăn hai nhân viên xác nhận
những đơn khác nhau dẫn đến bán vượt tồn.

Cần sử dụng giao dịch và cơ chế kiểm soát
đồng thời phù hợp với PostgreSQL.

Không được để tồn kho âm.

Không tin tưởng số tồn do Frontend gửi lên.

### 5.7. Ngừng kinh doanh sản phẩm

Khi thương hiệu không tiếp tục kinh doanh
một sản phẩm, Admin sử dụng chức năng Xóa.

Backend thực hiện xóa mềm:

- Ẩn sản phẩm khỏi danh mục công khai.
- Không cho tạo đơn mới với sản phẩm.
- Giữ lịch sử đơn hàng và dữ liệu liên quan.
- Không xóa mất thông tin giao dịch cũ.

---

## 6. Bill điện tử và mã QR

### 6.1. Thời điểm hiển thị

Bill xuất hiện ngay sau khi Backend tạo
đơn hàng CHO_XAC_NHAN thành công.

Khách thấy thông báo:

"Đặt hàng thành công!"

Thông báo này có nghĩa hệ thống đã tiếp nhận
yêu cầu đặt hàng, chưa phải nhân viên đã xác nhận.

### 6.2. Nội dung Bill

Bill điện tử gồm:

- Tên thương hiệu NutriDaLat.
- Slogan và nhận diện thương hiệu.
- Mã đơn hàng.
- Ngày giờ đặt hàng.
- Danh sách sản phẩm và biến thể.
- Số lượng, đơn giá và thành tiền.
- Tiền hàng.
- Phí vận chuyển.
- Tổng tiền COD.
- Tên người nhận.
- Số điện thoại liên hệ.
- Địa chỉ giao hàng.
- Thông tin liên hệ cửa hàng.
- Mã QR truy cập chi tiết đơn.

Bill là phiếu thông tin đơn hàng,
không mặc nhiên là hóa đơn thuế hoặc
chứng nhận đơn đã được thanh toán.

### 6.3. Vị trí mã QR

Mã QR được bố trí ở phần header của Bill,
cạnh tên thương hiệu NutriDaLat.

Bố cục tham khảo cách trình bày Bill của
Bếp Hoa, nhưng sử dụng nội dung và thiết kế
riêng của NutriDaLat.

Không sao chép trái phép logo hoặc
tài nguyên thương hiệu của đơn vị khác.

### 6.4. Lựa chọn lưu Bill

Ngay bên dưới dòng "Đặt hàng thành công!"
hiển thị câu hỏi:

"Lưu thông tin đơn hàng về thiết bị?"

Hai lựa chọn:

- Lưu.
- Không lưu.

Nếu chọn Lưu:

- Hệ thống cho khách tải ảnh Bill.
- Ảnh có đầy đủ nội dung Bill và mã QR.
- Không yêu cầu tạo tài khoản.

Nếu chọn Không lưu:

- Không tải ảnh xuống thiết bị.
- Không hủy đơn hàng.
- Không xóa thông tin đơn trong Database.

Không triển khai xuất Bill PDF trong
phiên bản đầu.

### 6.5. Liên kết đơn hàng trên trình duyệt

Sau khi tạo đơn thành công, hệ thống lưu
tham chiếu truy cập đơn trên trình duyệt,
kể cả khi khách chọn Không lưu ảnh Bill.

Mục đích:

- Cho phép mở lại đơn từ cùng trình duyệt.
- Không cần trang tra cứu công khai bằng SĐT.
- Không cần khách ghi nhớ mã đơn.

Đây không phải cơ chế đăng nhập.

Frontend không được tự quyết định quyền xem
đơn chỉ dựa vào dữ liệu localStorage.

Cách lưu thông tin truy cập và cơ chế bảo vệ
mã truy cập phải được thiết kế an toàn
trước khi lập trình.

### 6.6. Truy cập qua QR

QR dẫn tới trang chi tiết của đúng đơn hàng.

Trang chi tiết không hiển thị tiến trình
xử lý đơn hàng cho khách.

Trang chỉ hiển thị thông tin đơn phù hợp
và chức năng nhận xét khi đủ điều kiện.

QR không chỉ chứa mã đơn tuần tự
để làm bằng chứng cấp quyền truy cập.

Backend phải kiểm tra quyền truy cập
bằng cơ chế bảo mật phù hợp.

### 6.7. Mất Bill

Nếu khách mất ảnh Bill nhưng dữ liệu
truy cập còn trên trình duyệt:

- Khách có thể mở lại đơn từ trình duyệt đó.

Nếu mất cả Bill và quyền truy cập:

- Khách liên hệ cửa hàng.
- Nhân viên xác minh quyền yêu cầu.
- Nhân viên hỗ trợ cấp lại Bill khi hợp lệ.

Chỉ biết họ tên, SĐT hoặc mã đơn không
mặc nhiên đủ để cấp lại quyền truy cập.

---

## 7. Vòng đời đơn hàng

### 7.1. Trạng thái

| Mã trạng thái | Ý nghĩa |
|---|---|
| CHO_XAC_NHAN | Chờ nhân viên gọi xác nhận |
| DANG_CHUAN_BI | Đã xác nhận và đang chuẩn bị hàng |
| DANG_GIAO | Đã bàn giao vận chuyển |
| GIAO_THANH_CONG | Đã xác nhận giao thành công |
| GIAO_THAT_BAI | Giao thất bại, đang chờ xử lý |
| CHO_HOAN_HANG | Đang chờ hàng được trả về |
| DA_HOAN_HANG | Đã nhận và xử lý hàng hoàn |
| DA_HUY | Đơn đã bị hủy |

### 7.2. Luồng xử lý chính

CHO_XAC_NHAN
→ DANG_CHUAN_BI
→ DANG_GIAO
→ GIAO_THANH_CONG

Các trạng thái xử lý này phục vụ quản trị
nội bộ và không cần hiển thị cho khách
trên trang chi tiết mở từ QR.

### 7.3. Ma trận chuyển trạng thái

| Từ | Sang | Điều kiện |
|---|---|---|
| CHO_XAC_NHAN | DANG_CHUAN_BI | Đã gọi xác nhận, đủ tồn |
| CHO_XAC_NHAN | DA_HUY | Hủy hợp lệ, có lý do |
| DANG_CHUAN_BI | DANG_GIAO | Đã bàn giao hàng |
| DANG_CHUAN_BI | DA_HUY | Chưa bàn giao, hủy hợp lệ |
| DANG_GIAO | GIAO_THANH_CONG | Có xác nhận giao thành công |
| DANG_GIAO | GIAO_THAT_BAI | Có thông tin giao thất bại |
| GIAO_THAT_BAI | DANG_GIAO | Quyết định giao lại |
| GIAO_THAT_BAI | CHO_HOAN_HANG | Quyết định hoàn hoặc quá hạn |
| CHO_HOAN_HANG | DA_HOAN_HANG | Đã nhận và xử lý hàng hoàn |

Không cho chuyển trạng thái tùy ý
ngoài những luồng nghiệp vụ hợp lệ.

### 7.4. Xác nhận đơn qua điện thoại

Nhân viên liên hệ khách để:

- Xác nhận khách thực sự đặt hàng.
- Đối chiếu thông tin người nhận.
- Xác nhận sản phẩm, số lượng.
- Trao đổi những thay đổi nếu cần.
- Xác nhận tổng tiền COD.

Nếu khách yêu cầu sửa sản phẩm hoặc số lượng,
nhân viên phải sửa và thống nhất với khách
trước khi chuyển sang DANG_CHUAN_BI.

### 7.5. Quá hạn xác nhận 24 giờ

Thời hạn được tính từ created_at.

Nếu sau 24 giờ đơn chưa được xác nhận:

- Đơn vẫn ở CHO_XAC_NHAN.
- Hệ thống đánh dấu đơn cần xử lý.
- Trang quản trị hiển thị cảnh báo.
- Nhân viên tiếp tục liên hệ và quyết định
  hướng xử lý.

Không tự động hủy đơn chỉ vì quá 24 giờ.

### 7.6. Giao hàng thành công

Ở phiên bản đầu, nhân viên có quyền
cập nhật giao thành công thủ công.

Khi chuyển sang GIAO_THANH_CONG:

- Backend kiểm tra trạng thái trước đó.
- Backend ghi nhận delivered_at.
- Backend lưu lịch sử chuyển trạng thái.
- Không cho cập nhật lại delivered_at tùy tiện.

Tích hợp tự động với đơn vị vận chuyển
là hướng mở rộng, chưa bắt buộc triển khai.

---

## 8. Chỉnh sửa đơn hàng

### 8.1. Nguyên tắc chung

Khách không trực tiếp chỉnh sửa đơn trên website.

Khách liên hệ cửa hàng.
Nhân viên xác minh yêu cầu và thao tác
theo quyền được cấp.

### 8.2. Trường được chỉnh sửa

- Họ tên người nhận.
- Số điện thoại.
- Địa chỉ giao hàng.
- Ghi chú.
- Sản phẩm.
- Biến thể.
- Số lượng.

Những thay đổi ảnh hưởng tổng tiền phải
được thông báo và có sự đồng ý của khách.

### 8.3. Chỉnh sửa khi CHO_XAC_NHAN

- Đơn chưa trừ tồn.
- Nhân viên được sửa nội dung hợp lệ.
- Backend tính lại tiền hàng và phí vận chuyển.
- Khi xác nhận, Backend kiểm tra tồn mới nhất.

### 8.4. Chỉnh sửa khi DANG_CHUAN_BI

Cho phép chỉnh sửa nếu hàng chưa được
bàn giao vận chuyển.

Do tồn kho đã trừ, Backend phải:

- Xác định chênh lệch số lượng.
- Kiểm tra điều kiện bán thêm nếu cần.
- Điều chỉnh tồn kho phù hợp.
- Tính lại tổng tiền.
- Lưu lịch sử thay đổi.

Các thao tác phải nhất quán trong giao dịch.

### 8.5. Khi không đủ tồn kho

Nếu chỉnh sửa làm phát sinh nhu cầu
vượt quá số lượng có thể bán:

- Từ chối thay đổi.
- Giữ nguyên đơn cũ.
- Không thay đổi tổng tiền.
- Không thay đổi tồn kho.
- Thông báo nhân viên liên hệ khách.

### 8.6. Khi đơn đã giao

Sau khi bàn giao vận chuyển, không
chỉnh sửa trực tiếp sản phẩm và số lượng.

Nhân viên phải làm việc với đơn vị vận chuyển
và xử lý theo quy trình thực tế.

---

## 9. Hủy đơn hàng

### 9.1. Yêu cầu hủy

Khách liên hệ cửa hàng để yêu cầu hủy.

Nhân viên phải:

1. Xác minh yêu cầu phù hợp.
2. Kiểm tra trạng thái đơn.
3. Kiểm tra điều kiện hủy.
4. Nhập lý do hủy bắt buộc.
5. Xác nhận thao tác.
6. Để Backend xử lý trạng thái và tồn kho.
7. Ghi lịch sử.

### 9.2. Hủy khi CHO_XAC_NHAN

- Chuyển sang DA_HUY.
- Không hoàn tồn do chưa trừ.
- Lưu lý do và người thao tác.

### 9.3. Hủy khi DANG_CHUAN_BI

Chỉ hủy theo luồng thông thường khi
hàng chưa được bàn giao vận chuyển.

Backend phải:

- Chuyển trạng thái sang DA_HUY.
- Hoàn số lượng tồn đã trừ.
- Không hoàn tồn nhiều lần.
- Ghi lịch sử và lý do.

Hủy đơn và hoàn tồn phải cùng giao dịch.

### 9.4. Yêu cầu hủy khi DANG_GIAO

Không chuyển trực tiếp sang DA_HUY
và không cộng lại tồn kho ngay.

Nhân viên liên hệ đơn vị vận chuyển
để phối hợp thu hồi hoặc hoàn hàng.

Chỉ xử lý tồn kho khi xác định rõ
kết quả thu hồi hàng.

### 9.5. Đơn đã hoàn tất

Đơn GIAO_THANH_CONG không được hủy
theo luồng thông thường.

Các nghiệp vụ trả hàng sau khi đã giao
thành công cần có đặc tả riêng nếu
được bổ sung vào phạm vi dự án.

---

## 10. Giao thất bại và hoàn hàng

### 10.1. Giao thất bại

Khi đơn đang giao nhưng không giao được:

- Chuyển sang GIAO_THAT_BAI.
- Lưu thời điểm giao thất bại.
- Ghi nhận lý do nếu có.
- Nhân viên liên hệ khách.
- Xác định giao lại hoặc hoàn hàng.

### 10.2. Thời hạn 72 giờ

Nhân viên có 72 giờ kể từ thời điểm
ghi nhận giao thất bại để cập nhật
hướng xử lý hợp lệ.

Nếu hết 72 giờ mà chưa có quyết định xử lý:

- Backend tự chuyển sang CHO_HOAN_HANG.
- Ghi nhận thay đổi do hệ thống thực hiện.
- Không tự động hoàn tồn kho.

Cơ chế thực hiện tác vụ định kỳ
sẽ được thiết kế tại Backend.

### 10.3. Hoàn hàng

Quy trình:

1. Xác định hàng cần thu hồi.
2. Chờ đơn vị vận chuyển trả hàng.
3. Nhân viên/kho xác nhận đã nhận.
4. Kiểm tra tình trạng hàng.
5. Phân loại hàng còn bán được hoặc không.
6. Chỉ cộng hàng đủ điều kiện vào tồn bán được.
7. Cập nhật lịch sử và kết thúc xử lý hoàn.

Không xem CHO_HOAN_HANG là
hàng đã thực tế trở về kho.

Không hoàn tồn theo số lượng dự kiến
nếu số lượng nhận thực tế khác nhau.

---

## 11. Phí vận chuyển (Mô hình Hybrid Geoapify)

### 11.1. Nơi xuất hàng

NutriDaLat sử dụng địa chỉ kho xuất phát cố định tại Hải Phòng.

Địa chỉ chi tiết và tọa độ địa lý của kho xuất phát sẽ được cấu hình trong hệ thống Backend khi có thông tin cơ sở chính thức. Mọi cự ly vận chuyển đường bộ đều được tính từ tọa độ kho Hải Phòng đến địa chỉ giao hàng của khách.

### 11.2. Mô hình vận chuyển Hybrid và chính sách tính cước

Hệ thống áp dụng mô hình vận chuyển Hybrid: ưu tiên xác định khoảng cách đường bộ thực tế bằng Geoapify API (Geocoding & Routing) kết hợp công thức phí cấu hình trong Backend; sử dụng biểu phí phân vùng dự phòng lưu trong PostgreSQL khi có sự cố kỹ thuật hoặc địa bàn cách trở.

#### 11.2.1. Công thức tính cước theo cự ly đường bộ (Geoapify Routing API)

Khi khách hàng nhập địa chỉ nhận hàng, hệ thống ưu tiên gọi Geoapify Geocoding API để định vị tọa độ và Geoapify Routing API để tính khoảng cách đường bộ thực tế ($\text{Distance}$ tính bằng km) từ kho Hải Phòng đến điểm nhận hàng.

Theo Quyết định D-13/M-04 ngày 13/11/2026 của Điều phối tổng, hệ thống chính thức phê duyệt Phương án A: **Tính phí vận chuyển phân bậc theo bước km**.

Công thức tính cước thô:
$$\text{FeeRaw} = P_{\text{base}} + \left\lceil \frac{\max(0, \text{Distance} - d_{\text{base}})}{\Delta d} \right\rceil \times P_{\text{step}}$$

Trong đó:
- $\text{Distance} \ge 0$: Khoảng cách đường bộ thực tế tính từ kho Hải Phòng đến địa chỉ nhận hàng (km).
- $d_{\text{base}} \ge 0$: Cự ly cơ sở (km), do Admin cấu hình.
- $\Delta d > 0$: Bước nhảy cự ly (km), do Admin cấu hình.
- $P_{\text{base}} \ge 0$: Mức cước cơ sở (VND) áp dụng cho khoảng cách $\le d_{\text{base}}$.
- $P_{\text{step}} \ge 0$: Đơn giá cước cho mỗi bước nhảy cự ly vượt cơ sở (VND/bước).
- $\text{FeeRaw}$: Mức cước tính toán thô theo công thức phân bậc.

*Ghi chú quyết định và phạm vi tham số (D-13/M-04):*
- Phương án tuyến tính liên tục theo km ($P_{\text{km}}$) không được lựa chọn cho phiên bản triển khai ban đầu theo Quyết định D-13/M-04 ngày 13/11/2026.
- Các giá trị cụ thể của các tham số cước ($d_{\text{base}}, \Delta d, P_{\text{base}}, P_{\text{step}}, P_{\text{cap}}$) tiếp tục ở trạng thái chờ quyết định vận hành/kinh doanh; tài liệu không tự ý đặt giá trị cứng.
- Tuyệt đối chưa sửa đổi cấu trúc bảng cơ sở dữ liệu DB-01 (28 bảng). Việc cập nhật DDL sẽ được thực hiện tại mốc DB-01 V1.3 sau khi tài liệu nghiệp vụ được nghiệm thu chính thức.

#### 11.2.2. Chính sách làm tròn tiền cước và mức cước trần

Nhằm thuận tiện cho việc thu tiền mặt COD và bảo vệ quyền lợi người mua ở cự ly xa, mức cước cuối cùng ($\text{FeeFinal}$) được áp dụng quy tắc làm tròn lên hàng nghìn VND gần nhất và bị khống chế bởi mức cước trần ($P_{\text{cap}}$):

$$\text{FeeFinal} = \min\left(\left\lceil \frac{\text{FeeRaw}}{1000} \right\rceil \times 1000, P_{\text{cap}}\right)$$

Trong đó:
- $\lceil \cdot \rceil$: Phép toán làm tròn trần (ceiling) lên bội số của 1.000 VND gần nhất (ví dụ: cước tính ra 24.350đ được làm tròn thành 25.000đ).
- $P_{\text{cap}}$: Mức phí trần tối đa (VND), do Admin cấu hình trong bảng phí. Ràng buộc cấu hình: $P_{\text{cap}} \ge P_{\text{base}}$ và $P_{\text{cap}}$ bắt buộc là bội số của 1.000 VND ($P_{\text{cap}} \pmod{1000} = 0$).

#### 11.2.3. Tuyến dự phòng (Fallback Zone Matrix)

Khi xảy ra các tình huống ngoại lệ về kỹ thuật hoặc địa lý:
- Dịch vụ Geoapify gặp sự cố (timeout quá 3000ms, HTTP 429 Too Many Requests, lỗi 5xx, hoặc cạn hạn mức 3.000 credits/ngày của gói miễn phí; lưu ý không mặc định 1 request = 1 credit).
- Địa chỉ nhận hàng nằm tại các huyện đảo, vùng hải đảo cách trở không có mạng lưới cầu đường bộ kết nối liên tục từ đất liền (Routing API không tìm thấy tuyến).

Backend tự động chuyển sang áp dụng Biểu phí phân vùng dự phòng (Fallback Zone Matrix) được lưu sẵn trong cơ sở dữ liệu PostgreSQL theo 3 cấp độ ưu tiên chuẩn hóa:
1. Quy tắc theo Phường/Xã / Huyện đảo cụ thể (`PHUONG_XA`).
2. Quy tắc theo Tỉnh/Thành phố (`TINH`).
3. Quy tắc theo Vùng địa lý tổng thể (`VUNG`: Nội thành Hải Phòng, Miền Bắc, Miền Trung, Miền Nam).
*(Chuẩn hóa hệ thống chỉ hỗ trợ 3 cấp fallback trên, tuyệt đối không bổ sung cấp QUAN_HUYEN vào thiết kế).*

**Dữ liệu tham khảo V2.0:** Các mức phí cố định trước đây:
- Hải Phòng: 15.000–20.000đ (dự kiến ngày hôm sau).
- Miền Bắc ngoài Hải Phòng: 25.000–30.000đ (dự kiến 2–3 ngày).
- Miền Trung và miền Nam: 35.000đ (dự kiến 4–5 ngày).

Các mức trên chỉ là số liệu tham khảo cho biểu phí dự phòng chưa chốt cấu hình chính thức, không phải mức cước cứng cố định của toàn hệ thống. Mức phí thực tế của biểu phí dự phòng phải được cấu hình thành số tiền cụ thể trong bảng phí.

#### 11.2.4. Trường hợp không thể xác định cước phí

Nếu địa chỉ không thể định vị được qua Geoapify và đồng thời không khớp với bất kỳ quy tắc phân vùng dự phòng hợp lệ nào trong cơ sở dữ liệu:
- Tuyệt đối KHÔNG tự động gán cước phí bằng 0 hoặc số tiền tùy tiện.
- KHÔNG tạo đơn COD khi chưa xác định được cước phí giao hàng (`don_hang.tong_cod` không được phép nhận giá trị `NULL`).
- Giao diện hướng dẫn khách hàng gửi form "Yêu cầu liên hệ" để nhân viên hỗ trợ khảo sát tuyến và báo cước thủ công. Yêu cầu liên hệ được lưu riêng, không phải là đơn hàng và không sinh mã đơn hàng.

### 11.3. Phân định dữ liệu cự ly theo chuẩn Geoapify

Đối chiếu theo chuẩn Geoapify Geocoding API (`result_type`, `rank.match_type`, `rank.confidence`), hệ thống phân định minh bạch 3 cấp độ kết quả:

1. **Cự ly cấp công trình/số nhà (`GEOAPIFY_PRECISE`):**
   - Khi Geocoding khớp cấp công trình hoặc số nhà cụ thể (`result_type = 'building'`).
   - Cự ly Routing API là khoảng cách đường bộ tới tọa độ công trình/thửa đất được nhận diện trên bản đồ; không gọi là chính xác tuyệt đối tới cửa nhà (vì phụ thuộc độ phân giải bản đồ số và điểm tiếp giáp mạng lưới đường bộ).
   - Kết quả định vị bắt buộc phải kiểm tra đối soát với danh mục đơn vị hành chính Việt Nam nội bộ (PostgreSQL).

2. **Cự ly ước tính cấp đường phố (`GEOAPIFY_STREET`):**
   - Khi Geocoding chỉ khớp đến trục đường phố (`result_type = 'street'`), không định vị được số nhà cụ thể.
   - Cự ly Routing API là khoảng cách ước tính tới trục đường. Giao diện hiển thị rõ nhãn "Cự ly ước tính theo tuyến đường", tuyệt đối không gọi đây là cự ly chính xác đến từng số nhà. Bắt buộc kiểm tra đối soát với danh mục hành chính nội bộ.

3. **Cự ly ước tính cấp tâm đơn vị hành chính (`GEOAPIFY_CENTROID`):**
   - Khi địa chỉ chi tiết không định vị được hoặc độ tin cậy thấp, hệ thống thực hiện Geocoding với tham số truy vấn `type=locality` kết hợp tên Phường/Xã và Tỉnh/Thành phố (tuyệt đối không dùng `result_type = 'locality'`).
   - Không mặc định `suburb` hoặc `district` tương ứng với Phường/Xã Việt Nam; bắt buộc kiểm tra đối soát với danh mục đơn vị hành chính nội bộ.
   - Cự ly Routing API là khoảng cách ước tính từ kho Hải Phòng tới tâm Phường/Xã. Giao diện hiển thị rõ nhãn "Cự ly ước tính theo tâm Phường/Xã".
   - **Xử lý khi không đối soát được:** Trường hợp kết quả Geocoding cấp hành chính không đối soát chính xác được với đơn vị Phường/Xã đã chọn (hoặc trả về phạm vi địa lý quá rộng/không xác định), hệ thống tuyệt đối KHÔNG sử dụng tọa độ centroid đó để tính khoảng cách; lập tức chuyển sang mức biểu phí phân vùng dự phòng hợp lệ (`TINH > VUNG`) hoặc chặn Checkout theo quy định nếu không có biểu phí fallback hợp lệ.

### 11.4. Cấu hình vận chuyển của Quản trị viên (Admin)

Admin có quyền quản lý cấu hình vận chuyển (`PHI_VAN_CHUYEN_CAU_HINH`):

- **Cấu hình công thức cự ly:** Tham số công thức phân bậc ($d_{\text{base}}, P_{\text{base}}, \Delta d, P_{\text{step}}, P_{\text{cap}}$) đã phê duyệt chính thức theo Quyết định D-13/M-04 (ràng buộc: $d_{\text{base}} \ge 0, \Delta d > 0, P_{\text{base}} \ge 0, P_{\text{step}} \ge 0, P_{\text{cap}} \ge P_{\text{base}}$ và $P_{\text{cap}}$ là bội số của 1.000 VND).
- **Cấu hình biểu phí phân vùng dự phòng:** Mức cước và số ngày ETA dự phòng theo 3 cấp địa bàn (`PHUONG_XA`, `TINH`, `VUNG`).
- **Tham số vận hành:** Bật/tắt cờ sử dụng Geoapify, thời hạn hiệu lực của báo giá tạm tính (Quote TTL, mặc định 15 phút, cấu hình được).
- **Danh mục hành chính nội bộ:** Dữ liệu địa chỉ sử dụng danh mục đơn vị hành chính Việt Nam hiện hành được lưu trữ tại cơ sở dữ liệu PostgreSQL Backend để chuẩn hóa địa chỉ và phục vụ đối soát định vị cũng như biểu phí dự phòng.

Hệ thống tích hợp Geoapify API bên ngoài cho bài toán tính cự ly đường bộ, không sử dụng Google Maps API nhằm tối ưu chi phí, và chưa tích hợp tự động hãng vận chuyển thứ ba trong giai đoạn đầu.

### 11.5. Quy trình báo giá tạm tính và thẩm định khi tạo đơn

1. **Giai đoạn Báo giá tạm tính (Pre-checkout):**
   - Khi khách hàng nhập địa chỉ trên trang Checkout, giao diện hiển thị thông báo minh bạch cho khách hàng về việc địa chỉ giao hàng được chuyển tiếp đến dịch vụ bản đồ bên thứ ba để xác định khoảng cách và tính cước vận chuyển, kèm thông tin attribution hợp lệ (Powered by Geoapify, dữ liệu bản đồ © OpenStreetMap contributors).
   - Backend tính cước và sinh mã `Quote Token` kèm thời hạn hiệu lực (TTL 15 phút, cấu hình được) ràng buộc với địa chỉ nhận và cấu hình biểu phí.
   - Frontend hiển thị rõ ràng: Tiền hàng, Phí vận chuyển, Tổng COD, Cự ly đường bộ (km), Nguồn cự ly (`GEOAPIFY_PRECISE`, `GEOAPIFY_STREET`, `GEOAPIFY_CENTROID`, hoặc `FALLBACK`), và Thời gian giao hàng dự kiến (ETA).

2. **Giai đoạn Đặt hàng (Checkout Submission):**
   - Khách hàng nhấn xác nhận đặt hàng, gửi kèm Quote Token lên Backend.
   - Backend thẩm định tính hợp lệ của Quote Token (chưa hết hạn TTL 15 phút, khớp chính xác địa chỉ nhận hàng). Nếu Quote Token hết hạn hoặc không khớp, Backend từ chối tạo đơn và yêu cầu tính lại cước.
   - Backend kiểm tra và tính toán lại toàn bộ đơn giá, thành tiền và cước phí vận chuyển để xác định lại tổng tiền COD thực tế:
     + Nếu tổng tiền COD tính lại (do biến động giá sản phẩm hoặc cước phí) cao hơn mức tổng COD mà khách đã xác nhận trên màn hình Checkout: Backend từ chối tạo đơn (HTTP 409 Conflict), trả về bảng chi tiết số tiền mới và yêu cầu khách hàng xác nhận lại; tuyệt đối không tự ý âm thầm tăng tổng COD của đơn hàng.
     + Nếu tổng tiền COD tính lại hợp lệ và khớp (hoặc khách đã đồng ý mức mới): Backend tạo đơn hàng ở trạng thái `CHO_XAC_NHAN`.

### 11.6. Thời gian giao hàng dự kiến (ETA)

Thời gian giao hàng dự kiến (ETA) là quy tắc vận hành độc lập theo cự ly và địa bàn (ví dụ: nội tỉnh/lân cận $\le 50$ km dự kiến 1–2 ngày; khu vực miền Bắc khác: 2–3 ngày; miền Trung và miền Nam: 3–5 ngày). Các mốc ngày này là dữ liệu tham khảo vận hành, chưa phải cam kết cố định.

Mốc tính ETA bắt đầu từ thời điểm nhân viên liên hệ xác nhận đơn thành công và đơn chuyển sang trạng thái `DANG_CHUAN_BI` (`confirmed_at`). Không tính từ thời điểm khách hàng vừa nhấn đặt hàng trên website.

Thời gian giao dự kiến hoàn toàn độc lập với thời gian lái xe lý thuyết (duration) trả về từ Geoapify Routing API.

### 11.7. Lưu trữ và snapshot phí vận chuyển vào đơn hàng

Khi đơn hàng được tạo thành công ở trạng thái `CHO_XAC_NHAN`:

- Hệ thống thực hiện snapshot cố định toàn bộ thông tin vận chuyển vào bản ghi đơn hàng:
  + Mức phí vận chuyển áp dụng (`phi_van_chuyen`).
  + Khoảng cách đường bộ (`khoang_cach_km`, ghi nhận NULL nếu dùng biểu phí phân vùng dự phòng).
  + Phương thức tính cước (`phuong_thuc_tinh_phi`: `GEOAPIFY_KM` hoặc `FALLBACK_ZONE`).
  + Nguồn khoảng cách (`nguon_khoang_cach`: `GEOAPIFY_PRECISE`, `GEOAPIFY_STREET`, `GEOAPIFY_CENTROID`, hoặc `FALLBACK`).
  + Số ngày giao hàng dự kiến (`so_ngay_giao_du_kien`).
- **Lưu ý thiết kế:** Các tên trường snapshot trên là thuộc tính dữ liệu nghiệp vụ, không phải là tuyên bố schema DDL của DB-01 đã đổi cột.
- Khi Admin thay đổi bảng phí hoặc công thức cự ly trong tương lai, toàn bộ đơn hàng đã tạo trước đó giữ nguyên mức phí và dữ liệu snapshot lịch sử, tuyệt đối không bị cập nhật lại.
- Nếu nhân viên chỉnh sửa địa chỉ giao hàng trước khi bàn giao theo yêu cầu của khách, Backend bắt buộc tính lại cước phí và phải có sự đồng ý của khách hàng trước khi lưu cập nhật.

---

## 12. Nhận xét sản phẩm

### 12.1. Điều kiện gửi nhận xét

Khách chỉ được gửi nhận xét khi:

- Đơn đã GIAO_THANH_CONG.
- Đã có delivered_at hợp lệ.
- Có quyền truy cập và gửi nhận xét hợp lệ.
- Sản phẩm thuộc dòng chi tiết đơn.
- Dòng đơn đó chưa có nhận xét.
- Vẫn còn trong thời hạn 24 giờ.

Điều kiện thời gian:

delivered_at <= now < delivered_at + 24 giờ

Backend chịu trách nhiệm kiểm tra.

### 12.2. Nội dung nhận xét

Mỗi nhận xét gồm:

- Nội dung văn bản: bắt buộc.
- Hình ảnh: không bắt buộc.
- Tối đa 3 hình ảnh.
- Không sử dụng đánh giá sao.

Mỗi dòng chi tiết đơn hàng chỉ được
gửi một nhận xét.

### 12.3. Hiển thị trên Frontend

Trước khi giao thành công:

- Trang QR chỉ hiển thị chi tiết đơn.
- Không có nút Viết nhận xét.

Sau khi giao thành công:

- Backend bắt đầu tính thời hạn 24 giờ.
- Khi khách mở hoặc tải lại trang chi tiết,
  Frontend có thể hiển thị nút Viết nhận xét
  cho dòng sản phẩm đủ điều kiện.
- Không cần hiển thị tiến trình giao hàng.

Hết thời hạn hoặc đã nhận xét:

- Không cho gửi nhận xét mới.

### 12.4. Kiểm duyệt

Nhận xét mới có trạng thái CHO_DUYET.

Admin có quyền:

- Xem nội dung và ảnh.
- Duyệt để hiển thị công khai.
- Từ chối nếu vi phạm quy định.
- Ghi nhận quyết định kiểm duyệt.

Admin không tự ý sửa ý kiến của khách.

Nhận xét bị từ chối vẫn được xem là
đã sử dụng quyền gửi một lần của dòng đơn,
trừ khi có chính sách xử lý khác được phê duyệt.

---

## 13. Phân quyền và bảo mật

### 13.1. Phân quyền

- Khách sử dụng chức năng mua hàng công khai.
- Nhân viên phải đăng nhập để xử lý đơn.
- Nhân viên chỉ thao tác theo quyền được cấp.
- Admin quản lý phân quyền nội bộ.
- Backend kiểm tra mọi quyền quản trị.

Ẩn nút trên Frontend không thay thế
kiểm tra quyền ở Backend.

### 13.2. Bảo vệ dữ liệu đơn hàng

Mã đơn hàng chỉ là mã định danh nghiệp vụ.

Không dùng mã đơn tuần tự làm bí mật
cấp quyền xem dữ liệu đơn hàng.

Liên kết truy cập từ QR cần sử dụng
cơ chế cấp quyền có khả năng kiểm tra,
giới hạn và thu hồi phù hợp.

Dữ liệu localStorage có thể bị đọc hoặc sửa
tại trình duyệt, nên không được xem
là nguồn xác thực đáng tin cậy.

### 13.3. Quyền nhận xét

Có quyền mở Bill không tự động chứng minh
người đang truy cập chính là người mua.

Cần thiết kế cơ chế cấp quyền nhận xét phù hợp
với mô hình không tài khoản và QR.

Không tự động cấp quyền nhận xét chỉ vì
Frontend hiển thị nút tương ứng.

### 13.4. Lịch sử và nhật ký

Các nghiệp vụ cần lưu lịch sử:

- Tạo đơn.
- Chỉnh sửa đơn.
- Xác nhận đơn.
- Hủy đơn và lý do.
- Thay đổi trạng thái.
- Điều chỉnh tồn kho.
- Giao thành công.
- Giao thất bại và hoàn hàng.
- Cấp lại hoặc thu hồi quyền truy cập khi áp dụng.

Không ghi dữ liệu bí mật hoặc mã truy cập
nhạy cảm vào nhật ký không cần thiết.

---

## 14. Các trường hợp kiểm thử dự kiến

| Mã | Tình huống | Kết quả mong đợi |
|---|---|---|
| TC-SALE-001 | Khách đặt COD hợp lệ | Tạo CHO_XAC_NHAN |
| TC-SALE-002 | Khách chọn Không lưu Bill | Đơn vẫn được giữ |
| TC-SALE-003 | Khách chọn Lưu | Tải ảnh Bill có QR |
| TC-SALE-004 | Biến thể tồn bằng 10 | Không cho đặt mới |
| TC-SALE-005 | Biến thể tồn bằng 11 | Cho phép đặt hợp lệ |
| TC-SALE-006 | Đặt khi tồn 15, số lượng 8 | Ghi nhận đơn chờ |
| TC-SALE-007 | Nhân viên xác nhận đơn 8, tồn 15 | Trừ còn 7 |
| TC-SALE-008 | Xác nhận khi tồn đã còn 8 | Từ chối, giữ đơn chờ |
| TC-SALE-009 | Hai nhân viên xác nhận cùng lúc | Không bán vượt tồn |
| TC-SALE-010 | Đơn quá 24 giờ chưa xác nhận | Đánh dấu cần xử lý |
| TC-SALE-011 | Sửa đơn không đủ tồn | Giữ nguyên đơn cũ |
| TC-SALE-012 | Hủy đơn chưa xác nhận | Không hoàn tồn |
| TC-SALE-013 | Hủy đơn đang chuẩn bị | Hoàn tồn đúng một lần |
| TC-SALE-014 | Hủy không nhập lý do | Từ chối |
| TC-SALE-015 | Yêu cầu hủy khi đang giao | Quy trình hoàn hàng |
| TC-SALE-016 | Giao thất bại quá 72 giờ | Chuyển CHO_HOAN_HANG |
| TC-SALE-017 | Chờ hoàn hàng | Chưa tự cộng tồn |
| TC-SALE-018 | Nhận hàng hoàn đạt điều kiện | Cộng tồn đúng số lượng |
| TC-SALE-019 | Nhận hàng hoàn không đạt | Không cộng tồn bán được |
| TC-SALE-020 | Quét QR hợp lệ | Mở đúng đơn |
| TC-SALE-021 | Truy cập đơn không có quyền | Từ chối |
| TC-SALE-022 | Đơn chưa giao, gửi nhận xét | Từ chối |
| TC-SALE-023 | Nhận xét sau 24 giờ | Từ chối |
| TC-SALE-024 | Gửi nhận xét lần thứ hai | Từ chối |
| TC-SALE-025 | Nhận xét không có nội dung | Từ chối |
| TC-SALE-026 | Nhận xét quá 3 ảnh | Từ chối |
| TC-SALE-027 | Nhận xét chưa duyệt | Không hiển thị công khai |
| TC-SALE-028 | Khách gửi lặp yêu cầu đặt | Không tạo đơn trùng ngoài ý muốn |
| TC-SALE-029 | Đơn có địa chỉ hợp lệ tại Hải Phòng | Tính cước theo mô hình Hybrid (ưu tiên cự ly Km Geoapify, fallback biểu phí Hải Phòng), snapshot cố định vào đơn hàng |
| TC-SALE-030 | Admin sửa bảng phí | Không thay đổi phí đơn cũ |

### 14.2. Các trường hợp kiểm thử vận chuyển Hybrid (CR-SHIP-01)

| Mã | Tình huống kiểm thử | Kết quả mong đợi |
|---|---|---|
| TC-SHIP-01 | Geocoding khớp cấp công trình/số nhà (`result_type = 'building'`) | Tính cự ly đường bộ qua Routing API tới tọa độ công trình (không gọi là chính xác tuyệt đối tới cửa nhà); đối soát danh mục hành chính nội bộ; áp dụng công thức cước phân bậc theo bước km đã phê duyệt chính thức (Quyết định D-13/M-04); snapshot `phuong_thuc_tinh_phi = GEOAPIFY_KM` và `nguon_khoang_cach = GEOAPIFY_PRECISE` |
| TC-SHIP-02 | Geocoding chỉ khớp cấp đường phố (`result_type = 'street'`) | Tính cự ly ước tính tới trục đường qua Routing API; giao diện hiển thị nhãn ước tính cấp đường (không khẳng định chính xác tới số nhà); đối soát danh mục hành chính nội bộ; snapshot `nguon_khoang_cach = GEOAPIFY_STREET` |
| TC-SHIP-03 | Địa chỉ chi tiết không định vị được, fallback Geocoding với tham số `type=locality` kết hợp tên xã/tỉnh (không dùng `result_type = 'locality'`) | Không mặc định suburb/district là phường/xã, đối soát danh mục nội bộ. Nếu khớp: tính cự ly tới tâm Phường/Xã; hiển thị nhãn ước tính cấp tâm xã; snapshot `nguon_khoang_cach = GEOAPIFY_CENTROID`. Nếu KHÔNG đối soát được: không dùng cự ly centroid này, tự động chuyển biểu phí fallback cấp Tỉnh/Vùng (`TINH > VUNG`) hoặc chặn tạo đơn COD theo TC-SHIP-09 |
| TC-SHIP-04 | Địa chỉ hải đảo không có tuyến đường bộ liên tục | Routing API báo không có tuyến; tự động fallback sang Biểu phí dự phòng theo thứ tự `PHUONG_XA > TINH > VUNG`; snapshot `phuong_thuc_tinh_phi = FALLBACK_ZONE`, `khoang_cach_km = NULL` |
| TC-SHIP-05 | Geoapify gặp sự cố (Kịch bản giả lập: Timeout > 3000ms, HTTP 429/5xx, cạn quota 3.000 credits/ngày) | Tự động chuyển trong suốt sang Biểu phí dự phòng hợp lệ theo 3 cấp (`PHUONG_XA > TINH > VUNG`); đơn hàng tạo thành công bình thường; ghi log cảnh báo sự cố. Nếu không có biểu phí hợp lệ thì chặn COD theo TC-SHIP-09 |
| TC-SHIP-06 | Kiểm thử công thức phân bậc theo bước km (D-13/M-04), các điểm biên và mức cước trần $P_{\text{cap}}$ | Thử nghiệm các trường hợp biên: (1) Cự ly trong cự ly cơ sở $\text{Distance} \le d_{\text{base}} \implies \text{FeeRaw} = P_{\text{base}}$; (2) Biên bước nhảy: tại đúng mốc $\text{Distance} = d_{\text{base}} + k \times \Delta d \implies$ số bước là $k$, khi vượt mốc $\text{Distance} = d_{\text{base}} + k \times \Delta d + \epsilon \implies$ số bước nhảy $\lceil \dots \rceil$ tự động tăng lên $k + 1$; (3) Cước thô lẻ được làm tròn lên bội số 1.000 VND gần nhất ($\lceil \text{FeeRaw}/1000 \rceil \times 1000$); (4) Cự ly rất xa được khống chế không vượt quá mức phí trần $P_{\text{cap}}$ theo công thức $\text{FeeFinal} = \min(\lceil \text{FeeRaw}/1000 \rceil \times 1000, P_{\text{cap}})$; tham số cấu hình đảm bảo $d_{\text{base}} \ge 0, \Delta d > 0, P_{\text{base}} \ge 0, P_{\text{step}} \ge 0, P_{\text{cap}} \ge P_{\text{base}}$ và $P_{\text{cap}}$ là bội số của 1.000 VND |
| TC-SHIP-07 | Kiểm tra thời hạn hiệu lực của Quote Token (TTL 15 phút) | Đặt hàng trong 15 phút được chấp nhận; đặt hàng sau 15 phút bị từ chối và yêu cầu tính lại cước |
| TC-SHIP-08 | Thẩm định lại đơn hàng khi Checkout và tổng COD tăng | Mức phí vận chuyển hoặc đơn giá sản phẩm tính lại tại Backend làm tổng COD cao hơn mức hiển thị trên màn hình: Backend từ chối tạo đơn (HTTP 409 Conflict), trả về bảng chi tiết số tiền mới (tiền hàng, phí ship, tổng COD mới) và yêu cầu khách xác nhận lại; tuyệt đối không tự ý âm thầm tăng tổng COD |
| TC-SHIP-09 | Địa bàn không định vị được và không có biểu phí dự phòng | Chặn tạo đơn COD (không cho phép `tong_cod = NULL`); hiển thị hướng dẫn khách gửi form yêu cầu liên hệ để nhân viên hỗ trợ; yêu cầu liên hệ không phải đơn hàng |
| TC-SHIP-10 | Tính bất biến của snapshot vận chuyển | Admin thay đổi công thức cước hoặc bảng phí dự phòng; thông tin cước và cự ly của đơn hàng cũ vẫn giữ nguyên vẹn |
| TC-SEC-014 | Tối thiểu hóa dữ liệu và nghĩa vụ thông báo/attribution khi gọi Geoapify (SEC-014) | Payload gửi sang Geoapify Geocoding chỉ bao gồm dữ liệu địa chỉ tối thiểu cần thiết để định vị địa lý (số nhà, đường, phường/xã, tỉnh/thành theo mức độ cần thiết); tuyệt đối không gửi kèm họ tên khách hàng, SĐT, email, ghi chú giao hàng, mã đơn hàng hay PII không cần thiết khác ngoài dữ liệu địa chỉ phục vụ định vị; xác minh Backend không log PII/dữ liệu nhạy cảm ra bên thứ ba; kiểm tra giao diện hiển thị thông báo xử lý địa chỉ qua bên thứ ba và thông tin attribution hợp lệ (Powered by Geoapify, © OpenStreetMap contributors) |

Các test case trên là kế hoạch kiểm thử.

Chưa có kết quả chạy thử Backend,
Frontend hoặc Database thực tế.

---

## 15. Những chi tiết kỹ thuật cần thiết kế tiếp

Các nghiệp vụ chính đã được thống nhất,
nhưng những nội dung dưới đây cần được
quy định rõ trong giai đoạn thiết kế:

1. Cơ chế cấp, lưu và thu hồi quyền truy cập QR.
2. Cách xử lý an toàn khi lưu liên kết trên trình duyệt.
3. Quy trình xác minh khách khi cấp lại Bill.
4. Cơ chế kiểm soát quyền gửi nhận xét không tài khoản.
5. Cách lưu trữ và kiểm tra ảnh nhận xét.
6. Giao dịch tồn kho và kiểm soát đồng thời.
7. Cách ghi nhận điều chỉnh đơn và chênh lệch tồn.
8. Bộ dữ liệu đơn vị hành chính Việt Nam hiện hành.
9. Cấu hình mức phí cụ thể theo địa bàn.
10. Tác vụ xử lý đơn quá hạn 24 giờ và 72 giờ.
11. Cơ chế chống tạo đơn trùng.
12. Cách lưu lịch sử trạng thái và nhật ký thao tác.

Các chi tiết này không được tự coi là
đã triển khai chỉ vì đã được nêu trong tài liệu.

---

## 16. Các chức năng không thuộc phạm vi hiện tại

- Đăng ký hoặc đăng nhập tài khoản khách hàng.
- Thanh toán trực tuyến.
- Tra cứu công khai toàn bộ đơn bằng tên/SĐT.
- OTP SMS.
- Tích hợp Google Maps API (hệ thống sử dụng Geoapify API để tối ưu chi phí).
- Tự động đẩy vận đơn sang API của hãng vận chuyển bên thứ ba (GHN, GHTK, Viettel Post...) trong giai đoạn đầu; việc giao vận do cửa hàng tự điều phối hoặc liên hệ đơn vị chuyển phát.
- Lưu biểu mẫu giao hàng cho lần mua tiếp theo.
- Đánh giá sản phẩm bằng sao.
- Tạo Bill PDF.
- Cho khách tự thay đổi trạng thái hoặc hủy đơn.

Những nội dung ngoài phạm vi chỉ được bổ sung
sau khi nhóm phê duyệt yêu cầu thay đổi.

---

## 17. Trạng thái triển khai

**Nghiệp vụ bán hàng V2.1 (REV2):** Đã tích hợp CR-SHIP-01 (Mô hình vận chuyển Hybrid Geoapify) và được hiệu chỉnh toàn diện theo các yêu cầu rà soát của Điều phối tổng (Chat 00), đang chờ nghiệm thu tài liệu chính thức.

**Thiết kế Database (DB-01):** Bộ tài liệu thiết kế 28 bảng đang được Điều phối tổng rà soát song song, chưa nghiệm thu chính thức và chưa bàn giao DDL cuối cùng.

**Backend / Frontend / Migration:** Chưa triển khai mã nguồn mới và chưa tích hợp API Geoapify trong source code thực tế.

**Kiểm thử:** Đã lập kế hoạch các trường hợp kiểm thử nghiệp vụ (TC-SALE-001 đến TC-SALE-030, TC-SHIP-01 đến TC-SHIP-10 và TC-SEC-014), chưa thực hiện trên môi trường chạy thật.

Không được sử dụng tài liệu này làm bằng chứng
rằng chức năng đã được lập trình hoặc kiểm thử.

---

## LỊCH SỬ CẬP NHẬT

| Phiên bản | Nội dung | Trạng thái |
|---|---|---|
| 2.0 | Đồng bộ quy trình bán hàng và quản lý tồn kho theo thiết kế V2.0 | Đã phê duyệt nội dung |
| 2.1 | Hiệu chỉnh Mục 11 theo mô hình vận chuyển Hybrid Geoapify (CR-SHIP-01), làm rõ công thức làm tròn và phí trần, chuẩn hóa schema kết quả địa lý, xóa các ràng buộc ngoài phạm vi mâu thuẫn, hiệu chỉnh TC-SALE-029 và bổ sung TC-SHIP-01 đến TC-SHIP-10 | Dự thảo chờ nghiệm thu |
| 2.1 (REV2) | Hiệu chỉnh REV2 theo yêu cầu review Chat 00 và đồng bộ Quyết định D-13/M-04 ngày 13/11/2026: Phê duyệt chính thức Phương án A — tính cước phân bậc theo bước km, loại bỏ phương án tuyến tính khỏi đặc tả triển khai ban đầu; chuẩn hóa test case biên TC-SHIP-01 và TC-SHIP-06; bổ sung bước lấy báo giá tạm tính, Quote Token (TTL 15 phút), chặn tạo đơn COD khi thiếu phí, thẩm định lại tổng tiền COD (tiền hàng + phí ship) và xử lý HTTP 409 Conflict vào luồng chính Mục 3.1 và điều kiện tạo đơn Mục 3.2; bổ sung quy tắc xử lý khi Geocoding cấp hành chính không đối soát được Phường/Xã nội bộ (chuyển fallback hoặc chặn tạo đơn); hoàn thiện Mục 11.5 và SEC-014/TC-SEC-014 (tối thiểu hóa dữ liệu chỉ gửi địa chỉ tối thiểu, không gửi họ tên, SĐT, email, ghi chú, mã đơn hay PII không cần thiết; khôi phục nghĩa vụ thông báo xử lý địa chỉ và attribution Powered by Geoapify, © OpenStreetMap contributors); chuẩn hóa TC-SHIP-08 bao phủ thay đổi tổng tiền COD. | Dự thảo hoàn thiện chờ nghiệm thu |
