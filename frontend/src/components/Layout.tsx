import { Outlet, useLocation } from 'react-router-dom';
import Sidebar from './Sidebar';
import TopBar from './TopBar';

export default function Layout() {
  const isWidePage = ['/orders', '/runs'].includes(useLocation().pathname);
  return (
    <div className="min-h-screen bg-slate-50">
      <Sidebar />
      <div className="ml-[210px]">
        <TopBar />
        <main className="px-8 py-8">
            <div className={isWidePage ? 'mx-auto max-w-[1440px]' : 'mx-auto max-w-5xl'}>
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}
