import { useEffect, useRef } from 'react';

/** Scrolls to the referenced element when value changes, so that it is not left off screen. */
export function useReveal(value) {
  const ref = useRef(null);
  useEffect(() => {
    if (value) ref.current?.scrollIntoView({ block: 'nearest' });
  }, [value]);
  return ref;
}
