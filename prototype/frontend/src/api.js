const KEY = 'skillproof.session';

export const loadSession = () => JSON.parse(sessionStorage.getItem(KEY) || 'null');
export const saveSession = (session) => sessionStorage.setItem(KEY, JSON.stringify(session));
export const clearSession = () => sessionStorage.removeItem(KEY);

export async function api(path, { body, token, method } = {}) {
  let response;
  try {
    response = await fetch(`/api${path}`, {
      method: method || (body ? 'POST' : 'GET'),
      headers: {
        ...(body && { 'Content-Type': 'application/json' }),
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: body && JSON.stringify(body),
    });
  } catch {
    throw Object.assign(new Error('Server is not reachable'), { status: 0 });
  }
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw Object.assign(new Error(data.message || 'Request failed'), {
      status: response.status,
      fields: data.fields,
    });
  }
  return data;
}
