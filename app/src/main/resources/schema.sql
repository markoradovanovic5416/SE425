CREATE TABLE IF NOT EXISTS users (
    email VARCHAR(128) NOT NULL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
) CHARACTER SET utf8mb4;

CREATE TABLE IF NOT EXISTS reports (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(150) NOT NULL,
    status VARCHAR(20) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    author_email VARCHAR(128),
    CONSTRAINT fk_reports_author FOREIGN KEY (author_email) REFERENCES users(email)
) CHARACTER SET utf8mb4;
