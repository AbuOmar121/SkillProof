import Alert from './components/Alert';
const BADGES = { ACTIVE: '● Active', EXPIRED: '⏳ Expired', REVOKED: '✖ Revoked', WITHDRAWN: '✖ Withdrawn' };

export const Badge = ({ state }) => <span className={`badge ${state.toLowerCase()}`}>{BADGES[state]}</span>;

export function Status({ error, data }) {
  if (error) return <Alert>{error}</Alert>;
  return data ? null : <p role="status">Loading…</p>;
}

export const fieldErrors = (e) =>
  [e.message, ...Object.entries(e.fields || {}).map(([field, text]) => `${field}: ${text}`)].join('. ');
