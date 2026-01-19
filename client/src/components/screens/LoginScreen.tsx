import React from 'react';
import { MaterialButton } from '../MaterialButton';
import { Mail, Lock } from 'lucide-react';

export function LoginScreen() {
  return (
    <div className="min-h-[780px] bg-[var(--md-sys-color-background)] flex flex-col">
      {/* Header with Logo */}
      <div className="flex-1 flex flex-col items-center justify-center px-5">
        <div className="w-20 h-20 rounded-full bg-[var(--md-sys-color-primary-container)] flex items-center justify-center mb-6">
          <div className="text-4xl text-[var(--md-sys-color-on-primary-container)]">
            🚓
          </div>
        </div>
        
        <h1 className="md-typescale-headline-large text-[var(--md-sys-color-on-background)] mb-2">
          경도
        </h1>
        <p className="md-typescale-body-medium text-[var(--md-sys-color-on-surface-variant)] mb-10 text-center">
          GPS 기반 경찰과 도둑 게임
        </p>
        
        {/* Login Form */}
        <div className="w-full max-w-sm space-y-3">
          <div className="relative">
            <input
              type="email"
              placeholder="이메일"
              className="w-full px-4 py-3 pl-11 rounded-xl bg-[var(--md-sys-color-surface-container-highest)] text-[var(--md-sys-color-on-surface)] md-typescale-body-medium outline-none border-2 border-transparent focus:border-[var(--md-sys-color-primary)] transition-colors"
            />
            <Mail className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-[var(--md-sys-color-on-surface-variant)]" />
          </div>
          
          <div className="relative">
            <input
              type="password"
              placeholder="비밀번호"
              className="w-full px-4 py-3 pl-11 rounded-xl bg-[var(--md-sys-color-surface-container-highest)] text-[var(--md-sys-color-on-surface)] md-typescale-body-medium outline-none border-2 border-transparent focus:border-[var(--md-sys-color-primary)] transition-colors"
            />
            <Lock className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-[var(--md-sys-color-on-surface-variant)]" />
          </div>
          
          <MaterialButton variant="filled" fullWidth className="h-11">
            로그인
          </MaterialButton>
          
          <MaterialButton variant="text" fullWidth>
            비밀번호를 잊으셨나요?
          </MaterialButton>
        </div>
      </div>
      
      {/* Social Login */}
      <div className="px-5 pb-6">
        <div className="flex items-center gap-4 mb-5">
          <div className="flex-1 h-px bg-[var(--md-sys-color-outline-variant)]" />
          <span className="md-typescale-label-small text-[var(--md-sys-color-on-surface-variant)]">
            또는
          </span>
          <div className="flex-1 h-px bg-[var(--md-sys-color-outline-variant)]" />
        </div>
        
        <div className="space-y-2.5">
          <MaterialButton variant="outlined" fullWidth className="h-11">
            <span className="mr-2">🔐</span> OAuth2로 계속하기
          </MaterialButton>
          
          <MaterialButton variant="outlined" fullWidth className="h-11">
            <span className="mr-2">G</span> Google로 계속하기
          </MaterialButton>
          
          <MaterialButton variant="outlined" fullWidth className="h-11">
            <span className="mr-2">K</span> Kakao로 계속하기
          </MaterialButton>
        </div>
        
        <div className="mt-5 text-center">
          <span className="md-typescale-body-small text-[var(--md-sys-color-on-surface-variant)]">
            계정이 없으신가요?{' '}
          </span>
          <button className="md-typescale-label-medium text-[var(--md-sys-color-primary)]">
            회원가입
          </button>
        </div>
      </div>
    </div>
  );
}