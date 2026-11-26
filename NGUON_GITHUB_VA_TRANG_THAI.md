# Nguồn tham chiếu và trạng thái đã kiểm tra tại bàn giao

**Ngày kiểm tra:** 18/11/2026. Những mục dưới đây là kết quả đọc GitHub, **không phải kết quả kiểm thử source local**.

## Repository

- Repo private: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat
- Các nhánh quan sát được: `main`, `develop`, `feat/frontend-vue3-foundation`, `feat/frontend-antigravity-uiux`.
- Draft PR UI/UX Antigravity (chưa merge): https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/pull/15
- DB-01 Issue: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/issues/8
- DB-02 Issue: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/issues/12

## Tài liệu nghiệp vụ và database trên `develop`

- SRS V2.1 REV2, DRAFT: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/blob/develop/docs/02-yeu-cau/srs-nutridalat.md
- Ma trận chức năng V2.1 REV2, DRAFT: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/blob/develop/docs/02-yeu-cau/ma-tran-chuc-nang.md
- Quy trình đơn hàng/tồn kho V2.1 REV2, DRAFT: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/blob/develop/docs/02-yeu-cau/quy-trinh-don-hang-va-ton-kho.md
- ERD DB-01 V1.3, 28 bảng, DRAFT: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/blob/develop/docs/04-database/erd-nutridalat.md
- Từ điển dữ liệu DB V1.3, DRAFT: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/blob/develop/docs/04-database/tu-dien-du-lieu-v1.md
- Quyết định DB D-01..DB-D15: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/blob/develop/docs/04-database/quyet-dinh-thiet-ke-db.md
- Kiểm thử logic DB-T01..DB-T29: https://github.com/Nh-ng-doanh-nhan-m-i-nhu/NutriDaLat/blob/develop/docs/04-database/ma-tran-toan-ven-va-kiem-thu.md

## Source cũ và bằng chứng cần phân biệt

- Source Vue cũ tồn tại trên nhánh `feat/frontend-antigravity-uiux`; đây là **bản tham khảo lịch sử, không phải source chính lần xây dựng mới**.
- `frontend/package.json` có trên nhánh feature nhưng không có trên `develop` khi kiểm tra.
- Backend scaffold `NutriDatLat/pom.xml` có trên `develop`; còn H2/SQL Server trong dependency và chưa thấy cấu hình PostgreSQL/Flyway đầy đủ.
- `NutriDatLat/src/main/resources/db/migration/V1__initial_schema.sql` **không có trên `develop` remote** khi kiểm tra. File draft từng xuất hiện tại repository local, phải kiểm tra backup nếu muốn tham khảo.
- Lần quan sát Git worktree local thành công trước đây thấy **9 file frontend chỉnh sửa chưa commit** tại `NutriDaLat-Agent-Full`; trạng thái hiện tại **chưa được xác minh trực tiếp**, vì công cụ Bridge đọc Git bị lỗi.
- Một báo cáo trước đó của Antigravity cho biết `npm test` 7/7 và `npm run build` PASS cho phiên frontend local cũ. Đây là báo cáo của agent, không có xác minh lại trên workspace mới.

## Điều cần làm ngay với Antigravity

Đọc tài liệu bản gốc; chụp `git status` của clone mới và xác định danh sách file thực tế; xác nhận code cũ không bị vô tình nhập vào source mới; báo các quyết định nghiệp vụ còn DRAFT/chưa được phê duyệt trước khi triển khai Flyway hoặc các logic nhạy cảm.
