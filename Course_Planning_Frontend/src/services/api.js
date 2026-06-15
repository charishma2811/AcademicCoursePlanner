const BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8000/api';

export function getSession() {
  try {
    const token = localStorage.getItem('token');
    const userStr = localStorage.getItem('user');
    const profileStr = localStorage.getItem('profile');
    if (!token) return null;
    return {
      token,
      user: userStr ? JSON.parse(userStr) : null,
      profile: profileStr ? JSON.parse(profileStr) : null
    };
  } catch {
    return null;
  }
}

export function setSession(data) {
  if (!data) return;
  const target = data.data || data;
  const token = target.token || target.accessToken || target.jwt;
  if (token) {
    localStorage.setItem('token', token);
  }
  if (target.user) {
    localStorage.setItem('user', JSON.stringify(target.user));
  }
  if (target.profile) {
    localStorage.setItem('profile', JSON.stringify(target.profile));
  }
}

export function clearSession() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  localStorage.removeItem('profile');
  localStorage.removeItem('acp_session');
}

export async function api(path, { method = 'GET', body, auth = true } = {}) {
  const token = localStorage.getItem('token');
  const headers = { Accept: 'application/json' };
  
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }
  
  if (auth) {
    if (!token) {
      if (window.location.pathname !== '/login' && window.location.pathname !== '/signup') {
        clearSession();
        window.location.href = '/login';
        throw new Error('Session expired. Please login again.');
      }
    } else {
      headers.Authorization = `Bearer ${token}`;
    }
  }

  const cleanBase = BASE.replace(/\/+$/, '');
  const cleanPath = path.replace(/^\/+/, '');
  const url = `${cleanBase}/${cleanPath}`;

  const res = await fetch(url, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body)
  });

  if (res.status === 401) {
    if (window.location.pathname !== '/login' && window.location.pathname !== '/signup') {
      clearSession();
      alert("Session expired. Please login again.");
      window.location.href = '/login';
      return;
    }
  }

  let payload;
  try {
    payload = await res.json();
  } catch {
    payload = { message: 'Invalid server response' };
  }

  if (!res.ok) {
    throw new Error(payload.message || payload.detail || `Request failed (${res.status})`);
  }

  return payload;
}
