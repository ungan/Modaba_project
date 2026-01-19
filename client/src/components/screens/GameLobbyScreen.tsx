import React from 'react';
import { MaterialTopAppBar } from '../MaterialTopAppBar';
import { MaterialCard } from '../MaterialCard';
import { MaterialButton } from '../MaterialButton';
import { MapPin, Clock, Users, MessageCircle, Crown, Settings } from 'lucide-react';

export function GameLobbyScreen() {
  const players = [
    { id: 1, name: '김철수', nickname: '방장', role: null, level: 18, ready: true, isHost: true },
    { id: 2, name: '박영희', nickname: '스피드런너', role: 'police', level: 22, ready: true, isHost: false },
    { id: 3, name: '이민수', nickname: '전략가', role: 'thief', level: 16, ready: true, isHost: false },
    { id: 4, name: '정수진', nickname: '도망자', role: null, level: 14, ready: false, isHost: false },
    { id: 5, name: '최동욱', nickname: '검거왕', role: 'police', level: 20, ready: true, isHost: false },
    { id: 6, name: '강민지', nickname: '잠입자', role: 'thief', level: 17, ready: false, isHost: false },
  ];
  
  const policeCount = players.filter(p => p.role === 'police').length;
  const thiefCount = players.filter(p => p.role === 'thief').length;
  const readyCount = players.filter(p => p.ready && !p.isHost).length;
  
  return (
    <div className="min-h-screen bg-[var(--md-sys-color-background)] pb-32">
      <MaterialTopAppBar 
        title="대기실"
        onBack={() => {}}
        actions={
          <button className="w-10 h-10 flex items-center justify-center rounded-full hover:bg-[var(--md-sys-color-on-surface)] hover:bg-opacity-10">
            <Settings className="w-5 h-5 text-[var(--md-sys-color-on-surface)]" />
          </button>
        }
      />
      
      <div className="px-4 py-6 space-y-6">
        {/* Room Info Card */}
        <MaterialCard variant="elevated" className="p-5">
          <h2 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] mb-4">
            강남역 근처 경도 게임
          </h2>
          
          <div className="space-y-3">
            <div className="flex items-center gap-3">
              <MapPin className="w-5 h-5 text-[var(--md-sys-color-tertiary)]" />
              <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
                강남역 1km 반경
              </span>
            </div>
            <div className="flex items-center gap-3">
              <Clock className="w-5 h-5 text-[var(--md-sys-color-tertiary)]" />
              <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
                오후 7:00 시작
              </span>
            </div>
            <div className="flex items-center gap-3">
              <Users className="w-5 h-5 text-[var(--md-sys-color-tertiary)]" />
              <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
                {players.length}/10명 참여 중
              </span>
            </div>
          </div>
        </MaterialCard>
        
        {/* Role Distribution */}
        <div className="grid grid-cols-2 gap-4">
          <MaterialCard variant="filled" className="p-4">
            <div className="flex items-center gap-3 mb-3">
              <div className="w-10 h-10 rounded-full bg-[var(--game-color-police-light)] flex items-center justify-center">
                <span className="text-lg">👮</span>
              </div>
              <div>
                <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                  경찰
                </div>
                <div className="md-typescale-title-medium text-[var(--game-color-police)]">
                  {policeCount}명
                </div>
              </div>
            </div>
            <div className="w-full h-1.5 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
              <div 
                className="h-full bg-[var(--game-color-police)] transition-all"
                style={{ width: `${(policeCount / players.length) * 100}%` }}
              />
            </div>
          </MaterialCard>
          
          <MaterialCard variant="filled" className="p-4">
            <div className="flex items-center gap-3 mb-3">
              <div className="w-10 h-10 rounded-full bg-[var(--game-color-thief-light)] flex items-center justify-center">
                <span className="text-lg">🦹</span>
              </div>
              <div>
                <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                  도둑
                </div>
                <div className="md-typescale-title-medium text-[var(--game-color-thief)]">
                  {thiefCount}명
                </div>
              </div>
            </div>
            <div className="w-full h-1.5 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
              <div 
                className="h-full bg-[var(--game-color-thief)] transition-all"
                style={{ width: `${(thiefCount / players.length) * 100}%` }}
              />
            </div>
          </MaterialCard>
        </div>
        
        {/* Players List */}
        <div>
          <div className="flex items-center justify-between mb-4 px-2">
            <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)]">
              참여 인원
            </h3>
            <span className="md-typescale-body-medium text-[var(--md-sys-color-primary)]">
              {readyCount}/{players.length - 1} 준비 완료
            </span>
          </div>
          
          <div className="space-y-3">
            {players.map((player) => (
              <MaterialCard key={player.id} variant="outlined" className="p-4">
                <div className="flex items-center gap-4">
                  {/* Avatar */}
                  <div className="relative">
                    <div className={`w-12 h-12 rounded-full flex items-center justify-center ${
                      player.role === 'police'
                        ? 'bg-[var(--game-color-police-light)]'
                        : player.role === 'thief'
                        ? 'bg-[var(--game-color-thief-light)]'
                        : 'bg-gradient-to-br from-[var(--md-sys-color-primary)] to-[var(--md-sys-color-secondary)]'
                    }`}>
                      <span className="text-lg">
                        {player.role === 'police' ? '👮' : player.role === 'thief' ? '🦹' : player.name.charAt(0)}
                      </span>
                    </div>
                    {player.isHost && (
                      <div className="absolute -top-1 -right-1 w-5 h-5 rounded-full bg-[var(--md-sys-color-warning)] flex items-center justify-center">
                        <Crown className="w-3 h-3 text-white" />
                      </div>
                    )}
                  </div>
                  
                  {/* Player Info */}
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-1">
                      <span className="md-typescale-title-small text-[var(--md-sys-color-on-surface)]">
                        {player.nickname}
                      </span>
                      <span className="md-typescale-label-small px-2 py-0.5 rounded bg-[var(--md-sys-color-surface-variant)] text-[var(--md-sys-color-on-surface-variant)]">
                        Lv.{player.level}
                      </span>
                    </div>
                    <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                      {player.name}
                    </div>
                  </div>
                  
                  {/* Role Badge */}
                  {player.role && (
                    <div className={`px-3 py-1 rounded-full md-typescale-label-small ${
                      player.role === 'police'
                        ? 'bg-[var(--game-color-police-light)] text-[var(--game-color-police)]'
                        : 'bg-[var(--game-color-thief-light)] text-[var(--game-color-thief)]'
                    }`}>
                      {player.role === 'police' ? '경찰' : '도둑'}
                    </div>
                  )}
                  
                  {/* Ready Status */}
                  {!player.isHost && (
                    <div className={`px-3 py-1 rounded-full md-typescale-label-small ${
                      player.ready
                        ? 'bg-[var(--md-sys-color-success)] bg-opacity-20 text-[var(--md-sys-color-success)]'
                        : 'bg-[var(--md-sys-color-surface-variant)] text-[var(--md-sys-color-on-surface-variant)]'
                    }`}>
                      {player.ready ? '준비' : '대기'}
                    </div>
                  )}
                </div>
              </MaterialCard>
            ))}
          </div>
        </div>
        
        {/* Chat Preview */}
        <MaterialCard variant="filled" className="p-4 cursor-pointer">
          <div className="flex items-center gap-3">
            <MessageCircle className="w-5 h-5 text-[var(--md-sys-color-primary)]" />
            <div className="flex-1">
              <div className="md-typescale-body-medium text-[var(--md-sys-color-on-surface)]">
                팀 채팅
              </div>
              <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                박영희: 다들 준비되셨나요?
              </div>
            </div>
            <div className="w-5 h-5 rounded-full bg-[var(--md-sys-color-error)] flex items-center justify-center">
              <span className="md-typescale-label-small text-white">3</span>
            </div>
          </div>
        </MaterialCard>
      </div>
      
      {/* Bottom Actions */}
      <div className="fixed bottom-0 left-0 right-0 bg-[var(--md-sys-color-surface)] p-4 border-t border-[var(--md-sys-color-outline-variant)] space-y-3">
        {/* Role Selection (for non-host) */}
        <div className="grid grid-cols-2 gap-3">
          <MaterialButton variant="outlined" className="h-12">
            <span className="mr-2">👮</span> 경찰 선택
          </MaterialButton>
          <MaterialButton variant="outlined" className="h-12">
            <span className="mr-2">🦹</span> 도둑 선택
          </MaterialButton>
        </div>
        
        {/* Ready/Start Button */}
        <MaterialButton variant="filled" fullWidth className="h-14">
          게임 시작
        </MaterialButton>
      </div>
    </div>
  );
}
