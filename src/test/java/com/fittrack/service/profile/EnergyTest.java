package com.fittrack.service.profile;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class EnergyTest {
    @Test void estimatesBothFormulaBranchesWithoutIntermediateRounding() {
        assertEquals(1648.75, Energy.bmr(70, 175, 30, "MALE"));
        assertEquals(1482.75, Energy.bmr(70, 175, 30, "FEMALE"));
        double[] factors = {1.2, 1.375, 1.55, 1.725, 1.9};
        for (int i = 0; i < factors.length; i++)
            assertEquals(Math.round(1648.75 * factors[i]), Energy.tdee(1648.75, i + 1));
    }
    @Test void ageChangesOnBirthday() {
        LocalDate birth = LocalDate.of(2000, 6, 10);
        assertEquals(17, Energy.age(birth, LocalDate.of(2018, 6, 9)));
        assertEquals(18, Energy.age(birth, LocalDate.of(2018, 6, 10)));
    }
}
