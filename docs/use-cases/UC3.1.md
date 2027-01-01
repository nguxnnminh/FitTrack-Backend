# UC3.1 — Tra cứu bài tập

**Trạng thái** · ACCEPTED local. Chủ dự án đã nghiệm thu danh mục 146 bài và phần minh họa. Bản 100 bài là mốc nghiệm thu trước đó.

## Mô tả và tác nhân

USER tra cứu động tác để xem cách thực hiện, nhóm cơ, thiết bị và độ khó trước khi tập.

## Tiền điều kiện

USER có phiên hợp lệ. Một bài phải đang hiển thị để mở được chi tiết. Việc tra cứu độc lập với hồ sơ và kế hoạch tập.

## Luồng chính

1. USER mở thư viện. Hệ thống tải các bài đang hiển thị và phân trang 12 bài.
2. USER tìm theo một phần tên hoặc bí danh, kết hợp bộ lọc nhóm cơ, thiết bị và độ khó. Bản local hiển thị tên bài tiếng Anh. Bộ lọc dùng nhóm cơ và dụng cụ GymPlan. Bài dùng nhiều dụng cụ xuất hiện khi chọn từng dụng cụ tương ứng.
   - Thư viện có 29 nhóm. Bấm vùng cơ trên sơ đồ để đổi nhóm, giữ các điều kiện khác và về trang đầu. Trên điện thoại, mở “Chọn nhóm cơ trên sơ đồ”. Hai nhóm tổng hợp Full body & cardio và Lưng/xô chỉ có trong danh sách lọc, mỗi nhóm một lần.
   - Tên dụng cụ trên thẻ, bộ lọc, ảnh thiết bị và trang chi tiết dùng tiếng Anh. V15.1 quy đổi các giá trị cũ trong MySQL.
3. USER mở chi tiết để xem cơ chính, cơ phụ, thiết bị, độ khó, cách thực hiện và lưu ý kỹ thuật. USER chọn phát minh họa nếu bài có media phù hợp. GymPlan dùng nhãn **Full body & cardio**.

Sơ đồ chi tiết chỉ minh họa, không có nút hoặc liên kết. Màu cam đậm biểu thị cơ chính, cam nhạt biểu thị cơ hỗ trợ. Với Full body & cardio, toàn thân được tô màu và cơ hỗ trợ vẫn có màu riêng.

Trên thẻ danh sách và trang chi tiết, bấm **Phát minh họa** để phát tại chỗ, bấm **Dừng minh họa** để trở về ảnh tĩnh. Với 28 bài có cả hai nguồn, Video GymPlan là lựa chọn ban đầu. **Xem video GymPlan** và **Xem GIF Gym Visual** chuyển nguồn ngay trên cả hai trang. Danh sách dành sẵn chỗ cho nút đổi nguồn và căn thẳng hàng tên, nhóm cơ, dụng cụ và độ khó. Chi tiết dùng hai cột hướng dẫn độc lập trên màn hình rộng, một cột trên điện thoại. Video phát lặp, tắt âm thanh và phát trong trang. Dùng Enter hoặc Space khi nút có tiêu điểm.

## Luồng thay thế và ngoại lệ

Kết quả rỗng có thông báo và nút xóa bộ lọc. Bài thiếu media vẫn có hướng dẫn bằng văn bản. Khi video lỗi, hiển thị ảnh tĩnh và thông báo “Chưa tải được minh họa. Bấm phát để thử lại.” Bấm Phát minh họa để tải lại. Lỗi tải danh mục có nút Thử lại. Phiên không hợp lệ trả 401. Mở trực tiếp bài đã ẩn hoặc ID không tồn tại trả 404.

## Hậu điều kiện

USER nhận danh sách hoặc chi tiết được phép xem. Tìm, lọc, mở bài và phát media không ghi thay đổi vào danh mục.

## Dữ liệu và cách hiển thị

131 bài có dữ liệu GymPlan gồm tên, nhóm cơ chính, cơ hỗ trợ nếu có, dụng cụ, trình độ, cách thực hiện, lưu ý về form, mẹo và mô tả. Nội dung tiếng Việt lấy từ [API GymPlan](https://api.galaxy-fitness.com/docs) và phần lưu ý về form từ từng trang bài tập. Video MP4 lấy từ [workout-free-videos v2.2.0](https://github.com/namnq/workout-free-videos/tree/v2.2.0). 28 bài có thêm GIF Gym Visual. Với 15 biến thể chưa có video tương ứng, giữ GIF và hướng dẫn cũ. Độ khó của FitTrack vẫn hiển thị bằng sao.

## Nguồn dữ liệu và minh họa

| Nội dung | Nguồn | Tệp frontend và phạm vi |
|---|---|---|
| GIF | [omercotkd/exercises-gifs](https://github.com/omercotkd/exercises-gifs/tree/ebf642cd90fdf73a6c73e7127e93b607b12c229e), bản ZIP do chủ dự án cung cấp | `public/gymvisual/<id>.gif`. Có 100 tệp, 43 bài đang hiển thị sử dụng. Kho nguồn là bản sao lưu, chưa xác minh quyền phân phối. |
| Ảnh tĩnh cho GIF | [hasaneyldrm/exercises-dataset](https://github.com/hasaneyldrm/exercises-dataset), trường image | `public/gymvisual/<id>.jpg`. Giấy phép dữ liệu mô tả không tự động áp dụng cho ảnh. |
| MP4 | [namnq/workout-free-videos v2.2.0](https://github.com/namnq/workout-free-videos/tree/v2.2.0), CC0 | `public/gymplan/<slug>.mp4`, 131 tệp. Ảnh JPG cùng tên lấy từ khung hình đầu của video. |
| Hướng dẫn GymPlan | [Bản xuất tiếng Việt](https://api.galaxy-fitness.com/docs) với `lang=vi`, 131 bài có nhãn CC0. Lưu ý về form lấy từ trang GymPlan tương ứng. | `src/components/exercises/gymplan.json` theo mã minh họa, ưu tiên cả khi bài có GIF. |
| Hướng dẫn cũ | Nội dung FitTrack biên soạn, có liên kết GymNha khi có bài tương ứng | `public/gymvisual/vi.json`, 15 bài chỉ có GIF. |
| Ảnh dụng cụ | [RepDB](https://repdb.co), [CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/) | `src/assets/repdb/equipment/`, 15 ảnh, dùng phi thương mại. |

Đã đối chiếu SHA-256 của 131 MP4 với danh mục v2.2.0. Các bước, mẹo, mô tả và lưu ý form của 131 bài khớp bản nguồn đã tải. Mã `gymvisual-` là khóa tra cứu, không phải tên kho cung cấp ZIP.

## Điều kiện nghiệm thu theo mentor

Bản demo dùng hồ sơ dev, tự nạp ít nhất 50 bài hoạt động (146 bài sau V15). USER lọc đồng thời theo nhóm cơ, dụng cụ và mức sao. Bài 0408 đã ẩn vẫn giữ ID.

## Hợp đồng API

`GET /api/v1/exercises` trả danh sách phân trang. `GET /api/v1/exercises/{id}` trả chi tiết mục đang hiển thị.

## Kiểm thử bắt buộc

Bổ sung TC-UC3.1-04.

TC-UC3.1-01 đến TC-UC3.1-03 và TC-CATALOG-01 đến TC-CATALOG-03. Bản 146 bài bổ sung TC-UC3.1-GP-01 đến GP-06 và TC-UC3.1-MAP-01 đến MAP-04. Kiểm tra khung minh họa và chuyển nguồn theo các ca TC-UC3.1-MEDIA trong báo cáo.

Xem bước chạy và kết quả theo mã trong [TEST-CASES-DANH-MUC.md](../test-cases/TEST-CASES-DANH-MUC.md).

Độ khó hiển thị bằng năm sao, số sao tô đầy tương ứng mức 1–5. Bộ lọc chọn đúng một mức và kết hợp với các điều kiện khác. Xóa bộ lọc trả lại toàn bộ danh mục đang hiển thị.

## Bản dựng UC3.1 đã duyệt

Bản công khai dùng video và ảnh tĩnh GymPlan. GIF Gym Visual và JPG đi kèm chỉ dùng local khi có quyền sử dụng. Khi thiếu minh họa, thẻ hiển thị một thông báo trong khung ảnh phía trên tên, thiết bị và hàng sao.
