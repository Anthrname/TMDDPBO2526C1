-- Database schema for Eco Warrior (TMD DPBO)
CREATE DATABASE IF NOT EXISTS eco_warrior_db;
USE eco_warrior_db;

CREATE TABLE IF NOT EXISTS tachievement (
    username VARCHAR(50) PRIMARY KEY,
    destroyer INT NOT NULL DEFAULT 0,
    fire INT NOT NULL DEFAULT 0,
    achievement INT NOT NULL DEFAULT 0
);

-- 3 initial dummy records
INSERT INTO tachievement (username, destroyer, fire, achievement) VALUES
    ('SaveTheTree', 3000, 100, 1000),
    ('SaveTheCountry', 1000, 80, 800),
    ('SaveTheEcosystem', 7000, 40, 700)
ON DUPLICATE KEY UPDATE
    destroyer = VALUES(destroyer),
    fire = VALUES(fire),
    achievement = VALUES(achievement);
