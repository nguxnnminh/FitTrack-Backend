CREATE TABLE exercises (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    alias VARCHAR(150) NOT NULL,
    muscle VARCHAR(50) NOT NULL,
    secondary_muscles VARCHAR(200) NOT NULL,
    equipment VARCHAR(50) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    tracking VARCHAR(20) NOT NULL,
    bodyweight BOOLEAN NOT NULL,
    instructions VARCHAR(2000) NOT NULL,
    safety VARCHAR(500) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    source_id VARCHAR(30) UNIQUE,
    animation_slug VARCHAR(100)
);
