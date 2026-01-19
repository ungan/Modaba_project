import React from 'react';
import { ArrowLeft, MoreVertical } from 'lucide-react';

interface MaterialTopAppBarProps {
  title: string;
  onBack?: () => void;
  actions?: React.ReactNode;
  variant?: 'center-aligned' | 'small' | 'medium' | 'large';
}

export function MaterialTopAppBar({
  title,
  onBack,
  actions,
  variant = 'center-aligned',
}: MaterialTopAppBarProps) {
  if (variant === 'center-aligned') {
    return (
      <div className="bg-[var(--md-sys-color-surface)] h-16 flex items-center justify-between px-4">
        <button 
          onClick={onBack}
          className="w-12 h-12 flex items-center justify-center rounded-full hover:bg-[var(--md-sys-color-on-surface)] hover:bg-opacity-10 transition-colors"
        >
          {onBack && <ArrowLeft className="w-6 h-6 text-[var(--md-sys-color-on-surface)]" />}
        </button>
        
        <h1 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] flex-1 text-center">
          {title}
        </h1>
        
        <div className="w-12 h-12 flex items-center justify-center">
          {actions}
        </div>
      </div>
    );
  }
  
  return (
    <div className="bg-[var(--md-sys-color-surface)] px-4 py-3 flex items-center justify-between">
      {onBack && (
        <button 
          onClick={onBack}
          className="w-12 h-12 flex items-center justify-center rounded-full hover:bg-[var(--md-sys-color-on-surface)] hover:bg-opacity-10 transition-colors mr-2"
        >
          <ArrowLeft className="w-6 h-6 text-[var(--md-sys-color-on-surface)]" />
        </button>
      )}
      
      <h1 className="md-typescale-title-large text-[var(--md-sys-color-on-surface)] flex-1">
        {title}
      </h1>
      
      {actions}
    </div>
  );
}
