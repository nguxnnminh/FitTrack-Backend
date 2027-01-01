# UC1.2 — Quản lý tài khoản cá nhân

**Trạng thái:** **ACCEPTED** ở phạm vi local. Chủ dự án đã nghiệm thu sau kiểm thử backend, frontend và tích hợp. Căn cứ SPEC bản duyệt 25/12/2026 và OD04. Cả hai repo dùng nhánh `feature/uc1.2-personal-account`, mang theo thay đổi UC1.1 chưa commit theo phê duyệt của chủ dự án.

## Mô tả và tác nhân

USER hoặc ADMIN xem email và trạng thái xác minh của chính mình, đồng thời có thể đổi mật khẩu. Quản lý hồ sơ cá nhân thuộc UC2.

## Tiền điều kiện

Người dùng có phiên hợp lệ. Backend xác định tài khoản từ phiên. Khi đổi mật khẩu, yêu cầu cần CSRF token hợp lệ và người dùng phải xác nhận được mật khẩu hiện tại.

## Luồng chính

| Thao tác | Các bước | Hậu điều kiện khi thành công |
| --- | --- | --- |
| Xem tài khoản | Người dùng mở trang Tài khoản. Backend lấy email và trạng thái xác minh của tài khoản gắn với phiên. | Giao diện hiển thị email chỉ đọc và trạng thái xác minh. Lượt xem không ghi dữ liệu. |
| Đổi mật khẩu | Người dùng nhập mật khẩu hiện tại, mật khẩu mới và xác nhận. Backend kiểm tra đầu vào, giới hạn xác nhận sai và mật khẩu hiện tại. Nếu hợp lệ, ghi bản băm mới và tăng phiên bản xác thực trong cùng giao dịch. | Mọi phiên cũ mất quyền truy cập. Giao diện báo thành công và về đăng nhập. Mật khẩu mới dùng được, mật khẩu cũ bị từ chối. |

## Luồng thay thế và ngoại lệ

- **Hết phiên hoặc thiếu phiên.** API trả 401. Giao diện yêu cầu đăng nhập lại. Dữ liệu tài khoản không thay đổi.
- **Gửi thêm danh tính tài khoản khác.** Backend dùng tài khoản gắn với phiên. Dữ liệu và phiên của tài khoản khác giữ nguyên.
- **Dữ liệu sai.** Mật khẩu hiện tại sai, mật khẩu mới không hợp lệ, trùng mật khẩu hiện tại hoặc xác nhận lệch trả 400. Mật khẩu và phiên hiện hành giữ nguyên, trừ khi phiên bị thu hồi hoặc hết hạn độc lập. Bản đã nghiệm thu kiểm tra mật khẩu mới trong khoảng 8–128 điểm mã Unicode, có chữ số và ký tự đặc biệt và giữ nguyên khoảng trắng.
- **Vượt giới hạn.** Sau 5 lần xác nhận mật khẩu hiện tại sai trong 15 phút, yêu cầu tiếp theo bị trả 429. Bộ đếm dùng chung giữa các phiên của cùng tài khoản. Người dùng thử lại sau khi hết cửa sổ giới hạn.
- **Thiếu hoặc sai CSRF.** Yêu cầu đổi mật khẩu bị trả 403, dữ liệu và phiên giữ nguyên.
- **Hai yêu cầu đổi đồng thời.** Chỉ một lần ghi thành công. Yêu cầu còn lại không ghi đè mật khẩu và phải xác thực lại nếu phiên đã mất hiệu lực.

### Quy tắc đổi mật khẩu

Mật khẩu **mới** khi đổi áp dụng cùng quy tắc 8–128 điểm mã, có chữ số và ký tự đặc biệt như UC1.1. Mật khẩu **hiện tại** đối chiếu theo thông tin đã lưu. Bổ sung kiểm thử biên, thiếu từng loại ký tự, đổi từ tài khoản theo quy tắc cũ và thu hồi phiên sau đổi. Truy vết TC-UC1.2-03, TC-UC1.2-04, TC-UC1.2-07 và TC-UC1.2-09. Kết quả lượt sửa ghi riêng trong TEST-CASES.md.

## Hậu điều kiện

Đổi thành công ghi password_hash và tăng authentication_version trong cùng giao dịch. Mọi phiên cũ phải xác thực lại. Email chỉ đọc. Khi xác nhận sai, giữ dữ liệu tài khoản và cập nhật bộ đếm giới hạn.

## Hợp đồng API

| API | Yêu cầu và kết quả |
| --- | --- |
| GET /api/v1/account/me | 200 trả email và emailVerified của tài khoản trong phiên. 401 nếu chưa xác thực. |
| POST /api/v1/account/password | Nhận currentPassword, newPassword và newPasswordConfirmation. 204 khi đổi thành công, 400 khi dữ liệu hoặc xác nhận sai, 401 nếu thiếu phiên, 403 nếu CSRF sai hoặc thiếu và 429 khi vượt giới hạn. |

API dùng cùng origin và cookie phiên hiện hành. Phản hồi lỗi hiển thị tiếng Việt. Danh tính lấy từ phiên phía server. Không ghi mật khẩu vào nhật ký hoặc trả mật khẩu trong phản hồi.

## Kiểm thử bắt buộc

Xem [test case UC1.2](../test-cases/TEST-CASES.md#uc12--quản-lý-tài-khoản-cá-nhân) để chạy và ghi kết quả trước khi trình nghiệm thu.

- Khách bị từ chối. Hai tài khoản chỉ đọc và sửa được tài khoản của mình, kể cả khi gửi thêm trường nhận dạng của tài khoản khác.
- Kiểm tra mật khẩu hiện tại sai, xác nhận lệch, mật khẩu mới trùng mật khẩu cũ, giới hạn 8 và 128 ký tự, chữ số và ký tự đặc biệt, Unicode và khoảng trắng.
- Kiểm tra CSRF thiếu hoặc sai, lần xác nhận thứ sáu bị chặn qua các phiên, và được thử lại sau 15 phút.
- Trên MySQL thật, xác nhận mật khẩu cũ bị từ chối, mật khẩu mới dùng được, tất cả phiên cũ mất quyền truy cập và hai yêu cầu đổi đồng thời với cùng mật khẩu cũ chỉ có một yêu cầu thành công.
- Chạy lại hồi quy UC1.1. Kiểm tra trình duyệt với luồng xem tài khoản, đổi mật khẩu và đăng nhập lại trên desktop, tablet và mobile, gồm tiếng Việt, bàn phím và focus.

## Kết quả kiểm thử

| Phạm vi | Kết quả |
| --- | --- |
| Backend | **PASSED**. `mvnw.cmd -B -ntp verify` đạt 9/9 trên JDK 25 và MySQL 8.4 `fittrack_test`. Flyway áp dụng V3. Bao phủ quyền sở hữu, CSRF, giới hạn qua nhiều phiên, hết thời hạn theo đồng hồ kiểm thử, mật khẩu Unicode và biên, đổi đồng thời, thu hồi phiên và hồi quy UC1.1. |
| Frontend | **PASSED**. `npm.cmd test` đạt 6/6 và `npm.cmd run build` thành công trên Node 24 LTS. |
| Tích hợp | **PASSED**. Chrome headless → Vite → Spring Boot profile test → MySQL `fittrack_test` ở 1280, 768 và 375 px. Đã kiểm tra email chỉ đọc, trạng thái xác minh, Tab và focus, lỗi tiếng Việt, đổi mật khẩu, quyền truy cập sau đổi và đăng nhập lại. |

Giới hạn xác nhận sai dùng bộ nhớ của tiến trình và đặt lại khi backend khởi động lại. Phiên bản xác thực lưu trong MySQL và được kiểm tra trên yêu cầu từ các phiên cũ. Kiểm tra trên môi trường phát hành qua HTTPS **NOT RUN** trong lượt local này.
