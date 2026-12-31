const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
const TOKEN_KEY = 'taekwondo_token';

export function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token) {
    if (token) {
        localStorage.setItem(TOKEN_KEY, token);
    } else {
        localStorage.removeItem(TOKEN_KEY);
    }
}

export function clearToken() {
    localStorage.removeItem(TOKEN_KEY);
}

export async function apiRequest(endpoint, options = {}) {
    const { method = 'GET', body, auth = true, headers: extraHeaders = {} } = options;

    const headers = { ...extraHeaders };
    if (auth) {
        const token = getToken();
        if (token) {
            headers.Authorization = `Bearer ${token}`;
        }
    }

    const isFormData = body instanceof FormData;
    if (body !== undefined && !isFormData && !headers['Content-Type']) {
        headers['Content-Type'] = 'application/json';
    }

    let response;
    try {
        response = await fetch(`${API_BASE_URL}${endpoint}`, {
            method,
            headers,
            body: body === undefined ? undefined : isFormData ? body : JSON.stringify(body),
        });
    } catch {
        const error = new Error(
            'No se pudo conectar con el servidor. Comprueba que el backend esté iniciado en http://localhost:8080.'
        );
        error.status = 0;
        throw error;
    }

    if (response.status === 204) {
        return null;
    }

    const contentType = response.headers.get('content-type') || '';
    const esJson = contentType.includes('application/json');
    const data = esJson ? await response.json() : await response.text();

    if (!response.ok) {
        const mensaje =
            typeof data === 'string' && data.trim()
                ? data
                : data?.message || data?.error || `Error ${response.status} en la petición.`;
        const error = new Error(mensaje);
        error.status = response.status;
        throw error;
    }

    return data;
}

export async function apiDownload(endpoint, fallbackName = 'archivo') {
  const headers = {};
  const token = getToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${endpoint}`, {
      method: 'GET',
      headers,
    });
  } catch {
    const error = new Error(
      'No se pudo conectar con el servidor. Comprueba que el backend esté iniciado en http://localhost:8080.'
    );
    error.status = 0;
    throw error;
  }

  if (!response.ok) {
    const texto = await response.text();
    const error = new Error(texto.trim() || `Error ${response.status} al descargar el archivo.`);
    error.status = response.status;
    throw error;
  }

  const disposition = response.headers.get('Content-Disposition') || '';
  let nombreArchivo = fallbackName;

  const utf8Match = disposition.match(/filename\*\s*=\s*(?:UTF-8'')?([^;]+)/i);
  if (utf8Match && utf8Match[1]) {
    const crudo = utf8Match[1].trim().replace(/^["']|["']$/g, '');
    try {
      nombreArchivo = decodeURIComponent(crudo);
    } catch {
      nombreArchivo = crudo;
    }
  } else {
    const plainMatch = disposition.match(/filename\s*=\s*"([^"]+)"|filename\s*=\s*([^;]+)/i);
    const encontrado = plainMatch && (plainMatch[1] || plainMatch[2]);
    if (encontrado) {
      nombreArchivo = encontrado.trim().replace(/^["']|["']$/g, '');
    }
  }

  const blob = await response.blob();
  const url = window.URL.createObjectURL(blob);
  const enlace = document.createElement('a');
  enlace.href = url;
  enlace.download = nombreArchivo;
  document.body.appendChild(enlace);
  enlace.click();
  enlace.remove();
  window.URL.revokeObjectURL(url);
}