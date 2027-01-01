package com.fittrack.service.profile;

import com.fittrack.dto.profile.ProfileInput;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
class ProfileDatabaseTest {
    @Autowired ProfileService profiles;
    @Autowired JdbcTemplate db;
    @Autowired Validator validator;

    ProfileInput sample(String cm, String kg) {
        return new ProfileInput(LocalDate.now().minusYears(30),"MALE","HEALTH","BEGINNER",3,
            new BigDecimal(cm), new BigDecimal(kg), null, null, null);
    }
    @Test void boundaries() {
        assertTrue(validator.validate(sample("100","25")).isEmpty());
        assertTrue(validator.validate(sample("250","350")).isEmpty());
        for (var p : new ProfileInput[]{sample("99.99","70"), sample("250.01","70"),
                sample("175","24.99"), sample("175","350.01")})
            assertFalse(validator.validate(p).isEmpty());
    }
    @Test void initialMeasurementAndSubsequentEditsAreScopedToOwner() {
        String email = UUID.randomUUID()+"@example.invalid";
        db.update("INSERT INTO accounts(email,password_hash,role) VALUES (?,'unused','USER')",email);
        profiles.save(email,sample("175","70"));
        profiles.save(email,sample("175","70"));
        assertEquals(1,db.queryForObject("SELECT COUNT(*) FROM measurements m JOIN accounts a ON a.id=m.account_id WHERE a.email=?",Integer.class,email));
        assertEquals(2556,profiles.read(email).orElseThrow().tdee());
        for (String goal : "LOSE_WEIGHT FAT_LOSS GAIN_WEIGHT MUSCLE STRENGTH MAINTAIN HEALTH".split(" ")) {
            var input = new ProfileInput(LocalDate.now().minusYears(30), "MALE", goal, "BEGINNER", 3,
                BigDecimal.valueOf(175), BigDecimal.valueOf(70), null, new BigDecimal("65.50"), new BigDecimal("17.25"));
            assertTrue(validator.validate(input).isEmpty());
            profiles.save(email, input);
            var saved = profiles.read(email).orElseThrow();
            assertEquals(goal, saved.profile().goal());
            assertEquals(input.targetWeightKg(), saved.profile().targetWeightKg());
            assertEquals(input.targetBodyFatPct(), saved.profile().targetBodyFatPct());
            assertEquals(1649, saved.bmr());
            assertEquals(2556, saved.tdee());
        }
        assertEquals(1, db.queryForObject("SELECT COUNT(*) FROM measurements m JOIN accounts a ON a.id=m.account_id WHERE a.email=?", Integer.class,email));
        profiles.save(email,sample("175","71"));
        assertNull(profiles.read(email).orElseThrow().profile().targetWeightKg());
        assertEquals(0,new BigDecimal("175").compareTo(profiles.read(email).orElseThrow().profile().heightCm()));
        assertTrue(profiles.read("other-"+email).isEmpty());
    }
}
