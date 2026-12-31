import { StrictMode, useCallback, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { clearSession, loadSession, saveSession } from './api';
import AppShell from './components/AppShell';
import Competencies from './Competencies';
import Credentials from './Credentials';
import History from './History';
import Issue from './Issue';
import { CredentialDetail, Portfolio } from './Portfolio';
import Share from './Share';
import Shares from './Shares';
import { useCall } from './useApi';
import Verify from './Verify';
import Dashboard from './Dashboard';
import Register from './Register';
import SignIn from './SignIn';
import './styles/tokens.css';
import './styles/base.css';
import './styles/components.css';

const MENUS = {
  ISSUER_STAFF: [['/competencies', 'Competencies'], ['/issue', 'Issue credential'], ['/credentials', 'Credentials'], ['/history', 'Audit history']],
  ADMIN: [['/history', 'Audit history']],
  LEARNER: [['/portfolio', 'My portfolio'], ['/share', 'Share'], ['/shares', 'My shares'], ['/history', 'Audit history']],
  VERIFIER: [['/received', 'Received shares']],
};

function Workspace({ session, onExpired }) {
  const call = useCall(session, onExpired);
  const staff = session.role === 'ISSUER_STAFF';
  const learner = session.role === 'LEARNER';
  return (
    <AppShell session={session} onSignOut={onExpired} links={[['/', 'Dashboard'], ...(MENUS[session.role] || [])]}>
      <Routes>
        <Route path="/" element={<Dashboard session={session} onExpired={onExpired} links={MENUS[session.role] || []} />} />
        {staff && <Route path="/competencies" element={<Competencies call={call} />} />}
        {staff && <Route path="/issue" element={<Issue call={call} />} />}
        {staff && <Route path="/credentials" element={<Credentials call={call} />} />}
        {learner && <Route path="/portfolio" element={<Portfolio call={call} />} />}
        {learner && <Route path="/portfolio/:id" element={<CredentialDetail call={call} />} />}
        {learner && <Route path="/share" element={<Share call={call} />} />}
        {learner && <Route path="/shares" element={<Shares call={call} />} />}
        {session.role === 'VERIFIER' && <Route path="/received" element={<Verify call={call} />} />}
        {session.role !== 'VERIFIER' && <Route path="/history" element={<History call={call} />} />}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AppShell>
  );
}

function App() {
  const [session, setSession] = useState(loadSession);

  const signIn = useCallback((next) => {
    saveSession(next);
    setSession(next);
  }, []);
  const signOut = useCallback(() => {
    clearSession();
    setSession(null);
  }, []);

  if (session) return <Workspace session={session} onExpired={signOut} />;
  return (
    <AppShell>
      <Routes>
        <Route path="/sign-in" element={<SignIn onSignIn={signIn} />} />
        <Route path="/register" element={<Register />} />
        <Route path="*" element={<Navigate to="/sign-in" replace />} />
      </Routes>
    </AppShell>
  );
}

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
);
