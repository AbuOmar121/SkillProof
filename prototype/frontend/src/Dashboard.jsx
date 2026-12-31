import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Alert from './components/Alert';
import { api } from './api';

const TITLES = {
  ADMIN: 'Administrator',
  ISSUER_STAFF: 'Issuer Staff',
  LEARNER: 'Learner',
  VERIFIER: 'Verifier',
};

const ABOUT = {
  '/competencies': 'Define what can be awarded and at which levels.',
  '/issue': 'Award a competency to a learner, with evidence.',
  '/credentials': 'See issued credentials and revoke one.',
  '/portfolio': 'See your credentials and their status.',
  '/share': 'Choose what a verifier may see, and give consent.',
  '/shares': 'See who has access and withdraw consent.',
  '/received': 'Open a share and check a credential.',
  '/history': 'See what happened, who did it and when.',
};

/** links: the menu of the signed-in role, [[path, title]] */
export default function Dashboard({ session, onExpired, links }) {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api('/dashboard', { token: session.token })
      .then(setData)
      .catch((e) => (e.status === 401 ? onExpired() : setError(e.message)));
  }, [session, onExpired]);

  if (error) return <Alert>{error}</Alert>;
  if (!data) return <p role="status">Loading…</p>;
  return (
    <>
      <h1>{TITLES[data.role]} dashboard</h1>
      <p>Welcome, {data.fullName}.</p>
      <ul className="shortcuts">
        {links.map(([to, title]) => (
          <li key={to}>
            <Link to={to}><strong>{title}</strong><span>{ABOUT[to]}</span></Link>
          </li>
        ))}
      </ul>
    </>
  );
}
