import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api, session, useLoad } from './api';
import { Pager, Status } from './ui';

const NEXT: any = { PENDING: 'CONFIRMED', CONFIRMED: 'SHIPPED', SHIPPED: 'DELIVERED' };

export function Orders() {
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(0);
  const orders = useLoad(`/api/orders?page=${page}&size=5` + (status && `&status=${status}`));
  return (
    <>
      <h2>Orders</h2>
      <select value={status} onChange={e => { setStatus(e.target.value); setPage(0); }}>
        <option value="">All statuses</option>
        {['PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'].map(s => <option key={s}>{s}</option>)}
      </select>
      <Status {...orders} empty={orders.data?.items.length === 0} />
      {orders.data?.items.map((o: any) => (
        <p key={o.orderNumber}><Link to={'/orders/' + o.orderNumber}>{o.orderNumber}</Link> - {o.status} - ETB {o.total}</p>
      ))}
      {orders.data && <Pager page={page} total={orders.data.totalPages} onPage={setPage} />}
    </>
  );
}

export function OrderDetail() {
  const { number } = useParams();
  const admin = session().role === 'ADMIN';
  const order = useLoad('/api/orders/' + number);
  const [error, setError] = useState('');
  const o = order.data;
  const run = async (path: string, method: string, body?: unknown) => {
    try { await api(`/api/orders/${number}/${path}`, method, body); setError(''); order.reload(); }
    catch (x: any) { setError(x.message); }
  };
  if (!o) return <Status {...order} />;
  return (
    <>
      <h2>{o.orderNumber}</h2>
      <p>Status: <b>{o.status}</b> | Total: ETB {o.total} | Address: {o.address}</p>
      {o.items.map((i: any) => <p key={i.bookId}>{i.title}: {i.quantity} x ETB {i.unitPrice}</p>)}
      {admin && NEXT[o.status] && <button onClick={() => run('status', 'PATCH', { status: NEXT[o.status] })}>Mark {NEXT[o.status]}</button>}{' '}
      {(o.status === 'PENDING' || (admin && o.status === 'CONFIRMED')) && <button onClick={() => run('cancel', 'POST')}>Cancel order</button>}
      <p className="error">{error}</p>
    </>
  );
}
