import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, session, useLoad } from './api';
import { Pager, Status, values } from './ui';

export default function Books() {
  const admin = session().role === 'ADMIN';
  const [q, setQ] = useState('');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);
  const [selected, setSelected] = useState<any>(null);
  const [message, setMessage] = useState('');
  const go = useNavigate();
  const cats = useLoad('/api/categories');
  const books = useLoad(`/api/books?q=${encodeURIComponent(q)}&page=${page}&size=5` + (category && `&categoryId=${category}`));

  const run = async (action: () => Promise<any>) => {
    try { await action(); setMessage(''); } catch (x: any) { setMessage(x.message); }
  };
  const options = cats.data?.map((c: any) => <option key={c.id} value={c.id}>{c.name}</option>);

  function order(e: any) {
    const f = values(e);
    run(async () => {
      const o = await api('/api/orders', 'POST', { address: f.address, items: [{ bookId: selected.id, quantity: Number(f.quantity) }] });
      go('/orders/' + o.orderNumber);
    });
  }
  function addBook(e: any) {
    const f = values(e); const form = e.target;
    run(async () => { await api('/api/books', 'POST', f); form.reset(); books.reload(); });
  }
  function addCategory(e: any) {
    const f = values(e); const form = e.target;
    run(async () => { await api('/api/categories', 'POST', f); form.reset(); cats.reload(); });
  }

  return (
    <>
      <h2>Books</h2>
      <input placeholder="Search title" value={q} onChange={e => { setQ(e.target.value); setPage(0); }} />
      <select value={category} onChange={e => { setCategory(e.target.value); setPage(0); }}>
        <option value="">All categories</option>{options}
      </select>
      <p className="error">{message}</p>
      <Status {...books} empty={books.data?.items.length === 0} />
      {books.data?.items.map((b: any) => (
        <p key={b.id}>{b.title} - {b.author} - ETB {b.price} <button onClick={() => setSelected(b)}>Details</button></p>
      ))}
      {books.data && <Pager page={page} total={books.data.totalPages} onPage={setPage} />}
      {selected && (
        <section>
          <h3>{selected.title}</h3>
          <p>Author: {selected.author} | ISBN: {selected.isbn} | Category: {selected.category} | Stock: {selected.stock}</p>
          {!admin && (
            <form onSubmit={order}>
              <input name="quantity" type="number" min={1} defaultValue={1} required />
              <input name="address" placeholder="Delivery address" required />
              <button>Order</button>
            </form>
          )}
        </section>
      )}
      {admin && (
        <section>
          <h3>Add category</h3>
          <form onSubmit={addCategory}><input name="name" placeholder="Name" required /><button>Add</button></form>
          <h3>Add book</h3>
          <form onSubmit={addBook}>
            {['isbn', 'title', 'author'].map(n => <input key={n} name={n} placeholder={n} required />)}
            <input name="price" type="number" min={1} placeholder="price" required />
            <input name="stock" type="number" min={0} placeholder="stock" required />
            <select name="categoryId" required>{options}</select>
            <button>Add</button>
          </form>
        </section>
      )}
    </>
  );
}
