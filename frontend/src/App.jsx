import { useEffect, useState } from 'react'
import { deleteUrl, getUrls, shortenUrl } from './api.js'
import ShortenForm from './ShortenForm.jsx'
import UrlTable from './UrlTable.jsx'

export default function App() {
  const [urls, setUrls] = useState([])
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')

  const loadUrls = () => {
    getUrls().then(setUrls).catch((e) => setError(e.message))
  }

  useEffect(loadUrls, [])

  const handleShorten = async (body) => {
    setError('')
    setResult(null)
    try {
      const created = await shortenUrl(body)
      setResult(created)
      loadUrls()
    } catch (e) {
      setError(e.message)
    }
  }

  const handleDelete = async (code) => {
    try {
      await deleteUrl(code)
      loadUrls()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <div className="container">
      <h1>ZipLink</h1>
      <p className="subtitle">Shorten long URLs and track clicks</p>

      <ShortenForm onSubmit={handleShorten} />

      {error && <p className="error">{error}</p>}

      {result && (
        <div className="result">
          Short URL:{' '}
          <a href={result.shortUrl} target="_blank" rel="noreferrer">
            {result.shortUrl}
          </a>
          <button onClick={() => navigator.clipboard.writeText(result.shortUrl)}>Copy</button>
        </div>
      )}

      <div className="list-header">
        <h2>Your links</h2>
        <button onClick={loadUrls}>Refresh</button>
      </div>
      <UrlTable urls={urls} onDelete={handleDelete} />
    </div>
  )
}
