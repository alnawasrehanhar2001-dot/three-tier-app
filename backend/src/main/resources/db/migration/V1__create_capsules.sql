CREATE TABLE capsules (
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(200) NOT NULL, -- visible while sealed
    message    TEXT         NOT NULL, -- hidden until opens_at
    opens_at   DATETIME(6)  NOT NULL, -- UTC
    created_at DATETIME(6)  NOT NULL, -- UTC
    hearts     BIGINT       NOT NULL DEFAULT 0
);
