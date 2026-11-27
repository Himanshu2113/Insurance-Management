import axios from 'axios';

/**
 * Axios instance for the Spring Boot API. The CRA dev server proxies /api to the backend, so requests are
 * same-origin: the JSESSIONID session cookie and the XSRF-TOKEN cookie are sent automatically.
 */
const client = axios.create({
  baseURL: '/api',
  withCredentials: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
});

export const UNAUTHORIZED_EVENT = 'healthdekho:unauthorized';

const hasCsrfCookie = () => document.cookie.split('; ').some((c) => c.startsWith('XSRF-TOKEN='));

let csrfRequest = null;
/** Makes the backend issue the XSRF-TOKEN cookie (needed before any POST, including login). */
export function ensureCsrfToken() {
  if (hasCsrfCookie()) return Promise.resolve();
  if (!csrfRequest) {
    csrfRequest = axios
      .get('/api/auth/csrf', { withCredentials: true })
      .finally(() => {
        csrfRequest = null;
      });
  }
  return csrfRequest;
}

client.interceptors.request.use(async (config) => {
  if (config.method && config.method.toLowerCase() !== 'get') {
    await ensureCsrfToken();
  }
  return config;
});

client.interceptors.response.use(
  (response) => response,
  (error) => {
    const url = error.config?.url || '';
    // A 401 anywhere except the login/me probes means the session expired.
    if (error.response?.status === 401 && !url.includes('/auth/login') && !url.includes('/auth/me')) {
      window.dispatchEvent(new Event(UNAUTHORIZED_EVENT));
    }
    return Promise.reject(error);
  }
);

/** Normalises an Axios error into { message, fieldErrors }. */
export function parseApiError(error) {
  if (error?.response?.data) {
    const { message, fieldErrors } = error.response.data;
    return { message: message || 'Something went wrong. Please try again.', fieldErrors: fieldErrors || {} };
  }
  if (error?.request) {
    return { message: 'Unable to reach the server. Please check your connection and try again.', fieldErrors: {} };
  }
  return { message: 'Something went wrong. Please try again.', fieldErrors: {} };
}

export default client;
