import { useState } from 'react';
import Alert from './components/Alert';
import DataTable from './components/DataTable';
import EmptyState from './components/EmptyState';
import SelectField from './components/SelectField';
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
      <SelectField label="Reason (required)" name="reason" required defaultValue="">
        <option value="" disabled>Select…</option>
        {reasons.map((r) => <option key={r.value} value={r.value}>{r.label}</option>)}
      </SelectField>
      <Field label="Comment (required for Other)" name="comment" maxLength={500} />
      <Alert>{message}</Alert>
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
      <Alert notice>{message}</Alert>
      {data?.length === 0 && <EmptyState>No credentials issued yet.</EmptyState>}
      {data?.length > 0 && (
        <DataTable rows={data} rowKey={(c) => c.id} columns={[
          { title: 'Learner', cell: (c) => c.learner },
          { title: 'Competency', cell: (c) => c.competency },
          { title: 'Level', cell: (c) => c.level },
          { title: 'Issued', cell: (c) => c.issuedOn },
          { title: 'Status', cell: (c) => <Badge state={c.state} /> },
          { title: 'Actions', cell: (c) => c.state !== 'REVOKED' && <button className="link dark" onClick={() => start(c)}>Revoke</button> },
        ]} />
      )}
      {revoking && (
        <RevokeForm key={revoking.credential.id} call={call} {...revoking} onCancel={() => setRevoking(null)}
          onDone={() => { setRevoking(null); setMessage('Credential revoked.'); reload(); }} />
      )}
    </>
  );
}
