const express = require('express');
const cors = require('cors');
const jwt = require('jsonwebtoken');

const app = express();
app.use(cors());
app.use(express.json());

// ============ 설정 ============
const PORT = 8080;
const SECRET = 'modaba-secret-2024';
const ACCESS_EXPIRES = '10s';    // 테스트용: 10초 후 만료
const REFRESH_EXPIRES = '1h';

// ============ 저장소 ============
const users = new Map();
const refreshTokens = new Set();
const gameState = {
    started: false,
    hostEmail: null,
    members: new Set(),
    readyUsers: new Set()
};

// ============ 헬퍼 함수 ============
const createTokens = (email, nickname) => {
    const accessToken = jwt.sign({ email, nickname, type: 'access' }, SECRET, { expiresIn: ACCESS_EXPIRES });
    const refreshToken = jwt.sign({ email, type: 'refresh' }, SECRET, { expiresIn: REFRESH_EXPIRES });
    refreshTokens.add(refreshToken);
    return { accessToken, refreshToken, nickname };
};

const parseBooleanQuery = (value) => {
    if (value === 'true') return true;
    if (value === 'false') return false;
    return null;
};

// JWT 검증 미들웨어
const verifyToken = (req, res, next) => {
    const authHeader = req.headers['authorization'];
    if (!authHeader?.startsWith('Bearer ')) {
        return res.status(401).json({ message: '토큰이 없습니다' });
    }

    const token = authHeader.split(' ')[1];
    try {
        const decoded = jwt.verify(token, SECRET);
        req.user = decoded;
        console.log(`[인증됨] ${decoded.email}`);
        next();
    } catch (err) {
        if (err.name === 'TokenExpiredError') {
            console.log(`[만료됨] 토큰 만료`);
            return res.status(401).json({ message: '토큰이 만료되었습니다' });
        }
        console.log(`[실패] 유효하지 않은 토큰`);
        return res.status(401).json({ message: '유효하지 않은 토큰입니다' });
    }
};

// ============ 인증 API (토큰 불필요) ============

// 회원가입
app.post('/api/v0/auth', (req, res) => {
    const { email, nickname, password } = req.body;
    if (!email || !nickname || !password) return res.status(400).json({ message: '필수 값 누락' });
    if (users.has(email)) return res.status(409).json({ message: '이미 가입된 이메일' });

    users.set(email, { nickname, password });
    console.log(`[가입] ${email}`);
    res.status(201).json({ message: '가입 완료' });
});

// 로그인
app.post('/api/v0/auth/log-in', (req, res) => {
    const { email, password } = req.body;
    if (!email || !password) return res.status(400).json({ message: '필수 값 누락' });

    // 테스트 계정
    if (email === 'test@test.com' && password === 'test1234') {
        console.log(`[로그인] ${email} (테스트)`);
        if (!gameState.hostEmail) gameState.hostEmail = email;
        gameState.members.add(email);
        return res.json(createTokens(email, '테스트유저'));
    }

    const user = users.get(email);
    if (!user || user.password !== password) return res.status(401).json({ message: '인증 실패' });

    console.log(`[로그인] ${email}`);
    if (!gameState.hostEmail) gameState.hostEmail = email;
    gameState.members.add(email);
    res.json(createTokens(email, user.nickname));
});

// 토큰 재발급
app.post('/api/v0/auth/reissue', (req, res) => {
    const { refreshToken } = req.body;
    if (!refreshToken) return res.status(400).json({ message: 'Refresh 토큰 필요' });
    if (!refreshTokens.has(refreshToken)) return res.status(401).json({ message: '유효하지 않은 토큰' });

    try {
        const decoded = jwt.verify(refreshToken, SECRET);
        refreshTokens.delete(refreshToken);

        const newAccessToken = jwt.sign({ email: decoded.email, type: 'access' }, SECRET, { expiresIn: ACCESS_EXPIRES });
        const newRefreshToken = jwt.sign({ email: decoded.email, type: 'refresh' }, SECRET, { expiresIn: REFRESH_EXPIRES });
        refreshTokens.add(newRefreshToken);

        console.log(`[재발급] ${decoded.email}`);
        res.json({ newAccessToken, newRefreshToken });
    } catch {
        refreshTokens.delete(refreshToken);
        res.status(401).json({ message: '토큰 만료' });
    }
});

// 비밀번호 찾기
app.post('/api/v0/auth/forgot-pw', (req, res) => {
    const { email } = req.body;
    if (!email?.includes('@')) return res.status(400).json({ message: '이메일 형식 오류' });
    console.log(`[비번찾기] ${email}`);
    res.status(202).json({ message: '메일 발송됨' });
});

// 비밀번호 초기화
app.patch('/api/v0/auth/reset-pw', (req, res) => {
    const { token, password } = req.body;
    if (!token || !password) return res.status(400).json({ message: '필수 값 누락' });
    console.log(`[비번초기화]`);
    res.status(204).send();
});

// 로그아웃
app.delete('/api/v0/auth/log-out', verifyToken, (req, res) => {
    console.log(`[로그아웃] ${req.user.email}`);
    res.status(204).send();
});

// ============ 보호된 API (토큰 필요) ============

// 내 정보 조회
app.get('/api/v0/user/me', verifyToken, (req, res) => {
    res.json({
        email: req.user.email,
        nickname: req.user.nickname || '사용자',
        message: '토큰 검증 성공!'
    });
});

// 게임 목록 조회 (테스트용)
app.get('/api/v0/games', verifyToken, (req, res) => {
    res.json({
        games: [
            { id: 1, name: '술래잡기', players: 4 },
            { id: 2, name: '숨바꼭질', players: 6 }
        ]
    });
});

app.patch('/api/v0/games', verifyToken, (req, res) => {
    if (gameState.started) {
        return res.status(400).json({ message: 'Game already started' });
    }

    const isReady = parseBooleanQuery(req.query.isReady);
    if (isReady === null) {
        return res.status(400).json({ message: 'isReady query param required' });
    }

    if (!gameState.members.has(req.user.email)) {
        return res.status(403).json({ message: 'Not a room member' });
    }

    if (isReady) {
        gameState.readyUsers.add(req.user.email);
    } else {
        gameState.readyUsers.delete(req.user.email);
    }

    res.status(204).send();
});

app.post('/api/v0/games', verifyToken, (req, res) => {
    if (gameState.started) {
        return res.status(400).json({ message: 'Game already started' });
    }

    if (!gameState.hostEmail) {
        gameState.hostEmail = req.user.email;
        gameState.members.add(req.user.email);
    }

    if (req.user.email !== gameState.hostEmail) {
        return res.status(403).json({ message: 'Not the host' });
    }

    if (gameState.members.size === 0 || gameState.readyUsers.size < gameState.members.size) {
        return res.status(409).json({ message: 'Not everyone is ready' });
    }

    gameState.started = true;
    res.status(201).send();
});

app.patch('/api/v0/games/tagging', verifyToken, (req, res) => {
    const nfc = req.body?.nfc;
    if (typeof nfc !== 'string' || nfc.trim() === '') {
        return res.status(400).json({ message: 'nfc is required' });
    }

    if (!nfc.startsWith('THIEF-')) {
        return res.status(404).json({ message: 'Player not found' });
    }

    res.status(204).send();
});

// ============ 서버 정보 ============
app.get('/', (req, res) => res.json({
    name: 'Modaba Mock Server (JWT)',
    testAccount: { email: 'test@test.com', password: 'test1234' },
    accessTokenExpires: ACCESS_EXPIRES,
    endpoints: {
        public: ['POST /api/v0/auth', 'POST /api/v0/auth/log-in', 'POST /api/v0/auth/reissue'],
        protected: [
            'GET /api/v0/user/me',
            'GET /api/v0/games',
            'PATCH /api/v0/games',
            'POST /api/v0/games',
            'PATCH /api/v0/games/tagging',
            'DELETE /api/v0/auth/log-out'
        ]
    }
}));

// ============ 서버 시작 ============
app.listen(PORT, () => {
    console.log(`\n🚀 Modaba Mock Server (JWT 검증)`);
    console.log(`📍 http://localhost:${PORT}`);
    console.log(`⏰ Access Token 만료: ${ACCESS_EXPIRES}`);
    console.log(`🔑 테스트: test@test.com / test1234\n`);
});
