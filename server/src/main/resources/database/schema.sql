-- --------------------------------------------------------
-- PostgreSQL Database Schema - Hard Reset & Initialization Script
-- Generated: January 30, 2026
-- WARNING: This script DROPS all existing tables and types.
-- --------------------------------------------------------

-- ========================================================
-- SECTION 0: Cleanup (Drop existing objects)
-- ========================================================

-- Drop Tables (참조 무결성 때문에 하단부터 역순 혹은 CASCADE 사용)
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

-- Drop Types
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
-- SECTION 1: Type Definitions
-- ========================================================

CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');
CREATE TYPE provider_type AS ENUM ('LOCAL', 'KAKAO', 'NAVER', 'GOOGLE');
CREATE TYPE friendship_status AS ENUM ('PENDING', 'ACCEPTED', 'REJECTED');
CREATE TYPE room_type AS ENUM ('APPOINTMENT', 'KYUNGDO', 'FOCUS');
CREATE TYPE room_status AS ENUM ('WAITING', 'PLAYING', 'SCHEDULED', 'FINISHED');
CREATE TYPE participant_status AS ENUM ('READY', 'MOVING', 'ARRIVED', 'IN_GAME', 'ARRESTED');
CREATE TYPE player_role AS ENUM ('POLICE', 'THIEF');
CREATE TYPE action_type AS ENUM ('ARREST', 'ESCAPE');
CREATE TYPE item_type_enum AS ENUM ('CHARACTER', 'BADGE');

-- PostGIS Extension
CREATE EXTENSION IF NOT EXISTS postgis;

-- ========================================================
-- SECTION 2: Table Definitions
-- ========================================================

CREATE TABLE IF NOT EXISTS regions (
                                       region_id SERIAL PRIMARY KEY,
                                       city VARCHAR(50) NOT NULL,
    district VARCHAR(50) NOT NULL,
    neighborhood VARCHAR(50) NOT NULL,
    adm_code VARCHAR(20) UNIQUE,
    center_lat NUMERIC(10,8),
    center_lng NUMERIC(11,8)
    );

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

CREATE TABLE room_participants (
                                   room_id INT NOT NULL,
                                   user_id INT NOT NULL,
                                   status participant_status DEFAULT 'READY',
                                   rank_pos INT,
                                   role player_role,
                                   is_escaped BOOLEAN DEFAULT FALSE,
                                   PRIMARY KEY (room_id, user_id),
                                   FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
                                   FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE game_sessions (
                               session_id SERIAL PRIMARY KEY,
                               room_id INT NOT NULL,
                               voice_channel_id VARCHAR(100),
                               winner_team VARCHAR(50),
                               start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               avg_mmr INT,
                               FOREIGN KEY (room_id) REFERENCES rooms(room_id)
);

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

CREATE TABLE focus_records (
                               record_id SERIAL PRIMARY KEY,
                               user_id INT NOT NULL,
                               focus_scores JSONB NOT NULL,
                               avg_score NUMERIC(5,2),
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE user_inventory (
                                inventory_id SERIAL PRIMARY KEY,
                                user_id INT NOT NULL,
                                item_type item_type_enum NOT NULL,
                                item_name VARCHAR(100) NOT NULL,
                                acquired_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                FOREIGN KEY (user_id) REFERENCES users(user_id)
);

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
CREATE INDEX IF NOT EXISTS idx_regions_city_district ON regions(city, district);
-- 공간 인덱스 (GIST)
CREATE INDEX idx_rooms_boundary ON rooms USING GIST (boundary);

-- ========================================================
-- END OF SCHEMA
-- ========================================================