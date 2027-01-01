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
| Sửa | ADMIN chọn một bài, cập nhật trường cần đổi và lưu. | Bài giữ ID. Nếu tên gốc hoặc thiết bị đổi, liên kết minh họa cũ được bỏ để tránh sai biến thể. |
| Ẩn | ADMIN chọn Ẩn đi trên bài đang hiển thị. | Bài còn trong danh sách quản trị và giữ ID, dữ liệu, tham chiếu lịch sử. USER không thấy bài và nhận 404 khi mở trực tiếp. |

## Hậu điều kiện

Sau khi thành công, dữ liệu và trạng thái hiển thị phản ánh kết quả trong bảng luồng chính. Yêu cầu bị từ chối hoặc bị hủy không thay đổi bản ghi.

## Luồng thay thế và ngoại lệ

ADMIN có thể hủy biểu mẫu trước khi lưu. Dữ liệu không hợp lệ trả 400. Thiếu phiên trả 401, sai quyền hoặc thiếu CSRF khi ghi trả 403. ID không tồn tại khi sửa hoặc ẩn trả 404. Các yêu cầu bị từ chối không ghi thay đổi. Khi lỗi tải danh sách, ADMIN có thể thử lại.

## Dữ liệu và cách hiển thị

ADMIN sửa instructions và safety trong MySQL. Với 131 bài có dữ liệu GymPlan, trang USER ưu tiên gymplan.json theo animation_slug, kể cả 28 bài có mã gymvisual-. Với 15 bài còn lại, trang USER dùng gymvisual/vi.json. Biểu mẫu ADMIN không cập nhật các tệp này. Khi đổi tên hoặc dụng cụ, backend bỏ liên kết minh họa và trang USER đọc nội dung từ API. Độ khó lưu dạng chuỗi 1–5. Nhãn dụng cụ hiển thị bằng tiếng Anh.

## Điều kiện nghiệm thu theo mentor

Khi loại một bài đã có trong kế hoạch, ADMIN chỉ được ẩn. DELETE đặt active = FALSE và giữ ID để kế hoạch cũ vẫn tham chiếu được. USER không thể thêm bài ẩn từ thư viện. Kiểm tra kế hoạch thật phụ thuộc UC4.1.

## Hợp đồng API

`GET /api/v1/admin/exercises` trả danh sách quản trị. `POST` tạo mới trả 201. `PUT /{id}` sửa và `DELETE /{id}` ẩn trả 204. Yêu cầu ghi cần CSRF.

## Kiểm thử bắt buộc

Bổ sung TC-UC3.2-03.

TC-UC3.2-01 đến TC-UC3.2-02 và TC-CATALOG-01 đến TC-CATALOG-03. TC-UC3.2-02 kiểm tra ADMIN tạo và sửa bài Cardio, ẩn bài và USER nhận 404 ở đường dẫn chi tiết. Giao diện hiển thị Cardio, còn API dùng giá trị `Tim mạch` cho cả ghi dữ liệu và lọc.

Xem bước chạy và kết quả theo mã trong [TEST-CASES-DANH-MUC.md](../test-cases/TEST-CASES-DANH-MUC.md).

ADMIN chọn độ khó 1–5 bằng sao khi tạo hoặc sửa bài. Backend kiểm tra giá trị và lưu mức đã chọn. Bảng quản trị hiển thị số sao tô đầy tương ứng.
