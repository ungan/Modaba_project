import React from 'react';
import { MaterialTopAppBar } from '../MaterialTopAppBar';
import { MaterialCard } from '../MaterialCard';
import { MaterialButton } from '../MaterialButton';
import { MapPin, Clock, Users, Zap, Brain, Settings } from 'lucide-react';

export function CreateRoomScreen() {
  return (
    <div className="min-h-screen bg-[var(--md-sys-color-background)]">
      <MaterialTopAppBar 
        title="방 만들기"
        onBack={() => {}}
      />
      
      <div className="px-4 py-6 space-y-6 pb-24">
        {/* Room Title */}
        <div>
          <label className="md-typescale-label-large text-[var(--md-sys-color-on-surface)] block mb-2 px-2">
            방 제목
          </label>
          <input
            type="text"
            placeholder="게임 방 이름을 입력하세요"
            className="w-full px-4 py-4 rounded-xl bg-[var(--md-sys-color-surface-container-highest)] text-[var(--md-sys-color-on-surface)] md-typescale-body-large outline-none border-2 border-transparent focus:border-[var(--md-sys-color-primary)] transition-colors"
          />
        </div>
        
        {/* Game Mode Selection */}
        <div>
          <label className="md-typescale-label-large text-[var(--md-sys-color-on-surface)] block mb-3 px-2">
            게임 모드
          </label>
          <div className="grid grid-cols-2 gap-4">
            <MaterialCard variant="outlined" className="p-5 cursor-pointer hover:border-[var(--md-sys-color-primary)] transition-all">
              <div className="w-12 h-12 rounded-full bg-[var(--game-color-police-light)] flex items-center justify-center mb-3">
                <Zap className="w-6 h-6 text-[var(--game-color-police)]" />
              </div>
              <h4 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)] mb-2">
                경도 모드
              </h4>
              <p className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                빠른 템포의 액션 게임
              </p>
            </MaterialCard>
            
            <MaterialCard variant="filled" className="p-5 cursor-pointer border-2 border-[var(--md-sys-color-primary)]">
              <div className="w-12 h-12 rounded-full bg-[var(--md-sys-color-tertiary-container)] flex items-center justify-center mb-3">
                <Brain className="w-6 h-6 text-[var(--md-sys-color-on-tertiary-container)]" />
              </div>
              <h4 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)] mb-2">
                집중 모드
              </h4>
              <p className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                전략과 학습 중심
              </p>
            </MaterialCard>
          </div>
        </div>
        
        {/* Location & Time */}
        <div className="grid grid-cols-1 gap-4">
          <div>
            <label className="md-typescale-label-large text-[var(--md-sys-color-on-surface)] block mb-2 px-2">
              게임 장소
            </label>
            <MaterialCard variant="outlined" className="p-4 cursor-pointer">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-full bg-[var(--md-sys-color-tertiary-container)] flex items-center justify-center">
                  <MapPin className="w-5 h-5 text-[var(--md-sys-color-on-tertiary-container)]" />
                </div>
                <div className="flex-1">
                  <div className="md-typescale-body-medium text-[var(--md-sys-color-on-surface)]">
                    강남역 1번 출구
                  </div>
                  <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                    반경 1km 설정
                  </div>
                </div>
                <button className="md-typescale-label-medium text-[var(--md-sys-color-primary)]">
                  변경
                </button>
              </div>
            </MaterialCard>
          </div>
          
          <div>
            <label className="md-typescale-label-large text-[var(--md-sys-color-on-surface)] block mb-2 px-2">
              시작 시간
            </label>
            <MaterialCard variant="outlined" className="p-4 cursor-pointer">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-full bg-[var(--md-sys-color-secondary-container)] flex items-center justify-center">
                  <Clock className="w-5 h-5 text-[var(--md-sys-color-on-secondary-container)]" />
                </div>
                <div className="flex-1">
                  <div className="md-typescale-body-medium text-[var(--md-sys-color-on-surface)]">
                    오후 7:00
                  </div>
                  <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                    2024.01.15 (수)
                  </div>
                </div>
                <button className="md-typescale-label-medium text-[var(--md-sys-color-primary)]">
                  변경
                </button>
              </div>
            </MaterialCard>
          </div>
        </div>
        
        {/* Player Settings */}
        <div>
          <label className="md-typescale-label-large text-[var(--md-sys-color-on-surface)] block mb-3 px-2">
            인원 설정
          </label>
          <MaterialCard variant="filled" className="p-5">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-3">
                <Users className="w-5 h-5 text-[var(--md-sys-color-on-surface-variant)]" />
                <span className="md-typescale-body-large text-[var(--md-sys-color-on-surface)]">
                  최대 인원
                </span>
              </div>
              <div className="flex items-center gap-3">
                <button className="w-10 h-10 rounded-full bg-[var(--md-sys-color-surface-container-highest)] flex items-center justify-center md-typescale-title-medium">
                  -
                </button>
                <span className="md-typescale-headline-small text-[var(--md-sys-color-primary)] w-12 text-center">
                  10
                </span>
                <button className="w-10 h-10 rounded-full bg-[var(--md-sys-color-surface-container-highest)] flex items-center justify-center md-typescale-title-medium">
                  +
                </button>
              </div>
            </div>
            
            <div className="pt-4 border-t border-[var(--md-sys-color-outline-variant)]">
              <div className="flex items-center justify-between mb-2">
                <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
                  경찰 비율
                </span>
                <span className="md-typescale-label-large text-[var(--md-sys-color-on-surface)]">
                  30%
                </span>
              </div>
              <input
                type="range"
                min="20"
                max="50"
                defaultValue="30"
                className="w-full h-2 rounded-full appearance-none bg-[var(--md-sys-color-surface-variant)]"
                style={{
                  background: `linear-gradient(to right, var(--md-sys-color-primary) 0%, var(--md-sys-color-primary) 30%, var(--md-sys-color-surface-variant) 30%, var(--md-sys-color-surface-variant) 100%)`
                }}
              />
            </div>
          </MaterialCard>
        </div>
        
        {/* Role Assignment */}
        <div>
          <label className="md-typescale-label-large text-[var(--md-sys-color-on-surface)] block mb-3 px-2">
            역할 배분 방식
          </label>
          <div className="space-y-3">
            <MaterialCard variant="filled" className="p-4 cursor-pointer border-2 border-[var(--md-sys-color-primary)]">
              <div className="flex items-center gap-3">
                <div className="w-5 h-5 rounded-full border-2 border-[var(--md-sys-color-primary)] flex items-center justify-center">
                  <div className="w-3 h-3 rounded-full bg-[var(--md-sys-color-primary)]" />
                </div>
                <div className="flex-1">
                  <div className="md-typescale-body-large text-[var(--md-sys-color-on-surface)]">
                    랜덤 배분
                  </div>
                  <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                    자동으로 역할을 배정합니다
                  </div>
                </div>
              </div>
            </MaterialCard>
            
            <MaterialCard variant="outlined" className="p-4 cursor-pointer">
              <div className="flex items-center gap-3">
                <div className="w-5 h-5 rounded-full border-2 border-[var(--md-sys-color-outline)]" />
                <div className="flex-1">
                  <div className="md-typescale-body-large text-[var(--md-sys-color-on-surface)]">
                    선택권 부여
                  </div>
                  <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                    플레이어가 역할을 선택합니다
                  </div>
                </div>
              </div>
            </MaterialCard>
          </div>
        </div>
        
        {/* MMR Range */}
        <div>
          <label className="md-typescale-label-large text-[var(--md-sys-color-on-surface)] block mb-3 px-2">
            MMR 제한
          </label>
          <MaterialCard variant="filled" className="p-5">
            <div className="flex items-center justify-between mb-3">
              <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
                MMR 범위
              </span>
              <span className="md-typescale-label-large text-[var(--md-sys-color-primary)]">
                1500 - 2000
              </span>
            </div>
            <div className="flex items-center gap-2">
              <input
                type="checkbox"
                className="w-5 h-5 rounded accent-[var(--md-sys-color-primary)]"
              />
              <span className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                모든 레벨 허용
              </span>
            </div>
          </MaterialCard>
        </div>
        
        {/* Advanced Settings */}
        <MaterialCard variant="outlined" className="p-4 cursor-pointer">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <Settings className="w-5 h-5 text-[var(--md-sys-color-on-surface-variant)]" />
              <span className="md-typescale-body-large text-[var(--md-sys-color-on-surface)]">
                고급 설정
              </span>
            </div>
            <span className="md-typescale-label-medium text-[var(--md-sys-color-primary)]">
              더보기
            </span>
          </div>
        </MaterialCard>
      </div>
      
      {/* Bottom Action */}
      <div className="fixed bottom-0 left-0 right-0 bg-[var(--md-sys-color-surface)] p-4 border-t border-[var(--md-sys-color-outline-variant)]">
        <MaterialButton variant="filled" fullWidth className="h-14">
          방 만들기
        </MaterialButton>
      </div>
    </div>
  );
}
