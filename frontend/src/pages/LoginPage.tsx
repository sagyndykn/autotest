import { Eye, EyeOff, Lock, User } from 'lucide-react';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authApi } from '../api/client';
import { useAuth } from '../auth/AuthContext';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();

  const [jpid, setJpid] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);

    try {
      const { token, jpid: loggedInJpid } = await authApi.login(jpid, password);

      login(token, loggedInJpid);
      navigate('/');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Login failed');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="relative flex min-h-screen w-full items-center justify-center overflow-hidden bg-black">
      {/* Background image */}
      <div
        className="absolute inset-0 bg-cover bg-center bg-no-repeat"
        style={{ backgroundImage: "url('/login.jpeg')" }}
      />

      {/* Dark overlay */}
      <div className="absolute inset-0" />

      {/* Login form */}
      <form
        onSubmit={handleSubmit}
        className="relative z-10 mx-4 flex w-80 max-w-[calc(100vw-32px)] flex-col gap-3"
      >
        <div className="flex h-10 w-full items-center gap-3 rounded-[12px] bg-zinc-100 px-3 opacity-90 shadow-sm">
          <User className="shrink-0 text-zinc-900" size={18} />

          <input
            value={jpid}
            onChange={(e) => setJpid(e.target.value)}
            placeholder="JPID"
            autoComplete="username"
            className="h-full min-w-0 flex-1 bg-transparent text-sm text-zinc-900 placeholder:text-zinc-500 focus:outline-none"
            autoFocus
            required
          />
        </div>

        <div className="flex h-10 w-full items-center gap-3 rounded-[12px] bg-zinc-100 px-3 opacity-90 shadow-sm">
          <Lock className="shrink-0 text-zinc-900" size={18} />

          <input
            type={showPassword ? 'text' : 'password'}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="Password"
            autoComplete="current-password"
            className="h-full min-w-0 flex-1 bg-transparent text-sm text-zinc-900 placeholder:text-zinc-500 focus:outline-none"
            required
          />

          <button
            type="button"
            onClick={() => setShowPassword((prev) => !prev)}
            className="flex shrink-0 items-center justify-center text-zinc-500 hover:text-zinc-900"
            aria-label={showPassword ? 'Hide password' : 'Show password'}>
            {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
          </button>
        </div>

        {error && <p className="text-center text-sm text-red-300">{error}</p>}

        <button
          type="submit"
          disabled={loading}
          className="h-10 w-full rounded-[12px] bg-[#006fee] text-sm font-normal text-white opacity-90 shadow-sm transition-opacity disabled:opacity-50">
          {loading ? 'Logging in…' : 'Log in'}
        </button>
      </form>
    </div>
  );
}
