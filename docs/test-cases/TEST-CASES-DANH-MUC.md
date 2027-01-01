# Kiểm thử danh mục trên bản dựng local

Chrome 1440/390 px, MySQL riêng. Đối chiếu menu, URL, API và quyền người dùng.

| Phạm vi | Thao tác |
| --- | --- |
| UC3.1 | Kiểm tra 146 bài, mở chi tiết, lọc nhóm cơ, thiết bị và độ khó. |

## Kết quả nghiệm thu UC3.1
Chrome 1440 và 390 px, Vite 5175, Spring Boot và MySQL dev riêng. Frontend kiểm tra tại `1a584e0`.

| Ca | Kết quả trên cả hai kích thước |
| --- | --- |
| Tìm Dumbbell Bench Press, lọc thiết bị Dumbbell và mở chi tiết | Đạt |
| Phát GymPlan ở danh sách và chi tiết | Đạt, MP4 phát và thời gian video tăng |
| Barbell Seated Calf Raise thiếu minh họa | Đạt, thông báo trong khung ảnh, cách hàng sao |
| Lịch sử Git UC3.1 | Không có GIF hoặc JPG đi kèm trong public/gymvisual |

Đợt này kiểm tra các ca trên. Kết quả không bao gồm lượt phát lại toàn bộ 131 video hoặc GIF local.

## Kiểm thử UC3.2 trên cổng 5175

Chrome 1440 và 390 px, backend UC3.2 và MySQL dev riêng.

| Ca | Kết quả ở cả hai kích thước |
| --- | --- |
| ADMIN thêm bài Cardio từ giao diện | Đạt, USER xem được bài |
| ADMIN sửa kỹ thuật | Đạt, USER thấy nội dung mới ở chi tiết |
| ADMIN xác nhận ẩn bài | Đạt, ADMIN vẫn thấy cùng ID với trạng thái Đang ẩn, USER nhận 404 |
| USER truy cập quản trị, thêm, sửa hoặc ẩn qua API | API trả 403, giao diện không cung cấp nút thêm |
| Ẩn bài đã dùng trong kế hoạch thật | Chờ tích hợp UC4.1 |

GIF Gym Visual và ảnh JPG đi kèm chỉ dùng local. Lịch sử hai nhánh UC3.2 đã được kiểm tra.

## Hồi quy UC3.2 mở rộng
Chrome 1440 và 390 px trên 5175, MySQL dev riêng.

| Ca | Kết quả ở cả hai kích thước |
| --- | --- |
| ADMIN đăng nhập, vào dashboard, mở Quản lý bài tập và chuyển sang giao diện USER | Đạt, thanh quản trị thống nhất |
| Thêm, sửa, ẩn và hiện lại bài; USER xem đúng trạng thái và nội dung | Đạt, giữ cùng ID |
| Chọn và phát GymPlan; chọn và xem trước GIF với cặp tệp local | Đạt |
| Khóa minh họa không hợp lệ, hiện lại bài trùng, USER gọi API hiện lại | Đạt, lần lượt 400, 409 và 403 |
| Ẩn bài đã dùng trong kế hoạch thật | Chờ UC4.1 |
