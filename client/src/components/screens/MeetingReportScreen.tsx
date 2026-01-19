import React from 'react';
import { MaterialTopAppBar } from '../MaterialTopAppBar';
import { MaterialCard } from '../MaterialCard';
import { MaterialButton } from '../MaterialButton';
import { Brain, Clock, TrendingUp, Award, Users, FileText, Download, Sparkles } from 'lucide-react';

export function MeetingReportScreen() {
  const meetingData = {
    title: '스터디 모임',
    date: '2024.01.15',
    duration: '2시간 30분',
    location: '강남역 스터디카페',
    participants: 4,
    avgConcentration: 78,
    totalTasks: 12,
    completedTasks: 10,
  };
  
  const participants = [
    { name: '김철수', concentration: 85, onTime: true, points: '+50' },
    { name: '박영희', concentration: 72, onTime: true, points: '+30' },
    { name: '이민수', concentration: 68, onTime: false, points: '-10' },
    { name: '정수진', concentration: 88, onTime: true, points: '+40' },
  ];
  
  return (
    <div className="min-h-screen bg-[var(--md-sys-color-background)] pb-24">
      <MaterialTopAppBar 
        title="AI 모임 리포트"
        onBack={() => {}}
        actions={
          <button className="w-10 h-10 flex items-center justify-center rounded-full hover:bg-[var(--md-sys-color-on-surface)] hover:bg-opacity-10">
            <Download className="w-5 h-5 text-[var(--md-sys-color-on-surface)]" />
          </button>
        }
      />
      
      <div className="px-4 py-6 space-y-6">
        {/* AI Generated Badge */}
        <MaterialCard variant="elevated" className="p-5 bg-gradient-to-br from-[var(--md-sys-color-tertiary-container)] to-[var(--md-sys-color-primary-container)]">
          <div className="flex items-center gap-3 mb-4">
            <div className="w-12 h-12 rounded-full bg-white bg-opacity-30 flex items-center justify-center">
              <Sparkles className="w-6 h-6 text-[var(--md-sys-color-on-primary-container)]" />
            </div>
            <div>
              <h2 className="md-typescale-title-large text-[var(--md-sys-color-on-primary-container)] mb-1">
                {meetingData.title}
              </h2>
              <p className="md-typescale-body-medium text-[var(--md-sys-color-on-primary-container)] opacity-90">
                AI가 분석한 모임 리포트
              </p>
            </div>
          </div>
          
          <div className="flex items-center justify-between">
            <div className="md-typescale-body-small text-[var(--md-sys-color-on-primary-container)] opacity-80">
              {meetingData.date} • {meetingData.duration}
            </div>
            <div className="px-3 py-1 rounded-full bg-white bg-opacity-30">
              <span className="md-typescale-label-small text-[var(--md-sys-color-on-primary-container)]">
                자동 생성됨
              </span>
            </div>
          </div>
        </MaterialCard>
        
        {/* Key Metrics */}
        <div className="grid grid-cols-2 gap-4">
          <MaterialCard variant="filled" className="p-4">
            <div className="flex items-center gap-3 mb-3">
              <div className="w-10 h-10 rounded-full bg-[var(--md-sys-color-primary-container)] flex items-center justify-center">
                <Brain className="w-5 h-5 text-[var(--md-sys-color-on-primary-container)]" />
              </div>
              <div>
                <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                  평균 집중도
                </div>
                <div className="md-typescale-headline-small text-[var(--md-sys-color-primary)]">
                  {meetingData.avgConcentration}%
                </div>
              </div>
            </div>
            <div className="w-full h-1.5 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
              <div 
                className="h-full bg-[var(--md-sys-color-primary)]"
                style={{ width: `${meetingData.avgConcentration}%` }}
              />
            </div>
          </MaterialCard>
          
          <MaterialCard variant="filled" className="p-4">
            <div className="flex items-center gap-3 mb-3">
              <div className="w-10 h-10 rounded-full bg-[var(--md-sys-color-success)] bg-opacity-20 flex items-center justify-center">
                <Award className="w-5 h-5 text-[var(--md-sys-color-success)]" />
              </div>
              <div>
                <div className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                  완료율
                </div>
                <div className="md-typescale-headline-small text-[var(--md-sys-color-success)]">
                  {Math.round((meetingData.completedTasks / meetingData.totalTasks) * 100)}%
                </div>
              </div>
            </div>
            <div className="w-full h-1.5 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
              <div 
                className="h-full bg-[var(--md-sys-color-success)]"
                style={{ width: `${(meetingData.completedTasks / meetingData.totalTasks) * 100}%` }}
              />
            </div>
          </MaterialCard>
        </div>
        
        {/* AI Summary */}
        <MaterialCard variant="elevated" className="p-5">
          <div className="flex items-center gap-3 mb-4">
            <FileText className="w-6 h-6 text-[var(--md-sys-color-primary)]" />
            <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
              AI 요약
            </h3>
          </div>
          
          <div className="space-y-3 md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
            <p>
              이번 모임은 <strong className="text-[var(--md-sys-color-on-surface)]">매우 생산적</strong>이었습니다. 
              전체 참여자의 평균 집중도는 78%로 지난 모임 대비 12% 상승했습니다.
            </p>
            <p>
              특히 <strong className="text-[var(--md-sys-color-on-surface)]">정수진</strong> 님이 
              88%의 높은 집중도를 보여주었으며, 전체 진행 시간의 95%를 적극적으로 참여했습니다.
            </p>
            <p>
              설정된 12개 과제 중 10개를 완료하여 
              <strong className="text-[var(--md-sys-color-on-surface)]"> 83%의 완료율</strong>을 달성했습니다. 
              다음 모임에서는 나머지 2개 과제를 우선적으로 진행하는 것을 추천합니다.
            </p>
          </div>
        </MaterialCard>
        
        {/* Concentration Timeline */}
        <div>
          <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] mb-4 px-2">
            집중도 타임라인
          </h3>
          
          <MaterialCard variant="outlined" className="p-5">
            {/* Simple timeline visualization */}
            <div className="space-y-4">
              {[
                { time: '19:00', level: 65, label: '시작' },
                { time: '19:30', level: 80, label: '집중' },
                { time: '20:00', level: 85, label: '최고점' },
                { time: '20:30', level: 70, label: '휴식' },
                { time: '21:00', level: 78, label: '마무리' },
              ].map((point, idx) => (
                <div key={idx} className="flex items-center gap-4">
                  <div className="w-16 md-typescale-label-medium text-[var(--md-sys-color-on-surface-variant)]">
                    {point.time}
                  </div>
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-1">
                      <div className="flex-1 h-2 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
                        <div 
                          className={`h-full ${
                            point.level >= 80 
                              ? 'bg-[var(--md-sys-color-success)]'
                              : point.level >= 70
                              ? 'bg-[var(--md-sys-color-primary)]'
                              : 'bg-[var(--md-sys-color-warning)]'
                          }`}
                          style={{ width: `${point.level}%` }}
                        />
                      </div>
                      <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface)]">
                        {point.level}%
                      </span>
                    </div>
                    <div className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                      {point.label}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </MaterialCard>
        </div>
        
        {/* Participant Performance */}
        <div>
          <h3 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] mb-4 px-2">
            참여자 성과
          </h3>
          
          <div className="space-y-3">
            {participants.map((participant, idx) => (
              <MaterialCard key={idx} variant="outlined" className="p-4">
                <div className="flex items-center gap-4">
                  <div className="w-12 h-12 rounded-full bg-gradient-to-br from-[var(--md-sys-color-primary)] to-[var(--md-sys-color-secondary)] flex items-center justify-center">
                    <span className="text-lg text-white">{participant.name.charAt(0)}</span>
                  </div>
                  
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-2">
                      <span className="md-typescale-title-small text-[var(--md-sys-color-on-surface)]">
                        {participant.name}
                      </span>
                      <div className={`px-2 py-0.5 rounded-full md-typescale-label-small ${
                        participant.onTime
                          ? 'bg-[var(--md-sys-color-success)] bg-opacity-20 text-[var(--md-sys-color-success)]'
                          : 'bg-[var(--md-sys-color-error)] bg-opacity-20 text-[var(--md-sys-color-error)]'
                      }`}>
                        {participant.onTime ? '정시 도착' : '지각'}
                      </div>
                    </div>
                    
                    <div className="flex items-center gap-2">
                      <Brain className="w-4 h-4 text-[var(--md-sys-color-tertiary)]" />
                      <div className="flex-1 h-1.5 bg-[var(--md-sys-color-surface-variant)] rounded-full overflow-hidden">
                        <div 
                          className="h-full bg-[var(--md-sys-color-tertiary)]"
                          style={{ width: `${participant.concentration}%` }}
                        />
                      </div>
                      <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
                        {participant.concentration}%
                      </span>
                    </div>
                  </div>
                  
                  <div className={`md-typescale-title-medium ${
                    participant.points.startsWith('+')
                      ? 'text-[var(--md-sys-color-success)]'
                      : 'text-[var(--md-sys-color-error)]'
                  }`}>
                    {participant.points}
                  </div>
                </div>
              </MaterialCard>
            ))}
          </div>
        </div>
        
        {/* Point Redistribution */}
        <MaterialCard variant="elevated" className="p-5">
          <div className="flex items-center gap-3 mb-4">
            <TrendingUp className="w-6 h-6 text-[var(--md-sys-color-success)]" />
            <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
              포인트 재분배
            </h3>
          </div>
          
          <div className="space-y-3">
            <div className="flex items-center justify-between p-3 rounded-lg bg-[var(--md-sys-color-success)] bg-opacity-10">
              <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface)]">
                정시 도착 보상
              </span>
              <span className="md-typescale-label-large text-[var(--md-sys-color-success)]">
                +120 포인트
              </span>
            </div>
            
            <div className="flex items-center justify-between p-3 rounded-lg bg-[var(--md-sys-color-error)] bg-opacity-10">
              <span className="md-typescale-body-medium text-[var(--md-sys-color-on-surface)]">
                지각 페널티
              </span>
              <span className="md-typescale-label-large text-[var(--md-sys-color-error)]">
                -10 포인트
              </span>
            </div>
            
            <div className="pt-3 border-t border-[var(--md-sys-color-outline-variant)]">
              <p className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
                💡 지각자의 포인트가 정시 도착자에게 재분배되었습니다
              </p>
            </div>
          </div>
        </MaterialCard>
        
        {/* Digital Assets Earned */}
        <MaterialCard variant="filled" className="p-5">
          <div className="flex items-center gap-3 mb-4">
            <Award className="w-6 h-6 text-[var(--md-sys-color-tertiary)]" />
            <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
              획득한 자산
            </h3>
          </div>
          
          <div className="grid grid-cols-3 gap-3">
            {[
              { emoji: '🏆', title: '팀 엠블럼' },
              { emoji: '⭐', title: '완료 스티커' },
              { emoji: '🎯', title: '목표 달성' },
            ].map((asset, idx) => (
              <div key={idx} className="p-3 rounded-lg bg-[var(--md-sys-color-tertiary-container)] text-center">
                <div className="text-3xl mb-2">{asset.emoji}</div>
                <div className="md-typescale-label-small text-[var(--md-sys-color-on-tertiary-container)]">
                  {asset.title}
                </div>
              </div>
            ))}
          </div>
        </MaterialCard>
        
        {/* Recommendations */}
        <MaterialCard variant="outlined" className="p-5 border-[var(--md-sys-color-primary)]">
          <div className="flex items-center gap-3 mb-3">
            <Sparkles className="w-6 h-6 text-[var(--md-sys-color-primary)]" />
            <h3 className="md-typescale-title-medium text-[var(--md-sys-color-on-surface)]">
              다음 모임 추천사항
            </h3>
          </div>
          
          <ul className="space-y-2 md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)]">
            <li className="flex gap-2">
              <span>•</span>
              <span>오후 8시대에 집중도가 가장 높았습니다. 다음에도 같은 시간대를 추천합니다.</span>
            </li>
            <li className="flex gap-2">
              <span>•</span>
              <span>30분마다 짧은 휴식을 가지면 전체 집중도가 향상될 수 있습니다.</span>
            </li>
            <li className="flex gap-2">
              <span>•</span>
              <span>미완료 과제 2개를 다음 모임 전에 개별적으로 준비하면 효율적입니다.</span>
            </li>
          </ul>
        </MaterialCard>
      </div>
      
      {/* Bottom Actions */}
      <div className="fixed bottom-0 left-0 right-0 bg-[var(--md-sys-color-surface)] p-4 border-t border-[var(--md-sys-color-outline-variant)]">
        <div className="grid grid-cols-2 gap-3">
          <MaterialButton variant="outlined" className="h-12">
            <Download className="w-4 h-4 mr-2" />
            PDF 저장
          </MaterialButton>
          <MaterialButton variant="filled" className="h-12">
            <Users className="w-4 h-4 mr-2" />
            다음 모임
          </MaterialButton>
        </div>
      </div>
    </div>
  );
}
