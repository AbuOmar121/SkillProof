import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Alert from './components/Alert';
import AuthCard from './components/AuthCard';
import { api } from './api';
import Field from './Field';

export default function Register() {
  const [errors, setErrors] = useState({});
  const navigate = useNavigate();

  async function submit(event) {
    event.preventDefault();
    setErrors({});
    try {
      await api('/auth/register-verifier', { body: Object.fromEntries(new FormData(event.target)) });
      navigate('/sign-in', { state: { message: 'Account created. You can sign in now.' } });
    } catch (e) {
      setErrors({ form: e.message, ...e.fields });
    }
  }

  return (
    <AuthCard title="Register as verifier">
      <form onSubmit={submit}>
        <Field label="Full name" name="fullName" required maxLength={120} error={errors.fullName} />
        <Field label="Organisation" name="organisationName" required maxLength={160} error={errors.organisationName} />
        <Field label="E-mail" name="email" type="email" required error={errors.email} />
        <Field label="Password" hint="8+ characters, letters and digits." name="password" type="password"
          autoComplete="new-password" required error={errors.password} />
        <Alert>{errors.form}</Alert>
        <button type="submit">Create account</button>
        <p className="alternative"><Link to="/sign-in">Cancel</Link></p>
      </form>
    </AuthCard>
  );
}
