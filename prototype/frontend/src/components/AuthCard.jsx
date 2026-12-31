/** The card shared by the signed-out screens. */
export default function AuthCard({ title, children }) {
  return (
    <main className="card">
      <img className="mark" src="/favicon.svg" alt="" width="48" height="48" />
      <h1>{title}</h1>
      <p className="lead">Competency credentials that are shared only with your consent.</p>
      {children}
    </main>
  );
}
