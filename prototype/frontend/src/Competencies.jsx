import { useState } from 'react';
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
      <Status data={data} error={error} />
      {data && (
        <table>
          <thead><tr><th>Title</th><th>Category</th><th>Version</th><th>Levels</th></tr></thead>
          <tbody>
            {data.map((c) => (
              <tr key={c.id}>
                <td>{c.title}</td><td>{c.category}</td><td>{c.version}</td>
                <td>{c.levels.map((l) => l.name).join(', ')}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <h2>New competency</h2>
      <form onSubmit={create} className="form">
        <Field label="Title" name="title" required maxLength={160} />
        <Field label="Description" name="description" required maxLength={2000} />
        <Field label="Category" name="category" maxLength={80} />
        <Field label="Evidence criteria" name="evidenceCriteria" required maxLength={2000} />
        <Field label="Attainment levels, lowest first, separated by commas" name="levels" required
          defaultValue="Foundation, Intermediate, Advanced" />
        {message && <p className="error" role="alert">{message}</p>}
        <button type="submit">Save</button>
      </form>
    </>
  );
}
