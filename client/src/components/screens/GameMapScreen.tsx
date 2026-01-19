import React from 'react';
import { MaterialCard } from '../MaterialCard';
import { MaterialButton } from '../MaterialButton';
import { MapPin, Radio, Users, AlertCircle, Navigation, Clock, Zap, Shield } from 'lucide-react';

export function GameMapScreen() {
  const [gameTime, setGameTime] = React.useState(1245); // seconds
  const policeNearby = true;
  const teamStatus = {
    police: { total: 3, active: 3 },
    thief: { total: 7, active: 5, captured: 2 },
  };
  
  const formatTime = (seconds: number) => {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  };
  
  return (
    <div className="min-h-screen bg-[var(--md-sys-color-background)] relative">
      {/* Map Area (Placeholder) */}
      <div className="absolute inset-0 bg-gradient-to-br from-[var(--md-sys-color-surface-container)] to-[var(--md-sys-color-surface-container-high)]">
        {/* This would be replaced with actual map integration */}
        <div className="absolute inset-0 flex items-center justify-center">
          <div className="text-center">
            <MapPin className="w-16 h-16 text-[var(--md-sys-color-outline)] mx-auto mb-4" />
            <p className="md-typescale-body-large text-[var(--md-sys-color-on-surface-variant)]">
              GPS 맵 영역
            </p>
          </div>
        </div>
        
        {/* Player Markers (Example) */}
        <div className="absolute top-1/3 left-1/2 -translate-x-1/2 -translate-y-1/2">
          <div className="relative">
            <div className="w-12 h-12 rounded-full bg-[var(--game-color-police)] flex items-center justify-center md-elevation-3 animate-pulse">
              <span className="text-xl">👮</span>
            </div>
            <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-32 h-32 rounded-full border-2 border-[var(--game-color-police)] opacity-30 animate-ping" />
          </div>
        </div>
        
        {/* Thief Markers */}
        <div className="absolute top-2/3 left-1/3">
          <div className="w-10 h-10 rounded-full bg-[var(--game-color-thief)] flex items-center justify-center md-elevation-2">
            <span className="text-lg">🦹</span>
          </div>
        </div>
        
        {/* Prison Zone */}
        <div className="absolute bottom-32 right-8">
          <div className="w-20 h-20 rounded-2xl bg-[var(--md-sys-color-surface)] bg-opacity-80 md-elevation-2 flex items-center justify-center border-2 border-dashed border-[var(--md-sys-color-outline)]">
            <div className="text-center">
              <span className="text-2xl">🔒</span>
              <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface)]">
                감옥
              </div>
            </div>
          </div>
        </div>
      </div>
      
      {/* Top HUD */}
      <div className="absolute top-0 left-0 right-0 p-4 space-y-3">
        {/* Game Timer & Status */}
        <div className="flex gap-3">
          <MaterialCard variant="elevated" className="flex-1 p-3">
            <div className="flex items-center gap-2">
              <Clock className="w-5 h-5 text-[var(--md-sys-color-primary)]" />
              <div>
                <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                  남은 시간
                </div>
                <div className="md-typescale-title-large text-[var(--md-sys-color-on-surface)]">
                  {formatTime(gameTime)}
                </div>
              </div>
            </div>
          </MaterialCard>
          
          <MaterialCard variant="elevated" className="p-3">
            <button className="w-10 h-10 rounded-full bg-[var(--md-sys-color-primary-container)] flex items-center justify-center">
              <Navigation className="w-5 h-5 text-[var(--md-sys-color-on-primary-container)]" />
            </button>
          </MaterialCard>
        </div>
        
        {/* Police Proximity Alert */}
        {policeNearby && (
          <MaterialCard variant="elevated" className="p-4 bg-[var(--md-sys-color-error-container)] animate-pulse">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-full bg-[var(--md-sys-color-error)] flex items-center justify-center">
                <AlertCircle className="w-6 h-6 text-white" />
              </div>
              <div className="flex-1">
                <div className="md-typescale-title-small text-[var(--md-sys-color-on-error-container)]">
                  경찰 접근 중! (뚜뚜)
                </div>
                <div className="md-typescale-body-small text-[var(--md-sys-color-on-error-container)] opacity-90">
                  약 50m 이내 경찰 감지
                </div>
              </div>
              <Zap className="w-6 h-6 text-[var(--md-sys-color-error)]" />
            </div>
          </MaterialCard>
        )}
      </div>
      
      {/* Role Badge */}
      <div className="absolute top-40 left-4">
        <MaterialCard variant="elevated" className="p-3 bg-[var(--game-color-thief)]">
          <div className="flex items-center gap-2">
            <span className="text-2xl">🦹</span>
            <div>
              <div className="md-typescale-label-small text-white opacity-90">
                내 역할
              </div>
              <div className="md-typescale-title-medium text-white">
                도둑
              </div>
            </div>
          </div>
        </MaterialCard>
      </div>
      
      {/* Team Status */}
      <div className="absolute top-40 right-4 space-y-2">
        <MaterialCard variant="elevated" className="p-3 min-w-[120px]">
          <div className="flex items-center justify-between mb-2">
            <span className="text-lg">👮</span>
            <span className="md-typescale-label-large text-[var(--game-color-police)]">
              {teamStatus.police.active}/{teamStatus.police.total}
            </span>
          </div>
          <div className="w-full h-1.5 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
            <div 
              className="h-full bg-[var(--game-color-police)]"
              style={{ width: `${(teamStatus.police.active / teamStatus.police.total) * 100}%` }}
            />
          </div>
        </MaterialCard>
        
        <MaterialCard variant="elevated" className="p-3 min-w-[120px]">
          <div className="flex items-center justify-between mb-2">
            <span className="text-lg">🦹</span>
            <span className="md-typescale-label-large text-[var(--game-color-thief)]">
              {teamStatus.thief.active}/{teamStatus.thief.total}
            </span>
          </div>
          <div className="w-full h-1.5 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
            <div 
              className="h-full bg-[var(--game-color-thief)]"
              style={{ width: `${(teamStatus.thief.active / teamStatus.thief.total) * 100}%` }}
            />
          </div>
        </MaterialCard>
      </div>
      
      {/* Bottom Controls */}
      <div className="absolute bottom-0 left-0 right-0 p-4 space-y-3">
        {/* Team Communication */}
        <MaterialCard variant="elevated" className="p-4">
          <div className="flex items-center justify-between mb-3">
            <div className="flex items-center gap-2">
              <Radio className="w-5 h-5 text-[var(--md-sys-color-primary)]" />
              <span className="md-typescale-title-small text-[var(--md-sys-color-on-surface)]">
                팀 무전
              </span>
            </div>
            <div className="w-2 h-2 rounded-full bg-[var(--md-sys-color-success)] animate-pulse" />
          </div>
          
          <div className="flex gap-2">
            <MaterialButton variant="tonal" className="flex-1">
              <Users className="w-4 h-4 mr-2" />
              팀원 위치
            </MaterialButton>
            <MaterialButton variant="tonal" className="flex-1">
              <Radio className="w-4 h-4 mr-2" />
              음성 통화
            </MaterialButton>
          </div>
        </MaterialCard>
        
        {/* Main Action Buttons */}
        <div className="grid grid-cols-2 gap-3">
          <MaterialButton variant="elevated" className="h-16 flex-col">
            <Shield className="w-6 h-6 mb-1" />
            <span>탈옥 시도</span>
          </MaterialButton>
          <MaterialButton variant="filled" className="h-16 flex-col bg-[var(--game-color-thief)]">
            <Zap className="w-6 h-6 mb-1" />
            <span>NFC 태그</span>
          </MaterialButton>
        </div>
        
        {/* Geofencing Warning */}
        <MaterialCard variant="outlined" className="p-3 border-[var(--md-sys-color-warning)]">
          <div className="flex items-center gap-2">
            <AlertCircle className="w-4 h-4 text-[var(--md-sys-color-warning)]" />
            <span className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
              게임 구역을 벗어나지 마세요
            </span>
          </div>
        </MaterialCard>
      </div>
    </div>
  );
}
