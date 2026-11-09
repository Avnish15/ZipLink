import { useState } from 'react'

export default function ShortenForm({ onSubmit }) {
  const [url, setUrl] = useState('')
  const [customAlias, setCustomAlias] = useState('')
  const [expiresInDays, setExpiresInDays] = useState('')

  const handleSubmit = (e) => {
    e.preventDefault()
    onSubmit({
      url,
      customAlias: customAlias || null,
      expiresInDays: expiresInDays ? Number(expiresInDays) : null
    })
    setUrl('')
    setCustomAlias('')
    setExpiresInDays('')
  }

  return (
    <form className="form" onSubmit={handleSubmit}>
      <input
        type="text"
        placeholder="https://example.com/very/long/link"
        value={url}
        onChange={(e) => setUrl(e.target.value)}
        required
      />
      <div className="row">
        <input
          type="text"
          placeholder="Custom alias (optional)"
          value={customAlias}
          onChange={(e) => setCustomAlias(e.target.value)}
        />
        <input
          type="number"
          min="1"
          placeholder="Expires in days (optional)"
          value={expiresInDays}
          onChange={(e) => setExpiresInDays(e.target.value)}
        />
      </div>
      <button type="submit">Shorten</button>
    </form>
  )
}
