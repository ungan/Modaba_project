import React from 'react';
import { MaterialBottomNav } from './components/MaterialBottomNav';
import { Home, Users, MapPin, User } from 'lucide-react';

// Import all screens
import { LoginScreen } from './components/screens/LoginScreen';
import { ProfileScreen } from './components/screens/ProfileScreen';
import { FriendsScreen } from './components/screens/FriendsScreen';
import { RoomListScreen } from './components/screens/RoomListScreen';
import { CreateRoomScreen } from './components/screens/CreateRoomScreen';
import { GameLobbyScreen } from './components/screens/GameLobbyScreen';
import { GameMapScreen } from './components/screens/GameMapScreen';
import { WatchSyncScreen } from './components/screens/WatchSyncScreen';
import { GameResultScreen } from './components/screens/GameResultScreen';
import { MeetingReportScreen } from './components/screens/MeetingReportScreen';

type Screen = 
  | 'login'
  | 'home'
  | 'friends'
  | 'profile'
  | 'create-room'
  | 'lobby'
  | 'game'
  | 'watch-sync'
  | 'result'
  | 'report';

export default function App() {
  const [currentScreen, setCurrentScreen] = React.useState<Screen>('home');
  const [activeNav, setActiveNav] = React.useState('home');
  const [isInGamePlay, setIsInGamePlay] = React.useState(false);

  const navigationItems = [
    { id: 'home', icon: <Home className="w-5 h-5" />, label: '홈' },
    { id: 'map', icon: <MapPin className="w-5 h-5" />, label: '맵' },
    { id: 'friends', icon: <Users className="w-5 h-5" />, label: '친구' },
    { id: 'profile', icon: <User className="w-5 h-5" />, label: '프로필' },
  ];

  const handleNavClick = (id: string) => {
    setActiveNav(id);
    setIsInGamePlay(false); // Reset game play state when navigating
    if (id === 'home') setCurrentScreen('home');
    else if (id === 'friends') setCurrentScreen('friends');
    else if (id === 'profile') setCurrentScreen('profile');
    else if (id === 'map') setCurrentScreen('game');
  };

  const renderScreen = () => {
    switch (currentScreen) {
      case 'login':
        return <LoginScreen />;
      case 'home':
        return <RoomListScreen />;
      case 'friends':
        return <FriendsScreen />;
      case 'profile':
        return <ProfileScreen />;
      case 'create-room':
        return <CreateRoomScreen />;
      case 'lobby':
        return <GameLobbyScreen />;
      case 'game':
        return <GameMapScreen />;
      case 'watch-sync':
        return <WatchSyncScreen />;
      case 'result':
        return <GameResultScreen />;
      case 'report':
        return <MeetingReportScreen />;
      default:
        return <RoomListScreen />;
    }
  };

  return (
    <div className="min-h-screen bg-[var(--md-sys-color-background)] flex justify-center">
      {/* Mobile Container - Galaxy S23 size */}
      <div className="w-full max-w-[360px] min-h-screen bg-[var(--md-sys-color-background)] relative">
        {/* Main Content */}
        <div className="pb-20">
          {renderScreen()}
        </div>

        {/* Bottom Navigation */}
        {currentScreen !== 'login' && !isInGamePlay && (
          <div className="fixed bottom-0 left-1/2 -translate-x-1/2 w-full max-w-[360px] z-50">
            <MaterialBottomNav
              items={navigationItems}
              activeId={activeNav}
              onItemClick={handleNavClick}
            />
          </div>
        )}

        {/* Screen Switcher (Development Helper) */}
        <div className="fixed top-4 right-4 z-50">
          <div className="bg-[var(--md-sys-color-surface-container-highest)] rounded-2xl md-elevation-3 p-3 max-w-[200px]">
            <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)] mb-2 px-2">
              화면 전환 (개발용)
            </div>
            <select
              value={currentScreen}
              onChange={(e) => setCurrentScreen(e.target.value as Screen)}
              className="w-full px-3 py-2 rounded-lg bg-[var(--md-sys-color-surface-container)] text-[var(--md-sys-color-on-surface)] md-typescale-body-small outline-none cursor-pointer"
            >
              <option value="login">🔐 로그인</option>
              <option value="home">🏠 방 목록</option>
              <option value="friends">👥 친구</option>
              <option value="profile">👤 프로필</option>
              <option value="create-room">➕ 방 만들기</option>
              <option value="lobby">🎮 대기실</option>
              <option value="game">🗺️ 게임 맵</option>
              <option value="watch-sync">⌚ 워치 동기화</option>
              <option value="result">🏆 게임 결과</option>
              <option value="report">📊 AI 리포트</option>
            </select>
          </div>
        </div>
      </div>
    </div>
  );
}