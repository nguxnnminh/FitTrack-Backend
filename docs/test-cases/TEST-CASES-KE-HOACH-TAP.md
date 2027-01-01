# Kiểm thử kế hoạch tuần UC4.1

Mốc kiểm thử: Backend `996c2a4e`, Frontend `7f1048ff`, nhánh `feature/lap-ke-hoach-tuan`. Chrome truy cập bản local cổng 5175 với MySQL thử riêng và tài khoản mới cho từng kích thước.

| Ca | Kiểm tra và kết quả mong đợi | Chrome 1440 px | Chrome 390 px |
| --- | --- | --- | --- |
| TC-UC4.1-01 | Tạo kế hoạch 1 buổi/tuần, chọn T2, đặt tên buổi và thêm Dumbbell Bench Press vào bài chính. Lưu 4 hiệp × 11 lần. API trả đúng tên buổi và chỉ tiêu đã nhập. | Đạt | Đạt |
| TC-UC4.1-02 | Tải lại, mở kế hoạch đã lưu và sửa thành 5 hiệp × 12 lần. API trả phiên bản 2 với chỉ tiêu mới và dữ liệu phiên bản 1 giữ nguyên. | Đạt | Đạt |
| TC-UC4.1-03 | Hủy xác nhận xóa, kế hoạch vẫn có trong danh sách. Xác nhận xóa, kế hoạch biến mất khỏi danh sách và cả hai phiên bản vẫn truy xuất được qua API. | Đạt | Đạt |
| TC-UC4.1-04 | API từ chối số hiệp và số lần không hợp lệ, yêu cầu thiếu CSRF, yêu cầu xóa của tài khoản khác, sửa hoặc xóa từ phiên bản cũ và sửa kế hoạch đã ẩn. | Đạt | Đạt |
| TC-UC4.1-05 | Mở lại và đối chiếu buổi tập đã ghi sau khi sửa kế hoạch. | Chờ UC5 | Chờ UC5 |
| TC-UC4.1-06 | Mở lại và đối chiếu lịch sử buổi tập sau khi xóa kế hoạch khỏi danh sách. | Chờ UC5 | Chờ UC5 |

TC-UC4.1-05 và 06 cần UC5 để tạo và đọc bản ghi buổi tập thực tế. Việc đối chiếu hai phiên bản kế hoạch qua API đã chạy trong TC-UC4.1-02 và 03.
