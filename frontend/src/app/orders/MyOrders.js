'use client';

import { useState } from 'react';
import Link from 'next/link';
import { Empty, ErrorNote, Loading, PageHeader } from '@/components/ui';
import { useToast } from '@/context/toast';
import { api } from '@/lib/api';
import { label, money, ORDER_STATUSES, when } from '@/lib/format';
import { useLoad } from '@/lib/useLoad';

const METHODS = ['CASH', 'CARD', 'MOBILE_BANKING'];

const load = async () => {
  const [orders, payments] = await Promise.all([api.myOrders(), api.myPayments()]);
  const byOrder = Object.fromEntries(payments.map((p) => [p.orderId, p]));
  return orders.sort((a, b) => b.id - a.id).map((order) => ({ ...order, payment: byOrder[order.id] }));
};

export default function MyOrders() {
  const { data: orders, error, reload } = useLoad(load, 5000);

  return (
    <>
      <PageHeader eyebrow="Your table" title="My orders" />
      <ErrorNote message={error} />
      {!orders && !error && <Loading />}
      {orders?.length === 0 && (
        <Empty title="No orders yet">
          <Link className="btn primary" href="/">Browse the menu</Link>
        </Empty>
      )}
      <div className="stack">
        {orders?.map((order) => <OrderCard key={order.id} order={order} reload={reload} />)}
      </div>
    </>
  );
}

function OrderCard({ order, reload }) {
  const step = ORDER_STATUSES.indexOf(order.status);

  return (
    <article className="card order">
      <div className="order-head">
        <div>
          <h3>Order #{order.id}</h3>
          <small className="muted">{when(order.createdAt)}{order.tableNumber && ` · Table ${order.tableNumber}`}</small>
        </div>
        <span className={`pill ${order.status}`}>{label(order.status)}</span>
      </div>

      <ol className="tracker">
        {ORDER_STATUSES.map((status, i) => (
          <li key={status} className={i <= step ? 'done' : ''} aria-current={i === step ? 'step' : undefined}>
            {label(status)}
          </li>
        ))}
      </ol>

      <ul className="lines">
        {order.orderItems.map((item, i) => (
          <li key={i}><span>{item.quantity} × {item.itemName}</span><span>{money(item.subtotal)}</span></li>
        ))}
      </ul>
      <div className="total"><span>Total</span><strong>{money(order.totalAmount)}</strong></div>

      <PaymentPanel order={order} reload={reload} />
    </article>
  );
}

function PaymentPanel({ order, reload }) {
  const { payment } = order;
  const [method, setMethod] = useState('CASH');
  const [reference, setReference] = useState('');
  const [busy, setBusy] = useState(false);
  const toast = useToast();

  if (payment && payment.status !== 'FAILED') {
    return (
      <div className="payment">
        <span className={`pill ${payment.status}`}>
          {payment.status === 'PAID' ? 'Paid' : 'Awaiting confirmation'}
        </span>
        <small className="muted">{label(payment.paymentMethod)}{payment.transactionId && ` · ${payment.transactionId}`}</small>
      </div>
    );
  }

  const submit = async (event) => {
    event.preventDefault();
    setBusy(true);
    try {
      await api.pay({
        orderId: order.id,
        paymentMethod: method,
        transactionId: method === 'CASH' ? null : reference.trim() || null,
      });
      toast('Payment sent. A manager will confirm it.');
    } catch (e) {
      toast(e.message, 'error');
    }
    await reload();
    setBusy(false);
  };

  return (
    <form className="payment" onSubmit={submit}>
      {payment && <p className="error-note">Your last payment failed. Please try again.</p>}
      <div className="segmented" role="radiogroup" aria-label="Payment method">
        {METHODS.map((m) => (
          <label key={m} className={method === m ? 'active' : ''}>
            <input type="radio" name={`method-${order.id}`} checked={method === m} onChange={() => setMethod(m)} />
            {label(m)}
          </label>
        ))}
      </div>
      {method !== 'CASH' && (
        <input placeholder="Transaction ID (optional)" aria-label="Transaction ID" maxLength={255} value={reference} onChange={(e) => setReference(e.target.value)} />
      )}
      <button className="btn primary" disabled={busy}>Pay {money(order.totalAmount)}</button>
    </form>
  );
}
