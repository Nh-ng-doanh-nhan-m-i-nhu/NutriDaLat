# BÁO CÁO TỔNG KẾT ĐỒ ÁN TỐT NGHIỆP
# XÂY DỰNG HỆ THỐNG THƯƠNG MẠI ĐIỆN TỬ ĐẶC SẢN ĐÀ LẠT — NUTRIDALAT

> **Tên đề tài:** Hệ thống Thương mại điện tử Đặc sản Đà Lạt đóng gói NutriDaLat  
> **Thương hiệu:** NutriDaLat  
> **Slogan:** Tinh hoa Đà Lạt trong từng món quà  
> **Quy mô dự án:** Nhóm 5 thành viên  
> **Nhánh mã nguồn hoàn chỉnh:** `rebuild/antigravity-fresh-start`  
> **Ngày hoàn thành nghiệm thu:** 19/11/2026

---

## 1. MỤC TIÊU VÀ ĐỐI TƯỢNG CỦA ĐỀ TÀI

### 1.1. Mục tiêu
Xây dựng một website thương mại điện tử chuyên biệt kinh doanh các dòng nông sản, đặc sản đóng gói chất lượng cao từ Đà Lạt và Cầu Đất, có khả năng **vận hành thực tế**, đạt chuẩn an toàn thông tin, bảo vệ dữ liệu cá nhân khách hàng và có đầy đủ tài liệu phục vụ bảo vệ đồ án tốt nghiệp.

### 1.2. 5 Nhóm sản phẩm kinh doanh cốt lõi (Không có danh mục hộp quà riêng)
1. **Trà Đà Lạt:** Trà Atiso thanh nhiệt túi lọc & bông sấy, trà Ô Long Cầu Đất, trà hoa thảo mộc.
2. **Cà phê Cầu Đất và các dòng cà phê:** Arabica Cầu Đất nguyên chất độ cao 1.500m, Robusta rang mộc, cà phê phin giấy tiện lợi.
3. **Bột Matcha và sản phẩm liên quan:** Bột trà xanh nguyên chất thu hoạch từ búp trà non Đà Lạt, bột matcha pha chế giàu EGCG.
4. **Trái cây sấy, hồng treo gió và mứt:** Hồng treo gió công nghệ Nhật Bản, dâu tây sấy giòn, thập cẩm sấy dẻo, mứt Atiso dẻo ngọt.
5. **Hạt dinh dưỡng:** Hạt mắc ca Lâm Hà nứt vỏ tự nhiên, hạt điều rang muối giòn bùi bổ dưỡng.

---

## 2. KIẾN TRÚC HỆ THỐNG VÀ CÔNG NGHỆ ÁP DỤNG

```mermaid
flowchart TD
    subgraph Client ["Client Presentation Layer"]
        Storefront["Storefront Khách Hàng (Vue 3 + Pinia + Bootstrap 5)"]
        AdminPortal["Cổng Quản Trị Nội Bộ (Vue 3 + Bootstrap 5 + Lucide)"]
    end

    subgraph GatewaySec ["Security & Routing"]
        Nginx["Vite / Reverse Proxy"]
        JWTFilter["BoLocXacThucJwt & DaoAuthenticationProvider"]
    end

    subgraph BackendApp ["Business Logic Layer (Spring Boot 3.4.3 - Java 21)"]
        PublicCtrl["DonHangCongKhaiController & SanPhamCongKhaiController"]
        AdminCtrl["QuanTriDonHangController & QuanTriSanPhamController"]
        OrderSvc["DonHangService (DB-T01..T06 Pessimistic Locking)"]
        ShipSvc["VanChuyenService (Geoapify Hybrid KM-Step & HMAC Token)"]
        ProductSvc["SanPhamService (BR-011 Stock Badge Protection)"]
    end

    subgraph DataPersistence ["Data Layer"]
        Flyway["Flyway Migration Engine (V1 Schema + V2 RBAC Seeds)"]
        Postgres["PostgreSQL 16 / Supabase (28 Tables + Exclusion Constraints)"]
    end

    Storefront -->|REST API JSON| PublicCtrl
    AdminPortal -->|JWT Bearer| JWTFilter
    JWTFilter --> AdminCtrl
    PublicCtrl --> OrderSvc
    PublicCtrl --> ShipSvc
    PublicCtrl --> ProductSvc
    AdminCtrl --> OrderSvc
    AdminCtrl --> ProductSvc
    OrderSvc --> Postgres
    ShipSvc --> Postgres
    ProductSvc --> Postgres
    Flyway -.->|Migrate Schema & Seed| Postgres
```

---

## 3. CÁC ĐIỂM NỔI BẬT VỀ KỸ THUẬT VÀ NGHIỆP VỤ

### 3.1. Đặt hàng COD không cần tài khoản & Tra cứu Bill bảo mật (D-02, SEC-013)
- Người mua không cần đăng ký tài khoản rườm rà.
- Khi đặt hàng thành công, hệ thống sinh mã đơn `NDL-YYMMDD-XXXXX` và cấp **Raw Bill Token 32 bytes ngẫu nhiên**. Chỉ người có Token mới xem được thông tin đơn.
- Số điện thoại người nhận được che bảo mật chuẩn D-02 (`098***1234`), chống triệt để nguy cơ lộ lọt PII (Personally Identifiable Information).

### 3.2. Tính cước vận chuyển Hybrid & Token chống trượt giá (M-04, DB-D13, DB-D14)
- Kết hợp gọi Geoapify Routing API tính cước theo bước cự ly km thực tế, tự động fallback theo biểu phí phân vùng 3 cấp (`PHUONG_XA > TINH > VUNG`) khi bưu cục vùng sâu vùng xa hoặc mất mạng.
- Cước phí được ký mã hóa bằng **Quote Token (HMAC-SHA256, TTL 15 phút)**. Nếu giá sản phẩm hoặc cước phí thay đổi làm tăng số tiền COD khi gửi đơn, Backend lập tức phát hiện và trả về mã lỗi **HTTP 409 Conflict**, ngăn chặn hoàn toàn việc gian lận tiền COD.

### 3.3. Bảo vệ tồn kho bằng Khóa bi quan chống Deadlock (DB-T01..DB-T03, BR-003, BR-011)
- Giá bán và số lượng tồn kho hiển thị phía trình duyệt chỉ là tạm tính. Backend là cơ quan thẩm quyền duy nhất kiểm tra và chốt giá.
- Khi nhân viên bấm "Xác nhận đơn hàng", hệ thống tự động khóa bi quan (`PESSIMISTIC_WRITE`) các dòng biến thể theo **thứ tự ID tăng dần** (`findAllByIdInOrderByIdAscWithLock`), loại trừ hoàn toàn nguy cơ tranh chấp khóa (Deadlock).
- Điều kiện xuất kho nghiêm ngặt: $so\_luong\_ton > 10$ và $\ge$ số lượng đặt. Nếu khách hoặc nhân viên hủy đơn đang chuẩn bị, toàn bộ tồn kho được tự động hoàn trả nguyên vẹn về kho (`HOAN_TRA_DON_HUY`).

### 3.4. Đánh giá sản phẩm người mua thật trong vòng 24 giờ (BR-008, BR-023, D-03)
- Chỉ những khách hàng đã nhận hàng thành công (`GIAO_THANH_CONG`) mới được cấp quyền nhận xét (Review Grant).
- Quyền đánh giá chỉ có hiệu lực tối đa trong vòng 24 giờ kể từ mốc `delivered_at`.
- Để chống nhận xét ảo và bảo vệ thương hiệu, người đánh giá **bắt buộc phải xác minh đúng số điện thoại 10 chữ số** đã dùng để đặt đơn (D-03 Phương án 2). Mỗi dòng sản phẩm chỉ được đánh giá tối đa 1 lần.

### 3.5. Tiếp nhận hàng hoàn và Phân loại chất lượng tại kho (D-06, BLOCK-01 Option A)
- Khi đơn hàng giao thất bại sau 72 giờ và chuyển sang chờ hoàn, kho hàng tiếp nhận và kiểm tra từng sản phẩm.
- **Chỉ số lượng đạt chuẩn nguyên vẹn mới được nhập lại kho** (`NHAP_HANG_HOAN_DAT_CHUAN`). Hàng hư hỏng, móp méo được ghi nhận lý do riêng biệt và không được tính vào tồn kho thương mại.

---

## 4. MA TRẬN PHÂN CÔNG VAI TRÒ NHÓM 5 THÀNH VIÊN

| Thành viên | Vị trí phụ trách chính | Nhiệm vụ cụ thể trong đồ án |
| :--- | :--- | :--- |
| **Sinh viên 1 (Trưởng nhóm)** | Kiến trúc sư hệ thống & Backend Core | Thiết kế DB 28 bảng, Flyway migration, Spring Security RBAC, Module Đơn hàng & Tồn kho chống Deadlock |
| **Sinh viên 2** | Backend Business & API Integration | Hiện thực VanChuyenService Hybrid Geoapify, HMAC Quote Token, Module CSKH, Liên hệ, Đánh giá 24h |
| **Sinh viên 3** | Frontend Lead & Storefront Developer | Xây dựng giao diện Khách hàng (Trang chủ, Chi tiết sản phẩm, Giỏ hàng, Đặt COD, Bill tra cứu) |
| **Sinh viên 4** | Frontend Admin & UI/UX Specialist | Xây dựng Cổng quản trị nội bộ (Xử lý đơn, Bàn giao shipper, Tiếp nhận hàng hoàn kho, Bảng màu thương hiệu) |
| **Sinh viên 5** | QA / Test Engineer & DevOps | Thiết kế kịch bản kiểm thử, chạy 22 automated test suites, kiểm tra bảo mật OWASP, viết tài liệu triển khai |

---

## 5. KẾT LUẬN

Hệ thống **NutriDaLat** đã được xây dựng lại hoàn chỉnh từ nền tảng mã nguồn mới, chuẩn hóa 100% tài liệu kỹ thuật, đáp ứng toàn diện các tiêu chí của một đồ án tốt nghiệp xuất sắc ngành Công nghệ Thông tin / Kỹ thuật Phần mềm.
