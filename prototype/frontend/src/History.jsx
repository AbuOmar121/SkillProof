import { useState } from 'react';
import DataTable from './components/DataTable';
import EmptyState from './components/EmptyState';
import SelectField from './components/SelectField';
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
      <form className="filters panel" onSubmit={filter}>
        <SelectField label="Action" name="action">
          <option value="">All</option>
          {ACTIONS.map((a) => <option key={a}>{a}</option>)}
        </SelectField>
        <Field label="From" name="from" type="date" />
        <Field label="To" name="to" type="date" />
        <button type="submit" className="secondary">Filter</button>
      </form>
      <Status data={data} error={error} />
      {data?.length === 0 && <EmptyState>No events.</EmptyState>}
      {data?.length > 0 && (
        <DataTable variant="events" rows={data} rowKey={(e) => e.id} columns={[
          { title: 'Time', cell: (e) => new Date(e.time).toLocaleString() },
          { title: 'Actor', cell: (e) => e.actor },
          { title: 'Action', cell: (e) => e.action },
          { title: 'Target', cell: (e) => <span className="target">{e.target}</span> },
        ]} />
      )}
      {data?.length === 200 && <p>Showing the newest 200 events. Use the filters to narrow the list.</p>}
    </>
  );
}
