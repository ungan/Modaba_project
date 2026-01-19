import React from 'react';

interface MaterialCardProps {
  variant?: 'elevated' | 'filled' | 'outlined';
  children: React.ReactNode;
  className?: string;
  onClick?: () => void;
}

export function MaterialCard({
  variant = 'elevated',
  children,
  className = '',
  onClick,
}: MaterialCardProps) {
  const baseStyles = 'rounded-xl overflow-hidden transition-all duration-200';
  
  const variantStyles = {
    elevated: 'bg-[var(--md-sys-color-surface-container-low)] md-elevation-1 hover:md-elevation-2',
    filled: 'bg-[var(--md-sys-color-surface-container-highest)]',
    outlined: 'border border-[var(--md-sys-color-outline-variant)] bg-[var(--md-sys-color-surface)]',
  };
  
  const Component = onClick ? 'button' : 'div';
  
  return (
    <Component
      onClick={onClick}
      className={`${baseStyles} ${variantStyles[variant]} ${className} ${onClick ? 'cursor-pointer' : ''}`}
    >
      {children}
    </Component>
  );
}
