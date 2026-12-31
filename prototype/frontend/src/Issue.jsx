import { useState } from 'react';
import { Link } from 'react-router-dom';
import Alert from './components/Alert';
import DetailList from './components/DetailList';
import SelectField from './components/SelectField';
import Steps from './components/Steps';
import Field from './Field';
import { useLoad } from './useApi';
import { fieldErrors, Status } from './ui';

const today = () => new Date().toISOString().slice(0, 10);
const STEPS = ['Details', 'Confirm', 'Issued'];

const options = (entries) => [
  <option key="" value="">Select…</option>,
  ...entries.map(([id, text]) => <option key={id} value={id}>{text}</option>),
];

export default function Issue({ call }) {
  const { data, error } = useLoad(call, '/issuance/options');
  const [award, setAward] = useState({ learnerId: '', competencyId: '', levelId: '', validFrom: today(), validUntil: '' });
  const [evidence, setEvidence] = useState([]);
  const [summary, setSummary] = useState(null);
  const [issued, setIssued] = useState(false);
  const [message, setMessage] = useState('');

  const set = (key) => (value) =>
    setAward((a) => ({ ...a, [key]: value, ...(key === 'competencyId' && { levelId: '' }) }));
  const competency = data?.competencies.find((c) => c.id === award.competencyId);
  const request = { ...award, validUntil: award.validUntil || null, evidence };

  async function addEvidence(event) {
    event.preventDefault();
    const form = event.target;
    // Read the values now: React runs the state update after the form has been cleared.
    const { file, ...item } = Object.fromEntries(new FormData(form));
    if (file?.size) {
      // The file stays on this computer; only its name and SHA-256 value are sent (A-04).
      const digest = await crypto.subtle.digest('SHA-256', await file.arrayBuffer());
      item.fileName = file.name;
      item.fileHash = [...new Uint8Array(digest)].map((b) => b.toString(16).padStart(2, '0')).join('');
    }
    setEvidence((list) => [...list, item]);
    form.reset();
  }

  async function send(path, done) {
    setMessage('');
    try {
      done(await call(path, { body: request }));
    } catch (e) {
      setMessage(fieldErrors(e));
    }
  }

  const missing = [
    !award.learnerId && 'choose a learner',
    !award.levelId && 'choose a competency and level',
    !award.validFrom && 'set the start date',
    evidence.length === 0 && 'add at least one evidence item',
  ].filter(Boolean);

  if (issued) {
    return (
      <>
        <h1>Credential issued</h1>
        <Steps steps={STEPS} current={2} />
        <div className="panel success form">
          <p role="status">It is now in the learner&apos;s portfolio.</p>
          <p><Link to="/credentials">View issued credentials</Link></p>
        </div>
      </>
    );
  }
  if (summary) {
    return (
      <>
        <h1>Confirm issuance</h1>
        <Steps steps={STEPS} current={1} />
        <div className="form">
          <DetailList items={[
            ['Learner', summary.learner],
            ['Competency', `${summary.competency} (version ${summary.competencyVersion})`],
            ['Level', summary.level],
            ['Issuer', summary.issuer],
            ['Valid', `${award.validFrom} to ${award.validUntil || 'no end date'}`],
            ['Evidence', evidence.map((e) => e.title).join(', ')],
          ]} />
          <Alert>{message}</Alert>
          <div className="actions">
            <button className="secondary" onClick={() => setSummary(null)}>Back</button>
            <button onClick={() => send('/credentials', () => setIssued(true))}>Issue credential</button>
          </div>
        </div>
      </>
    );
  }
  return (
    <>
      <h1>Issue credential</h1>
      <Steps steps={STEPS} current={0} />
      <Status data={data} error={error} />
      {data && (
        <div className="form">
          <section className="panel">
            <h2>Award</h2>
            <SelectField label="Learner" name="learnerId" required value={award.learnerId}
              onChange={(e) => set('learnerId')(e.target.value)}>
              {options(data.learners.map((l) => [l.id, `${l.name} (${l.studentNumber})`]))}
            </SelectField>
            <SelectField label="Competency" name="competencyId" required value={award.competencyId}
              onChange={(e) => set('competencyId')(e.target.value)}>
              {options(data.competencies.map((c) => [c.id, c.title]))}
            </SelectField>
            <SelectField label="Attainment level" name="levelId" required value={award.levelId}
              onChange={(e) => set('levelId')(e.target.value)}>
              {options((competency?.levels || []).map((l) => [l.id, l.name]))}
            </SelectField>
            <Field label="Valid from" name="validFrom" type="date" value={award.validFrom} max={today()}
              onChange={(e) => set('validFrom')(e.target.value)} />
            <Field label="Valid until (optional)" name="validUntil" type="date" value={award.validUntil}
              onChange={(e) => set('validUntil')(e.target.value)} />
          </section>

          <section className="panel">
            <h2>Evidence</h2>
            {evidence.length === 0 ? <p>No evidence added yet. At least one item is required.</p> : (
              <ul className="items">
                {evidence.map((e, i) => (
                  <li key={i}>
                    <span><strong>{e.title}</strong><small>{e.type} · {e.date} · {e.assessor}</small></span>
                    <button type="button" className="secondary" aria-label={`Remove ${e.title}`}
                      onClick={() => setEvidence((l) => l.filter((_, j) => j !== i))}>
                      Remove
                    </button>
                  </li>
                ))}
              </ul>
            )}
            <form onSubmit={addEvidence} id="evidence">
              <Field label="Type" name="type" required maxLength={40} defaultValue="Project" />
              <Field label="Title" name="title" required maxLength={160} />
              <Field label="Description" name="description" required maxLength={2000} />
              <Field label="Date" name="date" type="date" required max={today()} />
              <Field label="Assessor" name="assessor" required maxLength={120} />
              <Field label="Reference link (optional)" name="referenceUrl" type="url" maxLength={500} />
              <Field label="Evidence file (optional, not uploaded)" name="file" type="file" />
              <button type="submit" className="secondary">Add evidence</button>
            </form>
          </section>

          <Alert>{message}</Alert>
          {missing.length > 0 && <p className="hint" id="review-hint">To review, {missing.join(', ')}.</p>}
          <div className="actions">
            <button onClick={() => send('/credentials/preview', setSummary)}
              disabled={missing.length > 0} aria-describedby={missing.length ? 'review-hint' : undefined}>
              Review and confirm
            </button>
          </div>
        </div>
      )}
    </>
  );
}
