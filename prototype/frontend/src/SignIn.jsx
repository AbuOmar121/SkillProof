import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import Alert from './components/Alert';
import AuthCard from './components/AuthCard';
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
    <AuthCard title="Sign in">
      <Alert notice>{message}</Alert>
      <form onSubmit={submit}>
        <Field label="E-mail" name="email" type="email" autoComplete="username" required />
        <Field label="Password" name="password" type="password" autoComplete="current-password" required />
        <Alert>{error}</Alert>
        <button type="submit">Sign in</button>
      </form>
      <p className="alternative"><Link to="/register">Register as verifier</Link></p>
    </AuthCard>
  );
}
