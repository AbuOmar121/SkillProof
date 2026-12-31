import { useState } from 'react';
import Alert from './components/Alert';
import EmptyState from './components/EmptyState';
import { useLoad } from './useApi';
import { Status } from './ui';

const STATUS = { ACTIVE: '● Active', WITHDRAWN: '✖ Withdrawn', EXPIRED: '⏳ Expired' };

export default function Shares({ call }) {
  const { data, error, reload } = useLoad(call, '/shares');
  const [message, setMessage] = useState('');

  async function withdraw(grant) {
    if (!window.confirm(`Withdraw consent for ${grant.verifier}? The verifier loses access immediately. Past checks stay in your history.`)) {
      return;
    }
    try {
      await call(`/shares/${grant.id}/withdraw`, { method: 'POST' });
      setMessage('Consent withdrawn.');
    } catch (e) {
      setMessage(e.message);
    }
    reload();
  }

  return (
    <>
      <h1>My shares and consent history</h1>
      <Status data={data} error={error} />
      <Alert notice>{message}</Alert>
      {data?.length === 0 && <EmptyState>You have not shared anything yet.</EmptyState>}
      {data?.map((g) => (
        <section className="panel" key={g.id}>
          <h2>{g.verifier} · {g.verifierOrganisation}</h2>
          <p><strong>{STATUS[g.status]}</strong> · ends {g.endDate} · code <span className="code">{g.shareCode}</span></p>
          <p>Purpose: {g.purpose}</p>
          <p>Credentials: {g.credentials.map((c) => c.competency).join(', ')}</p>
          {g.accesses.length === 0 ? <p>Not accessed yet.</p> : (
            <ul>{g.accesses.map((a, i) => <li key={i}>{new Date(a.time).toLocaleString()} — {a.event}</li>)}</ul>
          )}
          {g.status === 'ACTIVE' && <button className="danger" onClick={() => withdraw(g)}>Withdraw consent</button>}
        </section>
      ))}
    </>
  );
}
