import { useState } from 'react';
import Field from './Field';
import { useLoad } from './useApi';
import { Status } from './ui';

const ACTIONS = [
  'USER_LOGIN', 'USER_REGISTERED', 'COMPETENCY_CREATED', 'CREDENTIAL_ISSUED', 'CREDENTIAL_REVOKED',
  'CONSENT_GRANTED', 'CONSENT_WITHDRAWN', 'CONSENT_EXPIRED', 'SHARE_ACCESSED', 'VERIFICATION_PERFORMED',
  'ACCESS_DENIED',
];

export default function History({ call }) {
  const [query, setQuery] = useState('');
  const { data, error } = useLoad(call, `/history${query}`);

  function filter(event) {
    event.preventDefault();
    const values = [...new FormData(event.target)].filter(([, value]) => value);
    setQuery(values.length ? `?${new URLSearchParams(values)}` : '');
  }

  return (
    <>
      <h1>Audit history</h1>
      <form className="filters" onSubmit={filter}>
        <div className="field">
          <label htmlFor="action">Action</label>
          <select id="action" name="action">
            <option value="">All</option>
            {ACTIONS.map((a) => <option key={a}>{a}</option>)}
          </select>
        </div>
        <Field label="From" name="from" type="date" />
        <Field label="To" name="to" type="date" />
        <button type="submit" className="secondary">Filter</button>
      </form>
      <Status data={data} error={error} />
      {data?.length === 0 && <p>No events.</p>}
      {data?.length > 0 && (
        <table>
          <thead><tr><th>Time</th><th>Actor</th><th>Action</th><th>Target</th></tr></thead>
          <tbody>
            {data.map((e) => (
              <tr key={e.id}>
                <td>{new Date(e.time).toLocaleString()}</td><td>{e.actor}</td><td>{e.action}</td><td>{e.target}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {data?.length === 200 && <p>Showing the newest 200 events. Use the filters to narrow the list.</p>}
    </>
  );
}
