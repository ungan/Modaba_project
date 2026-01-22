-- 테스트 유저 1
INSERT INTO users (email, nickname, password, role, created_at)
VALUES ('test@example.com', '테스트유저1', 'password123', 'USER', NOW())
    ON CONFLICT (email) DO NOTHING;

-- 테스트 유저 2
INSERT INTO users (email, nickname, password, role, created_at)
VALUES ('test2@example.com', '테스트유저2', 'password123', 'USER', NOW())
    ON CONFLICT (email) DO NOTHING;