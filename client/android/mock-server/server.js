const express = require('express');
const cors = require('cors');
const jwt = require('jsonwebtoken');

const app = express();
app.use(cors());
app.use(express.json());

// Config
const PORT = 8080;
const SECRET = 'modaba-secret-key-2024';
const ACCESS_EXPIRES = '1h';
const REFRESH_EXPIRES = '7d';

// In-memory storage
const users = new Map();
const refreshTokens = new Set();

// JWT 생성
const createTokens = (email, nickname) => {
    const accessToken = jwt.sign({ email, nickname, type: 'access' }, SECRET, { expiresIn: ACCESS_EXPIRES });
    const refreshToken = jwt.sign({ email, type: 'refresh' }, SECRET, { expiresIn: REFRESH_EXPIRES });
    refreshTokens.add(refreshToken);
    return { accessToken, refreshToken, nickname };
};

// ============ AUTH API ============

// 회원가입: POST /api/v0/auth
app.post('/api/v0/auth', (req, res) => {
    const { email, nickname, password } = req.body;
    if (!email || !nickname || !password) return res.status(400).json({ message: '필수 값 누락' });
    if (users.has(email)) return res.status(409).json({ message: '이미 가입된 이메일' });

    users.set(email, { nickname, password });
    console.log(`[가입] ${email}`);
    res.status(201).json({ message: '가입 완료' });
});

// 로그인: POST /api/v0/auth/log-in
app.post('/api/v0/auth/log-in', (req, res) => {
    const { email, password } = req.body;
    if (!email || !password) return res.status(400).json({ message: '필수 값 누락' });

    // 테스트 계정
    if (email === 'test@test.com' && password === 'test1234') {
        console.log(`[로그인] ${email} (테스트)`);
        return res.json(createTokens(email, '테스트유저'));
    }

    const user = users.get(email);
    if (!user || user.password !== password) return res.status(401).json({ message: '인증 실패' });

    console.log(`[로그인] ${email}`);
    res.json(createTokens(email, user.nickname));
});

// 토큰 재발급: POST /api/v0/auth/reissue
app.post('/api/v0/auth/reissue', (req, res) => {
    const { refreshToken } = req.body;
    if (!refreshToken || !refreshTokens.has(refreshToken)) {
        return res.status(401).json({ message: '유효하지 않은 토큰' });
    }

    try {
        const decoded = jwt.verify(refreshToken, SECRET);
        refreshTokens.delete(refreshToken);

        const newAccessToken = jwt.sign({ email: decoded.email, type: 'access' }, SECRET, { expiresIn: ACCESS_EXPIRES });
        const newRefreshToken = jwt.sign({ email: decoded.email, type: 'refresh' }, SECRET, { expiresIn: REFRESH_EXPIRES });
        refreshTokens.add(newRefreshToken);

        console.log(`[재발급] ${decoded.email}`);
        res.json({ newAccessToken, newRefreshToken });
    } catch {
        res.status(401).json({ message: '토큰 만료' });
    }
});

// 비밀번호 찾기: POST /api/v0/auth/forgot-pw
app.post('/api/v0/auth/forgot-pw', (req, res) => {
    const { email } = req.body;
    if (!email?.includes('@')) return res.status(400).json({ message: '이메일 형식 오류' });
    console.log(`[비번찾기] ${email}`);
    res.status(202).json({ message: '메일 발송됨' });
});

// 비밀번호 초기화: PATCH /api/v0/auth/reset-pw
app.patch('/api/v0/auth/reset-pw', (req, res) => {
    const { token, password } = req.body;
    if (!token || !password) return res.status(400).json({ message: '필수 값 누락' });
    console.log(`[비번초기화]`);
    res.status(204).send();
});

// 로그아웃: DELETE /api/v0/auth/log-out
app.delete('/api/v0/auth/log-out', (req, res) => {
    console.log(`[로그아웃]`);
    res.status(204).send();
});

// 헬스체크
app.get('/', (req, res) => res.json({
    name: 'Modaba Mock Server',
    test: { email: 'test@test.com', password: 'test1234' }
}));

// 서버 시작
app.listen(PORT, () => {
    console.log(`\n🚀 Modaba Mock Server: http://localhost:${PORT}`);
    console.log(`🔑 테스트: test@test.com / test1234\n`);
});
