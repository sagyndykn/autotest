import { Activity, LinkIcon, ListChecks, LogOut, Package } from 'lucide-react';
import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

const NAV_ITEMS = [
  { to: '/orders', label: 'Orders', icon: Package },
  { to: '/', label: 'Scenarios', icon: ListChecks },
  { to: '/runs', label: 'Scenario runs', icon: Activity },
  { to: '/integrations', label: 'Integrations', icon: LinkIcon },
];

export default function Sidebar() {
  const location = useLocation();
  const { jpid, logout } = useAuth();

  return (
    <aside className="fixed left-0 top-0 flex h-screen w-[210px] flex-col overflow-hidden bg-sidebar text-gray-200">
      <div className="flex items-center justify-center border-b border-sidebar-border px-10 py-4">
        <Link to="/">
          <img
            src="/jana-white-logo.png"
            alt="JanaPost Logo"
            className="w-full h-auto"
          />
        </Link>
      </div>

      <nav className="flex-1 space-y-1 overflow-y-auto p-2">
        {NAV_ITEMS.map(({ to, label, icon: Icon }) => {
          const active =
            location.pathname === to || (to === '/' && location.pathname.startsWith('/scenarios/'));
          return (
            <Link
              key={to}
              to={to}
              className={`flex items-center gap-2 rounded-lg p-2 text-sm transition-colors ${
                active
                  ? 'bg-brand-500 text-white'
                  : 'text-sidebar-text hover:bg-sidebar-hover hover:text-sidebar-text-hover'
              }`}
            >
              <Icon size={17} />
              {label}
            </Link>
          );
        })}
      </nav>

      <div className="border-t border-sidebar-border p-2">
        <div className="flex items-center justify-between rounded-lg px-2 py-1.5 text-sm text-sidebar-text">
          <span className="truncate">{jpid}</span>
          <button
            onClick={logout}
            title="Log out"
            className="rounded-md p-1 hover:bg-sidebar-hover hover:text-sidebar-text-hover"
          >
            <LogOut size={15} />
          </button>
        </div>
      </div>
    </aside>
  );
}
