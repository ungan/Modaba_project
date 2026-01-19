# Modaba Mock Server

경도(Modaba) 프로젝트의 목업 API 서버입니다.

## 실행 방법

```bash
cd mock-server
npm install
npm start
```

서버가 `http://localhost:8080` 에서 실행됩니다.

## API 엔드포인트

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v0/auth | 회원가입 |
| POST | /api/v0/auth/log-in | 로그인 |
| POST | /api/v0/auth/reissue | Access Token 재발급 |
| POST | /api/v0/auth/forgot-pw | 비밀번호 찾기 메일 요청 |
| PATCH | /api/v0/auth/reset-pw | 비밀번호 초기화 |
| DELETE | /api/v0/auth/log-out | 로그아웃 |

## 테스트 계정

- **이메일**: test@test.com
- **비밀번호**: test1234

## 요청 예시

### 회원가입
```json
POST /api/v0/auth
{
  "email": "user@example.com",
  "nickname": "포돌이123",
  "password": "password123"
}
```

### 로그인
```json
POST /api/v0/auth/log-in
{
  "email": "test@test.com",
  "password": "test1234"
}
```

### 응답 예시
```json
{
  "accessToken": "mock_access_xxxxx",
  "refreshToken": "mock_refresh_xxxxx",
  "nickname": "테스트유저"
}
```
