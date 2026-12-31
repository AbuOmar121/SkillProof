import { useLoad } from './useApi';
import { Badge, Status } from './ui';

export default function Credentials({ call }) {
  const { data, error } = useLoad(call, '/credentials');
  return (
    <>
      <h1>Issued credentials</h1>
      <Status data={data} error={error} />
      {data?.length === 0 && <p>No credentials issued yet.</p>}
      {data?.length > 0 && (
        <table>
          <thead><tr><th>Learner</th><th>Competency</th><th>Level</th><th>Issued</th><th>Status</th></tr></thead>
          <tbody>
            {data.map((c) => (
              <tr key={c.id}>
                <td>{c.learner}</td><td>{c.competency}</td><td>{c.level}</td><td>{c.issuedOn}</td>
                <td><Badge state={c.state} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}
