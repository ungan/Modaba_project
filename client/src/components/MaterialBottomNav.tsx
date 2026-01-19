import React from 'react';

interface NavItem {
  id: string;
  icon: React.ReactNode;
  label: string;
}

interface MaterialBottomNavProps {
  items: NavItem[];
  activeId: string;
  onItemClick: (id: string) => void;
}

export function MaterialBottomNav({ items, activeId, onItemClick }: MaterialBottomNavProps) {
  return (
    <div className="bg-[var(--md-sys-color-surface-container)] h-16 flex items-center justify-around px-1 border-t border-[var(--md-sys-color-outline-variant)]">
      {items.map((item) => {
        const isActive = item.id === activeId;
        return (
          <button
            key={item.id}
            onClick={() => onItemClick(item.id)}
            className={`flex flex-col items-center justify-center gap-0.5 px-3 py-1.5 rounded-2xl transition-all duration-200 ${
              isActive 
                ? 'bg-[var(--md-sys-color-secondary-container)]' 
                : 'hover:bg-[var(--md-sys-color-on-surface)] hover:bg-opacity-5'
            }`}
          >
            <div className={`w-7 h-7 flex items-center justify-center rounded-full transition-all ${
              isActive 
                ? 'bg-[var(--md-sys-color-on-secondary-container)] text-[var(--md-sys-color-secondary-container)]' 
                : 'text-[var(--md-sys-color-on-surface-variant)]'
            }`}>
              {item.icon}
            </div>
            <span className={`md-typescale-label-small ${
              isActive 
                ? 'text-[var(--md-sys-color-on-surface)]' 
                : 'text-[var(--md-sys-color-on-surface-variant)]'
            }`}>
              {item.label}
            </span>
          </button>
        );
      })}
    </div>
  );
}