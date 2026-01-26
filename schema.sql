-- --------------------------------------------------------
-- 초기화: 기존 데이터 삭제 (재실행 시 오류 방지용)
-- --------------------------------------------------------
-- 테이블 삭제 (참조 무결성을 위해 순서대로 혹은 CASCADE 사용)
DROP TABLE IF EXISTS user_inventory CASCADE;
DROP TABLE IF EXISTS focus_records CASCADE;
DROP TABLE IF EXISTS action_logs CASCADE;
DROP TABLE IF EXISTS game_sessions CASCADE;
DROP TABLE IF EXISTS room_participants CASCADE;
DROP TABLE IF EXISTS rooms CASCADE;
DROP TABLE IF EXISTS friendships CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS regions CASCADE;

-- ENUM 타입 삭제
DROP TYPE IF EXISTS item_type_enum CASCADE;
DROP TYPE IF EXISTS action_type CASCADE;
DROP TYPE IF EXISTS participant_status CASCADE;
DROP TYPE IF EXISTS room_type CASCADE;
DROP TYPE IF EXISTS friendship_status CASCADE;
DROP TYPE IF EXISTS provider_type CASCADE;
DROP TYPE IF EXISTS user_role CASCADE; -- [수정] role 타입 추가됨


-- --------------------------------------------------------
-- 0. ENUM 타입 정의
-- --------------------------------------------------------

-- [추가] Users.role 전용 타입
CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');

CREATE TYPE provider_type AS ENUM ('LOCAL', 'KAKAO', 'GOOGLE');
CREATE TYPE friendship_status AS ENUM ('PENDING', 'ACCEPTED');
CREATE TYPE room_type AS ENUM ('GENERAL', 'GAME', 'FOCUS');
CREATE TYPE participant_status AS ENUM ('준비', '이동', '도착');
CREATE TYPE action_type AS ENUM ('ARREST', 'ESCAPE');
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
    role user_role DEFAULT 'USER',  -- [수정됨] VARCHAR에서 ENUM(user_role)으로 변경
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
COMMENT ON COLUMN users.role IS '사용자 권한 (USER, ADMIN)';
COMMENT ON COLUMN users.is_active IS '활성화 상태 (Soft Delete 활용)';

-- (이후 테이블 3~9번은 기존과 동일하므로 생략하거나 그대로 사용하시면 됩니다.)
-- ...