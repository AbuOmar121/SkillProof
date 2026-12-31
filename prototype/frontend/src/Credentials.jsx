import { useState } from 'react';
import Field from './Field';
import { useLoad } from './useApi';
import { Badge, fieldErrors, Status } from './ui';

function RevokeForm({ call, credential, reasons, onDone, onCancel }) {
  const [message, setMessage] = useState('');

  async function submit(event) {
    event.preventDefault();
    try {
      await call(`/credentials/${credential.id}/revocation`, {
        body: Object.fromEntries(new FormData(event.target)),
      });
      onDone();
    } catch (e) {
      setMessage(fieldErrors(e));
    }
  }

  return (
    <form className="panel warning form" onSubmit={submit} aria-labelledby="revoke-title">
      <h2 id="revoke-title">Revoke credential?</h2>
      <p>{credential.competency} · {credential.learner}</p>
      <p><strong>This cannot be undone.</strong> All later checks will return REVOKED.</p>
      <div className="field">
        <label htmlFor="reason">Reason (required)</label>
        <select id="reason" name="reason" required defaultValue="">
          <option value="" disabled>Select…</option>
          {reasons.map((r) => <option key={r.value} value={r.value}>{r.label}</option>)}
        </select>
      </div>
      <Field label="Comment (required for Other)" name="comment" maxLength={500} />
      {message && <p className="error" role="alert">{message}</p>}
      <button type="button" className="secondary" onClick={onCancel}>Cancel</button>{' '}
      <button type="submit" className="danger">Revoke</button>
    </form>
  );
}

export default function Credentials({ call }) {
  const { data, error, reload } = useLoad(call, '/credentials');
  const [revoking, setRevoking] = useState(null);
  const [message, setMessage] = useState('');

  async function start(credential) {
    setMessage('');
    try {
      setRevoking({ credential, reasons: await call(`/credentials/${credential.id}/revocation`) });
    } catch (e) {
      setMessage(e.message);
    }
  }

  return (
    <>
      <h1>Issued credentials</h1>
      <Status data={data} error={error} />
      {message && <p role="status">{message}</p>}
      {data?.length === 0 && <p>No credentials issued yet.</p>}
      {data?.length > 0 && (
        <table>
          <thead><tr><th>Learner</th><th>Competency</th><th>Level</th><th>Issued</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
            {data.map((c) => (
              <tr key={c.id}>
                <td>{c.learner}</td><td>{c.competency}</td><td>{c.level}</td><td>{c.issuedOn}</td>
                <td><Badge state={c.state} /></td>
                <td>{c.state !== 'REVOKED' && <button className="link dark" onClick={() => start(c)}>Revoke</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {revoking && (
        <RevokeForm key={revoking.credential.id} call={call} {...revoking} onCancel={() => setRevoking(null)}
          onDone={() => { setRevoking(null); setMessage('Credential revoked.'); reload(); }} />
      )}
    </>
  );
}
