import React from 'react';
import { MaterialTopAppBar } from '../MaterialTopAppBar';
import { MaterialCard } from '../MaterialCard';
import { MaterialButton } from '../MaterialButton';
import { Trophy, Award, TrendingUp, Clock, MapPin, Target, Zap, Users, Share2 } from 'lucide-react';

export function GameResultScreen() {
  const gameResult = {
    victory: true,
    role: 'thief',
    duration: '25:34',
    distance: '3.2km',
    captures: 0,
    rescues: 2,
    score: '+85',
    mmrChange: '+42',
    mannerScore: '+5',
  };
  
  const stats = [
    { label: '최고 속도', value: '12.5 km/h', icon: <Zap className="w-5 h-5" /> },
    { label: '평균 심박수', value: '142 bpm', icon: <Target className="w-5 h-5" /> },
    { label: '생존 시간', value: '23:12', icon: <Clock className="w-5 h-5" /> },
    { label: '이동 거리', value: '3.2 km', icon: <MapPin className="w-5 h-5" /> },
  ];
  
  const playerRanking = [
    { rank: 1, name: '김철수', role: 'thief', score: 95, mvp: true },
    { rank: 2, name: '박영희', role: 'police', score: 88, mvp: false },
    { rank: 3, name: '이민수', role: 'thief', score: 85, mvp: false },
    { rank: 4, name: '정수진', role: 'police', score: 78, mvp: false },
  ];
  
  return (
    <div className="min-h-screen bg-[var(--md-sys-color-background)] pb-24">
      <MaterialTopAppBar title="게임 결과" />
      
      <div className="px-4 py-6 space-y-6">
        {/* Victory Banner */}
        <MaterialCard variant="elevated" className={`p-8 text-center ${
          gameResult.victory 
            ? 'bg-gradient-to-br from-[var(--md-sys-color-success)] to-[var(--md-sys-color-primary)]'
            : 'bg-gradient-to-br from-[var(--md-sys-color-error)] to-[var(--md-sys-color-tertiary)]'
        }`}>
          <div className="w-24 h-24 rounded-full bg-white bg-opacity-30 flex items-center justify-center mx-auto mb-4">
            <span className="text-5xl">{gameResult.victory ? '🎉' : '😢'}</span>
          </div>
          <h1 className="md-typescale-display-small text-white mb-2">
            {gameResult.victory ? '승리!' : '패배'}
          </h1>
          <p className="md-typescale-body-large text-white opacity-90">
            도둑 팀 승리
          </p>
        </MaterialCard>
        
        {/* Score Summary */}
        <div className="grid grid-cols-3 gap-3">
          <MaterialCard variant="filled" className="p-4 text-center">
            <div className="md-typescale-headline-medium text-[var(--md-sys-color-success)] mb-1">
              {gameResult.score}
            </div>
            <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
              점수
            </div>
          </MaterialCard>
          
          <MaterialCard variant="filled" className="p-4 text-center">
            <div className="md-typescale-headline-medium text-[var(--md-sys-color-primary)] mb-1">
              {gameResult.mmrChange}
            </div>
            <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
              MMR
            </div>
          </MaterialCard>
          
          <MaterialCard variant="filled" className="p-4 text-center">
            <div className="md-typescale-headline-medium text-[var(--md-sys-color-tertiary)] mb-1">
              {gameResult.mannerScore}
            </div>
            <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
              매너
            </div>
          </MaterialCard>
        </div>
        
        {/* Personal Stats */}
        <div>
          <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] mb-4 px-2">
            내 기록
          </h3>
          
          <div className="grid grid-cols-2 gap-3">
            {stats.map((stat, idx) => (
              <MaterialCard key={idx} variant="outlined" className="p-4">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-full bg-[var(--md-sys-color-primary-container)] flex items-center justify-center text-[var(--md-sys-color-on-primary-container)]">
                    {stat.icon}
                  </div>
                  <div>
                    <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                      {stat.label}
                    </div>
                    <div className="md-typescale-title-small text-[var(--md-sys-color-on-surface)]">
                      {stat.value}
                    </div>
                  </div>
                </div>
              </MaterialCard>
            ))}
          </div>
        </div>
        
        {/* Achievements Earned */}
        <MaterialCard variant="elevated" className="p-5">
          <div className="flex items-center gap-3 mb-4">
            <Award className="w-6 h-6 text-[var(--md-sys-color-tertiary)]" />
            <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
              획득한 업적
            </h3>
          </div>
          
          <div className="flex gap-4 overflow-x-auto pb-2">
            {[
              { emoji: '🏃', title: '마라토너', desc: '3km 이상 달리기' },
              { emoji: '🦸', title: '구원자', desc: '팀원 2명 구출' },
              { emoji: '⚡', title: '전속력', desc: '최고 속도 10km/h 돌파' },
            ].map((achievement, idx) => (
              <div key={idx} className="flex-shrink-0 w-32 p-3 rounded-xl bg-[var(--md-sys-color-tertiary-container)] text-center">
                <div className="text-3xl mb-2">{achievement.emoji}</div>
                <div className="md-typescale-label-medium text-[var(--md-sys-color-on-tertiary-container)] mb-1">
                  {achievement.title}
                </div>
                <div className="md-typescale-label-small text-[var(--md-sys-color-on-tertiary-container)] opacity-80">
                  {achievement.desc}
                </div>
              </div>
            ))}
          </div>
        </MaterialCard>
        
        {/* Player Ranking */}
        <div>
          <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] mb-4 px-2">
            플레이어 순위
          </h3>
          
          <div className="space-y-3">
            {playerRanking.map((player) => (
              <MaterialCard key={player.rank} variant="outlined" className={`p-4 ${
                player.mvp ? 'border-2 border-[var(--md-sys-color-tertiary)]' : ''
              }`}>
                <div className="flex items-center gap-4">
                  <div className="w-10 h-10 rounded-full bg-[var(--md-sys-color-surface-variant)] flex items-center justify-center">
                    <span className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
                      {player.rank}
                    </span>
                  </div>
                  
                  <div className="w-12 h-12 rounded-full bg-gradient-to-br from-[var(--md-sys-color-primary)] to-[var(--md-sys-color-secondary)] flex items-center justify-center">
                    <span className="text-lg text-white">{player.name.charAt(0)}</span>
                  </div>
                  
                  <div className="flex-1">
                    <div className="flex items-center gap-2">
                      <span className="md-typescale-title-small text-[var(--md-sys-color-on-surface)]">
                        {player.name}
                      </span>
                      {player.mvp && (
                        <div className="px-2 py-0.5 rounded bg-[var(--md-sys-color-tertiary-container)]">
                          <span className="md-typescale-label-small text-[var(--md-sys-color-on-tertiary-container)]">
                            MVP
                          </span>
                        </div>
                      )}
                    </div>
                    <div className={`md-typescale-body-small ${
                      player.role === 'police'
                        ? 'text-[var(--game-color-police)]'
                        : 'text-[var(--game-color-thief)]'
                    }`}>
                      {player.role === 'police' ? '경찰' : '도둑'}
                    </div>
                  </div>
                  
                  <div className="md-typescale-headline-small text-[var(--md-sys-color-primary)]">
                    {player.score}
                  </div>
                </div>
              </MaterialCard>
            ))}
          </div>
        </div>
        
        {/* Play Style Analysis */}
        <MaterialCard variant="elevated" className="p-5">
          <div className="flex items-center gap-3 mb-4">
            <TrendingUp className="w-6 h-6 text-[var(--md-sys-color-primary)]" />
            <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
              플레이 스타일 분석
            </h3>
          </div>
          
          <div className="space-y-4">
            <div>
              <div className="flex items-center justify-between mb-2">
                <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
                  공격성
                </span>
                <span className="md-typescale-label-medium text-[var(--md-sys-color-on-surface)]">
                  85%
                </span>
              </div>
              <div className="w-full h-2 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
                <div className="h-full bg-[var(--game-color-thief)]" style={{ width: '85%' }} />
              </div>
            </div>
            
            <div>
              <div className="flex items-center justify-between mb-2">
                <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
                  전략성
                </span>
                <span className="md-typescale-label-medium text-[var(--md-sys-color-on-surface)]">
                  72%
                </span>
              </div>
              <div className="w-full h-2 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
                <div className="h-full bg-[var(--md-sys-color-primary)]" style={{ width: '72%' }} />
              </div>
            </div>
            
            <div>
              <div className="flex items-center justify-between mb-2">
                <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
                  팀워크
                </span>
                <span className="md-typescale-label-medium text-[var(--md-sys-color-on-surface)]">
                  90%
                </span>
              </div>
              <div className="w-full h-2 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
                <div className="h-full bg-[var(--md-sys-color-success)]" style={{ width: '90%' }} />
              </div>
            </div>
          </div>
          
          <div className="mt-4 p-3 rounded-lg bg-[var(--md-sys-color-primary-container)]">
            <p className="md-typescale-body-medium text-[var(--md-sys-color-on-primary-container)]">
              💡 당신은 <strong>공격형 플레이어</strong>입니다. 적극적인 플레이로 팀에 기여했습니다!
            </p>
          </div>
        </MaterialCard>
        
        {/* Map Replay Preview */}
        <MaterialCard variant="outlined" className="p-5 cursor-pointer hover:md-elevation-1 transition-all">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="w-12 h-12 rounded-lg bg-[var(--md-sys-color-secondary-container)] flex items-center justify-center">
                <MapPin className="w-6 h-6 text-[var(--md-sys-color-on-secondary-container)]" />
              </div>
              <div>
                <div className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
                  이동 경로 다시보기
                </div>
                <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                  게임 중 이동 경로를 확인하세요
                </div>
              </div>
            </div>
            <span className="md-typescale-label-medium text-[var(--md-sys-color-primary)]">
              보기
            </span>
          </div>
        </MaterialCard>
      </div>
      
      {/* Bottom Actions */}
      <div className="fixed bottom-0 left-0 right-0 bg-[var(--md-sys-color-surface)] p-4 border-t border-[var(--md-sys-color-outline-variant)] space-y-3">
        <div className="grid grid-cols-2 gap-3">
          <MaterialButton variant="outlined" className="h-12">
            <Share2 className="w-4 h-4 mr-2" />
            공유하기
          </MaterialButton>
          <MaterialButton variant="tonal" className="h-12">
            <Users className="w-4 h-4 mr-2" />
            다시 플레이
          </MaterialButton>
        </div>
        <MaterialButton variant="filled" fullWidth className="h-12">
          확인
        </MaterialButton>
      </div>
    </div>
  );
}
