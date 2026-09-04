import type { ReactNode } from 'react';

type Tone = 'success' | 'danger' | 'warning' | 'neutral' | 'brand';

const TONE_CLASSES: Record<Tone, string> = {
  success: 'bg-success-600/20 text-success-700',
  danger: 'bg-danger-600/20 text-danger-700',
  warning: 'bg-warning-600/20 text-warning-700',
  neutral: 'bg-slate-500/10 text-slate-600',
  brand: 'bg-brand-600/20 text-brand-700',
};

export default function Badge({ tone = 'neutral', children }: { tone?: Tone; children: ReactNode }) {
  return (
    <span
      className={`inline-flex h-6 max-w-fit items-center whitespace-nowrap rounded-full px-2 text-xs font-medium ${TONE_CLASSES[tone]}`}
    >
      {children}
    </span>
  );
}
