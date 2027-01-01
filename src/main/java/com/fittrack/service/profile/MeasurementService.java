package com.fittrack.service.profile;

import com.fittrack.dto.profile.Measurement;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MeasurementService {
    private final JdbcTemplate db;

    public MeasurementService(JdbcTemplate db) {
        this.db = db;
    }

    public List<Measurement> history(String email) {
        return db.query("""
            SELECT DATE(m.measured_at) AS measured_date, m.height_cm, m.weight_kg, m.body_fat_pct
            FROM measurements m JOIN accounts a ON a.id=m.account_id
            WHERE a.email=? ORDER BY m.measured_at DESC, m.id DESC
            """, (row, index) -> new Measurement(row.getDate("measured_date").toLocalDate(),
                row.getBigDecimal("height_cm"), row.getBigDecimal("weight_kg"),
                row.getBigDecimal("body_fat_pct")), email);
    }

    @Transactional
    public void recordMeasurement(String email, Measurement input) {
        long accountId = db.queryForObject("SELECT id FROM accounts WHERE email=? FOR UPDATE", Long.class, email);
        db.update("""
            INSERT INTO measurements(account_id, measured_at, height_cm, weight_kg, body_fat_pct)
            VALUES (?, IF(? = CURRENT_DATE, CURRENT_TIMESTAMP(6), TIMESTAMP(?)), ?, ?, ?)
            """, accountId, input.measuredDate(), input.measuredDate(),
                input.heightCm(), input.weightKg(), input.bodyFatPct());
    }
}
