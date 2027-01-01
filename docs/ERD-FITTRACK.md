# FitTrack — Các bảng đã triển khai

Mốc UC1.1–UC1.2. Khóa và kiểu dữ liệu theo Flyway trong `src/main/resources/db/migration`.

```mermaid
erDiagram
    accounts {
        bigint id PK
        varchar email UK "varchar(254)"
        varchar password_hash "varchar(255)"
        varchar role "varchar(16)"
        boolean enabled "tinyint(1)"
        boolean email_verified "tinyint(1)"
        bigint authentication_version
    }
```
