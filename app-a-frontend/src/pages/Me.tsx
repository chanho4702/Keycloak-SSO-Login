import { useEffect, useState } from 'react';
import { getUser, API_BASE } from '../auth';

export default function Me() {
  const [data, setData] = useState<unknown>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getUser().then((user) => {
      if (!user) { setError('로그인이 필요합니다'); return; }
      fetch(`${API_BASE}/api/me`, {
        headers: { Authorization: `Bearer ${user.access_token}` },
      })
        .then((r) => (r.ok ? r.json() : Promise.reject(`HTTP ${r.status}`)))
        .then(setData)
        .catch((e) => setError(String(e)));
    });
  }, []);

  if (error) return <pre style={{ color: 'red' }}>{error}</pre>;
  return <pre style={{ padding: 24 }}>{JSON.stringify(data, null, 2)}</pre>;
}
