# Test case nghiệm thu FitTrack

Căn cứ [SPEC mục 7](../SPEC.md#7-ca-kiểm-thử-bắt-buộc) và đặc tả UC tương ứng. Các ca dưới đây dùng MySQL thật `fittrack_test`, backend profile `test` và dữ liệu tổng hợp duy nhất theo lần chạy. Dùng hai trình duyệt hoặc hai hồ sơ cookie độc lập khi cần nhiều phiên. Với ca thay đổi trạng thái, lấy CSRF token mới sau khi đăng nhập, trừ khi ca yêu cầu thiếu hoặc sai token.

`NOT RUN` trong bảng là trạng thái của **đợt chạy theo bộ test case này**. Kết quả chạy đã ghi trước đây nằm trong từng đặc tả UC. Khi chạy, ghi ngày, nhánh, môi trường, người chạy, kết quả thực tế và lệnh hoặc đường dẫn bằng chứng theo mã ca. Mỗi biến thể trong cùng một ca phải đạt để đánh dấu PASSED.

## UC1.1 — Đăng ký, đăng nhập, đăng xuất

Truy vết [đặc tả UC1.1](../use-cases/UC1.1.md). Các kết quả PASSED khác trong bảng là bằng chứng từ bản đã nghiệm thu trước thay đổi mật khẩu. Các ca sửa nội dung ghi trạng thái chạy của bản mới.

| Mã | Mức | Chuẩn bị và bước thực hiện | Kết quả mong đợi | Đợt này |
| --- | --- | --- | --- | --- |
| TC-UC1.1-01 | Bắt buộc | Gửi đăng ký với email mới có chữ hoa và khoảng trắng hai đầu, mật khẩu hợp lệ và trường bổ sung `role=ADMIN`. Tra bản ghi thử trong MySQL. | HTTP 202. Email chuẩn hóa, đúng một USER, email chưa xác minh, mật khẩu lưu dạng băm. | PASSED |
| TC-UC1.1-02 | Bắt buộc | Đăng ký lại cùng email với biến thể chữ hoa/thường. Dùng email mới khác để gửi hai yêu cầu đăng ký đồng thời với hai mật khẩu hợp lệ khác nhau. | Phản hồi công khai 202 giống nhau, tài khoản cũ giữ nguyên, mỗi email chuẩn hóa chỉ có một bản ghi. | PASSED |
| TC-UC1.1-03 | Bắt buộc | Gửi đăng ký với email sai, email quá 254 ký tự, mật khẩu 7 hoặc 129 điểm mã, thiếu số, thiếu ký tự đặc biệt, hoặc xác nhận sai. Dùng email riêng thử biên 8 và 128, gồm Unicode và khoảng trắng. | HTTP 400 cho đầu vào sai và không tạo tài khoản. Hai biên hợp lệ trả 202 và đăng nhập được bằng đúng mật khẩu đã nhập. | PASSED phần mật khẩu và email sai. NOT RUN biến thể email quá 254 ký tự. |
| TC-UC1.1-04 | Bắt buộc | Tạo phiên khách, đăng nhập với tài khoản chưa xác minh, kiểm tra mã phiên và gọi API phiên. Lặp lại với tài khoản cũ có mật khẩu hợp lệ theo quy tắc cũ nhưng thiếu số hoặc ký tự đặc biệt. | HTTP 204 cho cả hai. Mã phiên đổi khi đăng nhập. API phiên trên nhánh UC1.1 trả email. Cookie có HttpOnly và SameSite=Lax. | PASSED |
| TC-UC1.1-05 | Bắt buộc | Thử email không tồn tại, mật khẩu sai và tài khoản thử đã vô hiệu hóa. Với tài khoản mới khác, nhập sai 5 lần trong 15 phút rồi thử đúng ở lần thứ sáu, kể cả khi đổi hoa/thường trong email. Dùng đồng hồ kiểm thử để xác minh mốc hết 15 phút. | Lỗi công khai thống nhất, lần thứ sáu bị chặn. Sau hết cửa sổ, thông tin đúng đăng nhập được. | PASSED |
| TC-UC1.1-06 | Bắt buộc | Xác minh giới hạn IP bằng nhiều email thử từ cùng IP theo ngưỡng ghi trong UC1.1. Gọi API phiên bằng khách và API yêu cầu ADMIN bằng USER. | Chặn yêu cầu đăng nhập vượt ngưỡng IP. API phiên trả 401 với khách, yêu cầu quyền ADMIN trả 403 với USER. | PASSED |
| TC-UC1.1-07 | Bắt buộc | Gửi từng POST đăng ký, đăng nhập và đăng xuất với token thiếu hoặc sai. Sau đó đăng xuất bằng token đúng và thử lại API bảo vệ với mã phiên cũ. | POST không có token hợp lệ trả 403. Đăng xuất hợp lệ trả 204, xóa cookie phiên, mã cũ bị từ chối. | PASSED |
| TC-UC1.1-08 | Bắt buộc | Đăng nhập rồi giữ phiên không hoạt động trong 30 phút, không gửi yêu cầu làm mới. Gọi API phiên sau ngưỡng. | Phiên hết hạn và API trả 401. Ghi cách thực sự quan sát hết hạn; kiểm tra giá trị cấu hình được ghi riêng. | PASSED |
| TC-UC1.1-09 | Bắt buộc | Trên Chromium ở 1280, 768 và 375 px, kiểm tra hướng dẫn 8–128 ký tự và thanh độ mạnh khi nhập mật khẩu Yếu, Trung bình, Mạnh. Đăng ký, đăng nhập sai rồi đúng, đăng xuất. Kiểm tra Tab, focus, tải lại, nút quay lại và tràn ngang. | Thanh có nhãn chữ và cập nhật khi nhập. Màn đăng nhập hướng dẫn dùng mật khẩu hiện tại. Luồng hoàn tất và trang bảo vệ yêu cầu đăng nhập lại sau khi thoát. | PASSED luồng Chrome bản mới. NOT RUN tải lại và nút quay lại ở lượt này. |
| TC-UC1.1-10 | Bắt buộc trước phát hành | Qua HTTPS ở môi trường được phép, kiểm tra Set-Cookie khi cấp phiên và đăng nhập. | Cookie phiên có Secure, HttpOnly và SameSite=Lax. Không ghi giá trị cookie trong bằng chứng. | NOT RUN |

## UC1.2 — Quản lý tài khoản cá nhân

Truy vết [đặc tả UC1.2](../use-cases/UC1.2.md).

| Mã | Mức | Chuẩn bị và bước thực hiện | Kết quả mong đợi | Đợt này |
| --- | --- | --- | --- | --- |
| TC-UC1.2-01 | Bắt buộc | Gọi GET `/api/v1/account/me` và POST `/api/v1/account/password` từ phiên khách. Lấy token cho yêu cầu POST để kiểm tra xác thực riêng. | HTTP 401, không lộ dữ liệu và không đổi mật khẩu. | PASSED |
| TC-UC1.2-02 | Bắt buộc | Tạo tài khoản A và B, dùng hai phiên độc lập. Mở trang Tài khoản ở mỗi phiên. Gửi thêm email hoặc ID của B trong yêu cầu đọc và đổi mật khẩu của A. | Mỗi phiên chỉ nhận email và trạng thái xác minh của chính mình. Email hiển thị chỉ đọc. Yêu cầu của A không sửa dữ liệu hay thu hồi phiên của B. | PASSED |
| TC-UC1.2-03 | Bắt buộc | Dùng tài khoản thử mới cho từng trường hợp: mật khẩu hiện tại sai, xác nhận lệch, mật khẩu mới trùng mật khẩu hiện tại, mật khẩu mới 7 hoặc 129 điểm mã, thiếu số hoặc thiếu ký tự đặc biệt. | HTTP 400 và thông báo tiếng Việt. Mật khẩu cũ vẫn đăng nhập được, phiên hiện có vẫn hợp lệ. | PASSED |
| TC-UC1.2-04 | Bắt buộc | Đổi mật khẩu với đúng 8 và 128 điểm mã, có số và ký tự đặc biệt bằng hai tài khoản thử, bao gồm Unicode và khoảng trắng. Đăng nhập lại với chuỗi mới giữ nguyên ký tự. | HTTP 204 cho cả hai biên. Mật khẩu mới dùng được và chỉ lưu bản băm. | PASSED |
| TC-UC1.2-05 | Bắt buộc | Từ phiên đã đăng nhập, gửi yêu cầu đổi hợp lệ về dữ liệu, lần lượt thiếu token và dùng token sai. | HTTP 403. Mật khẩu và phiên không thay đổi. | PASSED |
| TC-UC1.2-06 | Bắt buộc | Dùng hai phiên của A. Nhập sai mật khẩu hiện tại tổng cộng 5 lần trong 15 phút. Thử đúng từ phiên còn lại ở lần thứ sáu. Dùng đồng hồ kiểm thử qua mốc 15 phút. | Năm lần sai trả 400. Lần thứ sáu trả 429. Sau hết thời hạn, A được thử lại. | PASSED |
| TC-UC1.2-07 | Bắt buộc | Mở hai phiên của A rồi đổi mật khẩu ở phiên thứ nhất. Gọi API bảo vệ từ cả hai phiên cũ. Dùng hai phiên mới để thử đăng nhập bằng mật khẩu cũ và mới. | HTTP 204 khi đổi, cả hai phiên cũ trả 401. Mật khẩu cũ bị từ chối, mật khẩu mới đăng nhập được. | PASSED |
| TC-UC1.2-08 | Bắt buộc | Gửi đồng thời từ hai phiên của A, cùng mật khẩu hiện tại nhưng hai mật khẩu mới hợp lệ khác nhau. Kiểm tra kết quả trên MySQL và thử đăng nhập. | Chỉ một yêu cầu trả 204. Yêu cầu còn lại không ghi đè. Chỉ mật khẩu của yêu cầu thành công dùng được và mọi phiên cũ mất hiệu lực. | PASSED |
| TC-UC1.2-09 | Bắt buộc | Trên Chromium ở 1280, 768 và 375 px, mở Tài khoản, nhập xác nhận lệch, đổi hợp lệ, thử đăng nhập bằng mật khẩu cũ rồi dùng mật khẩu mới. Thử Tab, focus và kiểm tra tràn ngang. | Hiển thị email, trạng thái xác minh, lỗi và xác nhận bằng tiếng Việt. Đổi thành công đưa về đăng nhập. Mật khẩu mới truy cập được tài khoản. | PASSED |
| TC-UC1.2-10 | Bắt buộc | Chạy lại các ca UC1.1 bắt buộc áp dụng cho môi trường nghiệm thu và ghi kết quả theo từng mã. | Luồng xác thực, phiên, CSRF và phân quyền UC1.1 vẫn đạt. | PASSED |

## Bổ sung cho đợt thay đổi mật khẩu UC1.2

Quy tắc hiện hành áp dụng cho đăng ký và đổi mật khẩu. Xem bằng chứng ở mục hồi quy UC1.2.

| Mã liên quan | Bước thực hiện | Kết quả mong đợi | Đợt này |
| --- | --- | --- | --- |
| TC-UC1.2-03, TC-UC1.2-04, TC-UC1.2-07, TC-UC1.2-09 | Từ tài khoản cũ, thử đổi với các biên và trường hợp thiếu ký tự như TC-UC1.1-03, rồi đổi hợp lệ và đăng nhập lại. Kiểm tra các phiên đã mở trước đó. | Dữ liệu sai giữ nguyên mật khẩu và phiên. Đổi thành công cập nhật bản băm, thu hồi phiên cũ và đăng nhập lại được bằng mật khẩu mới. | PASSED phần biên và phiên. Đối chiếu từng biến thể theo biên bản cuối tệp. |

## Mẫu bổ sung cho UC tiếp theo

Thêm mục UC và liên kết đặc tả khi viết thiết kế. Bao phủ luồng chính, biến thể, dữ liệu sai hoặc ở biên, phân quyền, tích hợp và hồi quy theo tiêu chí đã duyệt.

| Mã | Mức | Chuẩn bị và bước thực hiện | Kết quả mong đợi | Đợt này |
| --- | --- | --- | --- | --- |
| TC-UCx.y-01 | Bắt buộc hoặc bổ sung | Điều kiện, dữ liệu tổng hợp và bước chạy | Hành vi cần quan sát | NOT RUN |

### Nhật ký thực thi

| Ngày | Mã ca | Nhánh và môi trường | Kết quả thực tế | Trạng thái | Lệnh hoặc bằng chứng |
| --- | --- | --- | --- | --- | --- |
| 28/12/2026 | TC-UC1.1-01 | UC1.2 local, MySQL 8.4 test | API trả 202, email được chuẩn hóa, đăng nhập và đọc phiên thành công. Test backend kiểm tra USER, email chưa xác minh và bản băm. | PASSED | api-results.log và AuthenticationIntegrationTests#enforcesCsrfAndRoleAndInvalidatesSessionOnLogout |
| 28/12/2026 | TC-UC1.1-02 | UC1.2 local, MySQL 8.4 test | Hai phản hồi 202 giống nhau và mật khẩu cũ vẫn dùng được. Kiểm thử đồng thời xác nhận chỉ một bản ghi. | PASSED | api-results.log và AuthenticationIntegrationTests#acceptsOneConcurrentRegistrationAndRejectsInvalidInput |
| 28/12/2026 | TC-UC1.1-03 | UC1.2 local, MySQL 8.4 test | Các dữ liệu sai trả 400. Mật khẩu 15 và 128 điểm mã có Unicode hoặc khoảng trắng đăng ký và đăng nhập thành công. | PASSED | api-results.log và AuthenticationIntegrationTests#acceptsOneConcurrentRegistrationAndRejectsInvalidInput |
| 28/12/2026 | TC-UC1.1-04 | UC1.2 local, MySQL 8.4 test | Đăng nhập khi email chưa xác minh, đổi mã phiên, API trả email và kiểm tra HttpOnly/SameSite=Lax. | PASSED | AuthenticationIntegrationTests#enforcesCsrfAndRoleAndInvalidatesSessionOnLogout |
| 28/12/2026 | TC-UC1.1-05 | UC1.2 local, MySQL 8.4 test | Đã chạy các nhánh lỗi chung, 5 lần sai, khóa lần thứ sáu và đồng hồ hết hạn. Chưa kiểm thử biến thể đổi hoa/thường trong chuỗi thử sai của cùng tài khoản. | NOT RUN | AuthenticationIntegrationTests#returnsTheSameFailureAndBlocksTheSixthAttempt và LoginAttemptsTests |
| 28/12/2026 | TC-UC1.1-06 | UC1.2 local, MySQL 8.4 test | Đã quan sát 401 với khách và 403 với USER. Chưa chạy tới ngưỡng theo IP. | NOT RUN | AuthenticationIntegrationTests#enforcesCsrfAndRoleAndInvalidatesSessionOnLogout |
| 28/12/2026 | TC-UC1.1-07 | UC1.2 local, MySQL 8.4 test | Các kiểm tra HTTP và CSRF đến bước đăng xuất đều đạt. Kịch bản dừng vì chỉ chấp nhận Max-Age=0 trong khi phản hồi xóa cookie bằng Expires đã quá hạn. Kiểm tra gửi lại mã phiên cũ đã đạt trong Maven. Chưa chạy lại ca bổ sung. | FAILED | Lỗi kịch bản api.mjs dòng 61 và AuthenticationIntegrationTests#enforcesCsrfAndRoleAndInvalidatesSessionOnLogout |
| 28/12/2026 | TC-UC1.1-08 | UC1.2 local, MySQL 8.4 test | Chưa thực hiện quan sát hết phiên sau 30 phút không hoạt động trong đợt này. | NOT RUN | Dừng tại TC-UC1.1-07 |
| 28/12/2026 | TC-UC1.1-09 | UC1.2 local, MySQL 8.4 test | Chưa chạy Chromium trong đợt này. | NOT RUN | Dừng tại TC-UC1.1-07 |
| 28/12/2026 | TC-UC1.1-10 | UC1.2 local, MySQL 8.4 test | Chưa kiểm tra trên HTTPS ở môi trường phát hành. Maven chỉ xác minh cờ cookie trong cấu hình test. | NOT RUN | SecureSessionCookieTests |
| 28/12/2026 | TC-UC1.2-01 | UC1.2 local, MySQL 8.4 test | Maven đã xác minh GET từ khách trả 401. Chưa chạy POST từ khách với CSRF hợp lệ. | NOT RUN | PersonalAccountIntegrationTests#changesOnlyOwnPasswordAndRevokesBothSessions |
| 28/12/2026 | TC-UC1.2-02 | UC1.2 local, MySQL 8.4 test | Maven đã thử đổi với email tài khoản khác, xác nhận phiên của tài khoản đó vẫn hợp lệ và mật khẩu cũ vẫn dùng được. Chưa chạy GET với trường nhận dạng chéo và kiểm tra giao diện chỉ đọc trong đợt này. | NOT RUN | PersonalAccountIntegrationTests#changesOnlyOwnPasswordAndRevokesBothSessions |
| 28/12/2026 | TC-UC1.2-03 | UC1.2 local, MySQL 8.4 test | Maven đã chạy các biến thể dữ liệu sai và kiểm tra 400. Chưa đối chiếu thông báo tiếng Việt và chứng minh mật khẩu, phiên cũ sau từng biến thể. | NOT RUN | PersonalAccountIntegrationTests#changesOnlyOwnPasswordAndRevokesBothSessions và #limitsWrongConfirmationsAcrossSessions |
| 28/12/2026 | TC-UC1.2-04 | UC1.2 local, MySQL 8.4 test | Đã kiểm tra hai biên và đăng nhập lại qua Maven. Chưa đối chiếu trực tiếp bản băm sau đổi cho hai biên. | NOT RUN | PersonalAccountIntegrationTests#concurrentChangesAllowOnlyOneWinnerAndEnforceValidBoundaries |
| 28/12/2026 | TC-UC1.2-05 | UC1.2 local, MySQL 8.4 test | Maven đã xác minh thiếu hoặc sai CSRF trả 403. Chưa kiểm tra riêng trạng thái mật khẩu và phiên sau mỗi yêu cầu bị chặn. | NOT RUN | PersonalAccountIntegrationTests#changesOnlyOwnPasswordAndRevokesBothSessions |
| 28/12/2026 | TC-UC1.2-06 | UC1.2 local, MySQL 8.4 test | Năm lần sai trả 400, lần tiếp theo ở phiên khác trả 429. Đồng hồ kiểm thử xác minh được phép thử lại sau 15 phút. | PASSED | PersonalAccountIntegrationTests#limitsWrongConfirmationsAcrossSessions và LoginAttemptsTests |
| 28/12/2026 | TC-UC1.2-07 | UC1.2 local, MySQL 8.4 test | Đổi trả 204, cả hai phiên cũ trả 401. Mật khẩu cũ trả 401 và mật khẩu mới đăng nhập thành công. | PASSED | PersonalAccountIntegrationTests#changesOnlyOwnPasswordAndRevokesBothSessions |
| 28/12/2026 | TC-UC1.2-08 | UC1.2 local, MySQL 8.4 test | Maven xác nhận một 204, một 401 và đăng nhập được bằng mật khẩu thắng. Chưa thử trực tiếp mật khẩu thua và truy cập từ cả hai phiên cũ ngay sau ca đồng thời. | NOT RUN | PersonalAccountIntegrationTests#concurrentChangesAllowOnlyOneWinnerAndEnforceValidBoundaries |
| 28/12/2026 | TC-UC1.2-09 | UC1.2 local, MySQL 8.4 test | Chưa chạy Chromium trong đợt này. | NOT RUN | Dừng tại TC-UC1.1-07 |
| 28/12/2026 | TC-UC1.2-10 | UC1.2 local, MySQL 8.4 test | Maven 9/9 và npm 6/6 đạt, nhưng chưa hoàn tất các ca hồi quy bắt buộc trong bảng UC1.1. | NOT RUN | mvnw.cmd -B -ntp verify, npm.cmd test và nhật ký các ca UC1.1 |

Đợt 28/12/2026 chạy trên `feature/uc1.2-personal-account`. Maven `mvnw.cmd -B -ntp verify` đạt 9/9, báo cáo ở `target/surefire-reports/`. Frontend `npm.cmd test` đạt 6/6. Bằng chứng API bổ sung nằm trong `%TEMP%/FitTrack-TestCases-e5b716009d564e06b641d7275ad911f6/api-results.log`. Đợt dừng tại lỗi assertion TC-UC1.1-07. Các ca có bằng chứng một phần giữ NOT RUN.

### Chạy lại sau khi sửa assertion cookie

Bằng chứng lượt chạy lại nằm trong %TEMP%/FitTrack-TestCases-Retry-71622307a58949a9a4c573057c1e4587. Kết quả tổng hợp ở các bảng trên phản ánh lần chạy gần nhất cho từng mã.

| Ngày | Mã ca | Nhánh và môi trường | Kết quả thực tế | Trạng thái | Lệnh hoặc bằng chứng |
| --- | --- | --- | --- | --- | --- |
| 28/12/2026 | TC-UC1.1-05 | UC1.2 local, MySQL 8.4 test | API xác nhận lỗi chung và khóa lần thứ sáu khi thay đổi hoa/thường. Mốc hết 15 phút và người dùng vô hiệu hóa đã kiểm tra trong Maven. | PASSED | extra-results.log, AuthenticationIntegrationTests và LoginAttemptsTests |
| 28/12/2026 | TC-UC1.1-06 | UC1.2 local, MySQL 8.4 test | Kiểm tra 401 với khách, 403 với USER và chặn thông tin đúng từ cùng IP sau khi vượt ngưỡng lần thử. | PASSED | extra-results.log |
| 28/12/2026 | TC-UC1.1-07 | UC1.2 local, MySQL 8.4 test | Assertion xác nhận JSESSIONID rỗng với Max-Age không dương hoặc Expires quá hạn. Kiểm tra CSRF và truy cập sau đăng xuất đạt. | PASSED | api-results.log, api.mjs và AuthenticationIntegrationTests |
| 28/12/2026 | TC-UC1.1-08 | UC1.2 local, MySQL 8.4 test | Dừng khi javap thoát mã 4 vì tài khoản sandbox bị từ chối đọc JAR Spring Boot Tomcat. Chưa quan sát phiên hết hạn sau 30 phút. | NOT RUN | Thông báo javap AccessDeniedException với spring-boot-tomcat-4.1.3.jar |
| 28/12/2026 | TC-UC1.1-09 | UC1.2 local, MySQL 8.4 test | Chromium đạt đăng ký, đăng nhập, đăng xuất, bàn phím và bố cục tại 1280, 768, 375 px. Kiểm tra tải lại và quay lại từ chối phiên cũ. | PASSED | TC-UC1.1-09.log và browser-uc11.mjs |
| 28/12/2026 | TC-UC1.1-10 | UC1.2 local, MySQL 8.4 test | Ca thuộc kiểm thử HTTPS trước phát hành. Chưa chạy trên môi trường phát hành. | NOT RUN | SecureSessionCookieTests chỉ xác minh cờ cookie trong cấu hình test |
| 28/12/2026 | TC-UC1.2-01 | UC1.2 local, MySQL 8.4 test | Khách bị từ chối khi đọc và khi POST với CSRF hợp lệ. | PASSED | api-results.log |
| 28/12/2026 | TC-UC1.2-02 | UC1.2 local, MySQL 8.4 test | GET có tham số email/ID khác vẫn trả tài khoản trong phiên. Maven xác nhận POST không ảnh hưởng tài khoản B. Chromium xác nhận email chỉ đọc. | PASSED | api-results.log, PersonalAccountIntegrationTests và TC-UC1.2-09.log |
| 28/12/2026 | TC-UC1.2-03 | UC1.2 local, MySQL 8.4 test | Từng biến thể sai trả 400 tiếng Việt, giữ phiên và mật khẩu hiện tại. | PASSED | extra-results.log |
| 28/12/2026 | TC-UC1.2-04 | UC1.2 local, MySQL 8.4 test | Hai biên 15/128 điểm mã, Unicode và khoảng trắng đổi và đăng nhập được. MySQL xác nhận bản băm PBKDF2 và phiên bản xác thực đã tăng. | PASSED | extra-results.log |
| 28/12/2026 | TC-UC1.2-05 | UC1.2 local, MySQL 8.4 test | Thiếu hoặc sai CSRF trả 403, không đổi mật khẩu hoặc mất phiên. | PASSED | extra-results.log |
| 28/12/2026 | TC-UC1.2-08 | UC1.2 local, MySQL 8.4 test | Hai lần đổi đồng thời trả một 204 và một 401. Hai phiên cũ bị từ chối. Mật khẩu thua không dùng được, mật khẩu thắng đăng nhập được. | PASSED | extra-results.log |
| 28/12/2026 | TC-UC1.2-09 | UC1.2 local, MySQL 8.4 test | Chromium đạt xem tài khoản, đổi mật khẩu, đăng nhập lại, focus, Tab và bố cục ở 1280, 768, 375 px. | PASSED | TC-UC1.2-09.log |
| 28/12/2026 | TC-UC1.2-10 | UC1.2 local, MySQL 8.4 test | Các hồi quy đã chạy đạt. Gate hồi quy còn thiếu TC-UC1.1-08. | NOT RUN | Nhật ký TC-UC1.1-08 |

### Xác minh hết hạn phiên và chốt hồi quy

| Ngày | Mã ca | Nhánh và môi trường | Kết quả thực tế | Trạng thái | Lệnh hoặc bằng chứng |
| --- | --- | --- | --- | --- | --- |
| 28/12/2026 | TC-UC1.1-08 | UC1.2 local, backend profile test, MySQL 8.4 fittrack_test, JDK 25 | GET phiên trả 200 lúc 02:02:59.912 UTC. Sau 1.802.009 ms không gửi yêu cầu từ phiên đó, GET phiên với cùng cookie trả 401 lúc 02:33:01.958 UTC. | PASSED | %TEMP%/FitTrack-Idle-06470bfd7002495ebfa87c0c3480af70/idle-results.log và backend.log |
| 28/12/2026 | TC-UC1.2-10 | UC1.2 local, Maven, npm, Chrome headless và MySQL 8.4 fittrack_test | Tất cả 9 ca UC1.1 bắt buộc cho nghiệm thu local (01–09) đã đạt. Ca 10 được dành cho kiểm tra HTTPS trước phát hành theo xác nhận của chủ dự án. | PASSED | Kết quả theo mã UC1.1 ở bảng và nhật ký phía trên |
## Chạy lại sau khi áp dụng UI OD08

**Lượt xác minh thành công sau khi đặt lại mật khẩu.** MySQL84 chạy lại dưới dịch vụ Windows. Đăng nhập trực tiếp bằng `fittrack_test` xác nhận schema `fittrack_test` trên MySQL 8.4.13. Health qua Vite trả `UP`. Chrome headless dùng frontend OD08 hiện tại, Spring Boot profile `test` và tài khoản tổng hợp mới cho từng kích thước 1280, 768 và 375 px.

| Mã | Kết quả lượt này | Quan sát và bằng chứng |
| --- | --- | --- |
| TC-UC1.1-09 | PASSED | Cả ba kích thước đạt luồng đăng ký, đăng nhập sai và đúng, đăng xuất, kiểm tra trang bảo vệ và nút quay lại, Tab và focus, kiểm tra tràn ngang. API phiên trả 401 sau đăng xuất. Xem `UC11.log`. |
| TC-UC1.2-09 | PASSED | Cả ba kích thước đạt đọc email trong tài khoản, trạng thái chưa xác minh, Tab, lỗi xác nhận tiếng Việt, đổi mật khẩu, từ chối phiên cũ và mật khẩu cũ, đăng nhập lại bằng mật khẩu mới. Xem `UC12.log`. |
| TC-UC1.2-10 | PASSED cho hồi quy trình duyệt sau đổi UI | Chạy lại luồng trình duyệt UC1.1 cùng UC1.2. Các ca API, giới hạn và hết phiên 30 phút vẫn dùng bằng chứng nghiệm thu trước đó. Ca HTTPS vẫn dành cho trước phát hành. |

Các tệp `direct-mysql.log`, `rerun-health.txt`, `UC11.log` và `UC12.log` được giữ trong thư mục bằng chứng `FitTrack-UI-regression`. Ảnh và snapshot nguồn đã được dọn sau nghiệm thu UI. Các mục phía dưới là lịch sử các lượt bị chặn.

Lượt nhập lại mật khẩu root qua lời nhắc ẩn vẫn nhận lỗi MySQL 1045 (28000) cho `root@localhost` qua TCP. Quy trình dừng trước lời nhắc mật khẩu mới cho `fittrack_test` và trước khi chạy trình duyệt. Bằng chứng: `root-check.log` và `retry-root-status.txt`. Trạng thái tích hợp của lượt này: **NOT RUN**.

Lượt đặt lại mật khẩu dành riêng cho `fittrack_test` dừng tại bước xác thực quản trị. MySQL CLI qua TCP tới `127.0.0.1:3306` trả lỗi 1045 (28000) cho `root@localhost`. Lệnh `ALTER USER` chưa chạy. TC-UC1.1-09, TC-UC1.2-09 và TC-UC1.2-10 vẫn **NOT RUN** cho lượt này. Bằng chứng lưu ở `root-check.log` và `reset-rerun-status.txt`.

Kiểm tra trực tiếp bằng MySQL CLI qua TCP tới `127.0.0.1:3306`, tài khoản `fittrack_test` và schema `fittrack_test`, sau khi nhập lại mật khẩu qua lời nhắc ẩn. Kết quả **FAILED**, MySQL trả 1045 (28000), từ chối xác thực. Dừng trước khi chạy tích hợp theo yêu cầu. Các ca trình duyệt của lượt này là **NOT RUN**. Bằng chứng lệnh MySQL nằm trong `direct-mysql.log`.

Lượt nhập mật khẩu qua lời nhắc ẩn đã khởi động Vite và Spring Boot profile `test`. MySQL vẫn trả `Access denied for user 'fittrack_test'@'localhost' (using password: YES)` khi Flyway mở kết nối. Vite chạy nhưng yêu cầu health không đến được backend. TC-UC1.1-09, TC-UC1.2-09 và TC-UC1.2-10 vẫn **NOT RUN** trong lượt này. Bằng chứng lưu ở `backend-rerun.log`, `frontend-rerun-error.log` và `rerun-status.txt` trong thư mục snapshot.

Đợt kiểm tra dùng JAR backend hiện có, profile `test`, Vite và MySQL 8.4 `fittrack_test`. Backend dừng khi JDBC bị MySQL từ chối xác thực cho `fittrack_test@localhost`. Chưa tới bước thực thi Chrome. Các kết quả nghiệm thu trước đây vẫn được lưu ở các bảng phía dưới.

| Mã | Kết quả lượt này | Bằng chứng |
| --- | --- | --- |
| TC-UC1.1-09 | NOT RUN | Spring Boot dừng trước khi luồng đăng ký/đăng nhập/đăng xuất có thể chạy. Nhật ký backend báo `Access denied for user 'fittrack_test'@'localhost' (using password: YES)`. |
| TC-UC1.2-09 | NOT RUN | Cùng lỗi xác thực MySQL ở bước khởi động. Chưa chạy luồng xem tài khoản và đổi mật khẩu. |
| TC-UC1.2-10 | NOT RUN | Chưa có kết quả hồi quy trình duyệt sau thay đổi UI. |


## Hồi quy tích hợp cho bản UI mới nhất

Ngày 28/12/2026, từ 13:45:19 đến 13:45:32 giờ máy. Nhánh `feature/uc1.2-personal-account`, Chrome headless → Vite chạy mã frontend hiện tại → JAR backend hiện có với profile `test` → MySQL 8.4.13. MySQL CLI xác nhận schema `fittrack_test` và health qua Vite trả `UP`. Dùng tài khoản tổng hợp và kiểm tra ở 1280, 768, 375 px.

| Mã | Trạng thái lượt này | Kết quả và bằng chứng |
| --- | --- | --- |
| TC-UC1.1-09 | PASSED | Cả ba kích thước đạt đăng ký, đăng nhập sai và đúng, đăng xuất, kiểm tra trang bảo vệ, focus và bố cục. Xem `UC11.log`. |
| TC-UC1.2-09 | PASSED | Cả ba kích thước đạt xem thông tin tài khoản, kiểm tra lỗi xác nhận, đổi mật khẩu và đăng nhập lại bằng mật khẩu mới. Xem `UC12.log`. |
| TC-UC1.2-10 | PASSED cho phần hồi quy trình duyệt | Luồng trình duyệt UC1.1 và UC1.2 đều đạt ở cả ba kích thước. Các ca API, giới hạn và hết phiên 30 phút dùng kết quả nghiệm thu đã ghi phía trên. HTTPS dành cho trước phát hành. |

Nhật ký lượt này được lưu trong `FitTrack-UI-latest-20261228-134351`. Xem thêm `direct-mysql.log`, `rerun-health.txt` và `direct-rerun-status.txt`.

## Kiểm thử nhánh fix/uc1.1-password-policy

Backend đóng gói thành công và hai test Java đã đạt, gồm biên quy tắc đăng ký và hồi quy giới hạn đăng nhập. Frontend build thành công và đạt 8/8 test, gồm hai test quy tắc đăng ký và cách tính mức độ mạnh.

## Tích hợp UC1.1 sau đổi quy tắc mật khẩu

Lượt ngày 28/12/2026 trên nhánh `fix/uc1.1-password-policy`. Chrome headless → Vite 8.4.6 cổng 5177 → Spring Boot 4.1.3 cổng 8084 với JDK 25.0.5.1, profile test → MySQL 8.4.13, schema `fittrack_test`. Maven verify đạt **12/12** gồm một test chuẩn bị tài khoản cũ tổng hợp cho Chrome, không có lỗi hay bỏ qua. Kiểm tra MySQL sau Chrome có đúng sáu tài khoản của kịch bản, đều là USER, chưa xác minh email và có mật khẩu dạng băm. Năm đầu vào mật khẩu bị từ chối không tạo thêm tài khoản. Đã dọn sáu tài khoản của kịch bản sau khi đối chiếu.

| Mã | Trạng thái lượt này | Bằng chứng |
| --- | --- | --- |
| TC-UC1.1-01 | PASSED phần API/MySQL | Đăng ký với chữ hoa và trường `role=ADMIN` vẫn tạo USER chưa xác minh, lưu mật khẩu dạng băm. Biến thể khoảng trắng hai đầu dùng kết quả cũ, không chạy lại. |
| TC-UC1.1-02 | PASSED phần đồng thời | Hai đăng ký đồng thời khác hoa/thường nhận 202 và chỉ có một bản ghi. Không chạy lại biến thể đăng ký lại tuần tự trong lượt này. |
| TC-UC1.1-03 | PASSED phần mật khẩu | Chrome gọi API qua Vite. 7 và 129 điểm mã, thiếu số, thiếu ký tự đặc biệt và xác nhận lệch đều trả 400. Biên 8 và 128, có khoảng trắng hoặc Unicode, trả 202 rồi đăng nhập trả 204. Maven xác nhận email sai trả 400. Email quá 254 ký tự chưa chạy lại. |
| TC-UC1.1-04 | PASSED | Tài khoản cũ tổng hợp có mật khẩu thiếu số và ký tự đặc biệt đăng nhập qua Chrome, đọc phiên và đăng xuất được. Maven xác nhận tài khoản chưa xác minh đăng nhập thành công, mã phiên đổi và cookie có HttpOnly, SameSite=Lax. |
| TC-UC1.1-05 | PASSED phần hồi quy backend | Tài khoản không tồn tại, mật khẩu sai và tài khoản vô hiệu hóa nhận lỗi chung. Lần thứ sáu bị chặn, test đồng hồ xác nhận được thử lại sau 15 phút. |
| TC-UC1.1-06 | PASSED phân quyền, NOT RUN ngưỡng IP | API phiên thiếu xác thực trả 401, USER gọi API ADMIN trả 403. Chưa chạy lại ngưỡng giới hạn theo IP. |
| TC-UC1.1-07 | PASSED phần hồi quy đã chạy | Đăng ký thiếu CSRF, đăng xuất thiếu hoặc sai CSRF bị từ chối. Đăng xuất hợp lệ khiến phiên cũ trả 401. Các tổ hợp token còn lại dùng bằng chứng cũ. |
| TC-UC1.1-08 | NOT RUN chờ đủ 30 phút | Maven xác nhận cấu hình timeout 30 phút. Lần chờ đủ 30 phút đã ghi ở lượt nghiệm thu trước. |
| TC-UC1.1-09 | PASSED luồng Chrome | 1280, 768 và 375 px đạt ba mức độ mạnh kèm chữ, Tab và focus, không tràn ngang, lỗi mật khẩu và xác nhận, đăng ký, đăng nhập sai rồi đúng, đăng xuất và từ chối trang bảo vệ. Tải lại và nút quay lại chưa chạy lại. |
| TC-UC1.1-10 | NOT RUN | Kiểm tra HTTPS thực tế vẫn thuộc đợt trước phát hành. |

Bằng chứng trong `FitTrack-UC11-1798476090217`: `browser.log`, `maven.log`, `mysql.tsv`, `accounts.tsv`, `vite.log` và `status.txt`.

## Hồi quy nhánh sửa quy tắc mật khẩu UC1.2

Maven verify đạt 9/9 trên profile test với MySQL. Frontend build và 6/6 test đạt. TC-UC1.2-03 đạt kiểm tra 7/129 điểm mã, thiếu số, thiếu ký tự đặc biệt và xác nhận lệch. TC-UC1.2-04 đạt đổi ở hai biên 8/128, gồm dấu cách và Unicode. Các test API kiểm tra quyền sở hữu, CSRF, giới hạn xác nhận sai, mất hiệu lực phiên cũ và đổi đồng thời cũng đạt. Kết quả Chrome của bản sửa ghi ở lượt dưới.

Bằng chứng backend trong thư mục tạm fittrack-uc12-36ed70e8-1525-4616-a63a-f639a5815f28, tệp verify.log.

### Hồi quy Chrome bản sửa UC1.2

TC-UC1.2-09 **PASSED** cho luồng đổi mật khẩu trên Chrome → Vite → Spring Boot → MySQL test ở 1280, 768 và 375 px. Giao diện từ chối mật khẩu 7 hoặc 129 ký tự, thiếu số, thiếu ký tự đặc biệt và xác nhận lệch. Mật khẩu mới 8 và 128 ký tự được lưu thành công. Phiên cũ và mật khẩu cũ bị từ chối sau đổi. Đăng nhập lại bằng mật khẩu mới thành công. Ba tài khoản thử đã được dọn. Bằng chứng trong `FitTrack-UC12-1798476631587`, tệp `browser.log`, `accounts.tsv` và `status.txt`.
