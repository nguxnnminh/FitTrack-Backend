package com.fittrack.service.profile;

import com.fittrack.dto.profile.Measurement;
import jakarta.validation.Validation;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MeasurementTest {
    @Test void requiresDateAndAtLeastOneValidMetric() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var today = LocalDate.now();
            assertTrue(validator.validate(new Measurement(today, null, BigDecimal.valueOf(25), null)).isEmpty());
            assertTrue(validator.validate(new Measurement(today, BigDecimal.valueOf(250), BigDecimal.valueOf(350), new BigDecimal("99.99"))).isEmpty());
            assertFalse(validator.validate(new Measurement(today, null, null, null)).isEmpty());
            assertFalse(validator.validate(new Measurement(today.plusDays(1), null, BigDecimal.valueOf(70), null)).isEmpty());
            assertFalse(validator.validate(new Measurement(today, null, null, BigDecimal.ZERO)).isEmpty());
        }
    }
}
