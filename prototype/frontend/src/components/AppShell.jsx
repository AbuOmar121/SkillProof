import { useEffect, useRef, useState } from 'react';
import { NavLink, useLocation } from 'react-router-dom';

const WIDE = '(min-width: 48rem)';

/** Header and, when signed in, the role menu: a sidebar on wide screens and a drawer on narrow ones. */
export default function AppShell({ session, onSignOut, links, children }) {
  const [open, setOpen] = useState(false);
  const menuButton = useRef(null);
  const closeButton = useRef(null);
  const content = useRef(null);
  const { key } = useLocation();
  const close = () => setOpen(false);
  // While the drawer is open the rest of the page cannot be reached. React 18 needs a string here.
  const behindDrawer = open ? { inert: '' } : {};

  useEffect(close, [key]);

  useEffect(() => {
    if (!open) return undefined;
    const button = menuButton.current;
    const wide = window.matchMedia(WIDE);
    const onKey = (event) => event.key === 'Escape' && close();
    closeButton.current.focus();
    document.body.style.overflow = 'hidden';
    document.addEventListener('keydown', onKey);
    wide.addEventListener('change', close);
    return () => {
      document.body.style.overflow = '';
      document.removeEventListener('keydown', onKey);
      wide.removeEventListener('change', close);
      button.focus();
    };
  }, [open]);

  function skip(event) {
    // A plain anchor would add an entry to the browser history.
    event.preventDefault();
    content.current.focus();
  }

  return (
    <>
      {session && <a className="skip" href="#content" onClick={skip} {...behindDrawer}>Skip to content</a>}
      <header {...behindDrawer}>
        {session && (
          <button type="button" className="menu-button" ref={menuButton} onClick={() => setOpen(true)}
            aria-expanded={open} aria-controls="sidebar">
            <span aria-hidden="true">☰</span> Menu
          </button>
        )}
        <strong>SkillProof</strong>
        {session && (
          <span className="user">
            <span className="user-name">{session.fullName} ·</span> <button className="link" onClick={onSignOut}>Sign out</button>
          </span>
        )}
      </header>
      {session ? (
        <div className="shell">
          <div id="sidebar" className={open ? 'sidebar open' : 'sidebar'}>
            <div className="sidebar-inner">
              <button type="button" className="drawer-close" ref={closeButton} onClick={close}>
                <span aria-hidden="true">✕</span> Close
              </button>
              <nav aria-label="Main">
                {links.map(([to, text]) => <NavLink key={to} to={to} end={to === '/'} onClick={close}>{text}</NavLink>)}
              </nav>
              <p className="drawer-user">Signed in as {session.fullName}</p>
            </div>
          </div>
          {open && <div className="backdrop" onClick={close} />}
          <main id="content" ref={content} tabIndex={-1} {...behindDrawer}>{children}</main>
        </div>
      ) : children}
    </>
  );
}
