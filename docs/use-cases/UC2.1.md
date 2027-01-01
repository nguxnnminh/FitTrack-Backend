# UC2.1 — Hồ sơ và mục tiêu

## Mô tả và tác nhân
USER trưởng thành thiết lập hồ sơ để xem BMR, TDEE ước tính và chuẩn bị vào kế hoạch. Backend xác định chủ sở hữu từ phiên đăng nhập.

## Tiền điều kiện
Có tài khoản và phiên còn hiệu lực. Có thể ghi số đo trực tiếp khi chưa có hồ sơ.

## Luồng chính
1. Sau đăng ký, người dùng đăng nhập rồi thiết lập hồ sơ hoặc chọn Để sau.
2. Từ Trang chủ hoặc menu Hồ sơ, mở biểu mẫu ba bước.
3. USER nhập ngày sinh, giới tính dùng cho công thức, chiều cao, cân nặng, mức hoạt động, mục tiêu và kinh nghiệm. BF% tùy chọn.
4. Backend lưu hồ sơ và lần đo đầu cùng giao dịch. Giao diện hiển thị năng lượng ước tính.
5. USER có thể sửa hồ sơ. Chỉ số thay đổi được lưu thành lần đo mới. Gửi lại cùng số liệu không tạo lần đo trùng.

## Luồng thay thế và ngoại lệ
- Để sau đưa về trang chủ.
- Từ đủ 18 tuổi tính theo ngày sinh. Chiều cao 100–250 cm và cân nặng 25–350 kg, lấy cả hai biên. BF% khi nhập phải lớn hơn 0 và nhỏ hơn 100. Số đo có tối đa hai chữ số thập phân.
- Từ chối dữ liệu thiếu hoặc ngoài giới hạn. Lỗi lưu giữ nguyên biểu mẫu để sửa hoặc gửi lại. Hết phiên yêu cầu đăng nhập lại.
- USER chỉ đọc và ghi hồ sơ của chính mình. Ghi dữ liệu yêu cầu CSRF.

## Mục tiêu cá nhân
Chọn một trong tám mục tiêu gồm giảm cân, giảm mỡ, tăng cân, tăng cơ, tăng cơ giảm mỡ, tăng sức mạnh, duy trì vóc dáng và cải thiện sức khỏe. Cân nặng mục tiêu (25–350 kg) và BF% mục tiêu (lớn hơn 0 và nhỏ hơn 100) tùy chọn, tối đa hai chữ số thập phân. Xóa giá trị rồi lưu để bỏ đích tương ứng. V12 lưu riêng hai giá trị trong profiles. Dashboard hiển thị đích đã nhập bên cạnh mục tiêu. Chỉ số hiện tại dùng để tính BMR và TDEE. Đổi riêng mục tiêu không tạo lần đo. Hồ sơ WEIGHT cũ giữ nhãn Quản lý cân nặng đến khi chọn lại.

GET và POST /api/v1/profile dùng targetWeightKg và targetBodyFatPct, nhận số hoặc null.

## Quy tắc tính năng lượng
BMR (kcal/ngày) = 10 × cân nặng (kg) + 6,25 × chiều cao (cm) − 5 × tuổi tròn + hệ số (+5 cho nam, −161 cho nữ).
TDEE = BMR chưa làm tròn × hệ số vận động. Các mức ít, nhẹ, vừa, cao và rất cao lần lượt dùng 1,2 / 1,375 / 1,55 / 1,725 / 1,9. Hiển thị làm tròn đến kcal gần nhất. Mỗi chỉ số lấy từ lần gần nhất có giá trị. BF% không tham gia công thức.

## Hậu điều kiện
Lưu thành công tạo hoặc cập nhật hồ sơ cá nhân. Lỗi xác thực dữ liệu không tạo hồ sơ hoặc số đo. Thao tác lập kế hoạch thực tế thuộc UC4.

## Hợp đồng API
GET /api/v1/profile trả 204 khi chưa có hồ sơ, 200 kèm hồ sơ, BMR và TDEE khi đã có. POST cùng đường dẫn lưu dữ liệu của chủ phiên và trả 204. Dữ liệu sai trả 400, thiếu phiên trả 401, thiếu CSRF khi ghi trả 403.

## Tiêu chí nghiệm thu
Hoàn tất các ca UC2.1 về quyền bỏ qua, biên dữ liệu, quyền sở hữu và công thức tính. Kiểm tra trên MySQL thật và trình duyệt.

## Kết quả kiểm thử
Xem [test case UC2](../test-cases/TEST-CASES-HO-SO.md).


## Giao diện Hồ sơ · Đã duyệt thiết kế

Khi thiết lập hoặc chỉnh sửa Hồ sơ UC2.1, hiển thị ba bước trong giao diện sáng của FitTrack. Dùng thanh tiến độ, nút Quay lại và Tiếp tục. Khi quay lại một bước, giữ các giá trị đã nhập.

1. **Mục tiêu.** Hiển thị đủ tám mục tiêu hiện có dưới dạng thẻ chọn một, có tên và dấu chọn rõ ràng. Hiển thị trường cân nặng mục tiêu và BF% mục tiêu theo quy tắc UC2.1.
2. **Kinh nghiệm tập.** Hiển thị các mức hiện có dưới dạng thẻ chọn một. Giữ các giá trị gửi tới API UC2.1.
3. **Thông tin tính BMR và TDEE.** Giữ ngày sinh, giới tính dùng cho công thức, chiều cao, cân nặng, mức vận động và BF% tùy chọn. Mức vận động dùng thẻ chọn một. Lưu hồ sơ ở bước cuối.

Desktop bố trí thẻ theo lưới và có tóm tắt lựa chọn. Mobile xếp thẻ theo một cột. Thẻ dùng điều khiển radio để thao tác được bằng bàn phím. Khi mở Hồ sơ trực tiếp, lưu và hiển thị hồ sơ vừa cập nhật. Khi chỉnh sửa, nạp sẵn các lựa chọn đã lưu. Chọn Để sau vẫn cho phép rời luồng và tiếp tục tra cứu.
