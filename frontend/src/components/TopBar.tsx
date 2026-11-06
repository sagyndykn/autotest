import { BookOpen } from 'lucide-react';

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '/api';
const SWAGGER_URL = API_BASE.startsWith('http')
  ? `${API_BASE.replace(/\/api$/, '')}/swagger-ui`
  : '/swagger-ui';

export default function TopBar() {
  return (
    <header className="flex h-10 items-center justify-between gap-1 bg-white px-3 shadow">
      <span className="text-xs text-slate-500">
        Environment: <span className="font-medium text-slate-700">{API_BASE}</span>
      </span>

      <a
        href={SWAGGER_URL}
        target="_blank"
        rel="noreferrer"
        title="Open API docs"
        className="flex items-center gap-1.5 text-xs font-medium text-slate-500 hover:text-brand-600"
      >
        <BookOpen size={14} />
        API docs
      </a>
    </header>
  );
}
