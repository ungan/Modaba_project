-- 1. provider_type
DROP TYPE IF EXISTS provider_type CASCADE;
CREATE TYPE provider_type AS ENUM ('LOCAL', 'KAKAO', 'GOOGLE');

-- 기존 타입 삭제
DROP TYPE IF EXISTS friendship_status CASCADE;
CREATE TYPE friendship_status AS ENUM ('PENDING', 'ACCEPTED', 'REJECTED');

-- 3. room_type
DROP TYPE IF EXISTS room_type CASCADE;
CREATE TYPE room_type AS ENUM ('APPOINTMENT', 'KYUNGDO', 'FOCUS');

-- 4. room_status
DROP TYPE IF EXISTS room_status CASCADE;
CREATE TYPE room_status AS ENUM ('WAITING', 'PLAYING', 'SCHEDULED', 'FINISHED');

-- 5. participant_status
DROP TYPE IF EXISTS participant_status CASCADE;
CREATE TYPE participant_status AS ENUM ('준비', '이동', '도착');

-- 6. action_type
DROP TYPE IF EXISTS action_type CASCADE;
CREATE TYPE action_type AS ENUM ('ARREST', 'ESCAPE');

-- 7. item_type_enum
DROP TYPE IF EXISTS item_type_enum CASCADE;
CREATE TYPE item_type_enum AS ENUM ('CHARACTER', 'BADGE');

-- 8. user_role
DROP TYPE IF EXISTS user_role CASCADE;
CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');

-- ==========================================
-- 2. 테이블 생성 (IF NOT EXISTS 활용)
-- ==========================================

-- 1. Regions
CREATE TABLE IF NOT EXISTS Regions (
                                       region_id SERIAL PRIMARY KEY,
                                       adm_code VARCHAR(20) UNIQUE,
    city VARCHAR(50) NOT NULL,
    district VARCHAR(50) NOT NULL,
    neighborhood VARCHAR(50) NOT NULL,
    center_lat DECIMAL(10, 8),
    center_lng DECIMAL(11, 8)
    );

-- 2. Users
CREATE TABLE IF NOT EXISTS Users (
                                     user_id SERIAL PRIMARY KEY,
                                     nickname VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    profile_image_url VARCHAR(255) DEFAULT NULL,
    role user_role DEFAULT 'USER' NOT NULL,
    provider provider_type DEFAULT 'LOCAL',
    mmr INT DEFAULT 1000,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- 3. Friendships
CREATE TABLE IF NOT EXISTS friendships (
                                           requester_id INT NOT NULL,
                                           receiver_id INT NOT NULL,
                                           status friendship_status DEFAULT 'PENDING',
                                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                           updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                           PRIMARY KEY (requester_id, receiver_id),
    FOREIGN KEY (requester_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES Users(user_id) ON DELETE CASCADE
    );

-- 4. Rooms
CREATE TABLE IF NOT EXISTS Rooms (
                                     room_id SERIAL PRIMARY KEY,
                                     host_id INT NOT NULL,
                                     type room_type NOT NULL,
                                     status room_status DEFAULT 'WAITING',
                                     title VARCHAR(100) NOT NULL,
    max_user INT DEFAULT 8,
    appointment_time TIMESTAMP,
    place_name VARCHAR(255),
    target_lat DECIMAL(10, 8),
    target_lng DECIMAL(11, 8),
    region_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (host_id) REFERENCES Users(user_id),
    FOREIGN KEY (region_id) REFERENCES Regions(region_id)
    );

-- 5. Room_Participants
CREATE TABLE IF NOT EXISTS Room_Participants (
                                                 room_id INT NOT NULL,
                                                 user_id INT NOT NULL,
                                                 status participant_status DEFAULT '준비',
                                                 rank_pos INT DEFAULT NULL,
                                                 PRIMARY KEY (room_id, user_id),
    FOREIGN KEY (room_id) REFERENCES Rooms(room_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
    );

-- 6. Game_Sessions
CREATE TABLE IF NOT EXISTS Game_Sessions (
                                             session_id SERIAL PRIMARY KEY,
                                             room_id INT NOT NULL,
                                             voice_channel_id VARCHAR(100),
    winner_team VARCHAR(50),
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES Rooms(room_id)
    );

-- 7. Action_Logs
CREATE TABLE IF NOT EXISTS Action_Logs (
                                           log_id SERIAL PRIMARY KEY,
                                           session_id INT NOT NULL,
                                           actor_id INT NOT NULL,
                                           target_id INT NOT NULL,
                                           type action_type NOT NULL,
                                           lat DECIMAL(10, 8),
    lng DECIMAL(11, 8),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES Game_Sessions(session_id),
    FOREIGN KEY (actor_id) REFERENCES Users(user_id),
    FOREIGN KEY (target_id) REFERENCES Users(user_id)
    );

-- 8. Focus_Records
CREATE TABLE IF NOT EXISTS Focus_Records (
                                             record_id SERIAL PRIMARY KEY,
                                             user_id INT NOT NULL,
                                             focus_scores JSONB NOT NULL,
                                             avg_score DECIMAL(5, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id)
    );

-- 9. User_Inventory
CREATE TABLE IF NOT EXISTS User_Inventory (
                                              inventory_id SERIAL PRIMARY KEY,
                                              user_id INT NOT NULL,
                                              item_type item_type_enum NOT NULL,
                                              item_name VARCHAR(100) NOT NULL,
    acquired_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id)
    );

-- 10. Chat_Logs
CREATE TABLE IF NOT EXISTS Chat_Logs (
                                         log_id SERIAL PRIMARY KEY,
                                         room_id INT NOT NULL,
                                         sender_id INT NOT NULL,
                                         message TEXT,
                                         type VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES Rooms(room_id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES Users(user_id)
    );