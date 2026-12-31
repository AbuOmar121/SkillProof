import { StrictMode, useCallback, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Navigate, NavLink, Route, Routes } from 'react-router-dom';
import { clearSession, loadSession, saveSession } from './api';
import Dashboard from './Dashboard';
import Register from './Register';
import SignIn from './SignIn';
import './styles.css';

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

  return (
    <>
      <header>
        <strong>SkillProof</strong>
        {session && (
          <span>
            {session.fullName} · <button className="link" onClick={signOut}>Sign out</button>
          </span>
        )}
      </header>
      {session ? (
        <div className="shell">
          <nav aria-label="Main">
            <NavLink to="/">Dashboard</NavLink>
          </nav>
          <main>
            <Routes>
              <Route path="/" element={<Dashboard session={session} onExpired={signOut} />} />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </main>
        </div>
      ) : (
        <Routes>
          <Route path="/sign-in" element={<SignIn onSignIn={signIn} />} />
          <Route path="/register" element={<Register />} />
          <Route path="*" element={<Navigate to="/sign-in" replace />} />
        </Routes>
      )}
    </>
  );
}

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
);
