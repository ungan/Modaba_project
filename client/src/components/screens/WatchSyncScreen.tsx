import React from 'react';
import { MaterialTopAppBar } from '../MaterialTopAppBar';
import { MaterialCard } from '../MaterialCard';
import { MaterialButton } from '../MaterialButton';
import { Watch, Heart, Activity, Navigation, Zap, CheckCircle, Users } from 'lucide-react';

export function WatchSyncScreen() {
  const teamMembers = [
    { name: '김철수', status: 'ready', distance: '0km', eta: '도착', heartRate: 72 },
    { name: '박영희', status: 'moving', distance: '1.2km', eta: '5분', heartRate: 95 },
    { name: '이민수', status: 'moving', distance: '0.8km', eta: '3분', heartRate: 88 },
    { name: '정수진', status: 'preparing', distance: '2.5km', eta: '10분', heartRate: 68 },
  ];
  
  return (
    <div className="min-h-screen bg-[var(--md-sys-color-background)]">
      <MaterialTopAppBar 
        title="약속 트래킹"
        onBack={() => {}}
      />
      
      <div className="px-4 py-6 space-y-6">
        {/* Meeting Info */}
        <MaterialCard variant="elevated" className="p-5 bg-gradient-to-br from-[var(--md-sys-color-primary-container)] to-[var(--md-sys-color-tertiary-container)]">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h2 className="md-typescale-title-large text-[var(--md-sys-color-on-primary-container)] mb-1">
                스터디 모임
              </h2>
              <p className="md-typescale-body-medium text-[var(--md-sys-color-on-primary-container)] opacity-90">
                강남역 1번 출구
              </p>
            </div>
            <div className="text-right">
              <div className="md-typescale-headline-small text-[var(--md-sys-color-on-primary-container)]">
                18:00
              </div>
              <div className="md-typescale-body-small text-[var(--md-sys-color-on-primary-container)] opacity-90">
                1시간 전
              </div>
            </div>
          </div>
          
          <div className="flex items-center gap-2">
            <div className="flex-1 h-2 bg-white bg-opacity-30 rounded-full overflow-hidden">
              <div className="h-full bg-white" style={{ width: '25%' }} />
            </div>
            <span className="md-typescale-label-medium text-[var(--md-sys-color-on-primary-container)]">
              1/4 도착
            </span>
          </div>
        </MaterialCard>
        
        {/* My Status */}
        <div>
          <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] mb-4 px-2">
            내 상태
          </h3>
          
          <div className="grid grid-cols-2 gap-4">
            <MaterialCard variant="filled" className="p-4">
              <div className="flex items-center gap-3">
                <div className="w-12 h-12 rounded-full bg-[var(--md-sys-color-success)] bg-opacity-20 flex items-center justify-center">
                  <Navigation className="w-6 h-6 text-[var(--md-sys-color-success)]" />
                </div>
                <div>
                  <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                    도착 예정
                  </div>
                  <div className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
                    도착
                  </div>
                </div>
              </div>
            </MaterialCard>
            
            <MaterialCard variant="filled" className="p-4">
              <div className="flex items-center gap-3">
                <div className="w-12 h-12 rounded-full bg-[var(--md-sys-color-tertiary-container)] flex items-center justify-center">
                  <Heart className="w-6 h-6 text-[var(--md-sys-color-on-tertiary-container)]" />
                </div>
                <div>
                  <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                    심박수
                  </div>
                  <div className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
                    72 bpm
                  </div>
                </div>
              </div>
            </MaterialCard>
          </div>
        </div>
        
        {/* Watch Integration */}
        <MaterialCard variant="elevated" className="p-5">
          <div className="flex items-center justify-between mb-4">
            <div className="flex items-center gap-3">
              <div className="w-12 h-12 rounded-full bg-[var(--md-sys-color-primary-container)] flex items-center justify-center">
                <Watch className="w-6 h-6 text-[var(--md-sys-color-on-primary-container)]" />
              </div>
              <div>
                <div className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
                  워치 연동
                </div>
                <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                  실시간 데이터 수집 중
                </div>
              </div>
            </div>
            <div className="w-3 h-3 rounded-full bg-[var(--md-sys-color-success)] animate-pulse" />
          </div>
          
          <div className="grid grid-cols-3 gap-3">
            <div className="text-center p-3 rounded-lg bg-[var(--md-sys-color-surface-container-highest)]">
              <Activity className="w-5 h-5 text-[var(--md-sys-color-primary)] mx-auto mb-1" />
              <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                활동량
              </div>
              <div className="md-typescale-label-large text-[var(--md-sys-color-on-surface)]">
                활발
              </div>
            </div>
            
            <div className="text-center p-3 rounded-lg bg-[var(--md-sys-color-surface-container-highest)]">
              <Navigation className="w-5 h-5 text-[var(--md-sys-color-primary)] mx-auto mb-1" />
              <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                이동 중
              </div>
              <div className="md-typescale-label-large text-[var(--md-sys-color-on-surface)]">
                도보
              </div>
            </div>
            
            <div className="text-center p-3 rounded-lg bg-[var(--md-sys-color-surface-container-highest)]">
              <Zap className="w-5 h-5 text-[var(--md-sys-color-primary)] mx-auto mb-1" />
              <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                집중도
              </div>
              <div className="md-typescale-label-large text-[var(--md-sys-color-on-surface)]">
                85%
              </div>
            </div>
          </div>
        </MaterialCard>
        
        {/* Team Members Status */}
        <div>
          <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] mb-4 px-2">
            팀원 현황
          </h3>
          
          <div className="space-y-3">
            {teamMembers.map((member, idx) => (
              <MaterialCard key={idx} variant="outlined" className="p-4">
                <div className="flex items-center gap-4">
                  <div className="w-12 h-12 rounded-full bg-gradient-to-br from-[var(--md-sys-color-primary)] to-[var(--md-sys-color-secondary)] flex items-center justify-center">
                    <span className="text-lg text-white">{member.name.charAt(0)}</span>
                  </div>
                  
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-1">
                      <span className="md-typescale-title-small text-[var(--md-sys-color-on-surface)]">
                        {member.name}
                      </span>
                      <div className={`px-2 py-0.5 rounded-full md-typescale-label-small ${
                        member.status === 'ready'
                          ? 'bg-[var(--md-sys-color-success)] bg-opacity-20 text-[var(--md-sys-color-success)]'
                          : member.status === 'moving'
                          ? 'bg-[var(--md-sys-color-warning)] bg-opacity-20 text-[var(--md-sys-color-warning)]'
                          : 'bg-[var(--md-sys-color-surface-variant)] text-[var(--md-sys-color-on-surface-variant)]'
                      }`}>
                        {member.status === 'ready' ? '도착' : member.status === 'moving' ? '이동 중' : '준비 중'}
                      </div>
                    </div>
                    
                    <div className="flex items-center gap-3 text-[var(--md-sys-color-on-surface-variant)]">
                      <div className="flex items-center gap-1">
                        <Navigation className="w-3 h-3" />
                        <span className="md-typescale-body-small">{member.distance}</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <Heart className="w-3 h-3" />
                        <span className="md-typescale-body-small">{member.heartRate} bpm</span>
                      </div>
                    </div>
                  </div>
                  
                  <div className="text-right">
                    <div className="md-typescale-label-large text-[var(--md-sys-color-primary)]">
                      {member.eta}
                    </div>
                  </div>
                </div>
              </MaterialCard>
            ))}
          </div>
        </div>
        
        {/* Ranking */}
        <MaterialCard variant="elevated" className="p-5">
          <h4 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)] mb-4">
            도착 순위 (실시간)
          </h4>
          
          <div className="space-y-3">
            {[
              { rank: 1, name: '김철수', reward: '+50P', emoji: '🥇' },
              { rank: 2, name: '이민수', reward: '+30P', emoji: '🥈' },
              { rank: 3, name: '박영희', reward: '+20P', emoji: '🥉' },
              { rank: 4, name: '정수진', reward: '-10P', emoji: '😢' },
            ].map((item) => (
              <div key={item.rank} className="flex items-center gap-3">
                <span className="text-2xl">{item.emoji}</span>
                <div className="flex-1">
                  <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface)]">
                    {item.name}
                  </span>
                </div>
                <span className={`md-typescale-label-large ${
                  item.rank <= 3 
                    ? 'text-[var(--md-sys-color-success)]'
                    : 'text-[var(--md-sys-color-error)]'
                }`}>
                  {item.reward}
                </span>
              </div>
            ))}
          </div>
        </MaterialCard>
        
        {/* Watch Tap Authentication */}
        <MaterialCard variant="filled" className="p-5 bg-gradient-to-br from-[var(--md-sys-color-secondary-container)] to-[var(--md-sys-color-primary-container)]">
          <div className="text-center mb-4">
            <div className="w-20 h-20 rounded-full bg-white bg-opacity-30 flex items-center justify-center mx-auto mb-3">
              <Users className="w-10 h-10 text-[var(--md-sys-color-on-primary-container)]" />
            </div>
            <h4 className="md-typescale-title-medium text-[var(--md-sys-color-on-primary-container)] mb-2">
              워치 탭 인증
            </h4>
            <p className="md-typescale-body-medium text-[var(--md-sys-color-on-primary-container)] opacity-90">
              팀원들과 워치를 접촉하여 모임을 시작하세요
            </p>
          </div>
          
          <MaterialButton variant="elevated" fullWidth className="h-12">
            <CheckCircle className="w-5 h-5 mr-2" />
            NFC 인증 시작
          </MaterialButton>
        </MaterialCard>
      </div>
    </div>
  );
}
