CREATE TABLE profiles (
    account_id BIGINT PRIMARY KEY,
    birth_date DATE NOT NULL,
    formula_sex VARCHAR(6) NOT NULL,
    goal VARCHAR(20) NOT NULL,
    experience VARCHAR(20) NOT NULL,
    activity_level INT NOT NULL CHECK (activity_level BETWEEN 1 AND 5),
    FOREIGN KEY (account_id) REFERENCES accounts(id)
);

CREATE TABLE measurements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id BIGINT NOT NULL,
    measured_at DATETIME(6) NOT NULL,
    height_cm DECIMAL(5,2) CHECK (height_cm BETWEEN 100 AND 250),
    weight_kg DECIMAL(5,2) CHECK (weight_kg BETWEEN 25 AND 350),
    body_fat_pct DECIMAL(4,2) CHECK (body_fat_pct > 0 AND body_fat_pct < 100),
    CHECK (height_cm IS NOT NULL OR weight_kg IS NOT NULL OR body_fat_pct IS NOT NULL),
    INDEX ix_measurements_latest (account_id, measured_at, id),
    FOREIGN KEY (account_id) REFERENCES accounts(id)
);
