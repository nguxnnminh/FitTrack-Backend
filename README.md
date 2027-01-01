# FitTrack Backend

Khung Spring Boot 4.1.3 chạy trên Oracle JDK 25 và MySQL 8.4 LTS.

## Hai repo của dự án

Repo này chứa backend. Mở [FitTrack Frontend](https://github.com/nguxnnminh/FitTrack-Frontend/tree/feature/tra-cuu-bai-tap#readme) để xem mã nguồn giao diện và hướng dẫn chạy frontend.

## Danh mục bài tập UC3

Flyway V4–V7 tạo bảng và dữ liệu mẫu. Profile dev áp dụng thêm V13–V15 để nạp danh mục GymPlan và ẩn bài mẫu 0408. Schema mới có đúng 146 bài đang hiển thị. Xem [đặc tả UC3.1](docs/use-cases/UC3.1.md).

## Lệnh đã kiểm chứng trên Windows

Chạy từ thư mục backend. `JAVA_HOME` trỏ tới JDK 25 và `java` trên `PATH` dùng cùng JDK.

| Tác vụ | Lệnh |
| --- | --- |
| Cài Maven Wrapper | `.\mvnw.cmd -version` tải Maven 3.9.14 nếu cần. Lần build đầu tải dependency dự án. |
| Build | `.\mvnw.cmd -DskipTests package` |
| Chạy dev sau khi build | `java -jar target/fittrack-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --server.address=127.0.0.1` |
| Test | `.\mvnw.cmd test` |

## MySQL dev và test

Dịch vụ `MySQL84` chạy trên `127.0.0.1:3306`. Kiểm tra bằng `Get-Service MySQL84`. Mỗi schema `fittrack_dev` và `fittrack_test` dùng tài khoản cùng tên, giới hạn ở `localhost` và schema tương ứng. Hai schema local đã được tạo. Flyway tự áp dụng các migration khi khởi động.

Nếu cần cấp lại ở môi trường local mới, quản trị viên đăng nhập bằng lời nhắc mật khẩu của MySQL, tạo hai schema với `utf8mb4`, tạo hai tài khoản `@localhost` và cấp các quyền `SELECT`, `INSERT`, `UPDATE`, `DELETE`, `CREATE`, `ALTER`, `INDEX`, `REFERENCES` trên từng schema tương ứng. Giữ mật khẩu ngoài kho mã nguồn.

Trong cửa sổ chạy test, nạp mật khẩu ứng dụng `fittrack_test` vào biến `FITTRACK_TEST_DB_PASSWORD`. Có thể nhập trực tiếp với lời nhắc ẩn:

```powershell
$secret = Read-Host 'Mật khẩu MySQL fittrack_test' -AsSecureString
$env:FITTRACK_TEST_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
try {
    .\mvnw.cmd test
} finally {
    Remove-Item Env:FITTRACK_TEST_DB_PASSWORD -ErrorAction SilentlyContinue
}
```

Test tự kích hoạt profile `test`, kết nối MySQL thật và kiểm tra migration Flyway trên `fittrack_test`. Dùng dữ liệu tổng hợp. Để chạy dev, nạp mật khẩu `fittrack_dev` vào `FITTRACK_DEV_DB_PASSWORD` trong cửa sổ chạy ứng dụng, rồi dùng lệnh chạy dev ở trên. Kiểm tra trạng thái tại `http://127.0.0.1:8080/actuator/health`.

## Demo 146 bài tập

Dùng nhánh `feature/tra-cuu-bai-tap` ở cả hai repo. Chuẩn bị schema MySQL `fittrack_dev` và tài khoản dev như trên. Sau khi build, chạy từ thư mục backend trong PowerShell.

```powershell
$secret = Read-Host 'MySQL fittrack_dev' -AsSecureString
try {
    $env:FITTRACK_DEV_DB_PASSWORD = [Net.NetworkCredential]::new('', $secret).Password
    java -jar target/fittrack-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --server.address=127.0.0.1
} finally {
    Remove-Item Env:FITTRACK_DEV_DB_PASSWORD
    $secret.Dispose()
}
```

Giữ cửa sổ mở. Chạy frontend, đăng nhập và mở /bai-tap. Schema dev mới có 146 bài. Với schema đã dùng, Flyway áp dụng mỗi phiên bản một lần. Chọn Phát minh họa để xem MP4 GymPlan. GIF Gym Visual và JPG đi kèm chỉ dùng local khi có quyền sử dụng. Khi có đủ tệp local, 28 bài có nút chuyển giữa GIF và MP4 trên danh sách và chi tiết. Khung minh họa giữ kích thước khi phát, dừng và đổi nguồn.


## Danh mục thực phẩm V16

Flyway tự nạp 100 nguyên liệu tươi USDA SR Legacy 04/2018 cùng 20 mục V9. Chạy profile dev, đăng nhập USER và mở /mon-an. Danh mục chuẩn có 120 thực phẩm. Tìm dau phu để kiểm tra Đậu phụ. ADMIN quản lý tại /quan-tri/thuc-pham.
