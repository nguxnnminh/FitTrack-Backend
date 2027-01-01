# UC4.1 — Lập và sửa kế hoạch tập theo tuần

**ACCEPTED** · [SPEC](../SPEC.md) · [ERD](../ERD-FITTRACK.md)

## Mô tả và tác nhân
USER tự lập lịch tập lặp theo tuần, chọn bài từ thư viện UC3.1, đặt mục tiêu từng hiệp và xem trước lịch. USER có thể sửa kế hoạch sau khi đã ghi buổi tập.

## Tiền điều kiện
USER đã đăng nhập và hoàn tất hồ sơ UC2.1 để vào Kế hoạch. Khi chỉnh sửa, USER phải là chủ sở hữu kế hoạch.

## Luồng chính
1. Mở Kế hoạch từ menu, đường dẫn trực tiếp hoặc nút “Thêm vào kế hoạch” trên trang chi tiết bài tập.
2. Tạo kế hoạch mới hoặc mở phiên bản mới nhất của kế hoạch đã có. Khi tạo mới, hệ thống lấy mục tiêu và kinh nghiệm tập từ hồ sơ.
3. Nhập tên kế hoạch dài 1–100 ký tự sau khi bỏ khoảng trắng hai đầu.
4. Chọn thứ trong tuần và thêm tối đa 30 bài đang hiển thị cho mỗi ngày. Mỗi thứ xuất hiện tối đa một lần trong lịch.
5. Nhập 1–20 hiệp cho mỗi bài. Mỗi hiệp có 1–999 lần lặp với bài REPS hoặc 1–3600 giây với bài TIME. Các giá trị phải là số nguyên và trường còn lại phải để trống.
6. Sắp xếp bài, xem trước lịch từ thứ Hai đến Chủ nhật. Ngày trống hiển thị “Chưa xếp bài”. Trên điện thoại, các ngày xếp theo chiều dọc.
7. Bấm Lưu. Hệ thống kiểm tra dữ liệu, lưu phiên bản mới và hiển thị lịch vừa lưu.

## Luồng thay thế và ngoại lệ
- Nếu thiếu hồ sơ, chuyển đến UC2.1 và giữ bài đã chọn. Sau khi lưu hồ sơ, quay lại Kế hoạch với bài đó. Chọn “Để sau” vẫn cho phép tra cứu và ghi trực tiếp.
- USER có thể bỏ bài, bỏ ngày hoặc lưu nháp trống. UC4.2 cho phép kích hoạt khi có ít nhất một ngày có bài.
- Bài đã ẩn trong lịch cũ được đánh dấu “Đã ẩn”. USER có thể giữ nguyên mã bài và chỉ tiêu, bỏ bài hoặc thay bằng bài đang hiển thị.
- Nếu dữ liệu sai, báo lỗi tại trường tương ứng. Nếu mất kết nối, giữ nội dung để thử lại. Nếu tab khác đã lưu phiên bản mới, yêu cầu tải lại trước khi sửa tiếp.
- Khi phiên hết hạn, yêu cầu đăng nhập lại. Từ chối yêu cầu ghi thiếu hoặc sai mã CSRF và mọi truy cập kế hoạch của người khác, kể cả từ ADMIN.

## Hậu điều kiện
Mỗi lần lưu thành công tạo một phiên bản cùng các ngày và bài riêng trong một giao dịch. Phiên bản đầu có số 1. Mỗi bản sau trỏ tới bản liền trước cùng chủ, tăng số phiên bản lên một và kế thừa mục tiêu, kinh nghiệm ban đầu. Mỗi bản có tối đa một bản kế tiếp. Nếu lưu thất bại, hệ thống hoàn tác toàn bộ giao dịch.

Buổi đã ghi liên kết với ngày của phiên bản lúc tập qua `workout_sessions.plan_day_id`. Buổi tự tập để trống trường này.

## Hợp đồng API
Theo thiết kế đề xuất, máy chủ xác định USER từ phiên, kiểm tra hồ sơ và quyền sở hữu khi đọc hoặc ghi. Yêu cầu lưu gồm tên, phiên bản đang sửa nếu có, các ngày từ 1 đến 7, mã bài, thứ tự, số hiệp và số lần hoặc số giây mỗi hiệp. Máy chủ kiểm tra loại bài theo danh mục, từ chối mã không tồn tại và mọi lần thêm mới bài ẩn. POST trả id của bản vừa lưu. GET theo id trả phiên bản, lịch và trạng thái bài ẩn.

## Tiêu chí nghiệm thu
Mở lại lịch phải thấy đúng ngày, thứ tự bài và chỉ tiêu. Đổi hồ sơ vẫn giữ mục tiêu và kinh nghiệm tại thời điểm tạo kế hoạch. Khi sửa 3 × 8 thành 4 × 10 rồi bỏ ngày tập, buổi cũ vẫn hiển thị mục tiêu 3 × 8 và ba hiệp thực tế 8, 8, 7 lần. Kiểm tra quyền truy cập, giới hạn nhập và thao tác trên Chrome ở 1440 px và 390 px.

## Kết quả kiểm thử
Các ca đã chạy được ghi riêng theo phạm vi thực tế. [Test case kế hoạch tập](../test-cases/TEST-CASES-KE-HOACH-TAP.md)

## Thiết kế đã duyệt

Phần lựa chọn thuộc [Hồ sơ UC2.1](UC2.1.md). Dùng cùng màn hình Hồ sơ cho cả luồng mở trực tiếp và luồng chuyển từ Kế hoạch.

### Trình lập kế hoạch

Chọn thứ để xem buổi, đặt tên tối đa 100 ký tự hoặc dùng tên thứ. Ngày trống hiển thị Nghỉ trên lịch và Chưa xếp bài trong trình sửa. Mỗi bài thuộc một phần WARMUP, MAIN hoặc COOLDOWN. REPS có thể thêm cận trên từ số lần tối thiểu đến 999. Nghỉ 0–3600 giây là giới hạn triển khai đề xuất. TIME dùng số giây và bỏ trống cả hai trường số lần. Có thể bỏ ngày, sắp xếp trong mỗi phần hoặc mở bảng hướng dẫn. Chọn Đổi bài để lọc cùng cơ chính, loại bài hiện tại và bài ẩn, ưu tiên bài chưa có trong ngày, ghi rõ ngày đã có. Đổi đơn vị đặt lại chỉ tiêu và nhắc kiểm tra. UC4.3 bổ sung lọc thiết bị và hạn chế theo câu trả lời.


- Màn hình Kế hoạch liệt kê kế hoạch của USER, cho tạo mới hoặc sửa bản mới nhất. Tên có thể sửa. Mục tiêu và kinh nghiệm chỉ đọc. Lưu nháp không kích hoạt.
- Chọn ngày để tìm bài hoặc nhận bài từ trang chi tiết. Mỗi dòng có tên bài, số hiệp, chỉ tiêu lần hoặc giây dùng chung cho các hiệp, nút lên, xuống, thay, bỏ. Cho xem trước cả tuần và khóa nút lưu trong khi gửi.
- API đề xuất dưới đường dẫn /api/v1/workout-plans gồm GET danh sách, GET /{id} xem một bản, POST tạo mới và POST /{id}/versions lưu từ bản đang mở. Báo xung đột nếu đã có bản kế tiếp.
- MySQL lưu workout_plans → plan_days → plan_exercises. Ràng buộc duy nhất trên tham chiếu phiên bản trước ngăn hai lần lưu đồng thời tạo hai bản kế tiếp. Buổi cũ giữ nguyên liên kết.
- Kiểm tra lịch sử bằng dữ liệu thử MySQL tại UC4.1 và qua giao diện khi có UC5.1–5.2. UC4.2 phụ trách lịch theo ngày thực tế, UC4.3 phụ trách gợi ý.

## Điều chỉnh giao diện kế hoạch tuần

- Trong chế độ chỉnh sửa, USER có thể đặt 1–7 buổi mỗi tuần hoặc chọn Linh hoạt. Bộ chọn ngày làm mờ và vô hiệu hóa các ngày chưa chọn khi đủ số ngày. Có thể bỏ chọn ngày trống. Với ngày đã có bài, mở ngày đó rồi dùng Bỏ ngày tập.
- Lưu với số buổi cố định yêu cầu đúng số ngày có bài. Ngày đã chọn nhưng chưa có bài không được tính. Hộp Ngày tập căn giữa, co theo nội dung và khóa nút Lưu ngày tập khi chưa chọn đủ ngày. Trình chỉnh sửa khóa nút Lưu kế hoạch khi chưa đủ ngày có bài. Với chế độ Linh hoạt, quy tắc lưu nháp cũ vẫn áp dụng. API nhận tùy chọn sessionsPerWeek và từ chối nếu khác số ngày có bài gửi lên. Cơ sở dữ liệu lưu các ngày có bài. Số buổi khi mở lại được suy ra từ các ngày đã lưu.
- Bấm ảnh hoặc Hướng dẫn để mở bảng bên. Lưu ý về form hiện sẵn, các mục hướng dẫn khác thu gọn khi có nội dung. Bảng Đổi bài thể hiện tên bài đang đổi, ảnh, nhóm cơ chính, dụng cụ, ngày đã xếp và nút Chọn bài. Có thể đóng bằng X, Escape hoặc bấm vùng nền.
- Bắt đầu buổi tập và lưu kết quả thuộc UC5.1. UC4.1 lưu chỉ tiêu dự kiến của kế hoạch.

- Khi chọn Thêm bài hoặc Đổi bài, danh sách ghi rõ Theo số lần (rep) hoặc Theo thời lượng. Trình sửa lấy đơn vị từ loại bài trong danh mục. Bài REPS mở ô Lần ngay khi thêm. Bài TIME mở ô Giây. Số giây nghỉ là chỉ tiêu riêng.

## Xóa khỏi danh sách

1. USER mở một kế hoạch đã lưu và chọn **Xóa khỏi danh sách**. Hộp xác nhận hiển thị tên kế hoạch. **Hủy** giữ nguyên kế hoạch và nội dung chưa lưu.
2. Khi xác nhận thành công, trang bỏ mục vừa ẩn khỏi danh sách và mở kế hoạch còn lại mới nhất, hoặc mở kế hoạch mới nếu danh sách trống. Phiên bản cũ của cùng kế hoạch không xuất hiện thay thế. Nếu có chỉnh sửa chưa lưu, hộp xác nhận báo rằng nội dung đó sẽ bị bỏ.
3. API `POST /api/v1/workout-plans/{id}/archive` yêu cầu đăng nhập, hồ sơ USER, CSRF và quyền sở hữu. Trả 204 khi ẩn hoặc lặp lại yêu cầu đã thành công, 404 cho ID ngoài quyền sở hữu, 409 nếu phiên bản đã có bản kế tiếp. Sửa phiên bản đã ẩn trả 409.
4. V18 cập nhật `archived_at`. API đọc chi tiết cho chủ kế hoạch giữ nguyên dữ liệu của mọi phiên bản. Kiểm thử buổi tập thực tế qua giao diện thuộc UC5.

- Khi vào Kế hoạch, mở mặc định bản lưu mới nhất còn hiện trong danh sách. Kế hoạch trống chỉ tự mở khi chưa có bản lưu. Có thể chủ động chọn Tạo mới hoặc một bản lưu khác.
- Lịch tuần làm mờ và khóa ngày nghỉ sau khi chốt ngày tập. Ngày đã chọn nhưng chưa thêm bài hiển thị Chưa xếp bài. Số buổi đã chọn hiển thị riêng với kinh nghiệm tập từ hồ sơ.

- Nếu yêu cầu ẩn chưa phản hồi sau 10 giây, hộp xác nhận mở lại nút Hủy và nút xác nhận. Người dùng có thể thử lại hoặc đóng hộp và tải lại danh sách để kiểm tra kết quả.

- API UC4.1 yêu cầu số hiệp, số lần và cận trên của khoảng lặp ở dạng số nguyên JSON. Giá trị thập phân bị từ chối với HTTP 400 trước khi ghi kế hoạch.

## Thêm bài từ chi tiết và chặn trùng trong buổi

- Nút **Thêm vào kế hoạch** mở kế hoạch gần nhất hoặc bản nháp mới, kèm bài đã chọn. USER chọn ngày trên lịch tuần. Nút trên trang kế hoạch ghi tên bài, phần **Bài tập chính** và thứ đầy đủ.
- Sau khi thêm, URL bỏ tham số chọn bài và nút ẩn ngay. Thao tác đưa bài vào bản đang chỉnh. USER vẫn bấm **Lưu kế hoạch** để lưu.
- Nếu ngày đang chọn đã có bài ở Khởi động, Bài tập chính hoặc Thả lỏng, nút thêm nhanh ẩn. Bộ chọn thêm và đổi bài cũng loại bài đã có trong ngày. Ngày khác vẫn có thể dùng bài đó.
- API trả 400 khi tạo hoặc sửa làm phát sinh thêm một lượt trùng trong cùng ngày. Kế hoạch cũ từng có bài trùng có thể xem và sửa mà không tăng số lượt trùng. Mỗi ngày có tối đa 30 bài.


## Quy tắc phân biệt bản ghi

Hai kế hoạch cùng tên và lịch khác nhau được lưu riêng theo ID. Tên không dùng làm khóa chống trùng.

Task LMS: **Kế hoạch và lịch tập (UC4.1, UC4.2)**. Nhánh này bàn giao kế hoạch tuần. So sánh buổi tập đã ghi chờ UC5.
