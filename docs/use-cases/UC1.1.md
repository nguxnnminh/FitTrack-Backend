# UC1.1 — Đăng ký, đăng nhập, đăng xuất

**Trạng thái:** ACCEPTED ở phạm vi local theo xác nhận của chủ dự án. Kết quả và giới hạn xác minh được ghi bên dưới. Áp dụng SPEC duyệt ngày 25/12/2026 và OD04. Backend và frontend dùng nhánh `feature/uc1.1-authentication`.

## Mô tả và tác nhân

Khách tạo tài khoản bằng email hoặc đăng nhập vào tài khoản đã có. USER và ADMIN đăng xuất khi kết thúc sử dụng. Xem và đổi mật khẩu thuộc UC1.2. Khôi phục mật khẩu thuộc UC1.3 theo OD05.

## Tiền điều kiện

- **Đăng ký và đăng nhập.** Khách mở được biểu mẫu công khai và lấy CSRF token trước khi gửi. Đăng nhập thành công cần tài khoản đang hoạt động và thông tin xác thực đúng. Tài khoản chưa xác minh email vẫn được đăng nhập.
- **Đăng xuất.** USER hoặc ADMIN có phiên đăng nhập và CSRF token hợp lệ.

## Luồng chính

| Thao tác | Các bước | Hậu điều kiện khi thành công |
| --- | --- | --- |
| Đăng ký | Khách nhập email, mật khẩu và xác nhận. Hệ thống chuẩn hóa email bằng cách bỏ khoảng trắng hai đầu và chuyển về chữ thường, kiểm tra dữ liệu rồi tạo tài khoản. Giao diện chuyển sang đăng nhập. | MySQL có đúng một tài khoản cho email chuẩn hóa. Tài khoản mới mang vai trò USER, email chưa xác minh và mật khẩu được lưu dạng băm. |
| Đăng nhập | Khách nhập email và mật khẩu hiện tại. Backend kiểm tra giới hạn và xác thực thông tin. Giao diện mở trang chủ. | Mã phiên được thay mới. Phiên được cấp quyền theo vai trò và hết hạn sau 30 phút không hoạt động. |
| Đăng xuất | Người dùng bấm Đăng xuất. Frontend gửi POST kèm CSRF token và chuyển về màn đăng nhập. | Phiên phía server bị hủy, cookie phiên bị xóa và mã phiên cũ bị từ chối. |

## Luồng thay thế và ngoại lệ

- **Đăng ký trùng hoặc đồng thời.** Khi đầu vào hợp lệ, trả cùng phản hồi công khai HTTP 202 như đăng ký mới. Dữ liệu và quyền của tài khoản hiện có giữ nguyên.
- **Đăng ký sai.** Email không hợp lệ, email quá 254 ký tự, mật khẩu ngoài quy định hoặc xác nhận sai trả 400. Không tạo tài khoản.
- **Đăng nhập không thành công.** Email không tồn tại, mật khẩu sai, tài khoản đã vô hiệu hóa hoặc vượt giới hạn dùng cùng phản hồi 401. Không cấp phiên đăng nhập mới. Giới hạn 5 lần theo email chuẩn hóa và 60 lần theo IP trong 15 phút. IP lấy từ kết nối phía server, trừ khi proxy chuyển tiếp đã được cấu hình tin cậy.
- **Phiên hết hạn hoặc bị thu hồi.** API yêu cầu đăng nhập trả 401. Khi mở lại trang bảo vệ, người dùng cần đăng nhập lại.
- **CSRF thiếu hoặc sai.** POST trả 403. Thao tác đăng ký, đăng nhập hoặc đăng xuất tương ứng không được thực hiện.

Cookie phiên dùng HttpOnly và SameSite=Lax, bật Secure qua HTTPS. Giữ nguyên chuỗi và khoảng trắng khi xác thực.

### Quy tắc đăng ký

- Khi đăng ký, mật khẩu mới có 8–128 điểm mã Unicode, ít nhất một chữ số và một ký tự đặc biệt. Xác nhận phải khớp và khoảng trắng giữ nguyên. Hiện yêu cầu cạnh ô mật khẩu và cập nhật thanh **Yếu / Trung bình / Mạnh** khi nhập, kèm nhãn chữ. Mức hiển thị dùng để hướng dẫn, còn backend xác thực theo quy tắc mật khẩu.
- Màn đăng nhập nhắc dùng mật khẩu hiện tại. Backend so khớp với bản băm đã lưu, kể cả tài khoản tạo theo quy định cũ. Nhánh UC1.1 áp dụng quy tắc mới khi đăng ký. UC1.2 áp dụng cùng quy tắc cho mật khẩu mới.
- Các biên mật khẩu, chữ số, ký tự đặc biệt, xác nhận lệch, thanh độ mạnh và đăng nhập bằng mật khẩu cũ đã được kiểm tra qua Chrome và MySQL test. Xem kết quả từng ca TC-UC1.1-03, TC-UC1.1-04 và TC-UC1.1-09 trong [TEST-CASES.md](../test-cases/TEST-CASES.md#tích-hợp-uc11-sau-đổi-quy-tắc-mật-khẩu).

## Hậu điều kiện

Đăng ký hợp lệ tạo một USER với email duy nhất, enabled bật và email_verified tắt. Cho phép đăng nhập trước xác minh. Đăng xuất hủy phiên hiện tại. Đăng ký trùng giữ nguyên tài khoản đã có.

## Hợp đồng API

Đường dẫn gốc `/api/v1/auth`. React dùng cùng origin. Thân lỗi JSON chứa `message` tiếng Việt.

| Phương thức và đường dẫn | Yêu cầu và kết quả |
| --- | --- |
| GET /csrf | 200, trả tên header và token để gửi trong yêu cầu thay đổi trạng thái. |
| POST /register | JSON có email, password, passwordConfirmation. 202 cho dữ liệu hợp lệ, gồm email trùng. 400 cho dữ liệu sai. |
| POST /login | Form URL-encoded có email và password. 204 thành công, 401 cho lỗi thông tin xác thực hoặc giới hạn. |
| GET /session | Bản tích hợp trả 200 với `email` và `role` của phiên hiện tại, 401 khi thiếu phiên hợp lệ. |
| POST /logout | 204 khi hủy phiên. |

POST thiếu hoặc sai CSRF token trả 403. Backend kiểm tra vai trò khi truy cập tài nguyên yêu cầu ADMIN.

## Tiêu chí nghiệm thu

Xem [test case UC1.1](../test-cases/TEST-CASES.md#uc11--đăng-ký-đăng-nhập-đăng-xuất) để chạy hồi quy theo từng mã ca.

- Email hợp lệ tạo đúng một USER. Khác chữ hoa/thường và yêu cầu đồng thời giữ duy nhất một tài khoản. Kiểm tra email sai, biên mật khẩu, xác nhận lệch và cố gán quyền ADMIN.
- Kiểm tra đăng nhập thành công với email chưa xác minh, lỗi chung, tài khoản vô hiệu hóa, giới hạn lần sai và hết thời gian giới hạn.
- Kiểm tra đổi mã phiên, cookie, timeout, CSRF, truy cập thiếu phiên, từ chối USER ở tài nguyên ADMIN và thu hồi phiên khi logout.
- Trên trình duyệt kiểm tra luồng đăng ký → đăng nhập → đăng xuất với MySQL test, tiếng Việt, bàn phím, focus và bố cục desktop/tablet/mobile. Ghi kết quả backend, frontend và tích hợp riêng.

## Kết quả kiểm thử

| Phạm vi | Kết quả |
| --- | --- |
| Backend | **PASSED**. `mvnw.cmd -B -ntp verify` chạy 6 test với JDK 25 và MySQL 8.4. Đã kiểm tra Flyway V2, email trùng đồng thời, USER, đăng nhập trước xác minh, giới hạn đăng nhập, CSRF, đổi mã phiên, cookie và thu hồi phiên. |
| Frontend | **PASSED**. `npm.cmd test` đạt 4/4 và `npm.cmd run build` thành công. |
| Tích hợp | **PASSED**. Chrome headless qua Vite, Spring Boot profile test và MySQL `fittrack_test` tại 1280, 768 và 375 px. Kiểm tra đăng ký, lỗi đăng nhập bằng tiếng Việt, đăng nhập, đăng xuất, từ chối mở lại trang bảo vệ, focus, Tab và tràn ngang. |

TC-UC1.1-08 đã đạt trên Spring Boot profile test. Sau 30 phút không sử dụng phiên, gọi lại API với cùng cookie trả 401. Kiểm tra HTTPS trên môi trường phát hành thuộc TC-UC1.1-10 và đang **NOT RUN**. Cờ Secure đã được xác minh bằng cấu hình test tương ứng. Bộ đếm đăng nhập nằm trong bộ nhớ của một tiến trình và được đặt lại khi ứng dụng khởi động lại.
