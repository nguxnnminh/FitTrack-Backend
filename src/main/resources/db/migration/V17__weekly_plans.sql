CREATE TABLE workout_plans (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 account_id BIGINT NOT NULL,
 name VARCHAR(100) NOT NULL,
 goal_snapshot VARCHAR(20) NOT NULL,
 experience_snapshot VARCHAR(20) NOT NULL,
 previous_version_id BIGINT UNIQUE,
 version_number INT NOT NULL,
 FOREIGN KEY(account_id) REFERENCES accounts(id),
 FOREIGN KEY(previous_version_id) REFERENCES workout_plans(id)
);
CREATE TABLE plan_days (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 plan_id BIGINT NOT NULL,
 day_number INT NOT NULL CHECK(day_number BETWEEN 1 AND 7),
 name VARCHAR(100) NOT NULL,
 UNIQUE(plan_id,day_number),
 FOREIGN KEY(plan_id) REFERENCES workout_plans(id)
);
CREATE TABLE plan_exercises (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 plan_day_id BIGINT NOT NULL,
 exercise_id BIGINT NOT NULL,
 position INT NOT NULL CHECK(position BETWEEN 1 AND 30),
 phase VARCHAR(10) NOT NULL,
 target_sets INT NOT NULL CHECK(target_sets BETWEEN 1 AND 20),
 target_reps INT,
 max_reps INT,
 target_seconds INT,
 rest_seconds INT NOT NULL CHECK(rest_seconds BETWEEN 0 AND 3600),
 UNIQUE(plan_day_id,position),
 FOREIGN KEY(plan_day_id) REFERENCES plan_days(id),
 FOREIGN KEY(exercise_id) REFERENCES exercises(id),
 CHECK ((target_reps IS NOT NULL AND target_reps BETWEEN 1 AND 999 AND target_seconds IS NULL AND (max_reps IS NULL OR max_reps BETWEEN target_reps AND 999))
 OR (target_reps IS NULL AND max_reps IS NULL AND target_seconds IS NOT NULL AND target_seconds BETWEEN 1 AND 3600))
);
