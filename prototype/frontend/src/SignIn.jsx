import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { api } from './api';
import Field from './Field';

export default function SignIn({ onSignIn }) {
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const message = useLocation().state?.message;

  async function submit(event) {
    event.preventDefault();
    setError('');
    try {
      onSignIn(await api('/auth/sign-in', { body: Object.fromEntries(new FormData(event.target)) }));
      navigate('/');
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <main className="card">
      <h1>Sign in</h1>
      {message && <p role="status">{message}</p>}
      <form onSubmit={submit}>
        <Field label="E-mail" name="email" type="email" autoComplete="username" required />
        <Field label="Password" name="password" type="password" autoComplete="current-password" required />
        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit">Sign in</button>
      </form>
      <p><Link to="/register">Register as verifier</Link></p>
    </main>
  );
}
