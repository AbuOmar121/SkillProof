import { useCallback, useEffect, useState } from 'react';
import { api } from './api';

/** Calls the API with the session token and signs out when the token is no longer accepted. */
export function useCall(session, onExpired) {
  return useCallback(
    async (path, options) => {
      try {
        return await api(path, { ...options, token: session.token });
      } catch (e) {
        if (e.status === 401) onExpired();
        throw e;
      }
    },
    [session, onExpired],
  );
}

export function useLoad(call, path) {
  const [state, setState] = useState({ data: null, error: '' });
  const reload = useCallback(() => {
    call(path)
      .then((data) => setState({ data, error: '' }))
      .catch((e) => setState({ data: null, error: e.message }));
  }, [call, path]);
  useEffect(reload, [reload]);
  return { ...state, reload };
}
