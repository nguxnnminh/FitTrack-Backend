# FitTrack - Phạm vi, quy tắc nghiệp vụ và lộ trình

**Phạm vi bản dựng local** · UC1–UC3.2. Quy tắc mật khẩu mới 8–128 điểm mã Unicode, có ít nhất một chữ số và một ký tự đặc biệt.

UC2 có tám mục tiêu, gồm Tăng cơ giảm mỡ. Hồ sơ và số đo theo ngày dùng V11–V12. [Đặc tả](use-cases/UC2.1.md) · [Kiểm thử](test-cases/TEST-CASES-HO-SO.md).

UC3.1 dùng danh mục GymPlan, năm mức độ khó, thiết bị tiếng Anh. GIF Gym Visual và JPG đi kèm chỉ dùng local khi có quyền sử dụng. [Tra cứu](use-cases/UC3.1.md).

[UC3.2](use-cases/UC3.2.md) có dashboard ADMIN riêng, thêm, sửa, ẩn, hiện lại, chọn minh họa và chỉnh nội dung chi tiết.

**Tên dùng trong hồ sơ thực tập:** FitTrack – Hệ thống quản lý tập luyện và dinh dưỡng cá nhân. AI được xem xét sau khi các chức năng chính đã được kiểm thử và nghiệm thu.

**Trạng thái: ĐÃ PHÊ DUYỆT ngày 25/12/2026.** Bản này và AGENTS.md được chủ dự án duyệt đồng thời, thay thế quy tắc phát triển phiên bản trước. Các quyết định còn mở và quyền thực hiện từng hành động vẫn cần phê duyệt riêng.

Vị trí bản gốc đã duyệt (áp dụng khi được phép khởi tạo repository): `fittrack-backend/docs/SPEC.md`. Frontend tham chiếu bản đã duyệt trong backend theo AGENTS.md. Các bản chụp cung cấp cho workspace độc lập chỉ dùng để đọc, không phải bản gốc thứ hai. Các quyết định Sprint 0 được ghi ở mục 11.

## 1. Phạm vi

USER có thể chỉ tập, chỉ theo dõi dinh dưỡng, hoặc cả hai; có hoặc không có kế hoạch. Được đổi chế độ và ghi thủ công. ADMIN chỉ duy trì dữ liệu và tài khoản thiết yếu, nằm trong UC1, UC3, UC6, có phân quyền ở backend.

| UC | Nhóm | Phạm vi chính |
| --- | --- | --- |
| UC1 | Tài khoản | Đăng ký, đăng nhập/đăng xuất, quản lý tài khoản, quản lý tài khoản tối thiểu cho ADMIN. Khôi phục mật khẩu xếp sau chuỗi chức năng chính theo mục 8. |
| UC2 | Hồ sơ và mục tiêu | Onboarding, số đo, kinh nghiệm, mục tiêu, BMR và TDEE |
| UC3 | Thư viện bài tập | Tìm/lọc, chi tiết, minh họa chuyển động, kỹ thuật; ADMIN thiết lập danh mục |
| UC4 | Kế hoạch tập | Tạo thủ công (P0) hoặc theo luật (P1), lịch, chỉnh sửa, kích hoạt |
| UC5 | Buổi tập | Set/rep/tạ/RPE/thời lượng, hoàn thành, lịch sử, ước tính năng lượng tiêu hao (P1) |
| UC6 | Cẩm nang thực phẩm, công thức | Lọc theo nhóm chất, nguyên liệu, món liên quan, công thức, dinh dưỡng ước tính; ADMIN thiết lập |
| UC7 | Dinh dưỡng, thực đơn | Ghi thủ công, thực đơn tự chọn (P0) hoặc theo luật (P1), khẩu phần, tổng, liên kết buổi tập |
| UC8 | Thống kê | Dashboard, xu hướng tập, dinh dưỡng, số đo, mục tiêu |
| UC9 | Trợ lý AI | Giải thích dữ liệu, gợi ý cá nhân hoá; có điều kiện, sau các nhóm cốt lõi |

- Mã UC con và tiêu chí được chốt ở Sprint 0. Không thêm nhóm, đổi phạm vi hay đổi mã khi chưa được duyệt.
- CRUD, tìm kiếm, vô hiệu hoá của cùng một nghiệp vụ gộp vào một UC và một nhánh. Quản lý thực phẩm và công thức là hai UC riêng.
- Luồng độc lập (xác thực, tạo và kích hoạt kế hoạch, ghi buổi tập, thống kê) đặc tả riêng. Mỗi thao tác vẫn giữ validation, phân quyền, ngoại lệ, tiêu chí và test.

## 2. Hồ sơ và onboarding

- Trường đề xuất: tên hiển thị, tuổi, chiều cao (cm), cân nặng (kg), mục tiêu, kinh nghiệm, mức vận động, số buổi/tuần, thời gian và thiết bị, chấn thương hoặc hạn chế tự khai, sở thích và dị ứng thực phẩm.
- BF% (tỉ lệ mỡ cơ thể) là tuỳ chọn. Không bịa giá trị thiếu.
- Chỉ hỏi trường liên quan đến chế độ, theo phân loại đã duyệt ở OD11. Hồ sơ chưa đủ vẫn được xem thư viện và ghi thủ công.
- Mục tiêu đề xuất: tăng cơ, tăng sức mạnh/thể lực, quản lý cân nặng, sức khoẻ chung. Không khuyến khích giảm cân cực đoan.
- Cho phép cập nhật hồ sơ và lưu lịch sử số đo cần thiết (ví dụ cân nặng) kèm ngày đo để theo dõi tiến độ; không ghi đè nhật ký hay số đo lịch sử. Nếu hạn chế sức khoẻ hoặc thiếu dữ liệu khiến gợi ý không an toàn: hỏi lại hoặc đề nghị ghi thủ công.
- Cá nhân hoá tự động đề xuất chỉ cho người trưởng thành; áp dụng ngưỡng từ 18 tuổi theo OD11.

## 3. Bài tập và buổi tập

- Danh mục: tên, cơ chính/phụ, thiết bị, độ khó, mô tả, minh họa chuyển động, hướng dẫn. Lọc theo cơ, thiết bị, độ khó. Thiếu minh họa chuyển động thì báo rõ và có văn bản thay thế; không gắn nhầm biến thể.
- Chỉ dùng minh họa chuyển động, ảnh, dữ liệu có giấy phép phù hợp; ghi nguồn, giấy phép, ghi công.
- Kế hoạch xét mục tiêu, kinh nghiệm, thiết bị, thời gian, hạn chế đã khai. Khi làm gợi ý tự động: ưu tiên luật giải thích được, không phụ thuộc LLM.
- Kế hoạch (dự định) tách khỏi buổi tập (thực tế). Set có rep, tạ kèm đơn vị, RPE (giải thích, tuỳ chọn), ghi chú. Bài tính giờ cần thời lượng; bài bodyweight không cần tạ.
- Buổi tập: ngày giờ, thời lượng, bài tập, mức hoàn thành, độc lập hoặc theo kế hoạch. Sửa hoặc gửi lại không được tính trùng.
- Ước tính calo tiêu hao do tập là P1 và luôn ghi là ước tính. Rep, tạ, RPE không đủ để tính chính xác; phải kiểm chứng phương pháp, đầu vào, nguồn. Nếu chưa triển khai hoặc thiếu dữ liệu, không tạo số giả; khi tính năng có mặt, hiển thị "Chưa có ước tính" thay vì 0.
- Không yêu cầu camera, nhận diện tư thế, đếm rep tự động, thiết bị đeo trong MVP.

## 4. Thực phẩm, công thức, dinh dưỡng

- Cẩm nang là tính năng tra cứu cho USER. Lọc theo nhóm chất nổi trội (carb, đạm, béo, xơ, rau/quả); một món có thể thuộc nhiều nhóm.
- Thực phẩm: tên, khẩu phần tham chiếu, kcal, đạm, carb, béo và chất xơ. Từ chi tiết thực phẩm, USER bấm xem món ăn sử dụng nguyên liệu đó; mỗi món có danh sách nguyên liệu, định lượng, các bước chế biến, số khẩu phần và dinh dưỡng ước tính mỗi phần.
- Thêm thực phẩm hoặc món ăn vào nhật ký/thực đơn, sửa khẩu phần thì cập nhật tổng. Tính năng ghi kcal nạp vào và các chất dinh dưỡng từ khẩu phần có dữ liệu đáng tin là P0, độc lập với ước tính calo tập P1. Nhập món ngoài danh mục được hoãn đến P1 theo OD09.
- Phân biệt per 100 g, per serving, sống/chín, cả công thức; không trộn đơn vị, không coi dữ liệu thiếu là 0. Ghi nguồn, đơn vị, phiên bản, cách làm tròn.
- Ghi theo ngày và bữa; thực đơn dự định tách khỏi thực ăn.
- Chế độ kết hợp: hoạt động chỉ là một tín hiệu tham khảo. Không bắt tập để "được ăn", không bù calo 1:1, không tự giảm khẩu phần khi bỏ tập, không khuyến khích nhịn ăn.
- Phân biệt năng lượng tiêu hao do vận động với nhu cầu hằng ngày; không tính hai lần. Kiểm chứng phương pháp và ngưỡng an toàn trước khi duyệt.
- Chỉ dinh dưỡng không cần tập; chỉ tập không cần ghi ăn. Gợi ý theo hồ sơ, sở thích, dị ứng; cho xem, sửa, chấp nhận hoặc bỏ qua. Không đưa gợi ý thiếu cơ sở hoặc không an toàn.
- Không dùng số dinh dưỡng do AI bịa làm đầu vào chính thức.

## 5. Dashboard và ADMIN

- Ưu tiên: hôm nay, buổi tập gần nhất, buổi kế tiếp, bữa đã ghi, tóm tắt tuần, tiến độ.
- Dữ liệu thật, có đơn vị và kỳ tổng hợp; phân biệt thiếu dữ liệu với 0. Không dùng ngôn ngữ thưởng/phạt về ăn uống.
- Biểu đồ đề xuất: cân nặng, tạ và rep, thời lượng và độ bám lịch, dinh dưỡng ngày/tuần; không bắt buộc đủ ở bản đầu.
- Liên kết kế hoạch/buổi tập để so sánh dự kiến và thực tế. P0 trình bày dữ liệu tập và tổng dinh dưỡng thực tế theo ngày/tuần cho cả ba chế độ; không cần calo tiêu hao hoặc đề xuất tự động mới hoạt động. Chỉ hiển thị phần ước tính năng lượng tập và gợi ý khi P1 đã nghiệm thu.
- ADMIN: tạo, sửa, vô hiệu hoá bài tập, thực phẩm, công thức; import/seed khi được duyệt; xem danh sách và trạng thái tài khoản.
- Không làm phân quyền nhiều cấp, báo cáo nâng cao, quản lý huấn luyện viên, thanh toán, cộng đồng trong MVP.
- Dữ liệu mẫu phải được gắn nhãn.

## 6. AI (UC9)

- Chỉ làm sau khi core chạy được, đã test và được duyệt.
- AI không thay thế tính toán xác định, dữ liệu tham chiếu hay quyết định của người dùng. Khi AI không hoạt động, hết hạn mức hoặc timeout, thông báo tiếng Việt phù hợp và tiếp tục cho dùng thư viện, kế hoạch thủ công, nhật ký, tổng dinh dưỡng và dashboard; không bịa kết quả.
- Xử lý lỗi và timeout, giới hạn chi phí, xác nhận trước khi sửa kế hoạch, gửi tối thiểu dữ liệu ra ngoài. API key chỉ ở server.
- Kiểm tra gợi ý theo luật, dữ liệu và ràng buộc an toàn; không vượt qua dị ứng, hạn chế, phân quyền, xác nhận. Không chẩn đoán y khoa, không hướng dẫn không an toàn, không bịa số đo.

## 7. Ca kiểm thử bắt buộc

- Khi viết đặc tả mỗi UC, thêm các test case tương ứng vào [bộ test case nghiệm thu](test-cases/TEST-CASES.md) trước khi bắt đầu triển khai. Mỗi ca ghi mã UC, mức bắt buộc hoặc bổ sung, điều kiện và dữ liệu thử, bước thực hiện, kết quả mong đợi.
- Trước khi trình nghiệm thu, chạy các test case bắt buộc của UC và các ca hồi quy liên quan. Ghi kết quả thực tế (PASSED, FAILED hoặc NOT RUN), môi trường, lệnh hoặc bằng chứng theo từng mã ca. Ca bắt buộc FAILED hoặc NOT RUN chặn nghiệm thu. Giữ lịch sử kết quả của các đợt trước.
- Dữ liệu thiếu/không hợp lệ, không có BF%, từng chế độ và đổi chế độ, kế hoạch và nhật ký độc lập.
- Set theo rep và theo thời gian; sửa nhật ký không tính trùng.
- Khẩu phần, đơn vị, làm tròn, thiếu calo, ước tính và cộng dồn.
- Có buổi tập không có dinh dưỡng, và ngược lại.
- Tra cứu thực phẩm → thêm khẩu phần vào nhật ký; kiểm tra tổng dinh dưỡng sau khi sửa. Khi triển khai công thức, kiểm thử thêm đường đi từ nguyên liệu đến món và ghi khẩu phần công thức.
- Cập nhật số đo không mất lịch sử; đối chiếu kế hoạch và thực tế. Không hiển thị calo tiêu hao giả khi thiếu dữ liệu hoặc P1 chưa triển khai.
- Khi triển khai P1/P2: kiểm tra phương pháp ước tính, điều kiện đủ/thiếu dữ liệu, gợi ý không an toàn và khả năng dùng core khi AI lỗi. Các kiểm thử phụ thuộc tính năng trở thành bắt buộc khi tính năng đó thuộc phạm vi nghiệm thu đã duyệt.
- Phân biệt test bắt buộc và test bổ sung trước khi triển khai. Test bắt buộc phải chạy và đạt; test bổ sung chưa chạy ghi NOT RUN kèm lý do, không tự ý miễn kiểm thử bảo mật hay tích hợp cốt lõi.

## 8. Ưu tiên

**P0 (MVP bắt buộc)**
- Xác thực/phân quyền, onboarding, hồ sơ đủ cho từng chế độ (BF% tuỳ chọn).
- Danh mục bài tập hợp pháp với minh họa chuyển động cho các bài đại diện và danh mục thực phẩm có khẩu phần, dinh dưỡng. Áp dụng chỉ tiêu tương ứng ở OD10. Danh mục thực phẩm và nhật ký ăn hoạt động độc lập với công thức.
- Kế hoạch tập thủ công, ghi set và lịch sử.
- Cẩm nang, nhật ký theo khẩu phần và tổng kcal nạp vào/dinh dưỡng, thực đơn tự chọn, liên kết hoạt động trên dashboard, đủ ba chế độ; không phụ thuộc P1.
- Dashboard và ADMIN tối thiểu; web tiếng Việt responsive, bảo mật, test, tài liệu, deploy production; kiểm tra môi trường, kỷ luật Git, đồng bộ API, hồi quy, rollback/backup, báo cáo trung thực.

**Thứ tự triển khai do chủ dự án chốt:** đăng nhập (UC1.1) → danh mục bài tập và thực phẩm (UC3, phần thực phẩm của UC6) → kế hoạch tập (UC4) → nhật ký tập (UC5) → nhật ký ăn và tổng dinh dưỡng (UC7) → bảng tổng quan (UC8). Chủ dự án xếp công thức món ăn, khôi phục mật khẩu và AI sau chuỗi này. Quy tắc an toàn của OD05 vẫn áp dụng khi triển khai khôi phục.

**P1 (sau khi nền P0 chạy được)**
- Gợi ý tập và thực đơn theo luật; ước tính năng lượng tập đáng tin trong giới hạn phương pháp (chỉ tham khảo). Đây là P1 có giá trị khác biệt cao; ưu tiên làm một luồng nhỏ có kiểm chứng khi nền P0 sẵn sàng, chỉ xếp lịch sau khi duyệt OD12 và bảo đảm mốc đóng băng P0 cuối tuần 6.
- Thêm dữ liệu/minh họa/công thức, bộ lọc, thay thế món/bài, biểu đồ.
- Không bỏ hạng mục nghiệm thu được yêu cầu riêng. Nếu giảng viên/chủ dự án xác nhận một tính năng P1 là bắt buộc, duyệt lại phạm vi P0 tối thiểu và tiêu chí trước khi làm. Nếu thiếu thời gian thì giữ lập kế hoạch thủ công, không phát hành phần chưa kiểm chứng, báo chủ dự án quyết định. Không coi P1 là đã hoàn thành khi chỉ demo P0.

**P2 (khi dư thời gian, cần duyệt)**
- AI hội thoại và phân tích nâng cao; dữ liệu lớn, thiết bị đeo, camera, nhận diện món ăn, ADMIN nâng cao, hiệu ứng phức tạp, cộng đồng.

## 9. Sprint 0 (= tuần 1)

- Ghi nhận phiên bản và tính tương thích: JDK 25, Spring Boot, build tool, MySQL, Node.js, package manager, Git, Codex CLI, trình duyệt test. Không tự ý đổi stack.
- Chốt: xác thực, thư viện frontend, phiên bản dependency, công cụ migration, repo/remote/nhánh, nơi lưu tài liệu, quy ước API, giấy phép dữ liệu/minh họa, hosting, design system.
- Chốt mã UC con, tiêu chí, mốc P0, nguồn dữ liệu; phương pháp tính (nếu làm).
- Khung frontend/backend tối thiểu (khi được phép), cấu hình mẫu không chứa secret, hướng dẫn cài đặt, lệnh install/run/build/test thực tế và cách chạy MySQL test ghi trong README.md và AGENTS.md phù hợp. Kiểm tra thực thi và tích hợp cơ bản; không nghiệm thu Sprint 0 nếu thiếu kiểm tra môi trường bắt buộc.
- Kiểm kê và audit skill; cài xong chưa có nghĩa là sẵn sàng.
- Lockfile khi có; xem xét phiên bản, giấy phép, rủi ro bảo mật trước khi thêm dependency. Không tốn Sprint 0 cho hạ tầng thừa.
- Chốt từng quyết định ở mục 11, ghi phương án được duyệt, ngày duyệt, lý do và tác động. Đánh dấu rõ quyết định hoãn và không tự triển khai khi chưa được duyệt.

### Kết quả kiểm tra môi trường Sprint 0

| Hạng mục | Kết quả |
| --- | --- |
| Java và Maven | **PASSED** cho kiểm tra phiên bản. Oracle JDK 25.0.5.1, JAVA_HOME là D:\Java, D:\Java\bin đứng đầu PATH cấp máy. java và javac chạy từ D:\Java\bin. Maven 3.9.6 báo JVM 25.0.5.1 tại D:\Java. Maven có cảnh báo Jansi về native access, lệnh phiên bản vẫn thành công. |
| MySQL | **PASSED** cho kiểm tra dịch vụ và cổng. MySQL 8.4.13 LTS, MySQL84 đang chạy. TCP chỉ lắng nghe tại 127.0.0.1 trên cổng 3306 và 33060. Kiểm tra root qua TCP không mật khẩu bị từ chối với lỗi 1045 (using password: NO). Chủ dự án xác nhận đăng nhập root có mật khẩu thành công (exit code 0) sau khi nhập trực tiếp vào lời nhắc của MySQL. |
| Node.js, npm, Git | **PASSED** cho kiểm tra phiên bản. Node.js 24.24.0 LTS, npm 11.21.3, Git 2.50.1.windows.1. Hai repo local có nhánh main theo dõi origin/main. Frontend xác minh Git bằng safe.directory chỉ áp dụng cho lệnh và đường dẫn repo cụ thể. |
| Kiểm tra khung dự án | **PASSED** cho Maven Wrapper, backend package với -DskipTests, backend test (1/1), npm ci, frontend test (2/2) và frontend build. Hai schema và tài khoản dev/test đã được xác nhận. Flyway V1 chạy trên fittrack_test. **PASSED** cho tích hợp qua Chrome headless. Trang Vite hiển thị “Đã kết nối với máy chủ.”, proxy Vite nhận UP từ Spring Boot profile dev và Flyway xác minh migration V1 trên MySQL 8.4 schema fittrack_dev. Các tiến trình kiểm tra đã dừng. OD07 đã duyệt. Chủ dự án đã nghiệm thu Sprint 0. |

**Trạng thái Sprint 0: ACCEPTED.** Chủ dự án đã nghiệm thu Sprint 0, duyệt nội dung Spec dùng cho hồ sơ thực tập và nghiệm thu [UC1.1](use-cases/UC1.1.md) cùng [UC1.2](use-cases/UC1.2.md) ở phạm vi local. UC1.2 là **ACCEPTED** sau kiểm thử backend, frontend và tích hợp local. Ca HTTPS của UC1.1 tiếp tục được kiểm tra trước phát hành.

**Giao diện UC1.1–UC1.2: ACCEPTED.** Chủ dự án đã nghiệm thu bản UI OD08 mới. Chrome ở 375, 768 và 1280 px chạy qua Vite → Spring Boot profile test → MySQL 8.4.13. TC-UC1.1-09 và TC-UC1.2-09 đạt, cùng phần hồi quy trình duyệt của TC-UC1.2-10. Kiểm tra HTTPS thực hiện trước phát hành. Xem [TEST-CASES.md](test-cases/TEST-CASES.md).

## 10. Lộ trình (ước tính)

Từ 2026-12-25 đến 2027-02-20 có 57 ngày (8 tuần + 1 ngày). Giữ khung tham chiếu 10 tuần nhưng kế hoạch phát hành thực tế phải kết thúc trong tuần 8. Tuần 9–10 không thuộc lịch cam kết trước deadline; chỉ cân nhắc sau deadline nếu được phép gia hạn.

| Tuần | Sản phẩm ưu tiên |
| --- | --- |
| 1 | Sprint 0: đặc tả, kiến trúc, môi trường, API, database, prototype và khảo sát nguồn bài tập, thực phẩm |
| 2 | Đăng nhập, phân quyền và kiểm thử. Chốt nguồn dữ liệu bài tập và thực phẩm chậm nhất cuối tuần 2 |
| 3 | Danh mục bài tập và thực phẩm, quản trị danh mục và dữ liệu mẫu trong phạm vi được duyệt |
| 4 | Lịch và kế hoạch tập, nhật ký set, test end-to-end |
| 5 | Nhật ký ăn theo khẩu phần và tổng dinh dưỡng, thực đơn thủ công |
| 6 | Liên kết tập/dinh dưỡng, dashboard, kiểm tra tích hợp cốt lõi và đóng băng phạm vi P0 cuối tuần, trước Tết |
| 7 | Ổn định P0 đã đóng băng, kiểm tra ba chế độ, responsive, bảo mật, hồi quy và tài liệu |
| 8 | Sửa lỗi, nghiệm thu, deploy, hướng dẫn, phát hành |

**Ngoài cửa sổ deadline, chỉ khi được duyệt gia hạn:** Tuần 9 nâng chất lượng P1; tuần 10 AI tối thiểu nếu core đã nghiệm thu và còn ngân sách, hoặc hoàn thiện báo cáo. Không tính hai tuần này vào kế hoạch bàn giao ngày 20/02/2027.

- Đóng băng phạm vi P0 vào cuối tuần 6, trước Tết; sau đó không thêm P1/P2 nếu chưa được duyệt. Không cắt test, tài liệu, deploy để chèn AI.
- Tính lại theo ngày bắt đầu thực tế; đánh giá hằng tuần bằng demo, test, backlog.
- Rủi ro chính: lấy dữ liệu/minh họa hợp pháp và kiểm chứng phương pháp tính. Tính khả thi còn phụ thuộc JDK 25/MySQL, thời gian thực tế, quyết định sớm về xác thực và hosting. Không hứa quy mô danh mục hay độ chính xác khi chưa có bằng chứng.

## 11. Quyết định mở cần chốt tại Sprint 0

Bảng dưới ghi quyết định Sprint 0 được chủ dự án duyệt ngày 25/12/2026 theo phạm vi duyệt mới nhất. Mỗi trạng thái duyệt chỉ áp dụng trong phạm vi ghi ở dòng tương ứng. Giữ Java/JDK 25, Spring Boot, ReactJS/JavaScript, MySQL và Modular Monolith; không cài thêm thư viện hay thay stack chỉ vì có đề xuất.

| Mã | Nội dung | Quyết định hoặc đề xuất | Trạng thái |
| --- | --- | --- | --- |
| OD01 | Phiên bản Spring Boot và JDK | Spring Boot 4.1.x với JDK 25. Xác minh bản vá cụ thể và môi trường thực tế. | ĐÃ DUYỆT |
| OD02 | Build tool backend | Maven Wrapper, ghim phiên bản Maven và kiểm chứng build/test trên Windows với JDK 25. | ĐÃ DUYỆT |
| OD03 | Build tool và package manager frontend | React 19 (JavaScript), Vite 8, Node.js 24 LTS và npm với package-lock.json. Dùng React Router, fetch, CSS và `lucide-react` cho SVG icon. Rà tương thích trước khi ghim bản vá. | ĐÃ DUYỆT |
| OD04 | Xác thực và phiên | Spring Security với phiên phía server, frontend và API cùng origin khi phát hành. Cookie HttpOnly, Secure qua HTTPS, SameSite=Lax, bảo vệ CSRF và giới hạn đăng nhập sai. Hết phiên sau 30 phút không hoạt động. Thu hồi phiên khi đăng xuất, đổi hoặc đặt lại mật khẩu, hoặc vô hiệu hóa tài khoản. Backend kiểm tra vai trò và quyền sở hữu từng tài nguyên. ADMIN chỉ quản lý tài khoản và danh mục trong phạm vi được giao. | ĐÃ DUYỆT |
| OD05 | Khôi phục mật khẩu | Xếp sau chuỗi chức năng chính theo chỉ đạo mới của chủ dự án. Gửi liên kết qua email đã xác minh, token dùng một lần, lưu dạng băm và hết hạn sau 15 phút. Phản hồi chung, giới hạn tần suất và thu hồi phiên cũ khi đặt lại thành công. Dịch vụ email chốt theo OD14. | ĐÃ DUYỆT |
| OD06 | MySQL kiểm thử và migration | Chuẩn hóa MySQL 8.4 LTS. Kế hoạch gỡ toàn bộ bản MySQL cũ cần phê duyệt thực hiện riêng. Dùng MySQL local với database và tài khoản test riêng, dữ liệu tổng hợp và Flyway cho migration SQL. Hoãn Docker/Testcontainers. | ĐÃ DUYỆT |
| OD07 | Lệnh vận hành | Đã kiểm chứng lệnh install/run/build/test của hai repo và MySQL test riêng. README mỗi repo ghi hướng dẫn thực thi, hai AGENTS.md ghi cùng bảng lệnh Windows. Nghiệm thu Sprint 0 chờ chủ dự án xác nhận. | ĐÃ DUYỆT |
| OD08 | Design system | Phong cách thể thao đen–cam, tương phản cao, chữ system-ui. Giao diện USER theo một cột nội dung ở mọi kích thước. Dashboard ADMIN có thể chia trái–phải trên màn hình rộng. Xem quy tắc ngay dưới bảng. | ĐÃ DUYỆT |
| OD09 | Nhập thực phẩm ngoài danh mục | Hoãn đến P1. Khi được duyệt triển khai, dữ liệu chỉ thuộc tài khoản, gắn nhãn Dữ liệu tự nhập, kiểm tra khẩu phần, đơn vị và giá trị không âm. Giá trị thiếu được lưu là chưa biết. Giữ riêng với danh mục chuẩn. | ĐÃ DUYỆT |
| OD10 | Quy mô và chất lượng dữ liệu | Tối thiểu 16 bài tập và 20 thực phẩm. Phủ bài theo số lần, thời lượng và trọng lượng cơ thể. Dùng [gói RepDB miễn phí](https://repdb.co/exercise-animations/) theo CC BY-NC 4.0 cho FitTrack phi thương mại. Có ít nhất 8 bài với minh họa MP4 hoặc WebP động đúng biến thể, phủ ngực, lưng/xô, vai, tay trước, tay sau, bụng, đùi trước và mông. Ghi tác giả, nguồn, liên kết giấy phép và thay đổi nếu có. Giữ dữ liệu không chứa media từ hasaneyldrm/exercises-dataset theo MIT và lưu phiên bản nguồn. Khi triển khai công thức ở đợt sau, tối thiểu 6 công thức có định lượng, số phần, dinh dưỡng mỗi phần và liên kết ngược từ nguyên liệu. | ĐÃ DUYỆT |
| OD11 | Hồ sơ và an toàn cá nhân hóa | Onboarding cơ bản chỉ bắt buộc chế độ sử dụng. Tên hiển thị, số đo và BF% tùy chọn. Cá nhân hóa yêu cầu xác nhận từ 18 tuổi, mục tiêu và dữ liệu cần cho phương pháp đã duyệt. Luồng tập hỏi kinh nghiệm, lịch, thiết bị và hạn chế. Luồng ăn hỏi dị ứng và sở thích, phân biệt chưa khai với không có. Khi thiếu dữ liệu hoặc chưa xử lý được hạn chế, vẫn cho xem thư viện và ghi thủ công. | ĐÃ DUYỆT |
| OD12 | P1 và tiêu chí nghiệm thu | Giữ gợi ý theo luật và ước tính năng lượng tập ở P1. Nếu còn thời gian sau khi bảo đảm mốc đóng băng P0 và được duyệt riêng, ưu tiên luồng gợi ý tập giải thích được từ mục tiêu, kinh nghiệm, thiết bị, thời gian và hạn chế. Gợi ý phải tuân thủ ràng buộc, cho sửa hoặc bỏ qua. Hoãn ước tính đến khi duyệt phương pháp, nguồn, đầu vào và ca thiếu dữ liệu. Gắn nhãn số ước tính. Giảng viên không bắt buộc P1. Hoãn P1 trong kế hoạch bàn giao. Từng hạng mục P1 cần duyệt riêng trước khi làm. | ĐÃ DUYỆT |
| OD13 | Repository, API và tài liệu | Hai repo và hai remote riêng theo AGENTS.md, nhánh ổn định main, nhánh UC ở repo bị ảnh hưởng. Hợp đồng OpenAPI đặt tại docs/api/ backend, dùng /api/v1, trường tiếng Anh và mã lỗi ổn định. Frontend đọc SPEC gốc bản duyệt 25/12/2026 qua đường dẫn sibling hoặc snapshot chỉ đọc được cấp. Đồng bộ AGENTS.md. URL do chủ dự án cung cấp để ghi nhận: backend https://github.com/nguxnnminh/FitTrack-Backend và frontend https://github.com/nguxnnminh/FitTrack-Frontend. Kiểm tra lịch sử remote và quyền đọc trước khi clone hoặc khởi tạo. Commit và push cần phê duyệt riêng. | ĐÃ DUYỆT |
| OD14 | Hosting, môi trường và phát hành | Một dịch vụ ứng dụng JDK 25 phục vụ React và API qua HTTPS, kết nối MySQL được quản lý. Tách dev/test/production, cấu hình bí mật phía server. Kiểm tra backup và phục hồi trong môi trường được phép, chuẩn bị rollback tương thích schema và smoke test sau deploy. Dùng Railway Free để thử (5 USD tài nguyên/tháng, 0,5 GB RAM mỗi dịch vụ, volume 0,5 GB). Dùng Hobby nếu cần chạy liên tục (tối thiểu 5 USD/tháng, tính theo mức dùng, volume mặc định 5 GB). MySQL 8.4 chạy riêng trên mạng nội bộ. Dùng Resend Free (3.000 email/tháng, 100/ngày), chi phí tên miền gửi email tính riêng nếu cần mua. Đo chi phí thực tế trước phát hành. | ĐÃ DUYỆT |
| OD15 | UC con, tiêu chí và kiểm thử | Đề xuất mã UC con, phụ thuộc và nhóm tiêu chí tại bảng dưới. Đặc tả và xác minh riêng backend, frontend và tích hợp. Kiểm thử bắt buộc theo mục 7 và AGENTS.md, gồm quyền sở hữu và từ chối truy cập chéo, MySQL thực, luồng chính trên ba kích thước, tiếng Việt và hồi quy. Mở rộng ma trận trình duyệt là bổ sung. | ĐÃ DUYỆT |
| OD16 | Skill và công cụ | Codex CLI đã kiểm tra là 0.180.0. Dùng Superpowers và chọn skill chuyên môn theo việc. Chọn Chromium làm trình duyệt kiểm thử chính. Audit nguồn, SHA, SKILL.md, tài liệu, script/hook, giấy phép, quyền mạng và tương thích CLI trước khi xin duyệt cài/cập nhật skill hoặc thêm test runner. | ĐÃ DUYỆT |

### Quy tắc giao diện FitTrack theo OD08

Tham khảo [đề xuất bố cục và tương tác UI/UX](architecture/UI-UX.md) để duyệt thiết kế từng màn hình trước khi triển khai.

- **Màu cơ bản.** Nền trang `#f4f4f4`, thẻ `#ffffff`, chữ chính `#111111`, chữ phụ `#555555`, viền `#dddddd`. Thanh điều hướng và khối nổi bật đầu trang dùng nền `#111111`, chữ trắng. Nút chính và mục đang chọn dùng nền `#ff5a1f` với chữ `#111111`. Trên nền sáng, chữ, liên kết và viền cam dùng `#b83a00`. Trạng thái nhẹ dùng nền `#ffe4d8`, chữ `#8a2c00`. Biểu đồ dùng `#ff5a1f`, `#111111` và `#9a9a9a`. Không dùng xanh lá, teal, xanh dương hoặc gradient.
- **Kiểu chữ.** Dùng font hệ thống (system-ui). Tiêu đề đậm 900, nghiêng, khoảng cách chữ -0.02em. Thương hiệu FITTRACK viết hoa, đậm và nghiêng. Nội dung chữ thẳng, 16 px. Số liệu kg, reps và kcal dùng chữ lớn, đậm và chữ số có độ rộng cố định.
- **Hình khối.** Thanh điều hướng nền đen. Khối nổi bật đầu trang nền đen, bo 32 px. Nút chính và tab dạng pill, cao tối thiểu 44 px. Thẻ bo 24 px, đệm 24–28 px, bóng rất nhẹ. Ô nhập bo 8 px, viền xám 1 px, cao ít nhất 44 px. Dùng hệ khoảng cách theo bội số 8.
- **Logo.** Ô vuông đen bo góc, chứa thanh đòn tạ màu cam nghiêng 30°.
- **Bố cục và Dashboard USER.** Giữ một cột theo chiều dọc ở mọi kích thước. Đăng nhập và Đăng ký đặt biểu mẫu dưới tiêu đề. Trang chủ và Tài khoản xếp các vùng theo chiều dọc. Dashboard USER theo luồng Hôm nay → Ghi nhanh → Tập luyện → Dinh dưỡng → Tiến độ.
- **Dashboard ADMIN.** Có thể chia trái–phải trên màn hình rộng khi bảng và phần chi tiết cần xuất hiện cùng lúc. Trên màn hình hẹp, xếp các vùng theo chiều dọc.
- **Tương tác và tiếp cận.** Mỗi vùng có tối đa một nút chính nền cam. Chữ có tương phản tối thiểu 4,5:1. Focus bàn phím dễ thấy. Trạng thái luôn kèm chữ. Dùng SVG icon từ `lucide-react` cho thao tác chính và ẩn/hiện mật khẩu; hỗ trợ `prefers-reduced-motion`. Thiết kế các trạng thái tải, trống, lỗi và thành công bằng tiếng Việt. Không dùng emoji, glassmorphism hoặc neon.

### Mã UC con và tiêu chí đã duyệt theo OD15

| Nhóm | Mã UC con | Tiêu chí kiểm thử chính |
| --- | --- | --- |
| UC1 | UC1.1 đăng ký/đăng nhập/đăng xuất, UC1.2 tài khoản cá nhân, UC1.3 khôi phục mật khẩu, UC1.4 ADMIN duy trì tài khoản | Phiên, CSRF, giới hạn đăng nhập sai, thu hồi phiên, phân quyền và khôi phục theo OD05. |
| UC2 | UC2.1 hồ sơ, mục tiêu và BMR/TDEE, UC2.2 số đo/lịch sử | Tám mục tiêu, BF% trống, giữ lịch sử số đo, ghi thủ công khi hồ sơ thiếu. |
| UC3 | UC3.1 tra cứu bài tập, UC3.2 ADMIN quản lý bài tập | Lọc đúng, minh họa chuyển động đúng biến thể hoặc hướng dẫn thay thế, giữ tham chiếu lịch sử khi vô hiệu hóa. |
| UC4 | UC4.1 tạo/sửa kế hoạch thủ công, UC4.2 lịch/kích hoạt, UC4.3 gợi ý theo luật (P1) | Tạo và kích hoạt riêng, lịch đúng, giữ dữ liệu thực tế khi đổi kế hoạch. |
| UC5 | UC5.1 ghi/sửa/hoàn thành buổi tập, UC5.2 lịch sử, UC5.3 ước tính năng lượng (P1) | Rep, thời lượng, bodyweight, buổi độc lập hoặc theo kế hoạch, sửa/gửi lại không nhân đôi. |
| UC6 | UC6.1 tra cứu thực phẩm/công thức, UC6.2 ADMIN quản lý thực phẩm, UC6.3 ADMIN quản lý công thức | Lọc nhóm chất, đi từ nguyên liệu đến công thức, đúng định lượng và số phần, kiểm tra riêng hai nghiệp vụ ADMIN. |
| UC7 | UC7.1 nhật ký, UC7.2 thực đơn tự chọn, UC7.3 thực phẩm tự nhập (P1), UC7.4 gợi ý thực đơn (P1) | Thêm công thức vào nhật ký, sửa khẩu phần cập nhật tổng, đúng đơn vị/làm tròn, phân biệt thiếu và 0, tách thực đơn khỏi thực ăn. |
| UC8 | UC8.1 dashboard ngày/tuần và đối chiếu tập–ăn, UC8.2 xu hướng nâng cao (P1) | Dùng được với ba chế độ, tổng từ dữ liệu thực tế, đối chiếu kế hoạch và thực tế, không hiển thị calo tập giả. |
| UC9 | UC9.1 trợ lý giải thích và gợi ý (P2, sau nghiệm thu core) | Timeout, hạn mức, ràng buộc an toàn và khả năng tiếp tục dùng core. |

Thứ tự triển khai ưu tiên theo mục 8 và mục 10. UC8 tổng hợp từ hồ sơ, kế hoạch, nhật ký tập và nhật ký ăn. Danh mục thực phẩm và nhật ký ăn dùng dữ liệu khẩu phần thực phẩm ngay trong đợt chính. Các luồng liên kết với công thức bổ sung khi triển khai phần công thức.

Chậm nhất cuối tuần 2, ghi nguồn, phiên bản, giấy phép, yêu cầu ghi công và mẫu dữ liệu đã đối chiếu cho cả bài tập và thực phẩm. Nguồn minh họa RepDB miễn phí đã chốt cho phạm vi phi thương mại. Đối chiếu từng tệp với biến thể bài tập và yêu cầu ghi công theo OD10 trước khi nhập.

**Nguồn thực phẩm đã chốt.** Dùng [USDA FoodData Central](https://fdc.nal.usda.gov/) (CC0) làm nguồn dữ liệu chính. Giữ Bảng thành phần thực phẩm Việt Nam 2007, bản 2017 và SMILING Việt Nam 2013 để đối chiếu. Mỗi mục trong danh mục thực phẩm mẫu phải đủ năm chỉ số trên 100 g phần ăn được: **đạm (g), carb (g), năng lượng (kcal), chất béo tổng (g) và chất xơ (g)**. Ghi mã thực phẩm USDA, phiên bản nguồn, trạng thái sống/chín và khẩu phần tham chiếu theo gram. Công thức món ăn tiếp tục xếp sau chuỗi chức năng chính theo mục 8.

Phạm vi nghiệm thu của từng nhánh được ghi ở đầu tài liệu.
