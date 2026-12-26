'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/auth';
import { homeFor } from '@/lib/format';
import { ErrorNote, Loading } from './ui';

export default function AuthForm({ mode }) {
  const registering = mode === 'register';
  const { user, login, register } = useAuth();
  const router = useRouter();
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (!user) return;
    // Only a known in-app path is honoured, never an arbitrary URL
    const next = new URLSearchParams(window.location.search).get('next');
    router.replace(user.role === 'CUSTOMER' && next === '/orders' ? next : homeFor(user.role));
  }, [user, router]);

  if (user) return <Loading />;

  const field = (name) => ({
    value: form[name],
    onChange: (e) => setForm({ ...form, [name]: e.target.value }),
    required: true,
  });

  const submit = async (event) => {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      await (registering ? register(form) : login({ email: form.email, password: form.password }));
    } catch (e) {
      setError(e.message);
    } finally {
      // The page's state is kept after navigating away, so always reset
      setBusy(false);
    }
  };

  return (
    <div className="auth">
      <div className="auth-art">
        <p className="eyebrow">Restaurante</p>
        <h2>Pull up a chair.</h2>
        <p>Order from your table and watch the kitchen bring it to life.</p>
      </div>
      <form className="auth-form" onSubmit={submit}>
        <h1>{registering ? 'Create your account' : 'Welcome back'}</h1>
        <ErrorNote message={error} />
        {registering && <label>Name<input autoComplete="name" {...field('name')} /></label>}
        <label>Email<input type="email" autoComplete="email" {...field('email')} /></label>
        <label>
          Password
          <input type="password" minLength={registering ? 8 : undefined} autoComplete={registering ? 'new-password' : 'current-password'} {...field('password')} />
        </label>
        <button className="btn primary wide" disabled={busy}>
          {busy ? 'One moment…' : registering ? 'Create account' : 'Sign in'}
        </button>
        <p className="muted">
          {registering ? 'Already have an account? ' : 'New here? '}
          <Link href={registering ? '/login' : '/register'}>{registering ? 'Sign in' : 'Create an account'}</Link>
        </p>
      </form>
    </div>
  );
}
