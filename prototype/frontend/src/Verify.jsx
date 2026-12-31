import { useState } from 'react';
import Field from './Field';
import { useLoad } from './useApi';
import { Status } from './ui';

const RESULT = {
  VALID: '✔ VALID',
  EXPIRED: '⏳ EXPIRED',
  REVOKED: '✖ REVOKED',
  UNVERIFIED: '? UNVERIFIED',
};

function Result({ response }) {
  const d = response.details;
  return (
    <div className="panel" role="status">
      <p className={`badge result ${response.result.toLowerCase()}`}>{RESULT[response.result]}</p>
      <p>Checked {new Date(response.checkedAt).toLocaleString()}</p>
      {d ? (
        <table>
          <tbody>
            <tr><th>Learner</th><td>{d.learner}</td></tr>
            <tr><th>Competency</th><td>{d.competency}</td></tr>
            <tr><th>Level</th><td>{d.level}</td></tr>
            <tr><th>Issuer</th><td>{d.issuer}</td></tr>
            <tr><th>Valid</th><td>{d.validFrom} to {d.validUntil || 'no end date'}</td></tr>
          </tbody>
        </table>
      ) : <p>The credential could not be verified. No details are shown.</p>}
    </div>
  );
}

export default function Verify({ call }) {
  const shares = useLoad(call, '/shares');
  const [open, setOpen] = useState(null);
  const [response, setResponse] = useState(null);
  const [message, setMessage] = useState('');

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
      <form className="form" onSubmit={(e) => { e.preventDefault(); openCode(new FormData(e.target).get('code')); }}>
        <Field label="Open by share code" name="code" required maxLength={12} />
        <button type="submit">Open</button>
      </form>
      {message && <p className="error" role="alert">{message}</p>}
      <Status data={shares.data} error={shares.error} />
      {shares.data?.length === 0 && <p>No shares yet.</p>}
      {shares.data?.length > 0 && (
        <table>
          <thead><tr><th>Learner</th><th>Purpose</th><th>Access ends</th><th>Status</th></tr></thead>
          <tbody>
            {shares.data.map((g) => (
              <tr key={g.id}>
                <td>{g.learner}</td><td>{g.purpose}</td><td>{g.endDate}</td>
                <td>{g.status === 'ACTIVE'
                  ? <button className="link dark" onClick={() => openCode(g.shareCode)}>Open</button>
                  : g.status.toLowerCase()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {open && (
        <section>
          <h2>Shared credentials</h2>
          <ul>
            {open.credentials.map((c) => (
              <li key={c.id}>{c.competency} <button className="secondary" onClick={() => check(c.id)}>Verify</button></li>
            ))}
          </ul>
          <form className="form" onSubmit={(e) => { e.preventDefault(); check(new FormData(e.target).get('identifier')); }}>
            <Field label="Or check a credential identifier" name="identifier" required maxLength={100} />
            <button type="submit" className="secondary">Check</button>
          </form>
          {response && <Result response={response} />}
        </section>
      )}
    </>
  );
}
