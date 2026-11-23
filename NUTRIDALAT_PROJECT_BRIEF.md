# NutriDaLat — Hồ sơ bàn giao dự án cho Google Antigravity

**Ngày bàn giao:** 18/11/2026  
**Chủ dự án:** nhóm 5 sinh viên  
**Cách làm mới:** làm việc trực tiếp với Google Antigravity Agent, không sử dụng ChatGPT–Antigravity Bridge.

## 1. Tầm nhìn, phạm vi và thương hiệu

**NutriDaLat** là website thương mại điện tử bán **đặc sản Đà Lạt đóng gói**, hướng tới hệ thống triển khai thật, có bảo mật, quản trị và dữ liệu nhất quán. Dòng mô tả thương hiệu là **“Quà tặng & Đặc sản Đà Lạt”**. Slogan là **“Cao nguyên trong từng món quà”**. Phạm vi danh mục sản phẩm theo danh sách dưới đây, không có danh mục hộp quà. Xem [quy chuẩn logo website](docs/06-giao-dien/logo-website.md) để chọn đúng tệp.

**Năm nhóm sản phẩm chính thức:** (1) Trà Đà Lạt; (2) Cà phê Cầu Đất và các dòng cà phê; (3) Matcha và sản phẩm liên quan; (4) Trái cây sấy, hồng treo gió và mứt; (5) Hạt dinh dưỡng như mắc ca và hạt điều.

Màu giao diện: xanh thông `#244F38`, xanh đậm `#193B29`, kem `#F8F5EC`, nâu trà `#A97A48`, chữ `#252A27`, chữ phụ `#66736B`, viền `#E5E8DF`, trắng `#FFFFFF`. Font: **Be Vietnam Pro**. Phong cách tự nhiên, tinh tế, hiện đại, đậm bản sắc Đà Lạt. Thiết kế responsive thực sự cho mobile/tablet/desktop. Logo/ảnh sản phẩm phải có bản quyền hoặc được chủ dự án cung cấp; không mặc nhiên tái sử dụng các file prototype cũ.

## 2. Người dùng và nghiệp vụ

### Khách hàng (không cần tài khoản)
- Xem danh mục, tìm kiếm không dấu tiếng Việt, lọc, sắp xếp, phân trang, xem sản phẩm/biến thể/tồn kho.
- Giỏ hàng; nhập thông tin người nhận; xem phí vận chuyển và tổng tiền; **đặt COD không bắt buộc đăng ký/đăng nhập**.
- Chọn có lưu ảnh Bill về thiết bị hay không; không lưu lại biểu mẫu giao hàng cho lần mua sau (FR-012/FR-014); tham chiếu truy cập đơn được giữ an toàn trên trình duyệt.
- Xem Bill/QR, tra cứu đúng đơn hàng sau **xác minh quyền truy cập phù hợp**. Mã đơn, QR hoặc localStorage không tự chứng minh danh tính.
- Liên hệ, gửi nhận xét khi đã giao thành công và xác minh người mua. **Mỗi dòng sản phẩm/đơn tối đa một nhận xét; chỉ trong 24 giờ** theo `delivered_at <= now < delivered_at + 24 giờ`; backend thực thi điều kiện.

### Nhân viên
Đăng nhập/đăng xuất; quản lý thông tin cá nhân, danh mục, sản phẩm/biến thể, đơn hàng, liên hệ theo quyền được cấp; không tự mặc định có quyền admin.

### Admin
Quản lý người dùng nội bộ và RBAC; sản phẩm, đơn hàng, nội dung CMS, banner/trang chủ, nhận xét, liên hệ, báo cáo và nhật ký hoạt động.

### Nghiệp vụ tồn kho và vận chuyển
- Theo quy trình V2.1 REV2, đơn COD mới ở trạng thái chờ xác nhận; **chỉ trừ tồn kho khi nhân viên xác nhận đơn thành công**, không trừ khi khách chỉ đặt hàng.
- Backend phải kiểm tra lại đơn giá, tồn kho, tính phí, quyền và trạng thái; không tin dữ liệu frontend.
- Quy tắc tình trạng bán dự kiến BR-011: biến thể tồn `> 10` cho phép mua, `<= 10` tạm hết (đối chiếu tài liệu gốc trước triển khai).
- Mô hình vận chuyển nghiệp vụ: Hybrid Geoapify, cước `KM_STEP` và dự phòng `FALLBACK_ZONE`; token báo giá signed HMAC-SHA256 TTL 15 phút theo DB-D13/D14/D15 **đã duyệt có phạm vi/điều kiện**, xem hồ sơ gốc để biết chi tiết.
- Hủy/hoàn/thu hồi và các tác vụ đồng thời phải chống trừ tồn/hoàn tồn lặp; xem DB-T01..DB-T29.

## 3. Công nghệ và kiến trúc chốt

| Tầng | Công nghệ |
|---|---|
| Frontend | Vue 3 + Vite + JavaScript + Vue Router + Pinia + Bootstrap 5 + Lucide Vue Next + CSS + Be Vietnam Pro |
| Backend | Java 21 + Spring Boot + Spring Security + Spring Data JPA/Hibernate + Maven + REST API |
| Database | PostgreSQL (Supabase về sau), Flyway migrations |
| Quản lý source | Git, GitHub, feature branches, Pull Request, code review |

Sơ đồ: `Vue 3 -> HTTPS/REST -> Spring Boot -> PostgreSQL`. Frontend không nhận secret database; quyền truy cập và logic kinh doanh ở backend. Chatbot giai đoạn đầu là câu hỏi mẫu, AI chỉ là phần mở rộng.

## 4. Tài liệu đã có và trạng thái thật

**GitHub private:** `Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat`. Giữ nguyên repository và lịch sử/nhánh hiện có; `develop` là nguồn tài liệu chính ở thời điểm bàn giao.

Đường dẫn cần đọc trong workspace:

1. `docs/02-yeu-cau/srs-nutridalat.md` — **V2.1 REV2, DRAFT**, bộ yêu cầu FR/BR/NFR/SEC/AC.
2. `docs/02-yeu-cau/ma-tran-chuc-nang.md` — **V2.1 REV2, DRAFT**, ma trận chức năng/phân quyền.
3. `docs/02-yeu-cau/quy-trinh-don-hang-va-ton-kho.md` — **V2.1 REV2, DRAFT**.
4. `docs/04-database/erd-nutridalat.md` — **ERD V1.3, 28 bảng/41 quan hệ, DRAFT chờ nghiệm thu**.
5. `docs/04-database/tu-dien-du-lieu-v1.md` — **từ điển V1.3, DRAFT**.
6. `docs/04-database/quyet-dinh-thiet-ke-db.md` — quyết định thiết kế, trạng thái từng mục.
7. `docs/04-database/ma-tran-toan-ven-va-kiem-thu.md` — kiểm thử logic DB-T01..DB-T29 (chưa phải kết quả PostgreSQL chạy thật).

**Quyết định hiện có**: D-06 chốt nguyên tắc mỗi đơn tối đa một phiếu hoàn tổng hợp; DB-D13 phê duyệt kiến trúc; DB-D14/DB-D15 phê duyệt có điều kiện. **D-01..D-05 và D-07..D-12 chưa chốt**, phải trình chủ dự án trước khi cài vào schema/backend.

**Phân biệt chứng cứ:** Source frontend trên nhánh GitHub cũ và worktree local từng phát triển nhiều thành phần UI, nhưng chủ dự án chủ động chọn **xây source mới từ đầu**. Không được xem source cũ là source chính. Bản Flyway `V1__initial_schema.sql` đã từng tồn tại cục bộ nhưng **không được kiểm chứng nằm trên `develop` remote**; nếu cần tham khảo phải lấy sau khi đối chiếu/duyệt, không thực thi lên Supabase thật. Backend trong `develop` có bộ khung `NutriDatLat` cũ, không coi là kiến trúc đã hoàn thiện.

## 5. Tiêu chí chất lượng bắt buộc

- Thiết kế ERD, SRS, UML, API docs, test plan/test cases, nhật ký phát triển, hướng dẫn triển khai và báo cáo đồ án.
- Validation frontend và backend; kiểm tra giá/tồn kho backend, transaction chống race condition, idempotency khi được duyệt; xác thực, RBAC, logging, không lộ PII.
- Test thực thi thật (không tạo log giả), review diff, commit trung thực; giữ bằng chứng để bảo vệ đồ án.
- Responsive, khả năng truy cập, UI nhất quán, ảnh/logo hợp pháp; tránh tuyên bố chứng nhận (OCOP, hữu cơ, chữa bệnh) nếu không có chứng cứ.
- Triển khai từng phần nhỏ, có kết quả chạy/kiểm thử rồi mới chuyển bước.

## 6. Mục tiêu của lần bắt đầu mới

Không tiếp tục frontend cũ, không hồi sinh Bridge và không phát triển đồng loạt tất cả chức năng. Trước tiên:

1. Kiểm tra nhánh Git và tài liệu, xác nhận workspace source đã được làm trống **chỉ trong nhánh làm việc mới**.
2. Tóm tắt chức năng, lộ trình và các điểm nghiệp vụ DRAFT cần người dùng quyết định.
3. Chuẩn hóa logo và cấu trúc dự án; đề xuất kiến trúc thực thi, sơ đồ thư mục, hợp đồng API.
4. Khởi tạo frontend/backend/database theo một kế hoạch có review, test và commit từng phần.
5. Hoàn thành dần storefront, COD và admin dựa trên yêu cầu đã phê duyệt, không giả mạo API thật.

Chủ dự án mong muốn trao đổi trực tiếp với Antigravity trong một workspace; agent sẽ tự đọc tài liệu, lập kế hoạch và báo cáo mà không cần chuyển prompt giữa ChatGPT và các công cụ trung gian.
