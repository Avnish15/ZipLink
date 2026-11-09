const formatDate = (value) => (value ? new Date(value).toLocaleString() : '-')

export default function UrlTable({ urls, onDelete }) {
  if (urls.length === 0) {
    return <p className="empty">No links yet.</p>
  }

  return (
    <table>
      <thead>
        <tr>
          <th>Short link</th>
          <th>Original URL</th>
          <th>Clicks</th>
          <th>Created</th>
          <th>Expires</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {urls.map((u) => (
          <tr key={u.shortCode}>
            <td>
              <a href={u.shortUrl} target="_blank" rel="noreferrer">{u.shortCode}</a>
            </td>
            <td className="original" title={u.originalUrl}>{u.originalUrl}</td>
            <td>{u.clickCount}</td>
            <td>{formatDate(u.createdAt)}</td>
            <td>{formatDate(u.expiresAt)}</td>
            <td>
              <button className="danger" onClick={() => onDelete(u.shortCode)}>Delete</button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
