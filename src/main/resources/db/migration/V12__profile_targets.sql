ALTER TABLE profiles
    ADD COLUMN target_weight_kg DECIMAL(5,2) NULL CHECK (target_weight_kg BETWEEN 25 AND 350),
    ADD COLUMN target_body_fat_pct DECIMAL(4,2) NULL CHECK (target_body_fat_pct > 0 AND target_body_fat_pct < 100);
