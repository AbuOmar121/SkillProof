import { Link, useParams } from 'react-router-dom';
import { useLoad } from './useApi';
import { Badge, Status } from './ui';

export function Portfolio({ call }) {
  const { data, error } = useLoad(call, '/portfolio');
  return (
    <>
      <h1>My portfolio</h1>
      <Status data={data} error={error} />
      {data?.length === 0 && <p>No credentials yet.</p>}
      {data?.length > 0 && (
        <table>
          <thead><tr><th>Competency</th><th>Issuer</th><th>Level</th><th>Valid until</th><th>Status</th></tr></thead>
          <tbody>
            {data.map((c) => (
              <tr key={c.id}>
                <td><Link to={`/portfolio/${c.id}`}>{c.competency}</Link></td>
                <td>{c.issuer}</td><td>{c.level}</td><td>{c.validUntil || 'No end date'}</td>
                <td><Badge state={c.state} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}

export function CredentialDetail({ call }) {
  const { id } = useParams();
  const { data, error } = useLoad(call, `/portfolio/${encodeURIComponent(id)}`);
  if (!data) return <Status data={data} error={error} />;
  const c = data.credential;
  return (
    <>
      <p><Link to="/portfolio">Back to portfolio</Link></p>
      <h1>{c.competency}</h1>
      <p><Badge state={c.state} /></p>
      <p>{c.issuer} · {c.level} · {c.validFrom} to {c.validUntil || 'no end date'}</p>
      <h2>Description</h2>
      <p>{data.competencyDescription}</p>
      <h2>Evidence summary</h2>
      <table>
        <thead><tr><th>Type</th><th>Title</th><th>Date</th><th>Assessor</th></tr></thead>
        <tbody>
          {data.evidence.map((e, i) => (
            <tr key={i}><td>{e.type}</td><td>{e.title}</td><td>{e.date}</td><td>{e.assessor}</td></tr>
          ))}
        </tbody>
      </table>
      <h2>Status history</h2>
      <ul>{data.history.map((h) => <li key={h}>{h}</li>)}</ul>
      <details>
        <summary>View JSON</summary>
        <p>Inspired by W3C Verifiable Credentials 2.0; not signed and not a compliant credential.</p>
        <pre className="json">{JSON.stringify(data.json, null, 2)}</pre>
      </details>
    </>
  );
}
