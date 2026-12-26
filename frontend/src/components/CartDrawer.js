'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/auth';
import { useCart } from '@/context/cart';
import { useToast } from '@/context/toast';
import { api } from '@/lib/api';
import { money } from '@/lib/format';
import { useLoad } from '@/lib/useLoad';
import DishArt from './DishArt';
import { ErrorNote } from './ui';

export default function CartDrawer() {
  const { open, setOpen } = useCart();
  // Mounted only while open, so it reads fresh prices every time
  return open ? <Drawer close={() => setOpen(false)} /> : null;
}

function Drawer({ close }) {
  const { quantities, setQuantity, clear } = useCart();
  const { user } = useAuth();
  const { data: menu, error: menuError, reload } = useLoad(api.menu);
  const [table, setTable] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const router = useRouter();
  const toast = useToast();

  useEffect(() => {
    const onKey = (e) => e.key === 'Escape' && close();
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [close]);

  // Drop dishes that have since been removed from the menu
  useEffect(() => {
    if (!menu) return;
    Object.keys(quantities)
      .filter((id) => !menu.some((item) => item.id === Number(id)))
      .forEach((id) => setQuantity(id, 0));
  }, [menu, quantities, setQuantity]);

  const lines = (menu || []).filter((item) => quantities[item.id]);
  const total = lines.reduce((sum, item) => sum + item.price * quantities[item.id], 0);
  const soldOut = lines.some((item) => !item.available);

  const placeOrder = async (event) => {
    event.preventDefault();
    if (!user) {
      close();
      router.push('/login');
      return;
    }
    setBusy(true);
    setError('');
    try {
      const order = await api.placeOrder({
        tableNumber: table ? Number(table) : null,
        orderItems: lines.map((item) => ({ menuItemId: item.id, quantity: quantities[item.id] })),
      });
      clear();
      close();
      toast(`Order #${order.id} placed`);
      router.push('/orders');
    } catch (e) {
      setError(e.message);
      reload();
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="overlay" onClick={close}>
      <aside className="drawer" role="dialog" aria-label="Your cart" onClick={(e) => e.stopPropagation()}>
        <div className="drawer-head">
          <h2>Your cart</h2>
          <button className="icon-btn" onClick={close} aria-label="Close cart">×</button>
        </div>

        <div className="drawer-body">
          {menu && lines.length === 0 && <p className="muted">Nothing here yet. Add a dish from the menu.</p>}
          {lines.map((item) => (
            <div className="cart-line" key={item.id}>
              <DishArt item={item} />
              <div className="grow">
                <strong>{item.name}</strong>
                <small>{money(item.price)}{!item.available && <span className="warn"> · sold out, remove to continue</span>}</small>
              </div>
              <div className="stepper">
                <button onClick={() => setQuantity(item.id, quantities[item.id] - 1)} aria-label={`One less ${item.name}`}>−</button>
                <span>{quantities[item.id]}</span>
                <button onClick={() => setQuantity(item.id, quantities[item.id] + 1)} aria-label={`One more ${item.name}`}>+</button>
              </div>
            </div>
          ))}
        </div>

        <form className="drawer-foot" onSubmit={placeOrder}>
          <ErrorNote message={error || menuError} />
          <label>
            Table number (optional)
            <input type="number" min="1" value={table} onChange={(e) => setTable(e.target.value)} />
          </label>
          <div className="total"><span>Total</span><strong>{money(total)}</strong></div>
          <button className="btn primary wide" disabled={busy || soldOut || lines.length === 0}>
            {!user ? 'Sign in to order' : busy ? 'Placing…' : 'Place order'}
          </button>
        </form>
      </aside>
    </div>
  );
}
