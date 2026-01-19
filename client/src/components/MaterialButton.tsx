import React from 'react';

interface MaterialButtonProps {
  variant?: 'filled' | 'outlined' | 'text' | 'elevated' | 'tonal';
  children: React.ReactNode;
  onClick?: () => void;
  className?: string;
  fullWidth?: boolean;
  icon?: React.ReactNode;
  disabled?: boolean;
}

export function MaterialButton({
  variant = 'filled',
  children,
  onClick,
  className = '',
  fullWidth = false,
  icon,
  disabled = false,
}: MaterialButtonProps) {
  const baseStyles = 'md-typescale-label-large px-6 py-2.5 rounded-full transition-all duration-200 flex items-center justify-center gap-2';
  
  const variantStyles = {
    filled: 'bg-[var(--md-sys-color-primary)] text-[var(--md-sys-color-on-primary)] hover:md-elevation-1 disabled:bg-[var(--md-sys-color-on-surface)] disabled:opacity-40',
    elevated: 'bg-[var(--md-sys-color-surface-container-low)] text-[var(--md-sys-color-primary)] md-elevation-1 hover:md-elevation-2 disabled:md-elevation-0 disabled:opacity-40',
    tonal: 'bg-[var(--md-sys-color-secondary-container)] text-[var(--md-sys-color-on-secondary-container)] hover:md-elevation-1 disabled:bg-[var(--md-sys-color-on-surface)] disabled:opacity-40',
    outlined: 'border border-[var(--md-sys-color-outline)] text-[var(--md-sys-color-primary)] hover:bg-[var(--md-sys-color-primary)] hover:bg-opacity-10 disabled:border-[var(--md-sys-color-on-surface)] disabled:opacity-40',
    text: 'text-[var(--md-sys-color-primary)] hover:bg-[var(--md-sys-color-primary)] hover:bg-opacity-10 disabled:opacity-40',
  };
  
  return (
    <button
      onClick={onClick}
      disabled={disabled}
      className={`${baseStyles} ${variantStyles[variant]} ${fullWidth ? 'w-full' : ''} ${className}`}
    >
      {icon && <span>{icon}</span>}
      {children}
    </button>
  );
}
