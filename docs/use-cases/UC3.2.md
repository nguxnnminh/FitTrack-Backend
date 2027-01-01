# UC3.2 — Quản lý bài tập

**Trạng thái:** ACCEPTED local cho bản đã nghiệm thu. Hồi quy nhánh tích hợp được ghi riêng trong bộ test.

## Mô tả và tác nhân

ADMIN duy trì thông tin bài tập và trạng thái hiển thị cho USER.

## Tiền điều kiện

Có phiên ADMIN. Thao tác ghi cần CSRF hợp lệ. Sửa và ẩn cần ID bài tập tồn tại.

## Luồng chính

| Thao tác | Các bước | Hậu điều kiện khi thành công |
| --- | --- | --- |
| Xem danh sách | ADMIN mở quản trị bài tập và xem trạng thái từng bài. | Danh sách hiển thị cả bài đang hoạt động và bài đã ẩn. |
| Tạo | ADMIN mở biểu mẫu, nhập tên gốc, tên tiếng Việt, nhóm cơ, thiết bị, độ khó, kiểu ghi, hướng dẫn và lưu ý rồi lưu. | MySQL tạo bài có ID riêng. USER thấy bài đang hiển thị. |
| Sửa | ADMIN chọn một bài, cập nhật trường cần đổi và lưu. | Bài giữ ID. ADMIN có thể chọn lại nguồn minh họa và sửa nội dung USER thấy. |
| Hiển thị lại | ADMIN chọn Hiển thị lại và xác nhận. | Bài xuất hiện cho USER với cùng ID. Nếu trùng tên và thiết bị với bài đang hiện, trả 409. |
| Ẩn | ADMIN chọn Ẩn đi trên bài đang hiển thị. | Bài còn trong danh sách quản trị và giữ ID, dữ liệu, tham chiếu lịch sử. USER không thấy bài và nhận 404 khi mở trực tiếp. |

## Hậu điều kiện

Sau khi thành công, dữ liệu và trạng thái hiển thị phản ánh kết quả trong bảng luồng chính. Yêu cầu bị từ chối hoặc bị hủy không thay đổi bản ghi.

## Luồng thay thế và ngoại lệ

ADMIN có thể hủy biểu mẫu trước khi lưu. Dữ liệu không hợp lệ trả 400. Thiếu phiên trả 401, sai quyền hoặc thiếu CSRF khi ghi trả 403. ID không tồn tại khi sửa hoặc ẩn trả 404. Các yêu cầu bị từ chối không ghi thay đổi. Khi lỗi tải danh sách, ADMIN có thể thử lại.

## Dữ liệu và cách hiển thị

ADMIN đăng nhập vào dashboard `/quan-tri`. Trang quản lý bài tập dùng cùng thanh điều hướng. Nút Xem giao diện người dùng mở Trang chủ và có lối quay về dashboard.

Form có tên, nhóm cơ, thiết bị, độ khó, cách ghi, trọng lượng cơ thể, chuẩn bị, cách thực hiện, lưu ý về form, mẹo và mô tả. Khi ADMIN lưu nội dung tùy chỉnh, USER xem dữ liệu đó từ MySQL. Bài có sẵn chưa được sửa tiếp tục lấy hướng dẫn từ GymPlan hoặc nội dung Việt hóa.

Nguồn minh họa gồm giữ nguồn hiện tại, không dùng minh họa, video GymPlan và GIF Gym Visual local. ADMIN xem trước từ danh mục có sẵn. Backend chỉ nhận khóa nguồn trong danh mục, không nhận đường dẫn tùy ý. GIF và JPG đi kèm chỉ dùng local.

Migration V15.2 lưu nguồn, các trường hướng dẫn bổ sung và khóa duy nhất cho bài đang hiển thị theo tên và thiết bị. Khóa này áp dụng khi tạo, sửa và hiện lại.

## Điều kiện nghiệm thu theo mentor

Khi loại một bài đã có trong kế hoạch, ADMIN chỉ được ẩn. DELETE đặt active = FALSE và giữ ID để kế hoạch cũ vẫn tham chiếu được. USER không thể thêm bài ẩn từ thư viện. Kiểm tra kế hoạch thật phụ thuộc UC4.1.

## Hợp đồng API

`GET /api/v1/admin/exercises` trả danh sách quản trị. `POST` tạo mới trả 201. `PUT /{id}` sửa và `DELETE /{id}` ẩn trả 204. `POST /api/v1/admin/exercises/{id}/reactivate` hiện lại và trả 204. Yêu cầu ghi cần CSRF.

## Kiểm thử bắt buộc

Bổ sung TC-UC3.2-03.

TC-UC3.2-01 đến TC-UC3.2-02 và TC-CATALOG-01 đến TC-CATALOG-03. TC-UC3.2-02 kiểm tra ADMIN tạo và sửa bài Cardio, ẩn bài và USER nhận 404 ở đường dẫn chi tiết. Giao diện hiển thị Cardio, còn API dùng giá trị `Tim mạch` cho cả ghi dữ liệu và lọc.

Xem bước chạy và kết quả theo mã trong [TEST-CASES-DANH-MUC.md](../test-cases/TEST-CASES-DANH-MUC.md).

ADMIN chọn độ khó 1–5 bằng sao khi tạo hoặc sửa bài. Backend kiểm tra giá trị và lưu mức đã chọn. Bảng quản trị hiển thị số sao tô đầy tương ứng.
