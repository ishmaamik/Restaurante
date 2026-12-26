'use client';

import { useState } from 'react';
import { ErrorNote, Loading, PageHeader } from '@/components/ui';
import { useAuth } from '@/context/auth';
import { useToast } from '@/context/toast';
import { api } from '@/lib/api';
import { label, money, ORDER_STATUSES, when } from '@/lib/format';
import { useLoad } from '@/lib/useLoad';

const ACTIONS = {
  PLACED: 'Confirm',
  CONFIRMED: 'Start preparing',
  PREPARING: 'Mark ready',
  READY: 'Mark served',
};

export default function Board() {
  const { user } = useAuth();
  const { data: orders, error, reload } = useLoad(api.allOrders, 5000);
  const [busyId, setBusyId] = useState(null);
  const toast = useToast();
  // Per the project README, cooks move orders along and managers only look
  const isCook = user.role === 'COOK';

  const advance = async (order) => {
    setBusyId(order.id);
    try {
      await api.setOrderStatus(order.id, ORDER_STATUSES[ORDER_STATUSES.indexOf(order.status) + 1]);
    } catch (e) {
      toast(e.message, 'error');
    }
    await reload();
    setBusyId(null);
  };

  return (
    <>
      <PageHeader eyebrow={isCook ? 'Kitchen' : 'Overview'} title={isCook ? 'The pass' : 'All orders'}>
        <span className="muted">Refreshes every 5 seconds</span>
      </PageHeader>
      <ErrorNote message={error} />
      {!orders && !error && <Loading />}
      {orders && (
        <div className="board">
          {ORDER_STATUSES.map((status) => {
            const column = orders
              .filter((o) => o.status === status)
              // Oldest first while cooking, newest first once served
              .sort((a, b) => (status === 'SERVED' ? b.id - a.id : a.id - b.id));
            return (
              <section className="column" key={status}>
                <h2>{label(status)} <span className="count">{column.length}</span></h2>
                {column.length === 0 && <p className="muted small">No orders</p>}
                {column.map((order) => (
                  <article className="card ticket" key={order.id}>
                    <header>
                      <strong>#{order.id}</strong>
                      <span>{order.tableNumber ? `Table ${order.tableNumber}` : 'No table'}</span>
                    </header>
                    <small className="muted">{order.customerName} · {when(order.createdAt)}</small>
                    <ul>
                      {order.orderItems.map((item, i) => <li key={i}><b>{item.quantity}×</b> {item.itemName}</li>)}
                    </ul>
                    {!isCook && <div className="ticket-total">{money(order.totalAmount)}</div>}
                    {isCook && ACTIONS[status] && (
                      <button className="btn primary wide" disabled={busyId === order.id} onClick={() => advance(order)}>
                        {ACTIONS[status]}
                      </button>
                    )}
                  </article>
                ))}
              </section>
            );
          })}
        </div>
      )}
    </>
  );
}
