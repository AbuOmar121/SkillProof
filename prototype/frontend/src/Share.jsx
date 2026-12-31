import { useState } from 'react';
import { Link } from 'react-router-dom';
import Alert from './components/Alert';
import DetailList from './components/DetailList';
import EmptyState from './components/EmptyState';
import Steps from './components/Steps';
import Field from './Field';
import { useLoad } from './useApi';
import { fieldErrors, Status } from './ui';

const inDays = (n) => new Date(Date.now() + n * 86400000).toISOString().slice(0, 10);
const STEPS = ['Select', 'Consent', 'Share code'];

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
        <Steps steps={STEPS} current={2} />
        <div className="panel success form">
          <p role="status">Share code: <strong className="code share-code">{code}</strong></p>
          <p>Only the verifier you chose can use it, after signing in.</p>
          <p><Link to="/shares">View my shares</Link></p>
        </div>
      </>
    );
  }
  if (review) {
    return (
      <>
        <h1>Review and consent</h1>
        <Steps steps={STEPS} current={1} />
        <div className="form">
          <DetailList items={[
            ['Credentials', review.credentials.join(', ')],
            ['Verifier', review.verifier],
            ['Purpose', review.purpose],
            ['Visible to the verifier', review.visibleFields.join(', ')],
            ['Access ends', review.endDate],
          ]} />
            <div className="consent">
              <label className="check">
                <input type="checkbox" checked={consent} onChange={(e) => setConsent(e.target.checked)} />
                I explicitly consent to share these details with this verifier for this purpose.
              </label>
            </div>
          <Alert>{message}</Alert>
          <p>
            <button className="secondary" onClick={() => { setReview(null); setConsent(false); }}>Back</button>{' '}
            <button disabled={!consent}
              onClick={() => run(async () => setCode((await call('/shares', { body: { ...request, consent } })).shareCode))}>
              Confirm share
            </button>
          </p>
        </div>
      </>
    );
  }
  const shareable = portfolio.data?.filter((c) => c.state !== 'REVOKED');
  const missing = [
    !selected.length && 'choose a credential',
    !verifierId && 'choose a verifier',
    purpose.trim().length < 10 && 'describe the purpose in at least 10 characters',
  ].filter(Boolean);
  return (
    <>
      <h1>Share credentials</h1>
      <Steps steps={STEPS} current={0} />
      <Status data={portfolio.data} error={portfolio.error} />
      {shareable && (
        <div className="form">
          <h2 id="share-credentials">Credentials</h2>
          {shareable.length === 0 && <EmptyState>You have no credentials that can be shared.</EmptyState>}
          <div role="group" aria-labelledby="share-credentials">
            {shareable.map((c) => (
              <label className="check option" key={c.id}>
                <input type="checkbox" checked={selected.includes(c.id)} onChange={() => toggle(c.id)} />
                <span><strong>{c.competency}</strong><small>{c.level} · {c.issuer}</small></span>
              </label>
            ))}
          </div>

          <h2 id="share-verifier">Verifier</h2>
          <form onSubmit={search} className="search">
            <Field label="Search by name, organisation or e-mail" name="search" />
            <button type="submit" className="secondary">Search</button>
          </form>
          {verifiers?.length === 0 && <EmptyState>No active verifier matches.</EmptyState>}
          <div role="radiogroup" aria-labelledby="share-verifier">
            {verifiers?.map((v) => (
              <label className="check option" key={v.id}>
                <input type="radio" name="verifier" checked={verifierId === v.id} onChange={() => setVerifierId(v.id)} />
                <span><strong>{v.name}</strong><small>{v.organisation} · {v.email}</small></span>
              </label>
            ))}
          </div>

          <h2>Purpose and end date</h2>
          <Field label="Purpose (10 to 500 characters)" name="purpose" value={purpose} maxLength={500}
            onChange={(e) => setPurpose(e.target.value)} />
          <Field label="Access ends" name="endDate" type="date" value={endDate} min={inDays(0)} max={inDays(365)}
            onChange={(e) => setEndDate(e.target.value)} />
          <Alert>{message}</Alert>
          {missing.length > 0 && <p className="hint" id="review-hint">To review, {missing.join(', ')}.</p>}
          <button disabled={missing.length > 0} aria-describedby={missing.length ? 'review-hint' : undefined}
            onClick={() => run(async () => setReview(await call('/shares/review', { body: request })))}>
            Review
          </button>
        </div>
      )}
    </>
  );
}
