/** Labelled facts about one thing. items: [[label, value]] */
export default function DetailList({ items }) {
  return (
    <dl className="details">
      {items.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}
    </dl>
  );
}
