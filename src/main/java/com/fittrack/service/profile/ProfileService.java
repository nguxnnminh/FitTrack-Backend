package com.fittrack.service.profile;

import com.fittrack.dto.profile.ProfileInput;
import java.time.LocalDate;
import java.util.Optional;
import java.math.BigDecimal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final JdbcTemplate db;
    public ProfileService(JdbcTemplate db) { this.db = db; }

    public record Summary(ProfileInput profile, long bmr, long tdee) {}
    public Optional<Summary> read(String email) {
        return db.query("""
            SELECT p.*,
              (SELECT height_cm FROM measurements WHERE account_id=p.account_id AND height_cm IS NOT NULL ORDER BY measured_at DESC,id DESC LIMIT 1) h,
              (SELECT weight_kg FROM measurements WHERE account_id=p.account_id AND weight_kg IS NOT NULL ORDER BY measured_at DESC,id DESC LIMIT 1) w,
              (SELECT body_fat_pct FROM measurements WHERE account_id=p.account_id AND body_fat_pct IS NOT NULL ORDER BY measured_at DESC,id DESC LIMIT 1) bf
            FROM profiles p JOIN accounts a ON a.id=p.account_id WHERE a.email=?
            """, (r,n) -> {
                var p = new ProfileInput(r.getDate("birth_date").toLocalDate(), r.getString("formula_sex"),
                    r.getString("goal"),r.getString("experience"),r.getInt("activity_level"),
                    r.getBigDecimal("h"),r.getBigDecimal("w"),r.getBigDecimal("bf"),
                    r.getBigDecimal("target_weight_kg"), r.getBigDecimal("target_body_fat_pct"));
                double bmr = Energy.bmr(p.weightKg().doubleValue(),p.heightCm().doubleValue(),
                    Energy.age(p.birthDate(),LocalDate.now()),p.formulaSex());
                return new Summary(p,Math.round(bmr),Energy.tdee(bmr,p.activityLevel()));
            }, email).stream().findFirst();
    }
    private static BigDecimal changed(BigDecimal value, BigDecimal previous) {
        return value != null && (previous == null || value.compareTo(previous) != 0) ? value : null;
    }
    @Transactional
    public void save(String email, ProfileInput p) {
        long id = db.queryForObject("SELECT id FROM accounts WHERE email=? FOR UPDATE", Long.class,email);
        var before = read(email).map(Summary::profile).orElse(null);
        db.update("""
            INSERT INTO profiles(account_id,birth_date,formula_sex,goal,experience,activity_level,
                target_weight_kg,target_body_fat_pct)
            VALUES (?,?,?,?,?,?,?,?) AS incoming ON DUPLICATE KEY UPDATE birth_date=incoming.birth_date,
            formula_sex=incoming.formula_sex,goal=incoming.goal,experience=incoming.experience,activity_level=incoming.activity_level,
            target_weight_kg=incoming.target_weight_kg, target_body_fat_pct=incoming.target_body_fat_pct
            """,id,p.birthDate(),p.formulaSex(),p.goal(),p.experience(),p.activityLevel(),
                p.targetWeightKg(),p.targetBodyFatPct());
        var h = changed(p.heightCm(),before == null ? null : before.heightCm());
        var w = changed(p.weightKg(),before == null ? null : before.weightKg());
        var bf = changed(p.bodyFatPct(),before == null ? null : before.bodyFatPct());
        if (h != null || w != null || bf != null)
            db.update("INSERT INTO measurements(account_id,measured_at,height_cm,weight_kg,body_fat_pct) VALUES (?,CURRENT_TIMESTAMP(6),?,?,?)",id,h,w,bf);
    }
}
