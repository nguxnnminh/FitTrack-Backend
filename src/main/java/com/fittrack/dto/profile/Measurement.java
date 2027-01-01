package com.fittrack.dto.profile;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record Measurement(
    @NotNull @PastOrPresent LocalDate measuredDate,
    @DecimalMin("100") @DecimalMax("250") @Digits(integer=3,fraction=2) BigDecimal heightCm,
    @DecimalMin("25") @DecimalMax("350") @Digits(integer=3,fraction=2) BigDecimal weightKg,
    @DecimalMin(value="0",inclusive=false) @DecimalMax(value="100",inclusive=false) @Digits(integer=2,fraction=2) BigDecimal bodyFatPct
) {
    @AssertTrue
    public boolean isValidMeasurement() {
        return (heightCm != null || weightKg != null || bodyFatPct != null)
            && (measuredDate == null || measuredDate.getYear() >= 1000);
    }
}
