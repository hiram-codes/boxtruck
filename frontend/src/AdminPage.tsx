import { useEffect, useState, type FormEvent } from 'react'
import { changeStatus, FriendlyError, getQuotes, logOut, NotLoggedIn, saveNotes, statuses, type Login, type Quote, type Status } from './api'
import logo from './assets/logo.webp'
import { business } from './business'
import { formatDate, formatPallets, formatWindow, today } from './format'

const nice = (status: Status) => status[0] + status.slice(1).toLowerCase()

const explain = (error: unknown) =>
  error instanceof FriendlyError ? error.message : 'Can’t reach the server right now. Please try again in a minute.'

export function AdminPage() {
  const [login, setLogin] = useState<Login>({ username: 'admin', password: '' })
  const [quotes, setQuotes] = useState<Quote[] | null>(null)
  const [checking, setChecking] = useState(true)
  const [problem, setProblem] = useState('')
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState<Status | 'ALL'>('ALL')

  async function load(withLogin?: Login) {
    setProblem('')
    try {
      setQuotes(await getQuotes(withLogin))
      setLogin((old) => ({ ...old, password: '' })) // don't keep it once it's been used
    } catch (error) {
      fail(error)
    }
  }

  function fail(error: unknown, before = '') {
    if (error instanceof NotLoggedIn) setQuotes(null)
    setProblem(before + explain(error))
  }

  // When the page opens, see if the login cookie still works.
  useEffect(() => {
    getQuotes()
      .then(setQuotes)
      .catch((error) => { if (!(error instanceof NotLoggedIn)) setProblem(explain(error)) })
      .finally(() => setChecking(false))
  }, [])

  // Runs a change, then swaps the updated quote into the list. Returns true if it worked.
  async function change(id: number, save: () => Promise<Quote>) {
    setProblem('')
    try {
      const updated = await save()
      setQuotes((old) => old && old.map((q) => (q.id === id ? updated : q)))
      return true
    } catch (error) {
      fail(error, `Request ${id} wasn’t changed. `)
      return false
    }
  }

  async function handleLogOut() {
    setProblem('')
    try {
      await logOut()
      setQuotes(null)
    } catch (error) {
      setProblem(`You’re still logged in. ${explain(error)}`)
    }
  }

  const top = (
    <header className="header">
      <div className="wrap">
        <a href="/" className="logo"><img src={logo} alt={business.name} width="1100" height="261" /></a>
        {quotes && (
          <div className="actions">
            <button type="button" className="button" onClick={() => load()}>Refresh</button>
            <button type="button" className="link" onClick={handleLogOut}>Log out</button>
          </div>
        )}
      </div>
    </header>
  )

  if (checking) return <>{top}<main className="wrap admin"><p role="status">Loading your requests…</p></main></>

  if (!quotes) {
    return (
      <>
        {top}
        <main className="wrap admin">
          <form className="panel login" onSubmit={(e: FormEvent) => { e.preventDefault(); load(login) }}>
            <h1>Admin login</h1>
            <div className="field">
              <label htmlFor="username">Username</label>
              <input id="username" autoComplete="username" value={login.username} onChange={(e) => setLogin({ ...login, username: e.target.value })} />
            </div>
            <div className="field">
              <label htmlFor="password">Password</label>
              <input id="password" type="password" autoComplete="current-password" value={login.password} onChange={(e) => setLogin({ ...login, password: e.target.value })} />
            </div>
            {problem && <p className="problem" role="alert">{problem}</p>}
            <button className="button dark">Log in</button>
          </form>
        </main>
      </>
    )
  }

  const words = search.trim().toLowerCase()
  const shown = quotes.filter((q) =>
    (filter === 'ALL' || q.status === filter) &&
    [q.id, q.contactName, q.companyName, q.phone, q.email, q.pickupAddress, q.deliveryAddress, q.notes]
      .join(' ').toLowerCase().includes(words))

  // MORNING must come before AFTERNOON, which is reverse alphabetical order.
  const upcoming = quotes
    .filter((q) => q.status === 'BOOKED' && q.pickupDate >= today())
    .sort((a, b) => a.pickupDate.localeCompare(b.pickupDate) || b.timeWindow.localeCompare(a.timeWindow))

  return (
    <>
      {top}
      <main className="wrap admin">
        {problem && <p className="problem" role="alert">{problem}</p>}

        <section aria-labelledby="schedule-title">
          <h2 id="schedule-title">Truck schedule</h2>
          {upcoming.length === 0 ? <p>No upcoming jobs. Mark a request as booked to add it here.</p> : (
            <ol className="schedule">
              {upcoming.map((q) => (
                <li key={q.id}>
                  <strong>{formatDate(q.pickupDate)}, {formatWindow(q.timeWindow)}</strong>
                  <span>{q.contactName}: {q.pickupAddress} to {q.deliveryAddress}</span>
                </li>
              ))}
            </ol>
          )}
        </section>

        <section aria-labelledby="requests-title">
          <h1 id="requests-title">Quote requests</h1>
          <div className="filters">
            <div className="field">
              <label htmlFor="search">Search</label>
              <input id="search" type="search" value={search} onChange={(e) => setSearch(e.target.value)} />
            </div>
            <div className="field">
              <label htmlFor="filter">Show</label>
              <select id="filter" value={filter} onChange={(e) => setFilter(e.target.value as Status | 'ALL')}>
                <option value="ALL">All ({quotes.length})</option>
                {statuses.map((s) => <option key={s} value={s}>{nice(s)} ({quotes.filter((q) => q.status === s).length})</option>)}
              </select>
            </div>
          </div>
          {shown.length === 0 && <p>{quotes.length === 0 ? 'No requests yet. New ones will show up here.' : 'Nothing matches. Try another search or filter.'}</p>}
          {shown.map((q) => (
            <QuoteRow key={q.id} quote={q}
              onStatus={(status) => change(q.id, () => changeStatus(q.id, status))}
              onNotes={(notes) => change(q.id, () => saveNotes(q.id, notes))} />
          ))}
        </section>
      </main>
    </>
  )
}

type RowProps = { quote: Quote; onStatus: (status: Status) => void; onNotes: (notes: string) => Promise<boolean> }

function QuoteRow({ quote: q, onStatus, onNotes }: RowProps) {
  const [notes, setNotes] = useState(q.notes ?? '')
  const changed = notes !== (q.notes ?? '')

  return (
    <article className="request">
      <div>
        <h3>{q.contactName}{q.companyName && `, ${q.companyName}`}</h3>
        <p><a href={`tel:${q.phone}`}>{q.phone}</a></p>
        <p><a href={`mailto:${q.email}?subject=${encodeURIComponent(`Your quote request #${q.id}`)}`}>{q.email}</a></p>
        <small>Request {q.id}{q.createdAt && `, sent ${new Date(q.createdAt).toLocaleString('en-US', { dateStyle: 'medium', timeStyle: 'short' })}`}</small>
      </div>
      <div>
        <p><strong>{formatDate(q.pickupDate)}, {formatWindow(q.timeWindow)}</strong></p>
        <p>{q.pickupAddress} to {q.deliveryAddress}</p>
        <p>{formatPallets(q.palletCount)}, {q.weightLbs.toLocaleString()} lbs{q.liftgateNeeded && ', liftgate needed'}</p>
        {q.details && <p className="details">{q.details}</p>}
      </div>
      <div className="manage">
        <label htmlFor={`status-${q.id}`}>Status</label>
        <select id={`status-${q.id}`} className={`status ${q.status.toLowerCase()}`} value={q.status} onChange={(e) => onStatus(e.target.value as Status)}>
          {statuses.map((s) => <option key={s} value={s}>{nice(s)}</option>)}
        </select>
        <label htmlFor={`notes-${q.id}`}>Private notes</label>
        <textarea id={`notes-${q.id}`} rows={2} maxLength={2000} value={notes} onChange={(e) => setNotes(e.target.value)} />
        {changed && <button type="button" className="button dark" onClick={() => onNotes(notes)}>Save notes</button>}
      </div>
    </article>
  )
}
