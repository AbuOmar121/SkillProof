import { Link, useParams } from 'react-router-dom';
import DataTable from './components/DataTable';
import DetailList from './components/DetailList';
import EmptyState from './components/EmptyState';
import { useLoad } from './useApi';
import { Badge, Status } from './ui';

export function Portfolio({ call }) {
  const { data, error } = useLoad(call, '/portfolio');
  return (
    <>
      <h1>My portfolio</h1>
      <Status data={data} error={error} />
      {data?.length === 0 && <EmptyState>No credentials yet.</EmptyState>}
      {data?.length > 0 && (
        <DataTable variant="credentials" rows={data} rowKey={(c) => c.id} columns={[
          { title: 'Competency', cell: (c) => <Link to={`/portfolio/${c.id}`}>{c.competency}</Link> },
          { title: 'Issuer', cell: (c) => c.issuer },
          { title: 'Level', cell: (c) => c.level },
          { title: 'Valid until', cell: (c) => c.validUntil || 'No end date' },
          { title: 'Status', cell: (c) => <Badge state={c.state} /> },
        ]} />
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
      <p><Link className="back" to="/portfolio">Back to portfolio</Link></p>
      <h1>{c.competency}</h1>
      <div className="panel">
        <Badge state={c.state} />
        <DetailList items={[
          ['Issuer', c.issuer],
          ['Level', c.level],
          ['Valid', `${c.validFrom} to ${c.validUntil || 'no end date'}`],
        ]} />
      </div>
      <h2>Description</h2>
      <p>{data.competencyDescription}</p>
      <h2>Evidence summary</h2>
      <DataTable rows={data.evidence} columns={[
        { title: 'Type', cell: (e) => e.type },
        { title: 'Title', cell: (e) => e.title },
        { title: 'Date', cell: (e) => e.date },
        { title: 'Assessor', cell: (e) => e.assessor },
      ]} />
      <h2>Status history</h2>
      <ol className="timeline">{data.history.map((h) => <li key={h}>{h}</li>)}</ol>
      <details>
        <summary>View JSON</summary>
        <p>Inspired by W3C Verifiable Credentials 2.0; not signed and not a compliant credential.</p>
        <pre className="json">{JSON.stringify(data.json, null, 2)}</pre>
      </details>
    </>
  );
}
