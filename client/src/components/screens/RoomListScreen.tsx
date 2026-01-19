import React from 'react';
import { MaterialTopAppBar } from '../MaterialTopAppBar';
import { MaterialCard } from '../MaterialCard';
import { MaterialFAB } from '../MaterialFAB';
import { Plus, MapPin, Clock, Users, Zap, Brain, Filter } from 'lucide-react';

export function RoomListScreen() {
  const rooms = [
    {
      id: 1,
      title: '강남역 근처 경도 게임',
      mode: '경도 모드',
      location: '강남역 1km 반경',
      time: '오후 7:00',
      players: { current: 6, max: 10 },
      host: '김철수',
      mmr: '1500-2000',
      distance: '0.8km',
    },
    {
      id: 2,
      title: '홍대 집중 모임',
      mode: '집중 모드',
      location: '홍대입구역 500m',
      time: '오후 8:30',
      players: { current: 4, max: 8 },
      host: '박영희',
      mmr: '1000-1500',
      distance: '2.5km',
    },
    {
      id: 3,
      title: '신촌 초보 환영',
      mode: '경도 모드',
      location: '신촌역 주변',
      time: '오후 6:00',
      players: { current: 8, max: 12 },
      host: '이민수',
      mmr: '500-1000',
      distance: '1.2km',
    },
  ];
  
  return (
    <div className="min-h-[780px] bg-[var(--md-sys-color-background)] pb-24">
      <MaterialTopAppBar 
        title="게임 방 찾기"
        actions={
          <button className="w-10 h-10 flex items-center justify-center rounded-full hover:bg-[var(--md-sys-color-on-surface)] hover:bg-opacity-10">
            <Filter className="w-5 h-5 text-[var(--md-sys-color-on-surface)]" />
          </button>
        }
      />
      
      <div className="px-3 py-4 space-y-4">
        {/* Quick Match */}
        <MaterialCard variant="elevated" className="p-4 bg-gradient-to-br from-[var(--md-sys-color-primary-container)] to-[var(--md-sys-color-secondary-container)]">
          <div className="flex items-center gap-3 mb-3">
            <div className="w-12 h-12 rounded-full bg-white bg-opacity-30 flex items-center justify-center">
              <Zap className="w-6 h-6 text-[var(--md-sys-color-on-primary-container)]" />
            </div>
            <div>
              <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-primary-container)] mb-0.5">
                빠른 매칭
              </h3>
              <p className="md-typescale-body-small text-[var(--md-sys-color-on-primary-container)] opacity-90">
                MMR 기반 자동 매칭
              </p>
            </div>
          </div>
          <button className="w-full bg-[var(--md-sys-color-primary)] text-[var(--md-sys-color-on-primary)] py-2.5 rounded-full md-typescale-label-large hover:md-elevation-2 transition-all">
            매칭 시작
          </button>
        </MaterialCard>
        
        {/* Filters Chips */}
        <div className="flex gap-2 overflow-x-auto pb-2 scrollbar-hide">
          {[
            { label: '내 주변', icon: <MapPin className="w-4 h-4" /> },
            { label: '경도 모드', icon: <Zap className="w-4 h-4" /> },
            { label: '집중 모드', icon: <Brain className="w-4 h-4" /> },
            { label: '초보 환영', icon: <Users className="w-4 h-4" /> },
          ].map((chip, idx) => (
            <button
              key={idx}
              className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg md-typescale-label-medium whitespace-nowrap transition-all ${
                idx === 0
                  ? 'bg-[var(--md-sys-color-secondary-container)] text-[var(--md-sys-color-on-secondary-container)]'
                  : 'bg-[var(--md-sys-color-surface-container-high)] text-[var(--md-sys-color-on-surface-variant)] hover:bg-[var(--md-sys-color-surface-container-highest)]'
              }`}
            >
              {chip.icon}
              {chip.label}
            </button>
          ))}
        </div>
        
        {/* Room List */}
        <div>
          <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)] mb-3 px-1">
            내 주변 방 ({rooms.length})
          </h3>
          
          <div className="space-y-3">
            {rooms.map((room) => (
              <MaterialCard key={room.id} variant="outlined" className="p-3.5 hover:md-elevation-1 transition-all cursor-pointer">
                {/* Header */}
                <div className="flex items-start justify-between mb-3">
                  <div className="flex-1 pr-2">
                    <h4 className="md-typescale-title-small text-[var(--md-sys-color-on-surface)] mb-1.5 leading-tight">
                      {room.title}
                    </h4>
                    <div className="flex items-center gap-2 mb-1.5">
                      <span className={`px-2.5 py-0.5 rounded-full md-typescale-label-small ${
                        room.mode === '경도 모드'
                          ? 'bg-[var(--game-color-police-light)] text-[var(--game-color-police)]'
                          : 'bg-[var(--md-sys-color-tertiary-container)] text-[var(--md-sys-color-on-tertiary-container)]'
                      }`}>
                        {room.mode}
                      </span>
                      <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                        MMR {room.mmr}
                      </span>
                    </div>
                  </div>
                  
                  {/* Distance Badge */}
                  <div className="flex items-center gap-1 px-2 py-1 rounded-lg bg-[var(--md-sys-color-surface-variant)]">
                    <MapPin className="w-3 h-3 text-[var(--md-sys-color-on-surface-variant)]" />
                    <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                      {room.distance}
                    </span>
                  </div>
                </div>
                
                {/* Info Grid */}
                <div className="grid grid-cols-2 gap-2 mb-3">
                  <div className="flex items-center gap-1.5">
                    <MapPin className="w-3.5 h-3.5 text-[var(--md-sys-color-tertiary)]" />
                    <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)] truncate">
                      {room.location}
                    </span>
                  </div>
                  <div className="flex items-center gap-1.5">
                    <Clock className="w-3.5 h-3.5 text-[var(--md-sys-color-tertiary)]" />
                    <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                      {room.time}
                    </span>
                  </div>
                </div>
                
                {/* Footer */}
                <div className="flex items-center justify-between pt-2.5 border-t border-[var(--md-sys-color-outline-variant)]">
                  <div className="flex items-center gap-2">
                    <div className="w-7 h-7 rounded-full bg-gradient-to-br from-[var(--md-sys-color-primary)] to-[var(--md-sys-color-secondary)] flex items-center justify-center">
                      <span className="text-xs text-white">{room.host.charAt(0)}</span>
                    </div>
                    <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                      {room.host}
                    </span>
                  </div>
                  
                  <div className="flex items-center gap-1.5">
                    <Users className="w-4 h-4 text-[var(--md-sys-color-primary)]" />
                    <span className="md-typescale-label-medium text-[var(--md-sys-color-primary)]">
                      {room.players.current}/{room.players.max}
                    </span>
                  </div>
                </div>
              </MaterialCard>
            ))}
          </div>
        </div>
      </div>
      
      {/* FAB for Creating Room */}
      <div className="fixed bottom-20 right-3">
        <MaterialFAB 
          icon={<Plus className="w-6 h-6" />}
          label="방 만들기"
          extended
          variant="primary"
        />
      </div>
    </div>
  );
}