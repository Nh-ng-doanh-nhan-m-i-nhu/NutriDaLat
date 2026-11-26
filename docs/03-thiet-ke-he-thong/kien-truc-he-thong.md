# NUTRIDALAT | THIẾT KẾ KIẾN TRÚC HỆ THỐNG

**Phiên bản:** 1.0  
**Ngày ban hành:** 19/11/2026  
**Trạng thái:** CHÍNH THỨC  
**Căn cứ tài liệu:** SRS V2.1 REV2, Hợp đồng REST API V1.0, ERD V1.3, Quyết định thiết kế CSDL D-01..DB-D15.

---

## 1. MÔ HÌNH KIẾN TRÚC TỔNG THỂ (3 TIERS)

Hệ thống NutriDaLat được thiết kế theo mô hình 3 tầng phân tách độc lập (Decoupled 3-Tier Architecture):

```mermaid
flowchart TD
    subgraph Client["Tầng Trình duyệt (Client-Side)"]
        A1["Storefront Khách hàng<br>(Vue 3 + Vite + Pinia + Bootstrap 5)"]
        A2["Cổng Quản trị Nội bộ<br>(Vue 3 Portal)"]
    end

    subgraph Backend["Tầng Ứng dụng & Nghiệp vụ (Spring Boot 3 / Java 21)"]
        B1["API Gateway & Security Filter Chain<br>(Spring Security, CORS, Rate Limit)"]
        B2["Controller Layer<br>(REST API v1, DTO Validation)"]
        B3["Service Layer<br>(Core Business, Transactions, Pessimistic Locks)"]
        B4["Repository Layer<br>(Spring Data JPA / Hibernate)"]
        B5["Scheduled Jobs<br>(Cảnh báo 24h, Tự chuyển hoàn 72h)"]
        B6["Integration Clients<br>(Geoapify Routing API, Object Storage)"]
    end

    subgraph Database["Tầng Dữ liệu & Lưu trữ"]
        C1["PostgreSQL 16+ Database<br>(28 bảng nghiệp vụ, btree_gist)"]
        C2["Cloud Object Storage<br>(Lưu ảnh sản phẩm, ảnh nhận xét)"]
    end

    A1 -->|"HTTPS / REST JSON"| B1
    A2 -->|"HTTPS / REST JSON (JWT Auth)"| B1
    B1 --> B2
    B2 --> B3
    B3 --> B4
    B3 --> B5
    B3 --> B6
    B4 -->|"JDBC / HikariCP (TLS)"| C1
    B6 -->|"HTTPS"| C2
```

---

## 2. NGUYÊN TẮC BẢO MẬT & BẢO VỆ DỮ LIỆU
1. **Frontend không kết nối trực tiếp CSDL (SEC-016):** Toàn bộ truy cập database phải thông qua Backend Spring Boot.
2. **Không tin tưởng dữ liệu client (BR-003, SEC-008):** Đơn giá sản phẩm, tình trạng còn hàng, cước vận chuyển và tổng tiền COD luôn được Backend tính toán lại và thẩm định trong giao dịch.
3. **Mã đơn hàng không phải bí mật truy cập (BR-004, SEC-013, D-02):** Khách hàng tra cứu qua liên kết Bill/QR bằng token 32 bytes ngẫu nhiên entropy cao, CSDL chỉ lưu SHA-256 `token_hash`.
4. **Tối thiểu hóa dữ liệu (SEC-014):** Khi gọi dịch vụ bản đồ bên thứ ba (Geoapify), payload chỉ chứa dữ liệu địa chỉ tối thiểu cần thiết để định vị, tuyệt đối không gửi kèm họ tên, số điện thoại, email hay mã đơn hàng.

---

## 3. SƠ ĐỒ TUẦN TỰ CÁC LUỒNG NGHIỆP VỤ TRỌNG YẾU

### 3.1. Luồng Báo giá tạm tính & Đặt hàng COD (FR-013, FR-045, DB-D14, DB-D15)

```mermaid
sequenceDiagram
    autonumber
    actor Khach as Khách hàng (Checkout)
    participant FE as Vue 3 Frontend
    participant BE as Spring Boot Backend
    participant Map as Geoapify API
    participant DB as PostgreSQL DB

    Khach->>FE: Nhập địa chỉ nhận hàng
    FE->>BE: POST /api/v1/cong-khai/van-chuyen/bao-gia-tam-tinh<br>(tinhThanhId, phuongXaId, diaChiChiTiet, danhSachMuc)
    activate BE
    BE->>Map: Geocoding & Routing từ kho Hải Phòng
    Map-->>BE: Cự ly đường bộ (Distance km)
    BE->>BE: Tính cước theo công thức bước km (D-13/M-04)<br>Ký số HMAC-SHA256 sinh Quote Token (TTL 15p)
    BE-->>FE: Trả Quote Token, cước ship, tổng COD tạm tính
    deactivate BE
    FE-->>Khach: Hiển thị bảng tóm tắt: Tiền hàng, Phí ship, ETA, Tổng COD

    Khach->>FE: Bấm "Xác nhận đặt hàng"
    FE->>BE: POST /api/v1/cong-khai/don-hang/dat-cod<br>(X-Idempotency-Key, quoteToken, tongCodXacNhan, ...)
    activate BE
    BE->>BE: Xác minh chữ ký HMAC & TTL 15 phút Quote Token
    BE->>BE: Tính lại tiền hàng & cước theo biểu phí hiện hành
    alt Tổng COD tính lại TĂNG LÊN (TC-SHIP-08)
        BE-->>FE: HTTP 409 Conflict (bảng tiền mới, yêu cầu xác nhận lại)
        FE-->>Khach: Cảnh báo giá thay đổi, yêu cầu xác nhận mức mới
    else Tổng COD khớp hợp lệ
        BE->>DB: INSERT don_hang (trạng thái CHO_XAC_NHAN, snapshot ship)<br>INSERT chi_tiet_don_hang<br>INSERT quyen_truy_cap_don_hang (token_hash)
        Note over BE,DB: Chưa trừ tồn kho (BR-003)
        BE-->>FE: HTTP 201 Created (maDonHang, tokenXemDon, lienKetBillQr)
        deactivate BE
        FE-->>Khach: Màn hình "Đặt hàng thành công!" kèm Bill ảnh QR
    end
```

---

### 3.2. Luồng Nhân viên gọi xác nhận & Trừ tồn kho chống Race Condition (FR-046, BR-003, DB-T01, DB-T02)

```mermaid
sequenceDiagram
    autonumber
    actor NV as Nhân viên bán hàng
    participant FE as Cổng Quản trị Vue 3
    participant BE as Spring Boot Backend
    participant DB as PostgreSQL DB

    NV->>FE: Gọi điện cho khách, khách đồng ý nhận hàng
    NV->>FE: Bấm "Xác nhận đơn hàng"
    FE->>BE: POST /api/v1/quan-tri/don-hang/{id}/xac-nhan-don
    activate BE
    Note over BE,DB: @Transactional (Isolation = READ_COMMITTED)
    BE->>DB: SELECT * FROM don_hang WHERE id = :id FOR UPDATE
    BE->>BE: Kiểm tra trạng thái == 'CHO_XAC_NHAN'
    BE->>DB: SELECT * FROM bien_the_san_pham WHERE id IN (...) ORDER BY id ASC FOR UPDATE
    BE->>BE: Kiểm tra điều kiện: Tồn > 10 VÀ Tồn >= Số lượng đặt (TC-SALE-008)
    alt Không đủ tồn kho
        BE-->>FE: HTTP 422 Unprocessable (Không đủ hàng, giữ nguyên đơn chờ)
        FE-->>NV: Cảnh báo hết hàng, liên hệ khách đổi sản phẩm
    else Đủ tồn kho hợp lệ
        BE->>DB: UPDATE bien_the_san_pham SET so_luong_ton = so_luong_ton - :qty
        BE->>DB: INSERT bien_dong_ton_kho (loai = 'XUAT_BAN_DON', delta âm)
        BE->>DB: UPDATE don_hang SET trang_thai = 'DANG_CHUAN_BI', confirmed_at = NOW()
        BE->>DB: INSERT lich_su_don_hang (CHO_XAC_NHAN -> DANG_CHUAN_BI)
        BE-->>FE: HTTP 200 OK (Xác nhận thành công, đơn chuyển DANG_CHUAN_BI)
        deactivate BE
        FE-->>NV: Cập nhật giao diện: đơn đã vào danh sách đóng gói
    end
```

---

### 3.3. Luồng Giao thành công & Mở cửa sổ 24h nhận xét (FR-034, FR-021, BR-008, D-03)

```mermaid
sequenceDiagram
    autonumber
    actor NV as Nhân viên / Shipper
    actor Khach as Khách hàng
    participant FE as Vue 3 Storefront
    participant BE as Spring Boot Backend
    participant DB as PostgreSQL DB

    NV->>BE: POST /api/v1/quan-tri/don-hang/{id}/giao-thanh-cong
    BE->>DB: UPDATE don_hang SET trang_thai = 'GIAO_THANH_CONG', delivered_at = NOW()
    Note over BE,DB: Cửa sổ 24 giờ bắt đầu tính: delivered_at <= now < delivered_at + 24h

    Khach->>FE: Mở chi tiết đơn từ Bill QR (GET /tra-cuu?token=...)
    BE-->>FE: Trả chi tiết đơn + cờ choPhepNhanXet = true (nếu trong 24h)
    FE-->>Khach: Hiển thị nút "Viết nhận xét" cho dòng sản phẩm

    Khach->>FE: Nhập nội dung, tải ảnh và nhập Số điện thoại mua hàng
    FE->>BE: POST /api/v1/cong-khai/don-hang/nhan-xet<br>(chiTietDonHangId, soDienThoaiXacMinh, noiDung, anhKeys)
    activate BE
    BE->>DB: SELECT don_hang, chi_tiet_don_hang FOR UPDATE
    BE->>BE: 1. Kiểm tra đơn hàng GIAO_THANH_CONG<br>2. Kiểm tra delivered_at <= now < delivered_at + 24h<br>3. Kiểm tra dòng hàng chưa từng nhận xét<br>4. Đối chiếu soDienThoaiXacMinh khớp chính xác SĐT đơn (D-03)
    alt Xác minh thất bại hoặc quá 24h
        BE-->>FE: HTTP 403 Forbidden (Hết hạn hoặc sai số điện thoại)
    else Hợp lệ
        BE->>DB: INSERT nhan_xet_san_pham (trạng thái CHO_DUYET)<br>INSERT anh_nhan_xet (tối đa 3 ảnh)
        BE-->>FE: HTTP 201 Created (Gửi nhận xét thành công, chờ duyệt)
        deactivate BE
        FE-->>Khach: Thông báo cảm ơn và thông báo nhận xét đang được kiểm duyệt
    end
```

---

### 3.4. Luồng Giao thất bại 72h & Xử lý Hoàn hàng (FR-049, FR-050, BR-019, BR-020, D-06, BLOCK-01)

```mermaid
sequenceDiagram
    autonumber
    participant Job as Scheduled Job (Mỗi 15 phút)
    actor Kho as Nhân viên Kho
    participant BE as Spring Boot Backend
    participant DB as PostgreSQL DB

    Note over Job,DB: Tự động chuyển đơn giao thất bại quá 72 giờ
    Job->>DB: SELECT don_hang WHERE trang_thai = 'GIAO_THAT_BAI'<br>AND thoi_diem_ket_thuc + 72h <= NOW()
    Job->>DB: UPDATE don_hang SET trang_thai = 'CHO_HOAN_HANG'<br>INSERT lich_su_don_hang (GIAO_THAT_BAI -> CHO_HOAN_HANG)
    Note over Job,DB: Tuyệt đối không tự động hoàn tồn kho (BR-019)

    Note over Kho,DB: Tiếp nhận hàng hoàn thực tế về kho
    Kho->>BE: POST /api/v1/quan-tri/don-hang/{id}/phieu-hoan-hang<br>(soLuongThucNhan, soLuongDatChuan, soLuongKhongDat, lyDo)
    activate BE
    BE->>DB: INSERT phieu_hoan_hang (don_hang_id UNIQUE - D-06)
    BE->>DB: INSERT chi_tiet_hang_hoan (don_hang_id NOT NULL, Composite FK - BLOCK-01)
    alt Có số lượng đạt chuẩn (soLuongDatChuan > 0)
        BE->>DB: UPDATE bien_the_san_pham SET so_luong_ton = so_luong_ton + :soLuongDatChuan
        BE->>DB: INSERT bien_dong_ton_kho (loai = 'NHAP_HANG_HOAN_DAT_CHUAN', delta dương)
    end
    BE->>DB: UPDATE don_hang SET trang_thai = 'DA_HOAN_HANG'
    BE-->>Kho: HTTP 200 OK (Lập phiếu hoàn và nhập kho thành công)
    deactivate BE
```
