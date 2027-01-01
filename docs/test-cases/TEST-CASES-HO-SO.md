# UC2.1 và UC2.2 — Kiểm thử bản dựng riêng

Chạy `mvnw.cmd -o verify` với MySQL 8.4 riêng, `npm.cmd run build` và `npm.cmd test` với Node.js 24. Chrome dùng cổng 5175, tài khoản thử riêng.

| Ca | Thao tác và tiêu chí | Kết quả |
| --- | --- | --- |
| TC-UC2.1-03 | BMR cho hai giới tính, tuổi và ngày sinh | PASSED — EnergyTest |
| TC-UC2.1-04 | TDEE theo năm mức hoạt động | PASSED — EnergyTest |
| TC-UC2.1-05 | Lưu hồ sơ và đọc lại số đo, năng lượng | PASSED — ProfileDatabaseTest |
| TC-UC2.1-UI-03 | Chọn Tăng cơ giảm mỡ, kinh nghiệm, chiều cao, cân nặng, mức vận động. Lưu ba bước rồi tải lại hồ sơ | PASSED — Chrome 1440 và 390 px |
| TC-UC2.2-01 | Ghi cùng mức cân nặng vào hai ngày, tải lại và xem lịch sử | PASSED — Chrome 1440 và 390 px |
| TC-UC2.2-02 | Nhập 500 kg. Giao diện chặn, API trả 400, không thêm bản ghi | PASSED — Chrome 1440 và 390 px |
| TC-UC2.1-02 | Chuyển từ chi tiết bài tập sang kế hoạch | Chờ tích hợp UC3 và UC4.1 |

Các ca khác xem lịch sử kiểm thử của bản tích hợp. Kết quả trên chỉ áp dụng cho lần dựng UC1–UC2 này.
