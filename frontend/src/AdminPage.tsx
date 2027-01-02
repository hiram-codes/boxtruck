import { useState, type FormEvent } from 'react'
import { getQuotes, type Quote } from './api'

export function AdminPage() {
  const [username, setUsername] = useState('admin')
  const [password, setPassword] = useState('')
  const [quotes, setQuotes] = useState<Quote[] | null>(null)
  const [problem, setProblem] = useState('')

  async function load() {
    setProblem('')
    try {
      const result = await getQuotes(username, password)
      if (result) setQuotes(result)
      else setProblem('That username or password is wrong.')
    } catch {
      setProblem("Can't reach the server. Is Spring Boot running?")
    }
  }

  function handleLogin(event: FormEvent) {
    event.preventDefault()
    load()
  }

  // The password is only kept in memory, so closing the page also logs you out.
  function logOut() {
    setQuotes(null)
    setPassword('')
  }

  if (!quotes) {
    return (
      <main className="wrap">
        <form className="card login" onSubmit={handleLogin}>
          <h1>Admin login</h1>
          <div className="field">
            <label htmlFor="username">Username</label>
            <input id="username" autoComplete="username" value={username} onChange={(e) => setUsername(e.target.value)} />
          </div>
          <div className="field">
            <label htmlFor="password">Password</label>
            <input id="password" type="password" autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} />
          </div>
          {problem && <p className="problem" role="alert">{problem}</p>}
          <button className="primary">Log in</button>
        </form>
      </main>
    )
  }

  return (
    <main className="wrap admin">
      <div className="topbar">
        <h1>Quote requests</h1>
        <div>
          <button type="button" onClick={load}>Refresh</button>
          <button type="button" onClick={logOut}>Log out</button>
        </div>
      </div>
      {problem && <p className="problem" role="alert">{problem}</p>}
      {quotes.length === 0 ? (
        <p>No requests yet. New ones will show up here.</p>
      ) : (
        <div className="table-scroll">
          <table>
            <thead>
              <tr><th>#</th><th>Customer</th><th>Contact</th><th>Trip</th><th>Pickup</th><th>Load</th></tr>
            </thead>
            <tbody>
              {quotes.map((q) => (
                <tr key={q.id}>
                  <td>{q.id}</td>
                  <td>{q.contactName}<small>{q.companyName}</small></td>
                  <td><a href={`tel:${q.phone}`}>{q.phone}</a><small><a href={`mailto:${q.email}`}>{q.email}</a></small></td>
                  <td>{q.pickupAddress}<small>to {q.deliveryAddress}</small></td>
                  <td className="nowrap">{q.pickupDate}</td>
                  <td className="nowrap">{q.palletCount} {q.palletCount === 1 ? 'pallet' : 'pallets'}, {q.weightLbs.toLocaleString()} lbs<small>{q.liftgateNeeded && 'Liftgate needed'}</small></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </main>
  )
}
