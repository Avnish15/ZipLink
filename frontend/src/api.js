const API_URL = import.meta.env.VITE_API_URL

async function request(path, options = {}) {
  const res = await fetch(`${API_URL}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  })
  if (!res.ok) {
    const error = await res.json().catch(() => ({}))
    throw new Error(error.message || `Request failed (${res.status})`)
  }
  return res.status === 204 ? null : res.json()
}

export const shortenUrl = (body) =>
  request('/api/urls', { method: 'POST', body: JSON.stringify(body) })

export const getUrls = () => request('/api/urls')

export const deleteUrl = (code) => request(`/api/urls/${code}`, { method: 'DELETE' })
