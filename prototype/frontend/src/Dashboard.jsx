import { useEffect, useState } from 'react';
import { api } from './api';

const TITLES = {
  ADMIN: 'Administrator',
  ISSUER_STAFF: 'Issuer Staff',
  LEARNER: 'Learner',
  VERIFIER: 'Verifier',
};

export default function Dashboard({ session, onExpired }) {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api('/dashboard', { token: session.token })
      .then(setData)
      .catch((e) => (e.status === 401 ? onExpired() : setError(e.message)));
  }, [session, onExpired]);

  if (error) return <p className="error" role="alert">{error}</p>;
  if (!data) return <p role="status">Loading…</p>;
  return (
    <>
      <h1>{TITLES[data.role]} dashboard</h1>
      <p>Welcome, {data.fullName}.</p>
    </>
  );
}
