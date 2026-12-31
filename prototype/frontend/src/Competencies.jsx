import { useState } from 'react';
import Alert from './components/Alert';
import DataTable from './components/DataTable';
import Field from './Field';
import { useLoad } from './useApi';
import { fieldErrors, Status } from './ui';

export default function Competencies({ call }) {
  const { data, error, reload } = useLoad(call, '/competencies');
  const [message, setMessage] = useState('');

  async function create(event) {
    event.preventDefault();
    const form = event.target;
    const values = Object.fromEntries(new FormData(form));
    values.levels = values.levels.split(',').map((l) => l.trim()).filter(Boolean);
    try {
      await call('/competencies', { body: values });
      form.reset();
      setMessage('');
      reload();
    } catch (e) {
      setMessage(fieldErrors(e));
    }
  }

  return (
    <>
      <h1>Competencies</h1>
      <div className="catalogue">
        <div>
          <Status data={data} error={error} />
          {data && (
            <DataTable rows={data} rowKey={(c) => c.id} columns={[
              { title: 'Title', cell: (c) => c.title },
              { title: 'Category', cell: (c) => c.category },
              { title: 'Version', cell: (c) => c.version },
              { title: 'Levels', cell: (c) => <ul className="chips">{c.levels.map((l) => <li key={l.name}>{l.name}</li>)}</ul> },
            ]} />
          )}
        </div>
        <section className="panel form">
          <h2>New competency</h2>
          <form onSubmit={create}>
            <Field label="Title" name="title" required maxLength={160} />
            <Field label="Description" name="description" required maxLength={2000} />
            <Field label="Category" name="category" maxLength={80} />
            <Field label="Evidence criteria" name="evidenceCriteria" required maxLength={2000} />
            <Field label="Attainment levels, lowest first, separated by commas" name="levels" required
              defaultValue="Foundation, Intermediate, Advanced" />
            <Alert>{message}</Alert>
            <button type="submit">Save</button>
          </form>
        </section>
      </div>
    </>
  );
}
