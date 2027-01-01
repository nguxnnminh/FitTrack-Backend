# FitTrack — Các bảng đã triển khai

Mốc UC1–UC3.2. Khóa và kiểu dữ liệu theo Flyway trong `src/main/resources/db/migration`.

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
    exercises {
        varchar media_source "varchar(8) NULL"
        boolean guide_custom
        varchar preparation "varchar(1000) NULL"
        varchar tips "varchar(2000) NULL"
        varchar description "varchar(2000) NULL"
        bigint id PK
        varchar name "varchar(150)"
        varchar alias "varchar(150)"
        varchar muscle "varchar(50)"
        varchar secondary_muscles "varchar(200)"
        varchar equipment "varchar(50)"
        varchar difficulty "varchar(20)"
        varchar tracking "varchar(20)"
        boolean bodyweight "tinyint(1)"
        varchar instructions "varchar(2000)"
        varchar safety "varchar(500)"
        boolean active "tinyint(1)"
        varchar source_id UK "varchar(30)"
        varchar animation_slug "varchar(100)"
    }
```
