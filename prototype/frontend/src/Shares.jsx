import { useState } from 'react';
import Alert from './components/Alert';
import DetailList from './components/DetailList';
import EmptyState from './components/EmptyState';
import { useLoad } from './useApi';
import { Badge, Status } from './ui';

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
      <div className="grants">
        {data?.map((g) => (
          <section className="panel" key={g.id}>
            <Badge state={g.status} />
            <h2>{g.verifier} · {g.verifierOrganisation}</h2>
            <DetailList items={[
              ['Access ends', g.endDate],
              ['Share code', <span className="code">{g.shareCode}</span>],
              ['Purpose', g.purpose],
              ['Credentials', g.credentials.map((c) => c.competency).join(', ')],
            ]} />
            <h3>Access log</h3>
            {g.accesses.length === 0 ? <p>Not accessed yet.</p> : (
              <ol className="timeline">
                {g.accesses.map((a, i) => <li key={i}>{new Date(a.time).toLocaleString()} — {a.event}</li>)}
              </ol>
            )}
            {g.status === 'ACTIVE' && <button className="danger" onClick={() => withdraw(g)}>Withdraw consent</button>}
          </section>
        ))}
      </div>
    </>
  );
}
