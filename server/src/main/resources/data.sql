INSERT INTO users (email, nickname, password, provider, created_at)
VALUES ('test@example.com', '테스트유저1', 'password123', 'LOCAL', NOW())
ON CONFLICT (email) DO NOTHING;

INSERT INTO users (email, nickname, password, provider, created_at)
VALUES ('test2@example.com', '테스트유저2', 'password123', 'LOCAL', NOW())
ON CONFLICT (email) DO NOTHING;

CREATE TABLE IF NOT EXISTS chat_logs (
    log_id SERIAL PRIMARY KEY,
    room_id INT NOT NULL,
    sender_id INT NOT NULL,
    message TEXT,
    type VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);