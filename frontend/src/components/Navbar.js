'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useAuth } from '@/context/auth';
import { useCart } from '@/context/cart';
import { label } from '@/lib/format';

const LINKS = {
  CUSTOMER: [['/', 'Menu'], ['/orders', 'My orders']],
  COOK: [['/', 'Menu'], ['/kitchen', 'Kitchen']],
  MANAGER: [['/manage/menu', 'Menu'], ['/kitchen', 'Orders'], ['/manage/payments', 'Payments'], ['/manage/team', 'Team']],
};

export default function Navbar() {
  const { user, logout } = useAuth();
  const { count, setOpen } = useCart();
  const pathname = usePathname();
  const canShop = !user || user.role === 'CUSTOMER';

  // A full reload so no guarded page redirects to login on the way out
  const signOut = () => {
    logout();
    window.location.assign('/');
  };

  return (
    <nav className="navbar">
      <div className="navbar-inner">
        <Link href="/" className="brand">Restaurante<em>.</em></Link>
        <div className="nav-links">
          {(LINKS[user?.role] || [['/', 'Menu']]).map(([href, text]) => (
            <Link key={href} href={href} className={pathname === href ? 'active' : ''}>{text}</Link>
          ))}
        </div>
        <div className="nav-side">
          {canShop && (
            <button className="btn ghost" onClick={() => setOpen(true)}>
              Cart {count > 0 && <span className="badge">{count}</span>}
            </button>
          )}
          {user ? (
            <>
              <span className="who"><strong>{user.name}</strong><small>{label(user.role)}</small></span>
              <button className="btn ghost" onClick={signOut}>Sign out</button>
            </>
          ) : (
            <Link className="btn primary" href="/login">Sign in</Link>
          )}
        </div>
      </div>
    </nav>
  );
}
