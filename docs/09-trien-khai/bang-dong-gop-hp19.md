# Bảng việc và bằng chứng đóng góp HP-19

Đây là đề xuất cho trưởng nhóm duyệt, chưa phải thông báo giao việc hay xác nhận hoàn thành. Ưu tiên đầu việc còn thiếu cho các thành viên có ít commit thực chất, không ép số lượng.

| Thành viên | Việc đề xuất | Bằng chứng cần nộp |
|---|---|---|
| Hoàng | Rà SKU, tồn kho và nguồn ảnh có quyền sử dụng (#42, #49, #50) | PR và danh sách SKU đã kiểm; nguồn ảnh hoặc phần còn thiếu; kiểm thử tồn kho theo biến thể |
| Tùng | Rà phí, thời gian giao, giao thất bại và hàng hoàn (#43) | PR và ca giao thất bại; chứng minh chỉ hàng bán lại được mới cộng tồn |
| Ngân | Rà tra cứu khách vãng lai và ưu đãi thường/thành viên (#44) | PR và ca kiểm thử dữ liệu được che, khách đúng/sai điều kiện giảm giá |
| Hiếu | Rà quyền sở hữu đơn và luồng đăng nhập, giữ mua không tài khoản (#41) | PR và ca đúng chủ đơn, sai chủ đơn, khách vãng lai vẫn đặt được |
| Cường | Kiểm thử PostgreSQL, đối soát và dựng bản bảo vệ từ clone sạch (#40) | SHA, báo cáo CI và checklist chạy lại trên máy thứ hai |

- Mỗi người tự commit phần việc thực sự làm. Ghi **issue → PR → SHA → kết quả kiểm thử** khi bàn giao. Trưởng nhóm duyệt trước khi đóng việc hoặc giao tiếp.
- Đối chiếu riêng số commit duy nhất trên `main`, commit/PR chưa gộp và liên kết tài khoản GitHub. Squash có thể khiến số commit trên `main` khác số trong PR; giữ liên kết gốc làm bằng chứng. Không đổi tác giả commit, không tạo commit rỗng.
- Cổng 1573 không xác định phiên bản. Một thành viên không tham gia thiết lập phải dựng được từ clone sạch, chỉ dựa vào README. Trưởng nhóm kiểm tra lại đúng SHA sau khi gộp.
- Trước khi public, kiểm lịch sử Git, PR và Actions để tránh đưa mã sinh viên, dữ liệu cá nhân hoặc thông tin đăng nhập thật ra ngoài. Không đổi quyền repo trong PR này.
