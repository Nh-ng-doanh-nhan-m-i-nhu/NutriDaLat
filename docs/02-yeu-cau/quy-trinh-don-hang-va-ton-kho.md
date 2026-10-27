
# NUTRIDALAT - QUY TRÌNH BÁN HÀNG VÀ QUẢN LÝ TỒN KHO

**Phiên bản nghiệp vụ:** 2.0  
**Trạng thái:** Nghiệp vụ đã được phê duyệt, chờ tích hợp tài liệu  
**Dự án:** Website thương mại điện tử NutriDaLat  
**Thương hiệu:** NutriDaLat  
**Slogan:** Tinh hoa Đà Lạt trong từng món quà  
**Phương thức thanh toán:** COD  
**Tài liệu liên quan:** SRS, ma trận chức năng và phân quyền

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
5. Khách nhập thông tin giao hàng.
6. Hệ thống tính phí vận chuyển.
7. Hệ thống hiển thị tổng tiền COD.
8. Khách kiểm tra lại thông tin đơn.
9. Khách nhấn xác nhận đặt hàng.
10. Backend kiểm tra dữ liệu đầu vào.
11. Backend kiểm tra sản phẩm và tồn kho hiện tại.
12. Backend tính giá và tổng tiền.
13. Backend tạo đơn ở trạng thái CHO_XAC_NHAN.
14. Backend lưu chi tiết đơn hàng.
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
- Số lượng đặt là số nguyên dương.
- Số lượng đặt không vượt tồn kho hiện tại.
- Thông tin giao hàng hợp lệ.
- Có phí vận chuyển xác định được.
- Khách đã xác nhận tổng tiền COD.

Backend phải tính lại giá, số lượng hợp lệ,
phí vận chuyển và tổng tiền trước khi lưu đơn.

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

## 11. Phí vận chuyển

### 11.1. Nơi xuất hàng

NutriDaLat sử dụng địa chỉ kho xuất phát
tại Hải Phòng.

Địa chỉ cụ thể của kho sẽ được cấu hình
khi có thông tin chính thức.

### 11.2. Chính sách khu vực

| Khu vực | Mức phí | Dự kiến |
|---|---|---|
| Hải Phòng | 15.000–20.000đ | Ngày hôm sau |
| Miền Bắc ngoài Hải Phòng | 25.000–30.000đ | 2–3 ngày |
| Miền Trung và miền Nam | 35.000đ | 4–5 ngày |

Mức phí thực tế phải được xác định thành
một số tiền cụ thể theo địa bàn.

### 11.3. Cấu hình vận chuyển

Admin cấu hình:

- Khu vực giao hàng.
- Mức phí áp dụng.
- Thời gian giao dự kiến.
- Ngoại lệ theo tỉnh/thành hoặc phường/xã nếu cần.

Dữ liệu địa chỉ sử dụng danh mục đơn vị
hành chính Việt Nam hiện hành.

Danh mục được quản lý tại Backend/PostgreSQL.

Không phụ thuộc API địa chỉ bên ngoài.
Không sử dụng Google Maps API.
Không tính phí vận chuyển theo km.

### 11.4. Thời gian giao dự kiến

Thời gian giao được tính từ khi nhân viên
xác nhận đơn và chuyển sang DANG_CHUAN_BI.

Không tính từ thời điểm khách nhấn đặt hàng.

Thời gian giao chỉ là ước tính,
không phải cam kết tuyệt đối.

### 11.5. Lưu phí vận chuyển

Trước khi khách xác nhận đặt hàng:

- Backend tính phí.
- Frontend hiển thị phí và tổng COD.

Khi đơn được tạo:

- Lưu mức phí đã áp dụng.
- Lưu thông tin địa bàn giao hàng.
- Giữ nguyên dữ liệu lịch sử của đơn.

Khi Admin thay đổi cấu hình,
không tự động sửa phí của các đơn cũ.

Nếu địa chỉ đơn hàng thay đổi,
Backend tính lại phí và cần có
sự đồng ý của khách trước khi lưu.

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
| TC-SALE-029 | Đơn có địa chỉ Hải Phòng | Áp dụng phí cấu hình Hải Phòng |
| TC-SALE-030 | Admin sửa bảng phí | Không thay đổi phí đơn cũ |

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
- Tính vận chuyển theo km.
- Tích hợp Google Maps API.
- API địa chỉ hành chính bên ngoài.
- Lưu biểu mẫu giao hàng cho lần mua tiếp theo.
- Đánh giá sản phẩm bằng sao.
- Tạo Bill PDF.
- Cho khách tự thay đổi trạng thái hoặc hủy đơn.
- Tích hợp tự động hãng vận chuyển trong giai đoạn đầu.

Những nội dung ngoài phạm vi chỉ được bổ sung
sau khi nhóm phê duyệt yêu cầu thay đổi.

---

## 17. Trạng thái triển khai

**Nghiệp vụ bán hàng V2.0:** Đã được phê duyệt.

**Tài liệu:** Đang trong quá trình đồng bộ GitHub.

**Database:** Chưa thiết kế chính thức.

**Backend:** Chưa triển khai trong source mới.

**Frontend:** Chưa triển khai trong source mới.

**Kiểm thử:** Chưa thực hiện trên hệ thống mới.

Không được sử dụng tài liệu này làm bằng chứng
rằng chức năng đã được lập trình hoặc kiểm thử.
