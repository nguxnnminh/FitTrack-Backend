# FitTrack — Các bảng đã triển khai

Mốc UC1–UC2.2. Khóa và kiểu dữ liệu theo Flyway trong `src/main/resources/db/migration`.

```mermaid
erDiagram
    accounts ||--o| profiles : "có hồ sơ"
    accounts ||--o{ measurements : "ghi số đo"
    accounts {
        bigint id PK
        varchar email UK "varchar(254)"
        varchar password_hash "varchar(255)"
        varchar role "varchar(16)"
        boolean enabled "tinyint(1)"
        boolean email_verified "tinyint(1)"
        bigint authentication_version
    }
    profiles {
        bigint account_id PK,FK
        date birth_date
        string formula_sex
        string goal
        string experience
        int activity_level
        decimal target_weight_kg "decimal(5,2) NULL"
        decimal target_body_fat_pct "decimal(4,2) NULL"
    }
    measurements {
        bigint id PK
        bigint account_id FK
        datetime measured_at
        decimal height_cm
        decimal weight_kg
        decimal body_fat_pct "tùy chọn"
    }
```
