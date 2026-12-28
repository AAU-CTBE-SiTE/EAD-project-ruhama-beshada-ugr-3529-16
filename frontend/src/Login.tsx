import { useState } from 'react';
import { api } from './api';
import { values } from './ui';

export default function Login() {
  const [register, setRegister] = useState(false);
  const [error, setError] = useState('');
  async function submit(e: any) {
    const form = values(e);
    try {
      const data = await api('/api/auth/' + (register ? 'register' : 'login'), 'POST', form);
      sessionStorage.setItem('session', JSON.stringify(data));
      location.href = '/';
    } catch (x: any) { setError(x.message); }
  }
  return (
    <form onSubmit={submit}>
      <h2>{register ? 'Create account' : 'Log in'}</h2>
      <input name="email" type="email" placeholder="Email" required />
      <input name="password" type="password" placeholder="Password (8+ characters)" minLength={8} required />
      <button>{register ? 'Register' : 'Log in'}</button>{' '}
      <button type="button" onClick={() => setRegister(!register)}>{register ? 'I have an account' : 'New here?'}</button>
      <p className="error">{error}</p>
    </form>
  );
}
