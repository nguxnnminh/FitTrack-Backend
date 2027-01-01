package com.fittrack.dto.exercises;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ExerciseInput(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 150) String alias,
        @NotNull @Pattern(regexp = "Ngực|Lưng/xô|Vai|Tay trước|Tay sau|Bụng|Đùi trước|Mông|Đùi sau|Bắp chân|Tim mạch|Cẳng tay|Hông|Đùi trong|Đùi ngoài|Cẳng chân|Cổ|Bàn tay|Bàn chân|Abductors \\(hông ngoài\\)|Adductors \\(đùi trong\\)|Cơ thang|Cột sống ngực|Full body & cardio|Hip flexors|IT band|Lưng dưới|Lưng giữa|Lưng trên|Obliques|Rotator cuff|Tibialis|Vai sau|Xô") String muscle,
        @NotNull @Size(max = 200) String secondaryMuscles,
        @NotNull @Pattern(regexp = "Ab wheel|BOSU ball|Barbell & rack|Barbell & rack, Bench|Bench|Bodyweight|Cable|Cable, Bench|Chest press machine|Decline bench|Dip bars|Dumbbell|Dumbbell, Bench|Dumbbell, Stability ball|EZ bar|EZ bar, Bench|Foam roller|Jump rope|Kettlebell|Machine|Massage ball|Plate|Plyo box|Pull-up bar|Resistance band|Rowing machine|Smith machine|Stability ball|Stationary bike|Treadmill") String equipment,
        @NotNull @Pattern(regexp = "[1-5]") String difficulty,
        @NotNull @Pattern(regexp = "REPS|TIME") String tracking,
        @NotNull Boolean bodyweight,
        @NotBlank @Size(max = 2000) String instructions,
        @NotBlank @Size(max = 500) String safety,
        @Size(max = 110) String media,
        @Size(max = 1000) String preparation,
        @Size(max = 2000) String tips,
        @Size(max = 2000) String description) {}
