/** Where the user is in a fixed sequence. current counts from 0. */
export default function Steps({ steps, current }) {
  return (
    <ol className="steps" aria-label="Progress">
      {steps.map((step, i) => (
        <li key={step} className={i < current ? 'done' : undefined} aria-current={i === current ? 'step' : undefined}>{step}</li>
      ))}
    </ol>
  );
}
