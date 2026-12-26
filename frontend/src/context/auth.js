'use client';

import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { api, setUnauthorizedHandler, token } from '@/lib/api';

const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  // False until the stored token has been checked (the server cannot see it)
  const [ready, setReady] = useState(false);

  const logout = useCallback(() => {
    token.clear();
    setUser(null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(logout);
    const restore = token.get() ? api.me().then(setUser).catch(() => {}) : Promise.resolve();
    restore.finally(() => setReady(true));
  }, [logout]);

  const accept = ({ token: jwt, user: account }) => {
    token.set(jwt);
    setUser(account);
  };

  const value = {
    user,
    ready,
    logout,
    login: async (body) => accept(await api.login(body)),
    register: async (body) => accept(await api.register(body)),
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
