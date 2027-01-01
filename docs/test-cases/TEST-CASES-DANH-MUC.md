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

## Kiểm thử UC3.2

Kiểm tra ADMIN thêm, sửa, ẩn và USER bị từ chối truy cập API quản trị. Chạy lại trên nhánh UC3.2.
