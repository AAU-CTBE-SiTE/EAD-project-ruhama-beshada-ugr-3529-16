import { useEffect, useState } from 'react';
const BASE = import.meta.env.VITE_API_BASE_URL;

// sessionStorage: survives a refresh, cleared when the tab closes.
export const session = () => JSON.parse(sessionStorage.getItem('session') || 'null');

export async function api(path: string, method = 'GET', body?: unknown): Promise<any> {
  const s = session();
  const res = await fetch(BASE + path, {
    method,
    headers: { 'Content-Type': 'application/json', ...(s && { Authorization: 'Bearer ' + s.token }) },
    body: body ? JSON.stringify(body) : undefined,
  });
  const data = await res.json().catch(() => null);
  if (res.status === 401 && s) { sessionStorage.clear(); location.href = '/login'; }
  if (!res.ok) throw new Error(data?.detail || 'Request failed (' + res.status + ')');
  return data;
}

export function useLoad(path: string) {
  const [state, setState] = useState<any>({ loading: true });
  const [version, setVersion] = useState(0);
  useEffect(() => {
    let current = true;
    setState({ loading: true });
    api(path).then(data => current && setState({ data }), e => current && setState({ error: e.message }));
    return () => { current = false; };
  }, [path, version]);
  return { ...state, reload: () => setVersion(v => v + 1) };
}
