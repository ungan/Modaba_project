-- 기존 스키마 초기화 (재실행 시 오류 방지)
--DROP SCHEMA IF EXISTS public CASCADE;
--CREATE SCHEMA public;

-- --------------------------------------------------------
-- 0. ENUM 타입 정의 (PostgreSQL은 타입을 먼저 정의해야 함)
-- --------------------------------------------------------

-- Users.provider
CREATE TYPE provider_type AS ENUM ('LOCAL', 'KAKAO', 'GOOGLE');

-- Friendships.status
CREATE TYPE friendship_status AS ENUM ('PENDING', 'ACCEPTED');

-- Rooms.type
CREATE TYPE room_type AS ENUM ('GENERAL', 'GAME', 'FOCUS');

-- Room_Participants.status
CREATE TYPE participant_status AS ENUM ('준비', '이동', '도착');

-- Action_Logs.type
CREATE TYPE action_type AS ENUM ('ARREST', 'ESCAPE');

-- User_Inventory.item_type
CREATE TYPE item_type_enum AS ENUM ('CHARACTER', 'BADGE');


-- --------------------------------------------------------
-- 1. 지역 마스터 테이블 (regions)
-- --------------------------------------------------------
CREATE TABLE regions (
    region_id SERIAL PRIMARY KEY,
    city VARCHAR(50) NOT NULL,
    district VARCHAR(50) NOT NULL,
    neighborhood VARCHAR(50) NOT NULL
);

COMMENT ON COLUMN regions.city IS '시/도';
COMMENT ON COLUMN regions.district IS '구/군';
COMMENT ON COLUMN regions.neighborhood IS '동/면/리';


-- --------------------------------------------------------
-- 2. 사용자 마스터 (users)
-- --------------------------------------------------------
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    nickname VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    profile_image_url VARCHAR(255) DEFAULT NULL,
    provider provider_type DEFAULT 'LOCAL',
    mmr INT DEFAULT 1000,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON COLUMN users.user_id IS '고유 식별자';
COMMENT ON COLUMN users.nickname IS '사용자 닉네임';
COMMENT ON COLUMN users.email IS '계정 정보';
COMMENT ON COLUMN users.password IS '암호화된 비밀번호';
COMMENT ON COLUMN users.profile_image_url IS '프로필 이미지 경로';
COMMENT ON COLUMN users.provider IS '로그인 제공자';
COMMENT ON COLUMN users.mmr IS '게임 레이팅 점수';
COMMENT ON COLUMN users.is_active IS '활성화 상태 (Soft Delete 활용)';


-- --------------------------------------------------------
-- 3. 친구 관계 (friendships)
-- --------------------------------------------------------
CREATE TABLE friendships (
    requester_id INT NOT NULL,
    receiver_id INT NOT NULL,
    status friendship_status DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (requester_id, receiver_id),
    FOREIGN KEY (requester_id) REFERENCES users(user_id),
    FOREIGN KEY (receiver_id) REFERENCES users(user_id)
);

COMMENT ON COLUMN friendships.status IS '상태';


-- --------------------------------------------------------
-- 4. 약속/게임 방 (rooms)
-- --------------------------------------------------------
CREATE TABLE rooms (
    room_id SERIAL PRIMARY KEY,
    host_id INT NOT NULL,
    type room_type NOT NULL,
    target_lat DECIMAL(10, 8),
    target_lng DECIMAL(11, 8),
    region_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (host_id) REFERENCES users(user_id),
    FOREIGN KEY (region_id) REFERENCES regions(region_id)
);

COMMENT ON COLUMN rooms.room_id IS '방 고유 식별자';
COMMENT ON COLUMN rooms.host_id IS '방장';
COMMENT ON COLUMN rooms.type IS '방 성격';
COMMENT ON COLUMN rooms.target_lat IS '목적지 위도 (GPS L5)';
COMMENT ON COLUMN rooms.target_lng IS '목적지 경도 (GPS L5)';


-- --------------------------------------------------------
-- 5. 참가자 상태 (room_participants)
-- --------------------------------------------------------
CREATE TABLE room_participants (
    room_id INT NOT NULL,
    user_id INT NOT NULL,
    status participant_status DEFAULT '준비',
    rank_pos INT DEFAULT NULL,
    PRIMARY KEY (room_id, user_id),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

COMMENT ON COLUMN room_participants.status IS '실시간 상태';
COMMENT ON COLUMN room_participants.rank_pos IS '도착 순위';


-- --------------------------------------------------------
-- 6. 경도 게임 인스턴스 (game_sessions)
-- --------------------------------------------------------
CREATE TABLE game_sessions (
    session_id SERIAL PRIMARY KEY,
    room_id INT NOT NULL,
    voice_channel_id VARCHAR(100),
    winner_team VARCHAR(50),
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id)
);

COMMENT ON COLUMN game_sessions.session_id IS '세션 고유 식별자';
COMMENT ON COLUMN game_sessions.voice_channel_id IS '무전기 채널 ID';
COMMENT ON COLUMN game_sessions.winner_team IS '승리 팀 정보';


-- --------------------------------------------------------
-- 7. 검거/탈옥 로그 (action_logs)
-- --------------------------------------------------------
CREATE TABLE action_logs (
    log_id SERIAL PRIMARY KEY,
    session_id INT NOT NULL,
    actor_id INT NOT NULL,
    target_id INT NOT NULL,
    type action_type NOT NULL,
    lat DECIMAL(10, 8),
    lng DECIMAL(11, 8),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES game_sessions(session_id),
    FOREIGN KEY (actor_id) REFERENCES users(user_id),
    FOREIGN KEY (target_id) REFERENCES users(user_id)
);

COMMENT ON COLUMN action_logs.actor_id IS '주체';
COMMENT ON COLUMN action_logs.target_id IS '대상';
COMMENT ON COLUMN action_logs.type IS '행동 종류';
COMMENT ON COLUMN action_logs.lat IS '발생 지점 위도';
COMMENT ON COLUMN action_logs.lng IS '발생 지점 경도';


-- --------------------------------------------------------
-- 8. 집중도 로그 (focus_records)
-- --------------------------------------------------------
CREATE TABLE focus_records (
    record_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    focus_scores JSONB NOT NULL, -- Postgres는 JSONB가 훨씬 빠릅니다
    avg_score DECIMAL(5, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

COMMENT ON COLUMN focus_records.focus_scores IS '10초 단위 점수 배열 (JSONB)';
COMMENT ON COLUMN focus_records.avg_score IS '세션 최종 평균 점수';


-- --------------------------------------------------------
-- 9. 수집형 자산 (user_inventory)
-- --------------------------------------------------------
CREATE TABLE user_inventory (
    inventory_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    item_type item_type_enum NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    acquired_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

COMMENT ON COLUMN user_inventory.item_type IS '아이템 종류';
COMMENT ON COLUMN user_inventory.acquired_at IS '획득 일시';
