export default function Field({ label, name, error, ...input }) {
  return (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      <input id={name} name={name} aria-invalid={Boolean(error)} aria-describedby={error && `${name}-error`} {...input} />
      {error && <p className="error" id={`${name}-error`}>{error}</p>}
    </div>
  );
}
