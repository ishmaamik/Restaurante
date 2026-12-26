'use client';

import { AuthProvider, useAuth } from '@/context/auth';
import { CartProvider } from '@/context/cart';
import { ToastProvider } from '@/context/toast';
import CartDrawer from './CartDrawer';
import Navbar from './Navbar';
import { Loading } from './ui';

function Frame({ children }) {
  const { ready, user } = useAuth();
  if (!ready) return <Loading />;

  return (
    <>
      <Navbar />
      <main className="container">{children}</main>
      {(!user || user.role === 'CUSTOMER') && <CartDrawer />}
      <footer className="footer">Restaurante · cooked to order</footer>
    </>
  );
}

export default function AppShell({ children }) {
  return (
    <ToastProvider>
      <AuthProvider>
        <CartProvider>
          <Frame>{children}</Frame>
        </CartProvider>
      </AuthProvider>
    </ToastProvider>
  );
}
