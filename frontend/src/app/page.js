'use client';

import { useState } from 'react';
import Link from 'next/link';
import DishArt from '@/components/DishArt';
import { Empty, ErrorNote, Loading } from '@/components/ui';
import { useAuth } from '@/context/auth';
import { useCart } from '@/context/cart';
import { useToast } from '@/context/toast';
import { api } from '@/lib/api';
import { money } from '@/lib/format';
import { useLoad } from '@/lib/useLoad';

export default function MenuPage() {
  const { data: menu, error } = useLoad(api.menu, 15000);
  const { user } = useAuth();
  const { quantities, add, setOpen, count } = useCart();
  const [query, setQuery] = useState('');
  const toast = useToast();
  const canShop = user?.role === 'CUSTOMER';

  const shown = (menu || []).filter((item) => item.name.toLowerCase().includes(query.trim().toLowerCase()));

  return (
    <>
      <section className="hero">
        <p className="eyebrow">Today&apos;s table</p>
        <h1>Good food,<br /><em>made when you ask.</em></h1>
        <p>Pick your dishes, send them to the kitchen and follow every step until they reach your table.</p>
        {canShop && count > 0 && <button className="btn light" onClick={() => setOpen(true)}>Review cart ({count})</button>}
      </section>

      <div className="section-head">
        <h2>The menu</h2>
        <input type="search" placeholder="Search dishes" aria-label="Search dishes" value={query} onChange={(e) => setQuery(e.target.value)} />
      </div>

      <ErrorNote message={error} />
      {!menu && !error && <Loading />}
      {menu && shown.length === 0 && (
        <Empty title={query ? 'No dish matches that' : 'The menu is empty'}>
          <p className="muted">{query ? 'Try another name.' : 'Check back soon.'}</p>
        </Empty>
      )}

      <div className="grid">
        {shown.map((item) => (
          <article className={`card dish ${item.available ? '' : 'sold-out'}`} key={item.id}>
            <div className="dish-media">
              <DishArt item={item} />
              {!item.available && <span className="ribbon">Sold out</span>}
            </div>
            <div className="dish-body">
              <h3>{item.name}</h3>
              <span className="price">{money(item.price)}</span>
              {!user && (
                item.available
                  ? <Link className="btn ghost" href="/login">Sign in to order</Link>
                  : <button className="btn ghost" disabled>Sold out</button>
              )}
              {canShop && (
                <button
                  className="btn primary"
                  disabled={!item.available}
                  onClick={() => { add(item.id); toast(`${item.name} added to cart`); }}
                >
                  {quantities[item.id] ? `Add another (${quantities[item.id]})` : 'Add to cart'}
                </button>
              )}
            </div>
          </article>
        ))}
      </div>
    </>
  );
}
