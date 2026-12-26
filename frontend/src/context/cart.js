'use client';

import { createContext, useCallback, useContext, useMemo, useState, useSyncExternalStore } from 'react';

const CartContext = createContext(null);
export const useCart = () => useContext(CartContext);

const KEY = 'restaurante.cart';
const MAX = 100;
const listeners = new Set();

const read = () => localStorage.getItem(KEY) || '{}';
const parse = (raw) => { try { return JSON.parse(raw) || {}; } catch { return {}; } };
const write = (quantities) => {
  localStorage.setItem(KEY, JSON.stringify(quantities));
  listeners.forEach((listener) => listener());
};
const subscribe = (listener) => {
  listeners.add(listener);
  window.addEventListener('storage', listener); // other tabs
  return () => {
    listeners.delete(listener);
    window.removeEventListener('storage', listener);
  };
};

// Only ids and quantities are kept; names and prices always come from the live menu
export function CartProvider({ children }) {
  const raw = useSyncExternalStore(subscribe, read, () => '{}');
  const quantities = useMemo(() => parse(raw), [raw]);
  const [open, setOpen] = useState(false);

  const setQuantity = useCallback((id, quantity) => {
    const next = parse(read());
    if (quantity <= 0) delete next[id];
    else next[id] = Math.min(quantity, MAX);
    write(next);
  }, []);

  const value = {
    quantities,
    count: Object.values(quantities).reduce((sum, q) => sum + q, 0),
    setQuantity,
    add: (id) => setQuantity(id, (quantities[id] || 0) + 1),
    clear: () => write({}),
    open,
    setOpen,
  };

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}
