/** An error is announced at once; a notice waits for the screen reader to finish. Renders nothing without content. */
export default function Alert({ notice, children }) {
  if (!children) return null;
  return <p className={notice ? 'notice' : 'error'} role={notice ? 'status' : 'alert'}>{children}</p>;
}
