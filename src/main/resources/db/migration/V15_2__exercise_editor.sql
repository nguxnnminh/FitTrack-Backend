ALTER TABLE exercises
    ADD COLUMN media_source VARCHAR(8),
    ADD COLUMN guide_custom BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN preparation VARCHAR(1000),
    ADD COLUMN tips VARCHAR(2000),
    ADD COLUMN description VARCHAR(2000);

CREATE UNIQUE INDEX uq_exercise_editor_active ON exercises
    ((IF(active, LOWER(TRIM(name)) COLLATE utf8mb4_bin, NULL)), (LOWER(equipment) COLLATE utf8mb4_bin));
