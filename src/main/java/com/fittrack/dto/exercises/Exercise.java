package com.fittrack.dto.exercises;

public record Exercise(long id, String name, String alias, String muscle, String secondaryMuscles,
                String equipment, String difficulty, String tracking, boolean bodyweight,
                String instructions, String safety, boolean active, String sourceId, String animationSlug,
                String mediaSource, boolean guideCustom, String preparation, String tips, String description) {}
