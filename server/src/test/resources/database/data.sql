-- 테스트용 기본 사용자 데이터 (Alice, Bob, Charlie)
INSERT INTO users (user_id, email, nickname, password)
VALUES (1, 'alice@ssafy.com', 'Alice', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

INSERT INTO users (user_id, email, nickname, password)
VALUES (2, 'bob@ssafy.com', 'Bob', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

INSERT INTO users (user_id, email, nickname, password)
VALUES (3, 'charlie@ssafy.com', 'Charlie', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- 빌런 사용자 데이터 (Mallory - Malicious)
INSERT INTO users (user_id, email, nickname, password)
VALUES (999, 'mallory@ssafy.com', 'Mallory', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;