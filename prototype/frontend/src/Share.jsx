import { useState } from 'react';
import { Link } from 'react-router-dom';
import Field from './Field';
import { useLoad } from './useApi';
import { fieldErrors, Status } from './ui';

const inDays = (n) => new Date(Date.now() + n * 86400000).toISOString().slice(0, 10);

export default function Share({ call }) {
  const portfolio = useLoad(call, '/portfolio');
  const [selected, setSelected] = useState([]);
  const [verifiers, setVerifiers] = useState(null);
  const [verifierId, setVerifierId] = useState('');
  const [purpose, setPurpose] = useState('');
  const [endDate, setEndDate] = useState(inDays(30));
  const [review, setReview] = useState(null);
  const [consent, setConsent] = useState(false);
  const [code, setCode] = useState('');
  const [message, setMessage] = useState('');

  const request = { credentialIds: selected, verifierId: verifierId || null, purpose, endDate };
  const toggle = (id) =>
    setSelected((list) => (list.includes(id) ? list.filter((x) => x !== id) : [...list, id]));

  async function run(action) {
    setMessage('');
    try {
      await action();
    } catch (e) {
      setMessage(fieldErrors(e));
    }
  }

  function search(event) {
    event.preventDefault();
    const text = new FormData(event.target).get('search');
    run(async () => {
      setVerifiers(await call(`/verifiers?search=${encodeURIComponent(text)}`));
      setVerifierId('');
    });
  }

  if (code) {
    return (
      <>
        <h1>Credential shared</h1>
        <p role="status">Share code: <strong className="code">{code}</strong></p>
        <p>Only the verifier you chose can use it, after signing in.</p>
        <p><Link to="/shares">View my shares</Link></p>
      </>
    );
  }
  if (review) {
    return (
      <>
        <h1>Review and consent</h1>
        <table>
          <tbody>
            <tr><th>Credentials</th><td>{review.credentials.join(', ')}</td></tr>
            <tr><th>Verifier</th><td>{review.verifier}</td></tr>
            <tr><th>Purpose</th><td>{review.purpose}</td></tr>
            <tr><th>Visible to the verifier</th><td>{review.visibleFields.join(', ')}</td></tr>
            <tr><th>Access ends</th><td>{review.endDate}</td></tr>
          </tbody>
        </table>
        <label className="check">
          <input type="checkbox" checked={consent} onChange={(e) => setConsent(e.target.checked)} />
          I explicitly consent to share these details with this verifier for this purpose.
        </label>
        {message && <p className="error" role="alert">{message}</p>}
        <p>
          <button className="secondary" onClick={() => { setReview(null); setConsent(false); }}>Back</button>{' '}
          <button disabled={!consent}
            onClick={() => run(async () => setCode((await call('/shares', { body: { ...request, consent } })).shareCode))}>
            Confirm share
          </button>
        </p>
      </>
    );
  }
  const shareable = portfolio.data?.filter((c) => c.state !== 'REVOKED');
  return (
    <>
      <h1>Share credentials</h1>
      <Status data={portfolio.data} error={portfolio.error} />
      {shareable && (
        <div className="form">
          <h2>1. Credentials</h2>
          {shareable.length === 0 && <p>You have no credentials that can be shared.</p>}
          {shareable.map((c) => (
            <label className="check" key={c.id}>
              <input type="checkbox" checked={selected.includes(c.id)} onChange={() => toggle(c.id)} />
              {c.competency} · {c.level} · {c.issuer}
            </label>
          ))}

          <h2>2. Verifier</h2>
          <form onSubmit={search}>
            <Field label="Search by name, organisation or e-mail" name="search" />
            <button type="submit" className="secondary">Search</button>
          </form>
          {verifiers?.length === 0 && <p>No active verifier matches.</p>}
          {verifiers?.map((v) => (
            <label className="check" key={v.id}>
              <input type="radio" name="verifier" checked={verifierId === v.id} onChange={() => setVerifierId(v.id)} />
              {v.name} · {v.organisation} · {v.email}
            </label>
          ))}

          <h2>3. Purpose and end date</h2>
          <Field label="Purpose (10 to 500 characters)" name="purpose" value={purpose} maxLength={500}
            onChange={(e) => setPurpose(e.target.value)} />
          <Field label="Access ends" name="endDate" type="date" value={endDate} min={inDays(0)} max={inDays(365)}
            onChange={(e) => setEndDate(e.target.value)} />
          {message && <p className="error" role="alert">{message}</p>}
          <button disabled={!selected.length || !verifierId || purpose.trim().length < 10}
            onClick={() => run(async () => setReview(await call('/shares/review', { body: request })))}>
            Review
          </button>
        </div>
      )}
    </>
  );
}
