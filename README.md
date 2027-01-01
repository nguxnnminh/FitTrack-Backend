# FitTrack Backend

Khung Spring Boot 4.1.3 chạy trên Oracle JDK 25 và MySQL 8.4 LTS.

## Hai repo của dự án

Repo này chứa backend. Mở [FitTrack Frontend](https://github.com/nguxnnminh/FitTrack-Frontend/tree/feature/ho-so-va-so-do#readme) để xem mã nguồn giao diện và hướng dẫn chạy frontend.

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

## UC2

Dùng nhánh `feature/ho-so-va-so-do` ở cả hai repo. Khởi động MySQL với schema mới, chạy backend profile dev và mở frontend trên cổng 5175. Flyway áp dụng V1–V3 và V11–V12.
