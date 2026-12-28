import { useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from './api';
import { values } from './ui';

export default function Assistant() {
  const [state, setState] = useState<any>({});
  async function ask(e: any) {
    const { question } = values(e);
    setState({ loading: true });
    try { setState({ data: await api('/api/ai/ask', 'POST', { question }) }); }
    catch (x: any) { setState({ error: x.message }); }
  }
  const d = state.data;
  return (
    <>
      <h2>AI Assistant</h2>
      <form onSubmit={ask}>
        <input name="question" maxLength={500} placeholder="Ask about books or your orders" required />
        <button disabled={state.loading}>Ask</button>
      </form>
      {!d && !state.loading && !state.error && <p>Try: What is the status of my orders?</p>}
      {state.loading && <p>Thinking... this can take a minute.</p>}
      <p className="error">{state.error}</p>
      {d && (
        <>
          <p style={{ whiteSpace: 'pre-wrap' }}>{d.answer}</p>
          {d.orders.length > 0 && (
            <table><tbody>
              {d.orders.map((o: any, i: number) => (
                <tr key={i}><td><Link to={'/orders/' + o.orderNumber}>{o.orderNumber}</Link></td><td>{o.status}</td><td>ETB {o.total}</td></tr>
              ))}
            </tbody></table>
          )}
          <small>Tools used: {d.toolsUsed.join(', ') || 'none'}</small>
        </>
      )}
    </>
  );
}
