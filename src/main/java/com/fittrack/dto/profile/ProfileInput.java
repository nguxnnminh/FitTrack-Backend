package com.fittrack.dto.profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

public record ProfileInput(
    @NotNull @Past LocalDate birthDate,
    @NotNull @Pattern(regexp="MALE|FEMALE") String formulaSex,
    @NotNull @Pattern(regexp="LOSE_WEIGHT|FAT_LOSS|GAIN_WEIGHT|MUSCLE|RECOMPOSITION|STRENGTH|MAINTAIN|HEALTH|WEIGHT") String goal,
    @NotNull @Pattern(regexp="BEGINNER|REGULAR|ADVANCED") String experience,
    @NotNull @Min(1) @Max(5) Integer activityLevel,
    @NotNull @DecimalMin("100") @DecimalMax("250") @Digits(integer=3,fraction=2) BigDecimal heightCm,
    @NotNull @DecimalMin("25") @DecimalMax("350") @Digits(integer=3,fraction=2) BigDecimal weightKg,
    @DecimalMin(value="0",inclusive=false) @DecimalMax(value="100",inclusive=false) @Digits(integer=2,fraction=2) BigDecimal bodyFatPct,
    @DecimalMin("25") @DecimalMax("350") @Digits(integer=3,fraction=2) BigDecimal targetWeightKg,
    @DecimalMin(value="0",inclusive=false) @DecimalMax(value="100",inclusive=false) @Digits(integer=2,fraction=2) BigDecimal targetBodyFatPct
) {}
