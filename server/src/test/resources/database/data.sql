-- ==========================================
-- A-Z 사용자 데이터 (보안/암호학 표준 이름)
-- ==========================================

-- A: Alice (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (1, 'alice@ssafy.com', 'Alice', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- B: Bob (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (2, 'bob@ssafy.com', 'Bob', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- C: Charlie (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (3, 'charlie@ssafy.com', 'Charlie', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- D: Dave (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (4, 'dave@ssafy.com', 'Dave', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- E: Eve (Eavesdropper - 도청자/빌런)
INSERT INTO users (user_id, email, nickname, password)
VALUES (5, 'eve@ssafy.com', 'Eve', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- F: Frank (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (6, 'frank@ssafy.com', 'Frank', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- G: Grace (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (7, 'grace@ssafy.com', 'Grace', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- H: Heidi (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (8, 'heidi@ssafy.com', 'Heidi', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- I: Ivan (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (9, 'ivan@ssafy.com', 'Ivan', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- J: Judy (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (10, 'judy@ssafy.com', 'Judy', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- K: Kevin (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (11, 'kevin@ssafy.com', 'Kevin', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- L: Larry (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (12, 'larry@ssafy.com', 'Larry', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- M: Mallory (Malicious - 악의적 공격자/빌런)
INSERT INTO users (user_id, email, nickname, password)
VALUES (13, 'mallory@ssafy.com', 'Mallory', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- N: Nancy (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (14, 'nancy@ssafy.com', 'Nancy', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- O: Oscar (Opponent - 적대자/빌런)
INSERT INTO users (user_id, email, nickname, password)
VALUES (15, 'oscar@ssafy.com', 'Oscar', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- P: Peggy (Prover - 증명자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (16, 'peggy@ssafy.com', 'Peggy', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- Q: Quentin (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (17, 'quentin@ssafy.com', 'Quentin', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- R: Rupert (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (18, 'rupert@ssafy.com', 'Rupert', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- S: Sybil (Sybil Attack - 다중 계정 공격자/빌런)
INSERT INTO users (user_id, email, nickname, password)
VALUES (19, 'sybil@ssafy.com', 'Sybil', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- T: Trudy (Intruder - 침입자/빌런)
INSERT INTO users (user_id, email, nickname, password)
VALUES (20, 'trudy@ssafy.com', 'Trudy', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- U: Ursula (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (21, 'ursula@ssafy.com', 'Ursula', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- V: Victor (Verifier - 검증자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (22, 'victor@ssafy.com', 'Victor', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- W: Walter (Warden - 감시자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (23, 'walter@ssafy.com', 'Walter', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- X: Xavier (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (24, 'xavier@ssafy.com', 'Xavier', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- Y: Yves (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (25, 'yves@ssafy.com', 'Yves', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

-- Z: Zelda (일반 사용자)
INSERT INTO users (user_id, email, nickname, password)
VALUES (26, 'zelda@ssafy.com', 'Zelda', 'pass1234')
    ON CONFLICT (user_id) DO NOTHING;

SELECT setval('users_user_id_seq', 27, false);