// Everything that talks to the Spring Boot backend lives in this file.

export type TimeWindow = 'MORNING' | 'AFTERNOON'

// The names here must match the fields in Quote.java.
export type NewQuote = {
  companyName: string
  contactName: string
  phone: string
  email: string
  pickupAddress: string
  deliveryAddress: string
  pickupDate: string
  timeWindow: TimeWindow
  palletCount: number
  weightLbs: number
  liftgateNeeded: boolean
  details: string
  website: string // hidden spam trap, always empty for real people
}

// These must match QuoteStatus.java.
export const statuses = ['NEW', 'CONTACTED', 'BOOKED', 'DECLINED'] as const
export type Status = (typeof statuses)[number]

export type Quote = Omit<NewQuote, 'website'> & {
  id: number
  status: Status
  notes: string | null
  createdAt: string | null
}

// For example: { phone: 'Please enter a phone number' }
export type FieldErrors = Partial<Record<keyof NewQuote, string>>

export type SendResult = { ok: true; quote: Quote } | { ok: false; errors: FieldErrors }

// An error whose message is safe to show to a person.
export class FriendlyError extends Error {}

const tooMany = 'Too many tries in a short time. Please wait a few minutes and try again.'

export async function sendQuote(quote: NewQuote): Promise<SendResult> {
  const response = await fetch('/quotes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(quote),
  })
  if (response.ok) return { ok: true, quote: await response.json() }
  if (response.status === 400) return { ok: false, errors: await response.json() }
  if (response.status === 429) throw new FriendlyError(tooMany)
  throw new Error(`Server answered ${response.status}`)
}

export type Login = { username: string; password: string }

// The login is missing, wrong, or expired.
export class NotLoggedIn extends FriendlyError {}

// Sends a request as the admin. The login is only needed once: the server answers
// with a cookie, and the browser sends that cookie with every later request.
async function adminFetch(path: string, change?: object, login?: Login) {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  if (login) {
    const bytes = new TextEncoder().encode(`${login.username}:${login.password}`)
    headers.Authorization = `Basic ${btoa(String.fromCharCode(...bytes))}`
  }
  const response = await fetch(path, {
    method: change ? 'PATCH' : 'GET',
    headers,
    body: change && JSON.stringify(change),
  })
  if (response.ok) return response.json()
  if (response.status === 401)
    throw new NotLoggedIn(login ? 'That username or password is wrong.' : 'Please log in again.')
  if (response.status === 429) throw new FriendlyError(tooMany)
  // 409 means the truck is already booked in that slot.
  if (response.status === 409) throw new FriendlyError((await response.json()).message)
  throw new Error(`Server answered ${response.status}`)
}

export const getQuotes = (login?: Login): Promise<Quote[]> => adminFetch('/quotes', undefined, login)

export const changeStatus = (id: number, status: Status): Promise<Quote> =>
  adminFetch(`/quotes/${id}/status`, { status })

export const saveNotes = (id: number, notes: string): Promise<Quote> =>
  adminFetch(`/quotes/${id}/notes`, { notes })

export async function logOut() {
  const response = await fetch('/logout', { method: 'POST' })
  if (!response.ok) throw new Error(`Server answered ${response.status}`)
}
