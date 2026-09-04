import { createContext, useContext, useState, type ReactNode } from 'react';

const TOKEN_KEY = 'janapost-autotest.token';
const JPID_KEY = 'janapost-autotest.jpid';

interface AuthContextValue {
  token: string | null;
  jpid: string | null;
  login: (token: string, jpid: string) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem(TOKEN_KEY));
  const [jpid, setJpid] = useState<string | null>(() => localStorage.getItem(JPID_KEY));

  function login(newToken: string, newJpid: string) {
    localStorage.setItem(TOKEN_KEY, newToken);
    localStorage.setItem(JPID_KEY, newJpid);
    setToken(newToken);
    setJpid(newJpid);
  }

  function logout() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(JPID_KEY);
    setToken(null);
    setJpid(null);
  }

  return (
    <AuthContext.Provider value={{ token, jpid, login, logout }}>{children}</AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within an AuthProvider');
  return ctx;
}

export function getStoredToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function clearStoredAuth() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(JPID_KEY);
}
