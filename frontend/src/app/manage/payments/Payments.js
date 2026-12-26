'use client';

import { useState } from 'react';
import { Empty, ErrorNote, Loading, PageHeader } from '@/components/ui';
import { useToast } from '@/context/toast';
import { api } from '@/lib/api';
import { label, money, when } from '@/lib/format';
import { useLoad } from '@/lib/useLoad';

const FILTERS = ['ALL', 'PENDING', 'PAID', 'FAILED'];

export default function Payments() {
  const { data: payments, error, reload } = useLoad(api.allPayments, 5000);
  const [filter, setFilter] = useState('ALL');
  const toast = useToast();

  const decide = async (payment, status) => {
    if (!window.confirm(`Mark payment for order #${payment.orderId} as ${label(status).toLowerCase()}? This cannot be undone.`)) return;
    try {
      await api.setPaymentStatus(payment.id, status);
      toast(`Order #${payment.orderId} marked ${label(status).toLowerCase()}`);
    } catch (e) {
      toast(e.message, 'error');
    }
    reload();
  };

  const sum = (status) => (payments || []).filter((p) => p.status === status).reduce((total, p) => total + p.amount, 0);
  const shown = (payments || []).filter((p) => filter === 'ALL' || p.status === filter).sort((a, b) => b.id - a.id);

  return (
    <>
      <PageHeader eyebrow="Manager" title="Payments">
        <div className="segmented">
          {FILTERS.map((f) => (
            <button key={f} className={filter === f ? 'active' : ''} aria-pressed={filter === f} onClick={() => setFilter(f)}>
              {label(f)}
            </button>
          ))}
        </div>
      </PageHeader>

      <div className="stats">
        <div className="card stat"><span>Collected</span><strong>{money(sum('PAID'))}</strong></div>
        <div className="card stat"><span>Awaiting confirmation</span><strong>{money(sum('PENDING'))}</strong></div>
        <div className="card stat"><span>Failed</span><strong>{money(sum('FAILED'))}</strong></div>
      </div>

      <ErrorNote message={error} />
      {!payments && !error && <Loading />}
      {payments && shown.length === 0 && <Empty title="No payments here" />}
      {shown.length > 0 && (
        <div className="card table-wrap">
          <table>
            <thead><tr><th>Order</th><th>When</th><th>Method</th><th>Reference</th><th>Amount</th><th>Status</th><th><span className="sr-only">Actions</span></th></tr></thead>
            <tbody>
              {shown.map((p) => (
                <tr key={p.id}>
                  <td><strong>#{p.orderId}</strong></td>
                  <td>{when(p.createdAt)}</td>
                  <td>{label(p.paymentMethod)}</td>
                  <td>{p.transactionId || '—'}</td>
                  <td>{money(p.amount)}</td>
                  <td><span className={`pill ${p.status}`}>{label(p.status)}</span></td>
                  <td className="row-actions">
                    {p.status === 'PENDING' && (
                      <>
                        <button className="btn primary" onClick={() => decide(p, 'PAID')}>Confirm</button>
                        <button className="btn ghost danger" onClick={() => decide(p, 'FAILED')}>Reject</button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}
