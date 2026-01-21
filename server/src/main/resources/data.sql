INSERT INTO users (email, nickname, password, provider, created_at)
VALUES ('test@example.com', '테스트유저1', 'password123', 'LOCAL', NOW())
ON CONFLICT (email) DO NOTHING;

INSERT INTO users (email, nickname, password, provider, created_at)
VALUES ('test2@example.com', '테스트유저2', 'password123', 'LOCAL', NOW())
ON CONFLICT (email) DO NOTHING;