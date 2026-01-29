-- ========================================================
-- SECTION 0: Clean Up
-- ========================================================
CREATE EXTENSION IF NOT EXISTS postgis;

-- 1. Drop Tables (외래 키 제약 조건 때문에 순서가 중요합니다)
DROP TABLE IF EXISTS mmr_history CASCADE;
DROP TABLE IF EXISTS chat_logs CASCADE;
DROP TABLE IF EXISTS user_inventory CASCADE;
DROP TABLE IF EXISTS focus_records CASCADE;
DROP TABLE IF EXISTS action_logs CASCADE;
DROP TABLE IF EXISTS game_sessions CASCADE;
DROP TABLE IF EXISTS room_participants CASCADE;
DROP TABLE IF EXISTS rooms CASCADE;
DROP TABLE IF EXISTS friendships CASCADE;
DROP TABLE IF EXISTS gyeongdo_records CASCADE;
DROP TABLE IF EXISTS users CASCADE;
-- Regions 테이블은 보존 (데이터가 크므로)

-- 2. Drop Types
DROP TYPE IF EXISTS item_type_enum CASCADE;
DROP TYPE IF EXISTS action_type CASCADE;
DROP TYPE IF EXISTS player_role CASCADE;
DROP TYPE IF EXISTS participant_status CASCADE;
DROP TYPE IF EXISTS room_status CASCADE;
DROP TYPE IF EXISTS room_type CASCADE;
DROP TYPE IF EXISTS friendship_status CASCADE;
DROP TYPE IF EXISTS provider_type CASCADE;
DROP TYPE IF EXISTS user_role CASCADE;


-- ========================================================
-- SECTION 1: ENUM Type Definitions
-- ========================================================

CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');
CREATE TYPE provider_type AS ENUM ('LOCAL', 'KAKAO', 'GOOGLE');
CREATE TYPE friendship_status AS ENUM ('PENDING', 'ACCEPTED', 'REJECTED');
CREATE TYPE room_type AS ENUM ('APPOINTMENT', 'KYUNGDO', 'FOCUS');
CREATE TYPE room_status AS ENUM ('WAITING', 'PLAYING', 'SCHEDULED', 'FINISHED');
-- '준비'와 같은 한글 대신 영문 대문자로 통일 (Spring Enum 매핑 안정성)
CREATE TYPE participant_status AS ENUM ('READY', 'MOVING', 'ARRIVED');
CREATE TYPE player_role AS ENUM ('POLICE', 'THIEF');
CREATE TYPE action_type AS ENUM ('ARREST', 'ESCAPE');
CREATE TYPE item_type_enum AS ENUM ('CHARACTER', 'BADGE');


-- ========================================================
-- SECTION 2: Table Definitions
-- ========================================================

-- 1. Regions (없을 때만 생성)
CREATE TABLE IF NOT EXISTS regions (
                                       region_id SERIAL PRIMARY KEY,
                                       adm_code VARCHAR(20) UNIQUE,
    city VARCHAR(50) NOT NULL,
    district VARCHAR(50) NOT NULL,
    neighborhood VARCHAR(50) NOT NULL,
    center_lat DECIMAL(10, 8),
    center_lng DECIMAL(11, 8)
    );

-- 2. Users
CREATE TABLE users (
                       user_id SERIAL PRIMARY KEY,
                       nickname VARCHAR(50) NOT NULL UNIQUE,
                       email VARCHAR(100) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       profile_image_url VARCHAR(255) DEFAULT NULL,
                       provider provider_type DEFAULT 'LOCAL',
                       mmr INT DEFAULT 1000,
                       role user_role DEFAULT 'USER',
                       is_active BOOLEAN DEFAULT TRUE,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       device_token VARCHAR(255)
);

-- 3. Gyeongdo Records (승률 및 통계)
CREATE TABLE gyeongdo_records (
                                  user_id INT NOT NULL PRIMARY KEY,
                                  police_win INT NOT NULL DEFAULT 0,
                                  police_lose INT NOT NULL DEFAULT 0,
                                  imprisoning_cnt INT NOT NULL DEFAULT 0,
                                  thief_win INT NOT NULL DEFAULT 0,
                                  thief_lose INT NOT NULL DEFAULT 0,
                                  rescuing_cnt INT NOT NULL DEFAULT 0,
                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 4. Friendships
CREATE TABLE friendships (
                             requester_id INT NOT NULL,
                             receiver_id INT NOT NULL,
                             status friendship_status DEFAULT 'PENDING',
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             PRIMARY KEY (requester_id, receiver_id),
                             FOREIGN KEY (requester_id) REFERENCES users(user_id) ON DELETE CASCADE,
                             FOREIGN KEY (receiver_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 5. Rooms
CREATE TABLE rooms (
                       room_id SERIAL PRIMARY KEY,
                       host_id INT NOT NULL,
                       type room_type NOT NULL,
                       status room_status DEFAULT 'WAITING',
                       title VARCHAR(100) NOT NULL,
                       max_user INT DEFAULT 8,
                       appointment_time TIMESTAMP,
                       place_name VARCHAR(255),
                       target_lat NUMERIC(10,8),
                       target_lng NUMERIC(11,8),
                       region_id INT,
                       boundary GEOMETRY(Polygon, 4326),
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       FOREIGN KEY (host_id) REFERENCES users(user_id),
                       FOREIGN KEY (region_id) REFERENCES regions(region_id)
);

-- 6. Room Participants
CREATE TABLE room_participants (
                                   room_id INT NOT NULL,
                                   user_id INT NOT NULL,
                                   status participant_status DEFAULT 'READY', -- '준비'에서 'READY'로 변경
                                   rank_pos INT,
                                   role player_role,
                                   is_escaped BOOLEAN DEFAULT FALSE,
                                   PRIMARY KEY (room_id, user_id),
                                   FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
                                   FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 7. Game Sessions
CREATE TABLE game_sessions (
                               session_id SERIAL PRIMARY KEY,
                               room_id INT NOT NULL,
                               voice_channel_id VARCHAR(100),
                               winner_team VARCHAR(50),
                               start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               avg_mmr INT,
                               FOREIGN KEY (room_id) REFERENCES rooms(room_id)
);

-- 8. Action Logs
CREATE TABLE action_logs (
                             log_id SERIAL PRIMARY KEY,
                             session_id INT NOT NULL,
                             actor_id INT NOT NULL,
                             target_id INT NOT NULL,
                             type action_type NOT NULL,
                             lat NUMERIC(10,8),
                             lng NUMERIC(11,8),
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             FOREIGN KEY (session_id) REFERENCES game_sessions(session_id),
                             FOREIGN KEY (actor_id) REFERENCES users(user_id),
                             FOREIGN KEY (target_id) REFERENCES users(user_id)
);

-- 9. Focus Records
CREATE TABLE focus_records (
                               record_id SERIAL PRIMARY KEY,
                               user_id INT NOT NULL,
                               focus_scores JSONB NOT NULL,
                               avg_score NUMERIC(5,2),
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 10. User Inventory
CREATE TABLE user_inventory (
                                inventory_id SERIAL PRIMARY KEY,
                                user_id INT NOT NULL,
                                item_type item_type_enum NOT NULL,
                                item_name VARCHAR(100) NOT NULL,
                                acquired_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 11. Chat Logs
CREATE TABLE chat_logs (
                           log_id SERIAL PRIMARY KEY,
                           room_id INT NOT NULL,
                           sender_id INT NOT NULL,
                           message TEXT,
                           type VARCHAR(20),
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
                           FOREIGN KEY (sender_id) REFERENCES users(user_id)
);

-- 12. MMR History
CREATE TABLE mmr_history (
                             history_id SERIAL PRIMARY KEY,
                             user_id INT NOT NULL,
                             change_value INT NOT NULL,
                             final_mmr INT NOT NULL,
                             reason VARCHAR(100),
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ========================================================
-- SECTION 3: Indexes
-- ========================================================
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_nickname ON users(nickname);
CREATE INDEX idx_friendships_receiver ON friendships(receiver_id);
CREATE INDEX idx_rooms_status ON rooms(status);
CREATE INDEX idx_rooms_type ON rooms(type);
CREATE INDEX idx_room_participants_user ON room_participants(user_id);
CREATE INDEX idx_rooms_boundary ON rooms USING GIST (boundary);