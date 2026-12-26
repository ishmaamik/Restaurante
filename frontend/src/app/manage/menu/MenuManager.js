'use client';

import { useState } from 'react';
import DishArt from '@/components/DishArt';
import { Empty, ErrorNote, Loading, PageHeader } from '@/components/ui';
import { useToast } from '@/context/toast';
import { api } from '@/lib/api';
import { money } from '@/lib/format';
import { useLoad } from '@/lib/useLoad';

export default function MenuManager() {
  const { data: menu, error, reload } = useLoad(api.menu);
  const [editing, setEditing] = useState(null); // null, {} for new, or an item
  const toast = useToast();

  const act = async (action, message) => {
    try {
      await action();
      toast(message);
    } catch (e) {
      toast(e.message, 'error');
    }
    reload();
  };

  const remove = (item) => {
    if (window.confirm(`Delete "${item.name}" from the menu? Past orders keep it.`)) {
      act(() => api.deleteItem(item.id), `${item.name} deleted`);
    }
  };

  return (
    <>
      <PageHeader eyebrow="Manager" title="Menu items">
        <button className="btn primary" onClick={() => setEditing({})}>Add a dish</button>
      </PageHeader>
      <ErrorNote message={error} />
      {!menu && !error && <Loading />}
      {menu?.length === 0 && <Empty title="No dishes yet"><p className="muted">Add the first one.</p></Empty>}
      {menu?.length > 0 && (
        <div className="card table-wrap">
          <table>
            <thead><tr><th>Dish</th><th>Price</th><th>In stock</th><th><span className="sr-only">Actions</span></th></tr></thead>
            <tbody>
              {menu.map((item) => (
                <tr key={item.id}>
                  <td><div className="cell-dish"><DishArt item={item} /><strong>{item.name}</strong></div></td>
                  <td>{money(item.price)}</td>
                  <td>
                    <button
                      className={`switch ${item.available ? 'on' : ''}`}
                      role="switch"
                      aria-checked={item.available}
                      aria-label={`${item.name} in stock`}
                      onClick={() => act(
                        () => api.setAvailability(item.id, !item.available),
                        `${item.name} is now ${item.available ? 'sold out' : 'available'}`,
                      )}
                    />
                  </td>
                  <td className="row-actions">
                    <button className="btn ghost" onClick={() => setEditing(item)}>Edit</button>
                    <button className="btn ghost danger" onClick={() => remove(item)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {editing && <ItemForm item={editing} close={() => setEditing(null)} saved={reload} />}
    </>
  );
}

function ItemForm({ item, close, saved }) {
  const [form, setForm] = useState({ name: item.name || '', price: item.price ?? '', imageUrl: item.imageUrl || '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const toast = useToast();

  const field = (name) => ({ value: form[name], onChange: (e) => setForm({ ...form, [name]: e.target.value }) });

  const submit = async (event) => {
    event.preventDefault();
    setBusy(true);
    setError('');
    const body = { name: form.name.trim(), price: Number(form.price), imageUrl: form.imageUrl.trim() || null };
    try {
      await (item.id ? api.updateItem(item.id, body) : api.createItem(body));
      toast(`${body.name} saved`);
      saved();
      close();
    } catch (e) {
      setError(e.message);
      setBusy(false);
    }
  };

  return (
    <div className="overlay center" onClick={close}>
      <form className="modal" role="dialog" aria-label="Dish details" onClick={(e) => e.stopPropagation()} onSubmit={submit}>
        <h2>{item.id ? 'Edit dish' : 'New dish'}</h2>
        <ErrorNote message={error} />
        <label>Name<input required autoFocus maxLength={255} {...field('name')} /></label>
        <label>Price<input required type="number" min="0.01" step="0.01" max="99999999.99" {...field('price')} /></label>
        <label>Image URL (optional)<input type="url" maxLength={255} {...field('imageUrl')} /></label>
        <div className="modal-actions">
          <button type="button" className="btn ghost" onClick={close}>Cancel</button>
          <button className="btn primary" disabled={busy}>Save</button>
        </div>
      </form>
    </div>
  );
}
