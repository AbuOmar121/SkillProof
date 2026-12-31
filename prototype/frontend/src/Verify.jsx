import { useEffect, useRef, useState } from 'react';
import Alert from './components/Alert';
import DataTable from './components/DataTable';
import DetailList from './components/DetailList';
import EmptyState from './components/EmptyState';
import Field from './Field';
import { useLoad } from './useApi';
import { Status } from './ui';

const RESULT = {
  VALID: '✔ VALID',
  EXPIRED: '⏳ EXPIRED',
  REVOKED: '✖ REVOKED',
  UNVERIFIED: '? UNVERIFIED',
};

/** Scrolls to the referenced element when value changes, so that it is not left below the screen. */
function useReveal(value) {
  const ref = useRef(null);
  useEffect(() => {
    if (value) ref.current?.scrollIntoView({ block: 'nearest' });
  }, [value]);
  return ref;
}

function Result({ response }) {
  const reveal = useReveal(response);
  const d = response.details;
  return (
    <div className="panel outcome" role="status" ref={reveal}>
      <p className={`badge result ${response.result.toLowerCase()}`}>{RESULT[response.result]}</p>
      <p>Checked {new Date(response.checkedAt).toLocaleString()}</p>
      {d ? (
        <DetailList items={[
          ['Learner', d.learner],
          ['Competency', d.competency],
          ['Level', d.level],
          ['Issuer', d.issuer],
          ['Valid', `${d.validFrom} to ${d.validUntil || 'no end date'}`],
        ]} />
      ) : <p>The credential could not be verified. No details are shown.</p>}
    </div>
  );
}

export default function Verify({ call }) {
  const shares = useLoad(call, '/shares');
  const [open, setOpen] = useState(null);
  const [response, setResponse] = useState(null);
  const [message, setMessage] = useState('');
  const openedShare = useReveal(open);
  const refusal = useReveal(message);

  async function run(action) {
    setMessage('');
    setResponse(null);
    try {
      await action();
    } catch (e) {
      // After a refusal nothing from the share stays on screen.
      if (e.status === 403) setOpen(null);
      setMessage(e.message);
    }
  }

  const openCode = (code) =>
    run(async () => setOpen(await call(`/verification/shares/${encodeURIComponent(code)}`)));

  const check = (identifier) =>
    run(async () =>
      setResponse(await call('/verification/checks', { body: { grantId: open.grantId, identifier } })));

  return (
    <>
      <h1>Received shares</h1>
      <div className={open ? 'verify split' : 'verify'}>
        <div>
          <form className="form" onSubmit={(e) => { e.preventDefault(); openCode(new FormData(e.target).get('code')); }}>
            <Field label="Open by share code" name="code" required maxLength={12} />
            <button type="submit">Open</button>
          </form>
          <div ref={refusal}><Alert>{message}</Alert></div>
          <Status data={shares.data} error={shares.error} />
          {shares.data?.length === 0 && <EmptyState>No shares yet.</EmptyState>}
          {shares.data?.length > 0 && (
            <DataTable rows={shares.data} rowKey={(g) => g.id} columns={[
              { title: 'Learner', cell: (g) => g.learner },
              { title: 'Purpose', cell: (g) => g.purpose },
              { title: 'Access ends', cell: (g) => g.endDate },
              { title: 'Status', cell: (g) => (g.status === 'ACTIVE'
                ? <button className="secondary" onClick={() => openCode(g.shareCode)}>Open</button>
                : <span className={`badge ${g.status.toLowerCase()}`}>{g.status.toLowerCase()}</span>) },
            ]} />
          )}
        </div>
        {open && (
          <section className="panel opened" ref={openedShare}>
            <h2>Shared credentials</h2>
            <ul className="checks">
              {open.credentials.map((c) => (
                <li key={c.id}><span>{c.competency}</span> <button className="secondary" onClick={() => check(c.id)}>Verify</button></li>
              ))}
            </ul>
            <form className="form" onSubmit={(e) => { e.preventDefault(); check(new FormData(e.target).get('identifier')); }}>
              <Field label="Or check a credential identifier" name="identifier" required maxLength={100} />
              <button type="submit" className="secondary">Check</button>
            </form>
            {response && <Result response={response} />}
          </section>
        )}
      </div>
    </>
  );
}
