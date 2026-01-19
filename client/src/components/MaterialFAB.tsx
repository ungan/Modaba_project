import React from 'react';

interface MaterialFABProps {
  icon: React.ReactNode;
  label?: string;
  onClick?: () => void;
  variant?: 'surface' | 'primary' | 'secondary' | 'tertiary';
  size?: 'small' | 'normal' | 'large';
  extended?: boolean;
}

export function MaterialFAB({
  icon,
  label,
  onClick,
  variant = 'primary',
  size = 'normal',
  extended = false,
}: MaterialFABProps) {
  const variantStyles = {
    surface: 'bg-[var(--md-sys-color-surface-container-high)] text-[var(--md-sys-color-primary)]',
    primary: 'bg-[var(--md-sys-color-primary-container)] text-[var(--md-sys-color-on-primary-container)]',
    secondary: 'bg-[var(--md-sys-color-secondary-container)] text-[var(--md-sys-color-on-secondary-container)]',
    tertiary: 'bg-[var(--md-sys-color-tertiary-container)] text-[var(--md-sys-color-on-tertiary-container)]',
  };
  
  const sizeStyles = {
    small: 'w-10 h-10',
    normal: 'w-14 h-14',
    large: 'w-24 h-24',
  };
  
  if (extended && label) {
    return (
      <button
        onClick={onClick}
        className={`${variantStyles[variant]} md-elevation-3 hover:md-elevation-4 rounded-2xl px-4 h-14 flex items-center gap-3 md-typescale-label-large transition-all duration-200`}
      >
        {icon}
        <span>{label}</span>
      </button>
    );
  }
  
  return (
    <button
      onClick={onClick}
      className={`${variantStyles[variant]} ${sizeStyles[size]} md-elevation-3 hover:md-elevation-4 rounded-2xl flex items-center justify-center transition-all duration-200`}
    >
      {icon}
    </button>
  );
}
