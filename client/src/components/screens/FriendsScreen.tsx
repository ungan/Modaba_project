import React from 'react';
import { MaterialTopAppBar } from '../MaterialTopAppBar';
import { MaterialCard } from '../MaterialCard';
import { MaterialButton } from '../MaterialButton';
import { MaterialFAB } from '../MaterialFAB';
import { UserPlus, Search, Users, MapPin } from 'lucide-react';

export function FriendsScreen() {
  const friends = [
    { name: '김영희', nickname: '스피드런너', status: 'online', level: 18, distance: '0.5km' },
    { name: '박민수', nickname: '전략가', status: 'in-game', level: 22, distance: '1.2km' },
    { name: '이지은', nickname: '도망자', status: 'offline', level: 14, distance: '3.5km' },
    { name: '최동욱', nickname: '검거왕', status: 'online', level: 20, distance: '0.8km' },
  ];
  
  return (
    <div className="min-h-screen bg-[var(--md-sys-color-background)] pb-24">
      <MaterialTopAppBar 
        title="친구" 
        actions={
          <button className="w-10 h-10 flex items-center justify-center rounded-full hover:bg-[var(--md-sys-color-on-surface)] hover:bg-opacity-10">
            <Search className="w-5 h-5 text-[var(--md-sys-color-on-surface)]" />
          </button>
        }
      />
      
      <div className="px-4 py-6 space-y-6">
        {/* Friend Stats */}
        <div className="grid grid-cols-2 gap-4">
          <MaterialCard variant="filled" className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-12 h-12 rounded-full bg-[var(--md-sys-color-primary-container)] flex items-center justify-center">
                <Users className="w-6 h-6 text-[var(--md-sys-color-on-primary-container)]" />
              </div>
              <div>
                <div className="md-typescale-headline-small text-[var(--md-sys-color-on-surface)]">
                  24
                </div>
                <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                  전체 친구
                </div>
              </div>
            </div>
          </MaterialCard>
          
          <MaterialCard variant="filled" className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-12 h-12 rounded-full bg-[var(--md-sys-color-success)] bg-opacity-20 flex items-center justify-center">
                <div className="w-3 h-3 rounded-full bg-[var(--md-sys-color-success)]" />
              </div>
              <div>
                <div className="md-typescale-headline-small text-[var(--md-sys-color-on-surface)]">
                  8
                </div>
                <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                  온라인
                </div>
              </div>
            </div>
          </MaterialCard>
        </div>
        
        {/* Nearby Friends */}
        <div>
          <div className="flex items-center gap-2 mb-4 px-2">
            <MapPin className="w-5 h-5 text-[var(--md-sys-color-primary)]" />
            <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)]">
              근처 친구
            </h3>
          </div>
          
          <MaterialCard variant="elevated" className="p-4">
            <p className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)] text-center py-2">
              GPS 기반으로 내 주변 친구를 표시합니다
            </p>
          </MaterialCard>
        </div>
        
        {/* Friends List */}
        <div>
          <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] mb-4 px-2">
            친구 목록
          </h3>
          
          <div className="space-y-3">
            {friends.map((friend, idx) => (
              <MaterialCard key={idx} variant="outlined" className="p-4">
                <div className="flex items-center gap-4">
                  {/* Avatar with Status */}
                  <div className="relative">
                    <div className="w-14 h-14 rounded-full bg-gradient-to-br from-[var(--md-sys-color-primary)] to-[var(--md-sys-color-secondary)] flex items-center justify-center">
                      <span className="text-xl text-white">
                        {friend.name.charAt(0)}
                      </span>
                    </div>
                    <div className={`absolute bottom-0 right-0 w-4 h-4 rounded-full border-2 border-white ${
                      friend.status === 'online' 
                        ? 'bg-[var(--md-sys-color-success)]'
                        : friend.status === 'in-game'
                        ? 'bg-[var(--md-sys-color-warning)]'
                        : 'bg-[var(--md-sys-color-outline)]'
                    }`} />
                  </div>
                  
                  {/* Friend Info */}
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-1">
                      <span className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
                        {friend.nickname}
                      </span>
                      <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                        Lv.{friend.level}
                      </span>
                    </div>
                    <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                      {friend.name}
                    </div>
                    <div className="flex items-center gap-1 mt-1">
                      <MapPin className="w-3 h-3 text-[var(--md-sys-color-tertiary)]" />
                      <span className="md-typescale-label-small text-[var(--md-sys-color-tertiary)]">
                        {friend.distance}
                      </span>
                    </div>
                  </div>
                  
                  {/* Status Badge */}
                  <div className={`px-3 py-1 rounded-full md-typescale-label-small ${
                    friend.status === 'online'
                      ? 'bg-[var(--md-sys-color-success)] bg-opacity-20 text-[var(--md-sys-color-success)]'
                      : friend.status === 'in-game'
                      ? 'bg-[var(--md-sys-color-warning)] bg-opacity-20 text-[var(--md-sys-color-warning)]'
                      : 'bg-[var(--md-sys-color-surface-variant)] text-[var(--md-sys-color-on-surface-variant)]'
                  }`}>
                    {friend.status === 'online' ? '온라인' : friend.status === 'in-game' ? '게임 중' : '오프라인'}
                  </div>
                </div>
                
                {/* Action Buttons */}
                {friend.status !== 'offline' && (
                  <div className="flex gap-2 mt-4">
                    <MaterialButton variant="tonal" className="flex-1">
                      프로필
                    </MaterialButton>
                    <MaterialButton variant="filled" className="flex-1">
                      초대하기
                    </MaterialButton>
                  </div>
                )}
              </MaterialCard>
            ))}
          </div>
        </div>
        
        {/* Friend Requests */}
        <div>
          <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] mb-4 px-2">
            친구 요청
          </h3>
          
          <MaterialCard variant="outlined" className="p-4">
            <div className="flex items-center gap-4">
              <div className="w-14 h-14 rounded-full bg-gradient-to-br from-[var(--md-sys-color-tertiary)] to-[var(--md-sys-color-primary)] flex items-center justify-center">
                <span className="text-xl text-white">정</span>
              </div>
              <div className="flex-1">
                <div className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)] mb-1">
                  정우성
                </div>
                <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                  함께 게임한 적이 있습니다
                </div>
              </div>
            </div>
            <div className="flex gap-2 mt-4">
              <MaterialButton variant="outlined" className="flex-1">
                거절
              </MaterialButton>
              <MaterialButton variant="filled" className="flex-1">
                수락
              </MaterialButton>
            </div>
          </MaterialCard>
        </div>
      </div>
      
      {/* FAB for Adding Friends */}
      <div className="fixed bottom-24 right-6">
        <MaterialFAB 
          icon={<UserPlus className="w-6 h-6" />}
          variant="primary"
        />
      </div>
    </div>
  );
}
