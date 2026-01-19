const express = require('express');
const cors = require('cors');

const app = express();
const PORT = 8080;

// Middleware
app.use(cors());
app.use(express.json());

// Mock Data
const users = new Map();
const tokens = new Map();

// Helper: Generate random token
const generateToken = () => Math.random().toString(36).substring(2) + Date.now().toString(36);

// ================================
// Auth API Endpoints
// ================================

// POST /api/v0/auth - 회원가입
app.post('/api/v0/auth', (req, res) => {
    const { email, nickname, password } = req.body;
    
    console.log('[회원가입 요청]', { email, nickname });
    
    if (!email || !nickname || !password) {
        return res.status(400).json({ message: '잘못된 데이터가 들어왔습니다.' });
    }
    
    if (users.has(email)) {
        return res.status(409).json({ message: '이미 가입된 이메일입니다.' });
    }
    
    users.set(email, { email, nickname, password });
    console.log('[회원가입 성공]', email);
    
    res.status(201).json({ message: '가입에 성공했습니다!' });
});

// POST /api/v0/auth/log-in - 로그인
app.post('/api/v0/auth/log-in', (req, res) => {
    const { email, password } = req.body;
    
    console.log('[로그인 요청]', { email });
    
    if (!email || !password) {
        return res.status(400).json({ message: '값이 누락되어 왔습니다.' });
    }
    
    const user = users.get(email);
    
    // Mock: 테스트 계정 허용 (test@test.com / test1234)
    if (email === 'test@test.com' && password === 'test1234') {
        const accessToken = 'mock_access_' + generateToken();
        const refreshToken = 'mock_refresh_' + generateToken();
        
        tokens.set(refreshToken, { email, accessToken });
        
        console.log('[로그인 성공 - 테스트 계정]', email);
        return res.status(200).json({
            accessToken,
            refreshToken,
            nickname: '테스트유저'
        });
    }
    
    if (!user || user.password !== password) {
        return res.status(401).json({ message: '아이디가 존재하지 않거나 비밀번호가 틀렸습니다.' });
    }
    
    const accessToken = 'mock_access_' + generateToken();
    const refreshToken = 'mock_refresh_' + generateToken();
    
    tokens.set(refreshToken, { email, accessToken });
    
    console.log('[로그인 성공]', email);
    res.status(200).json({
        accessToken,
        refreshToken,
        nickname: user.nickname
    });
});

// POST /api/v0/auth/reissue - Access Token 재발급
app.post('/api/v0/auth/reissue', (req, res) => {
    const { refreshToken } = req.body;
    
    console.log('[토큰 재발급 요청]');
    
    if (!refreshToken) {
        return res.status(400).json({ message: 'Refresh Token이 필요합니다.' });
    }
    
    const tokenData = tokens.get(refreshToken);
    
    if (!tokenData) {
        return res.status(401).json({ message: '유효하지 않은 Refresh Token입니다.' });
    }
    
    // 기존 토큰 삭제
    tokens.delete(refreshToken);
    
    // 새 토큰 발급
    const newAccessToken = 'mock_access_' + generateToken();
    const newRefreshToken = 'mock_refresh_' + generateToken();
    
    tokens.set(newRefreshToken, { email: tokenData.email, accessToken: newAccessToken });
    
    console.log('[토큰 재발급 성공]');
    res.status(200).json({
        newAccessToken,
        newRefreshToken
    });
});

// POST /api/v0/auth/forgot-pw - 비밀번호 초기화 메일 요청
app.post('/api/v0/auth/forgot-pw', (req, res) => {
    const { email } = req.body;
    
    console.log('[비밀번호 찾기 요청]', { email });
    
    if (!email || !email.includes('@')) {
        return res.status(400).json({ message: '이메일 형식이 잘못됐습니다.' });
    }
    
    console.log('[비밀번호 찾기 메일 발송 (Mock)]');
    res.status(202).json({ message: '이메일을 보냈습니다.' });
});

// PATCH /api/v0/auth/reset-pw - 비밀번호 실제 초기화
app.patch('/api/v0/auth/reset-pw', (req, res) => {
    const { token, password } = req.body;
    
    console.log('[비밀번호 초기화 요청]');
    
    if (!token) {
        return res.status(400).json({ message: '토큰이 필요합니다.' });
    }
    
    if (!password || password.length < 4) {
        return res.status(400).json({ message: '비밀번호 형식이 잘못됐습니다.' });
    }
    
    console.log('[비밀번호 초기화 성공 (Mock)]');
    res.status(204).send();
});

// DELETE /api/v0/auth/log-out - 로그아웃
app.delete('/api/v0/auth/log-out', (req, res) => {
    const authorization = req.headers['authorization'];
    
    console.log('[로그아웃 요청]');
    
    // 모든 관련 토큰 삭제 (실제로는 refresh token 기반으로 삭제)
    console.log('[로그아웃 성공]');
    res.status(204).send();
});

// ================================
// 헬스체크 & 정보
// ================================

app.get('/', (req, res) => {
    res.json({
        name: 'Modaba Mock Server',
        version: 'v0',
        endpoints: [
            'POST   /api/v0/auth          - 회원가입',
            'POST   /api/v0/auth/log-in   - 로그인',
            'POST   /api/v0/auth/reissue  - 토큰 재발급',
            'POST   /api/v0/auth/forgot-pw - 비밀번호 찾기',
            'PATCH  /api/v0/auth/reset-pw  - 비밀번호 초기화',
            'DELETE /api/v0/auth/log-out   - 로그아웃'
        ],
        testAccount: {
            email: 'test@test.com',
            password: 'test1234'
        }
    });
});

app.get('/health', (req, res) => {
    res.json({ status: 'OK', timestamp: new Date().toISOString() });
});

// ================================
// 서버 시작
// ================================

app.listen(PORT, () => {
    console.log('');
    console.log('🚀 Modaba Mock Server 시작!');
    console.log(`📍 http://localhost:${PORT}`);
    console.log('');
    console.log('📋 API 엔드포인트:');
    console.log('   POST   /api/v0/auth          - 회원가입');
    console.log('   POST   /api/v0/auth/log-in   - 로그인');
    console.log('   POST   /api/v0/auth/reissue  - 토큰 재발급');
    console.log('   POST   /api/v0/auth/forgot-pw - 비밀번호 찾기');
    console.log('   PATCH  /api/v0/auth/reset-pw  - 비밀번호 초기화');
    console.log('   DELETE /api/v0/auth/log-out   - 로그아웃');
    console.log('');
    console.log('🔑 테스트 계정: test@test.com / test1234');
    console.log('');
});
