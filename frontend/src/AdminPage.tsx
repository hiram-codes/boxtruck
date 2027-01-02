import { useState, type FormEvent } from 'react'
import { changeStatus, getQuotes, statuses, type Quote, type Status } from './api'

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

  // Saves the new status, then swaps the updated quote into the list.
  async function handleStatus(id: number, status: Status) {
    setProblem('')
    try {
      const result = await changeStatus(id, status, username, password)
      if (result.ok) setQuotes((old) => old && old.map((q) => (q.id === id ? result.quote : q)))
      else setProblem(`Can't book quote #${id}. ${result.message}`)
    } catch {
      setProblem(`Couldn't change the status of quote #${id}. Please try again.`)
    }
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

  // Dates like 2027-01-15 sort correctly as plain text. 'sv' gives today in that format.
  const today = new Date().toLocaleDateString('sv')
  const upcoming = quotes
    .filter((q) => q.status === 'BOOKED' && q.pickupDate >= today)
    .sort((a, b) => a.pickupDate.localeCompare(b.pickupDate))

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
      {upcoming.length > 0 && (
        <section className="schedule" aria-labelledby="schedule-title">
          <h2 id="schedule-title">Truck schedule</h2>
          <ol>
            {upcoming.map((q) => (
              <li key={q.id}>
                <strong>{q.pickupDate}</strong> {q.contactName}: {q.pickupAddress} to {q.deliveryAddress}
              </li>
            ))}
          </ol>
        </section>
      )}
      {quotes.length === 0 ? (
        <p>No requests yet. New ones will show up here.</p>
      ) : (
        <div className="table-scroll">
          <table>
            <thead>
              <tr><th>#</th><th>Customer</th><th>Contact</th><th>Trip</th><th>Pickup</th><th>Load</th><th>Status</th></tr>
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
                  <td>
                    <select
                      className={`status ${q.status.toLowerCase()}`}
                      aria-label={`Status of quote ${q.id}`}
                      value={q.status}
                      onChange={(e) => handleStatus(q.id, e.target.value as Status)}
                    >
                      {statuses.map((s) => (
                        <option key={s} value={s}>{s[0] + s.slice(1).toLowerCase()}</option>
                      ))}
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </main>
  )
}
