package com.fittrack.service.profile;

import java.time.LocalDate;
import java.time.Period;

final class Energy {
    private static final double[] FACTORS = {1.2, 1.375, 1.55, 1.725, 1.9};
    static int age(LocalDate birth, LocalDate today) {
        return Period.between(birth, today).getYears();
    }
    static double bmr(double kg, double cm, int age, String sex) {
        return 10 * kg + 6.25 * cm - 5 * age + ("MALE".equals(sex) ? 5 : -161);
    }
    static long tdee(double bmr, int activity) {
        return Math.round(bmr * FACTORS[activity - 1]);
    }
}
