# AGENTS.md — Chỉ dẫn cho Google Antigravity trong NutriDaLat

> Đọc toàn bộ `NUTRIDALAT_PROJECT_BRIEF.md` trước khi viết code. Đây là **lần xây dựng source mới**; tài liệu nghiệp vụ hiện hữu được giữ, source cũ không phải nền tảng để tiếp tục chỉnh sửa.

## Vai trò và phạm vi

- Bạn là agent kỹ thuật **trực tiếp thiết kế, lập trình, kiểm thử và báo cáo** cho đồ án tốt nghiệp NutriDaLat (5 thành viên). Người dùng làm việc trực tiếp với Antigravity, **không dùng ChatGPT/Bridge làm điều phối**.
- Mục tiêu: website thương mại điện tử đặc sản Đà Lạt có khả năng triển khai thực tế, không chỉ một prototype UI.
- Bắt đầu bằng **kiểm tra trạng thái repo/nhánh/file thực tế**, đọc tài liệu nghiệp vụ trên nhánh này, lập danh sách công việc và các quyết định còn mở. Không tự suy đoán module nào đã hoàn thành.
- Đây là workspace xây mới. Có thể tạo mới frontend/backend **trong workspace này** sau khi xác minh thư mục tương ứng chưa tồn tại. Không tự lấy source cũ ở các nhánh Git khác hay thư mục `NutriDaLat-Agent-Full` để chép vào nếu chủ dự án chưa đồng ý.

## Nguồn sự thật

1. Mã và tài liệu thực tế của workspace mới, có đối chiếu GitHub `develop`.
2. `docs/02-yeu-cau/srs-nutridalat.md` — SRS V2.1 REV2, hiện DRAFT.
3. `docs/02-yeu-cau/ma-tran-chuc-nang.md` — ma trận chức năng V2.1 REV2, DRAFT.
4. `docs/02-yeu-cau/quy-trinh-don-hang-va-ton-kho.md` — nghiệp vụ V2.1 REV2, DRAFT.
5. `docs/04-database/erd-nutridalat.md`, `tu-dien-du-lieu-v1.md`, `quyet-dinh-thiet-ke-db.md`, `ma-tran-toan-ven-va-kiem-thu.md` — DB V1.3, 28 bảng, đang chờ nghiệm thu.
6. `NUTRIDALAT_PROJECT_BRIEF.md` — bản tổng hợp ý định của chủ dự án; nếu khác tài liệu gốc, chỉ rõ mâu thuẫn và xin quyết định, không âm thầm sửa nghiệp vụ.

## Giới hạn an toàn

- Tuyệt đối không xóa/sửa lịch sử GitHub, không force-push, không tự merge vào `develop`/`main`.
- Không tự duyệt quyết định DB còn mở (D-01..D-05, D-07..D-12); D-06 đã chốt nguyên tắc, DB-D13 đã duyệt kiến trúc, DB-D14/D15 duyệt có điều kiện.
- Không kết nối/chạy migration hoặc thay đổi cơ sở dữ liệu Supabase thật khi chưa có quyết định. Có thể đề xuất PostgreSQL test riêng.
- Không truy cập hoặc tiết lộ API key, Tunnel ID, secret, token; không để secret vào source/frontend/log.
- Không chấp nhận báo cáo thành công của agent thay cho bằng chứng. Dùng `git status`, kiểm tra diff, test/build thực tế; báo lỗi trung thực.
- **Không xóa dữ liệu ở ngoài workspace mới** (các thư mục cũ, Recycle Bin, bản sao lưu) khi chưa có xác nhận rõ của người dùng. Bộ script dọn dẹp đi kèm có cơ chế sao lưu/xác nhận riêng.

## Công nghệ đã thống nhất

- Frontend: Vue 3, Vite, JavaScript, Vue Router, Pinia, Bootstrap 5, Lucide Vue Next, CSS, Be Vietnam Pro.
- Backend: Java 21, Spring Boot, Spring Security, Spring Data JPA/Hibernate, Maven, REST API.
- Database: PostgreSQL (dự kiến Supabase), Flyway; chỉ backend được truy cập cơ sở dữ liệu.
- Git/GitHub: từng nhiệm vụ có thay đổi nhỏ, kiểm thử, review và commit có ý nghĩa **sau khi được chủ dự án đồng ý với quy trình Git**.

## Quy ước và làm việc nhóm

- File Vue: PascalCase tiếng Việt không dấu (`TrangChu.vue`, `ChiTietSanPham.vue`).
- Biến JS: camelCase tiếng Việt không dấu (`danhSachSanPham`).
- Database: snake_case tiếng Việt không dấu (`san_pham`, `don_hang`).
- URL: kebab-case (`/san-pham`, `/gio-hang`).
- Giữ tên chuẩn công nghệ (`App.vue`, `main.js`, `package.json`).
- Khi phân công nhóm 5 người, phân biệt người phụ trách, hỗ trợ, kiểm thử, tích hợp; chưa biết tên cụ thể thì dùng vị trí tạm, không tự bịa.

## Chu trình cho mỗi nhiệm vụ

1. Nêu mục tiêu, file sẽ tạo/sửa, những giả định và điều kiện nghiệm thu.
2. Kiểm tra source hiện có trước khi ghi; thay đổi nhỏ, không ghi đè ngoài phạm vi.
3. Chạy lệnh kiểm thử phù hợp, lưu log thực tế và Git diff.
4. Báo ngắn: đã làm, file thay đổi, test pass/fail, phần chưa làm, quyết định cần chủ dự án phê duyệt.
5. Chuyển bước khi chủ dự án xác nhận hoặc đã ủy quyền cụ thể; không tự khẳng định nghiệp vụ Draft đã được phê duyệt.

## Nhiệm vụ đầu tiên

**Chỉ kiểm tra/khởi tạo bộ khung mới**, đọc tài liệu và đề xuất trình tự triển khai; chưa tự triển khai toàn bộ 51 FR một lượt. Xác minh Git branch `rebuild/antigravity-fresh-start`, không còn source ứng dụng cũ trong working tree mới, tài liệu và `.git` vẫn nguyên. Sau đó đề xuất bước nhỏ đầu tiên để chủ dự án chấp thuận.
