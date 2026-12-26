'use client';

import { useState } from 'react';
import { ErrorNote, Loading, PageHeader } from '@/components/ui';
import { useToast } from '@/context/toast';
import { api } from '@/lib/api';
import { label } from '@/lib/format';
import { useLoad } from '@/lib/useLoad';

const EMPTY = { name: '', email: '', password: '', role: 'COOK' };

export default function Team() {
  const { data: users, error, reload } = useLoad(api.users);
  const [form, setForm] = useState(EMPTY);
  const [formError, setFormError] = useState('');
  const [busy, setBusy] = useState(false);
  const toast = useToast();

  const field = (name) => ({ value: form[name], onChange: (e) => setForm({ ...form, [name]: e.target.value }), required: true });

  const submit = async (event) => {
    event.preventDefault();
    setBusy(true);
    setFormError('');
    try {
      const created = await api.createUser(form);
      toast(`${created.name} added as ${label(created.role).toLowerCase()}`);
      setForm(EMPTY);
      reload();
    } catch (e) {
      setFormError(e.message);
    }
    setBusy(false);
  };

  return (
    <>
      <PageHeader eyebrow="Manager" title="People" />
      <div className="split">
        <div>
          <ErrorNote message={error} />
          {!users && !error && <Loading />}
          {users && (
            <div className="card table-wrap">
              <table>
                <thead><tr><th>Name</th><th>Email</th><th>Role</th></tr></thead>
                <tbody>
                  {users.map((u) => (
                    <tr key={u.id}>
                      <td><strong>{u.name}</strong></td>
                      <td>{u.email}</td>
                      <td><span className={`pill ${u.role}`}>{label(u.role)}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
        <form className="card panel" onSubmit={submit}>
          <h2>Add an account</h2>
          <ErrorNote message={formError} />
          <label>Name<input {...field('name')} /></label>
          <label>Email<input type="email" autoComplete="off" {...field('email')} /></label>
          <label>Temporary password<input type="password" minLength={8} autoComplete="new-password" {...field('password')} /></label>
          <label>
            Role
            <select {...field('role')}>
              <option value="COOK">Cook</option>
              <option value="MANAGER">Manager</option>
              <option value="CUSTOMER">Customer</option>
            </select>
          </label>
          <button className="btn primary wide" disabled={busy}>Create account</button>
        </form>
      </div>
    </>
  );
}
