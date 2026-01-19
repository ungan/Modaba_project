import React from 'react';
import { MaterialTopAppBar } from '../MaterialTopAppBar';
import { MaterialCard } from '../MaterialCard';
import { MaterialButton } from '../MaterialButton';
import { Settings, Trophy, Users, TrendingUp, Award, Target } from 'lucide-react';

export function ProfileScreen() {
  return (
    <div className="min-h-[780px] bg-[var(--md-sys-color-background)]">
      <MaterialTopAppBar 
        title="프로필" 
        actions={
          <button className="w-10 h-10 flex items-center justify-center rounded-full hover:bg-[var(--md-sys-color-on-surface)] hover:bg-opacity-10">
            <Settings className="w-5 h-5 text-[var(--md-sys-color-on-surface)]" />
          </button>
        }
      />
      
      <div className="px-3 py-4 space-y-4">
        {/* Profile Header */}
        <MaterialCard variant="elevated" className="p-4">
          <div className="flex items-center gap-3 mb-4">
            <div className="w-16 h-16 rounded-full bg-gradient-to-br from-[var(--md-sys-color-primary)] to-[var(--md-sys-color-tertiary)] flex items-center justify-center">
              <span className="text-2xl text-white">👤</span>
            </div>
            <div className="flex-1">
              <h2 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)] mb-1">
                플레이어123
              </h2>
              <p className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                김철수 • Lv. 15
              </p>
            </div>
          </div>
          
          {/* Stats Grid */}
          <div className="grid grid-cols-3 gap-3">
            <div className="text-center">
              <div className="md-typescale-title-medium text-[var(--md-sys-color-primary)] mb-1">
                68%
              </div>
              <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                승률
              </div>
            </div>
            <div className="text-center">
              <div className="md-typescale-title-medium text-[var(--md-sys-color-primary)] mb-1">
                142
              </div>
              <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                총 게임
              </div>
            </div>
            <div className="text-center">
              <div className="md-typescale-title-medium text-[var(--md-sys-color-primary)] mb-1">
                1,850
              </div>
              <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                MMR
              </div>
            </div>
          </div>
        </MaterialCard>
        
        {/* Role Stats */}
        <div className="grid grid-cols-2 gap-3">
          <MaterialCard variant="filled" className="p-3">
            <div className="flex items-center gap-2 mb-2">
              <div className="w-8 h-8 rounded-full bg-[var(--game-color-police-light)] flex items-center justify-center">
                <span className="text-base">👮</span>
              </div>
              <span className="md-typescale-title-small text-[var(--md-sys-color-on-surface)]">
                경찰
              </span>
            </div>
            <div className="space-y-1.5">
              <div className="flex justify-between">
                <span className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                  승률
                </span>
                <span className="md-typescale-label-small text-[var(--game-color-police)]">
                  72%
                </span>
              </div>
              <div className="flex justify-between">
                <span className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                  평균 검거
                </span>
                <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface)]">
                  3.2명
                </span>
              </div>
            </div>
          </MaterialCard>
          
          <MaterialCard variant="filled" className="p-3">
            <div className="flex items-center gap-2 mb-2">
              <div className="w-8 h-8 rounded-full bg-[var(--game-color-thief-light)] flex items-center justify-center">
                <span className="text-base">🦹</span>
              </div>
              <span className="md-typescale-title-small text-[var(--md-sys-color-on-surface)]">
                도둑
              </span>
            </div>
            <div className="space-y-1.5">
              <div className="flex justify-between">
                <span className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                  승률
                </span>
                <span className="md-typescale-label-small text-[var(--game-color-thief)]">
                  64%
                </span>
              </div>
              <div className="flex justify-between">
                <span className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                  평균 생존
                </span>
                <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface)]">
                  18분
                </span>
              </div>
            </div>
          </MaterialCard>
        </div>
        
        {/* Achievements */}
        <div>
          <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)] mb-3 px-1">
            업적
          </h3>
          <MaterialCard variant="outlined" className="p-3">
            <div className="grid grid-cols-4 gap-3">
              {[
                { icon: <Trophy className="w-5 h-5" />, label: '첫 승리', unlocked: true },
                { icon: <Award className="w-5 h-5" />, label: '연승왕', unlocked: true },
                { icon: <Target className="w-5 h-5" />, label: '명사수', unlocked: true },
                { icon: <TrendingUp className="w-5 h-5" />, label: '랭커', unlocked: false },
              ].map((achievement, idx) => (
                <div key={idx} className="flex flex-col items-center gap-1">
                  <div className={`w-12 h-12 rounded-full flex items-center justify-center ${
                    achievement.unlocked 
                      ? 'bg-[var(--md-sys-color-tertiary-container)] text-[var(--md-sys-color-on-tertiary-container)]' 
                      : 'bg-[var(--md-sys-color-surface-variant)] text-[var(--md-sys-color-on-surface-variant)] opacity-40'
                  }`}>
                    {achievement.icon}
                  </div>
                  <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)] text-center leading-tight">
                    {achievement.label}
                  </span>
                </div>
              ))}
            </div>
          </MaterialCard>
        </div>
        
        {/* Recent Activity */}
        <div>
          <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)] mb-3 px-1">
            최근 활동
          </h3>
          <div className="space-y-2.5">
            {[
              { result: '승리', role: '경찰', time: '2시간 전', score: '+45' },
              { result: '패배', role: '도둑', time: '5시간 전', score: '-18' },
              { result: '승리', role: '경찰', time: '1일 전', score: '+52' },
            ].map((game, idx) => (
              <MaterialCard key={idx} variant="outlined" className="p-3">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2.5">
                    <div className={`w-9 h-9 rounded-full flex items-center justify-center ${
                      game.result === '승리'
                        ? 'bg-[var(--md-sys-color-success)] bg-opacity-20 text-[var(--md-sys-color-success)]'
                        : 'bg-[var(--md-sys-color-error)] bg-opacity-20 text-[var(--md-sys-color-error)]'
                    }`}>
                      {game.result === '승리' ? '✓' : '✗'}
                    </div>
                    <div>
                      <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface)]">
                        {game.role} • {game.result}
                      </div>
                      <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                        {game.time}
                      </div>
                    </div>
                  </div>
                  <div className={`md-typescale-title-small ${
                    game.result === '승리'
                      ? 'text-[var(--md-sys-color-success)]'
                      : 'text-[var(--md-sys-color-error)]'
                  }`}>
                    {game.score}
                  </div>
                </div>
              </MaterialCard>
            ))}
          </div>
        </div>
        
        {/* Manner Score */}
        <MaterialCard variant="elevated" className="p-3">
          <div className="flex items-center justify-between mb-2">
            <span className="md-typescale-title-small text-[var(--md-sys-color-on-surface)]">
              매너 지수
            </span>
            <span className="md-typescale-title-large text-[var(--md-sys-color-success)]">
              92
            </span>
          </div>
          <div className="w-full h-2 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
            <div className="h-full bg-[var(--md-sys-color-success)]" style={{ width: '92%' }} />
          </div>
          <p className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)] mt-2">
            훌륭한 매너를 유지하고 있습니다!
          </p>
        </MaterialCard>
      </div>
    </div>
  );
}