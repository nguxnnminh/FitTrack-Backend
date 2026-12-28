# Thiết kế UI/UX FitTrack

**Trạng thái:** Chủ dự án đã nghiệm thu UI UC1.1–UC1.2 theo OD08. Bố cục các chức năng còn lại là đề xuất chờ duyệt. Phong cách và thành phần theo [OD08 trong SPEC](../SPEC.md#quy-tắc-giao-diện-fittrack-theo-od08).

## Bản chỉnh giao diện theo ảnh tham khảo

Bản chỉnh local chờ người dùng xem lại. Lấy cảm hứng từ nền sáng và khối tương phản ở mẫu Paperpillar, cách phân cấp thông tin ở mẫu AppFit và cách nhấn thao tác ở mẫu Bato. Áp dụng theo OD08 với vùng đầu trang đen, tiêu đề nghiêng, nút cam chữ đen và nội dung USER một cột.

- Đăng nhập và đăng ký đặt tiêu đề trên khối đen với nét tạ, sau đó là biểu mẫu trắng. Giữ nút hiện mật khẩu, lỗi cạnh ô nhập và thứ tự Tab.
- Trang chủ hiện phiên đăng nhập và lối vào tài khoản. Chỉ bổ sung số liệu tập và ăn khi các luồng đó có dữ liệu thực.
- Trang tài khoản đặt email và trạng thái xác minh trong một thẻ, biểu mẫu đổi mật khẩu ở thẻ tiếp theo. Phản hồi khi bấm ngắn và hỗ trợ cài đặt giảm chuyển động.
- Build thành công, test frontend 6/6. Chrome với API mô phỏng đã kiểm tra bốn màn tại 375, 768 và 1280 px, gồm bố cục một cột, không tràn ngang, vùng chạm, focus và lỗi nhập. Tích hợp MySQL của bản chỉnh này chưa chạy lại.

## Điều hướng USER

- Desktop và tablet dùng **Top App Bar** nền đen `#111111` sát mép trên, logo và chữ FITTRACK ở đầu thanh, điều hướng và lối vào Tài khoản / Đăng xuất gọn bên phải. Bốn mục Hôm nay, Danh mục, Tập luyện và Dinh dưỡng dùng tab pill. Mục đang chọn nền cam chữ đen, có trạng thái aria-current.
- Mobile giữ Top App Bar gọn ở đầu trang, bốn mục chính ở thanh dưới. Tính cả vùng an toàn của thiết bị và kiểm tra khi bàn phím mở để thanh dưới không che nút hoặc trường nhập đang có focus.
- Mobile xếp một cột; desktop mở rộng khung (`max-width: 1120px`) để hiển thị lưới thẻ gọn (Dashboard/Danh mục) hoặc bố cục chia đôi (Đăng nhập/Đăng ký).

## Màn hình theo thứ tự triển khai

| Màn hình | Bố cục và thao tác chính | Trạng thái cần thiết kế |
| --- | --- | --- |
| Đăng nhập | Top App Bar đen gọn với logo FITTRACK. Trên desktop dùng thẻ chia đôi (bên trái giới thiệu ngắn FitTrack, bên phải là form email và mật khẩu); mobile gộp 1 cột. Nút cam **Đăng nhập**, text link **Đăng ký** gọn dưới form, kèm icon ẩn/hiện mật khẩu (`lucide-react`). Trang đăng ký dùng cùng bố cục; trang Tài khoản chia thẻ thông tin và bảo mật rõ ràng. | Giữ dữ liệu khi có lỗi. Lỗi tại trường đưa focus về trường, lỗi chung đưa focus đến thông báo. |
| Danh mục | Hai tab **Bài tập** và **Thực phẩm**, tiếp đến tìm kiếm, bộ lọc và danh sách. Mobile mở bộ lọc trong bảng trượt. Chi tiết bài tập đặt minh họa MP4/WebP động và hướng dẫn theo chiều dọc. Chi tiết thực phẩm ghi rõ khẩu phần tham chiếu, đạm, carb, kcal, chất béo và chất xơ. | Giữ bộ lọc khi quay lại. Có thông báo cho danh sách trống, thiếu minh họa hoặc thiếu dinh dưỡng. |
| Kế hoạch tập | Khối đầu trang tóm tắt kế hoạch, bên dưới là ngày và bài tập theo thứ tự. Form chỉnh sửa có nút **Lưu kế hoạch**. | Gắn nhãn **Đang áp dụng**. Hiển thị lỗi tại ngày hoặc bài tương ứng. |
| Nhật ký tập | Mỗi bài là một thẻ dọc có các dòng set. Mobile ưu tiên bàn phím số cho reps, kg và thời lượng. **Thêm set** là thao tác phụ, **Lưu buổi tập** là hành động chính. | Khi lưu lỗi, giữ nguyên các set đã nhập. Ghi rõ đơn vị và trạng thái lưu. |
| Nhật ký ăn | Chọn ngày và bữa, xem tổng dinh dưỡng, rồi đến các mục đã ghi. Khi thêm thực phẩm, hiển thị khẩu phần tham chiếu và tổng dự kiến trước khi lưu. | Phân biệt **Chưa có dữ liệu** với số 0. |
| Dashboard USER | Xếp dọc: **Hôm nay → Ghi nhanh → Tập luyện → Dinh dưỡng → Tiến độ**. Một nút cam **Ghi nhanh** mở lựa chọn ghi buổi tập hoặc bữa ăn theo chế độ. | Chỉ hiện nhóm phù hợp chế độ. Biểu đồ có đơn vị, kỳ thống kê và tóm tắt bằng chữ. |

## ADMIN

Trên desktop, có thể đặt bảng danh sách bên trái và chi tiết hoặc biểu mẫu bên phải. Trên tablet và mobile, dùng luồng danh sách → chi tiết. Khi vô hiệu hóa, hiển thị tên mục và tác động trước khi xác nhận.

## Tiêu chí rà soát thiết kế

- Kiểm tra ở 375, 768 và 1280 px. Mobile một cột, desktop không tràn ngang với email hoặc tên bài dài. Nút và tab đạt tối thiểu 44 px.
- Kiểm tra Tab, focus sau khi chuyển trang hoặc có lỗi, đóng bộ lọc bằng bàn phím và trả focus về nút mở.
- Mỗi vùng tối đa một nút chính nền cam, chữ đen. Biểu đồ dùng nhãn hoặc kiểu nét để người xem nhận ra từng chuỗi. Trạng thái luôn có chữ.
- Kiểm tra trạng thái tải, trống, lỗi và thành công. Xác minh form giữ dữ liệu khi gửi lỗi và chặn gửi lặp trong lúc lưu.
- Khi có điều hướng lặp lại, thêm liên kết bỏ qua đến nội dung chính. Gắn lỗi cạnh trường và liên kết thông báo với trường tương ứng. Dùng thông báo trực tiếp phù hợp cho trạng thái tải, lưu hoặc lỗi.
- Đưa bộ lọc danh mục vào URL để giữ khi tải lại hoặc quay lại. Minh họa chuyển động có hướng dẫn bằng chữ, chỉ chạy khi người dùng chủ động mở và có cách dừng hoặc quay về ảnh tĩnh.

## Rà soát theo web-design-guidelines

Dùng bản Vercel 1.1.0 tại commit `18e8440f8e9eebe072fe1617bf19af957e942a97` được cài ở phạm vi repo backend. Bản tham chiếu đi kèm đã xác minh SHA-256 theo SKILL.md. Gói đã rà chỉ gồm hai tài liệu Markdown, không có script hoặc hook thực thi. README nguồn ghi giấy phép MIT. Bản tham chiếu được dùng cục bộ khi review.

- `src/main.jsx` — trường email tắt kiểm tra chính tả. Lỗi mật khẩu và xác nhận xuất hiện cạnh trường, được liên kết bằng `aria-describedby` và đưa focus về trường.
- `src/AccountPage.jsx` — email là văn bản chỉ đọc. Lỗi nhập mật khẩu hiển thị tại trường và lỗi do máy chủ trả về hiển thị trong thông báo chung.
- `src/style.css` — dùng biến màu OD08 và focus bàn phím rõ. Tương phản chữ đen trên nút cam 6,06:1, liên kết cam đậm trên thẻ trắng 5,76:1, trạng thái nền cam nhạt 7,10:1.
- Build thành công, unit test frontend 6/6. Chrome headless với API mô phỏng đã kiểm tra bốn màn ở 375, 768 và 1280 px, gồm một cột, không tràn ngang, nút cao ít nhất 44 px, Tab vào trường email và focus khi lỗi nhập ở đăng ký/đổi mật khẩu. Lượt tích hợp riêng với MySQL 8.4.13 sau đó đã đạt ở cả ba kích thước. Kết quả theo mã ghi trong [TEST-CASES.md](../test-cases/TEST-CASES.md). Chủ dự án đã nghiệm thu UI UC1.1–UC1.2.

## Bổ sung từ UI UX Pro Max

Đã chạy tra cứu thiết kế dashboard tập luyện và vùng chạm bằng skill cục bộ từ commit `336a501bafa5d34c3d91f39b45d35636d410252b`. Áp dụng những điểm phù hợp với OD08:

- Mỗi thẻ có một mục đích chính và một tiêu đề dễ quét. Trong Nhật ký tập, ưu tiên tên bài, set hiện tại, reps và mức tạ. Đặt ghi chú bên dưới.
- Vùng chạm ít nhất 44 × 44 px, cách các thao tác liền kề ít nhất 8 px. Ưu tiên khoảng cách này cho các nút thêm set, đổi khẩu phần và tác vụ có thể bấm nhầm khi đang tập.
- Nút có phản hồi khi bấm và hiển thị trạng thái đang xử lý. Với người dùng chọn giảm chuyển động, dùng phản hồi chữ và focus rõ.

Bảng màu, font và bố cục một cột theo OD08 là nguồn quyết định cho FitTrack.
