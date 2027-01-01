# UC2.2 — Số đo và lịch sử

## Mô tả và tác nhân
USER ghi chiều cao, cân nặng hoặc tỉ lệ mỡ cơ thể theo ngày, xem lại các lần đo của mình. Dùng bảng measurements từ V11, kể cả các lần đã ghi ở UC2.1.

## Tiền điều kiện
USER đã đăng nhập. Có thể ghi trước khi hoàn tất hồ sơ và khi chưa có kế hoạch.

## Luồng chính
1. Từ hồ sơ hoặc dashboard, mở Số đo và lịch sử.
2. Chọn ngày đo (mặc định hôm nay) và nhập ít nhất một chỉ số.
3. Bấm Lưu số đo. Hệ thống ghi một lần đo mới, thông báo thành công và cập nhật danh sách.
4. Xem lịch sử từ mới đến cũ. Mỗi dòng chỉ hiển thị giá trị đã ghi ở lần đó. Các lần cùng ngày xếp theo thời điểm ghi, sau đó theo ID giảm dần.
5. Hồ sơ và dashboard lấy riêng giá trị gần nhất có dữ liệu của từng chỉ số. Khi đã có hồ sơ, BMR và TDEE được tính lại theo UC2.1.

6. Trên Trang chủ, thẻ Cân nặng hiển thị tối đa 7 ngày đo gần nhất, chọn lần ghi cuối có cân nặng của mỗi ngày. Khi có ít nhất hai ngày, nối các điểm theo thứ tự ngày. Bấm thẻ để mở Số đo và lịch sử. Liên kết Cập nhật hồ sơ mở Hồ sơ.

## Luồng thay thế và ngoại lệ
- Khi chưa đo, hiện “Chưa có dữ liệu”. Ghi bù ngày cũ giữ nguyên chỉ số mới hơn.
- Từ chối ngày thiếu, ngày tương lai, lần đo trống hoặc giá trị sai. Chiều cao 100–250 cm, cân nặng 25–350 kg, BF% lớn hơn 0 và nhỏ hơn 100. Tối đa hai chữ số thập phân.
- Khóa nút trong lúc gửi. Lỗi tải cho phép thử lại. Lỗi lưu giữ dữ liệu nhập. Hết phiên yêu cầu đăng nhập.
- Tài khoản do backend xác định từ phiên. Không cho truy xuất số đo người khác.

## Hậu điều kiện
Thành công thêm một bản ghi, giữ nguyên lịch sử và mục tiêu. Yêu cầu sai không ghi dữ liệu.

## Hợp đồng API
GET /api/v1/measurements trả 200 và danh sách gồm measuredDate (YYYY-MM-DD), heightCm, weightKg, bodyFatPct. POST cùng đường dẫn nhận các trường trên và CSRF, trả 204 khi lưu thành công. Lỗi dữ liệu 400, chưa đăng nhập 401, thiếu CSRF 403.

## Tiêu chí nghiệm thu
Đạt các ca TC-UC2.2-01 đến 06 trên MySQL thật, gồm ghi riêng từng chỉ số, dữ liệu cũ, quyền riêng tư và giao diện responsive.

## Kết quả kiểm thử
[Xem từng ca](../test-cases/TEST-CASES-HO-SO.md).


## Quy tắc phân biệt bản ghi

Hai lần ghi thủ công cùng ngày vẫn lưu thành hai bản ghi riêng dù mọi số đo giống nhau. Ngày đo có thể trùng. ID xác định lần ghi.
