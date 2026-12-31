/** A labelled select. The options are the children; other properties go to the select. */
export default function SelectField({ label, name, children, ...select }) {
  return (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      <select id={name} name={name} {...select}>{children}</select>
    </div>
  );
}
