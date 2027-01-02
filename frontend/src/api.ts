// Everything that talks to the Spring Boot backend lives in this file.

// The names here must match the fields in Quote.java.
export type NewQuote = {
  companyName: string
  contactName: string
  phone: string
  email: string
  pickupAddress: string
  deliveryAddress: string
  pickupDate: string
  palletCount: number
  weightLbs: number
  liftgateNeeded: boolean
}

// These must match QuoteStatus.java.
export const statuses = ['NEW', 'CONTACTED', 'BOOKED', 'DECLINED'] as const
export type Status = (typeof statuses)[number]

export type Quote = NewQuote & { id: number; status: Status }

// For example: { phone: 'Please enter a phone number' }
export type FieldErrors = Partial<Record<keyof NewQuote, string>>

export type SendResult =
  | { ok: true; quote: Quote }
  | { ok: false; errors: FieldErrors }

export async function sendQuote(quote: NewQuote): Promise<SendResult> {
  const response = await fetch('/quotes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(quote),
  })
  if (response.ok) return { ok: true, quote: await response.json() }
  if (response.status === 400) return { ok: false, errors: await response.json() }
  throw new Error(`Server answered ${response.status}`)
}

export async function getServices(): Promise<string[]> {
  const response = await fetch('/services')
  if (!response.ok) throw new Error(`Server answered ${response.status}`)
  return response.json()
}

function loginHeader(username: string, password: string) {
  const bytes = new TextEncoder().encode(`${username}:${password}`)
  return `Basic ${btoa(String.fromCharCode(...bytes))}`
}

// Returns null when the username or password is wrong.
export async function getQuotes(username: string, password: string): Promise<Quote[] | null> {
  const response = await fetch('/quotes', {
    headers: { Authorization: loginHeader(username, password) },
  })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`Server answered ${response.status}`)
  return response.json()
}

export type StatusResult = { ok: true; quote: Quote } | { ok: false; message: string }

export async function changeStatus(id: number, status: Status, username: string, password: string): Promise<StatusResult> {
  const response = await fetch(`/quotes/${id}/status`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', Authorization: loginHeader(username, password) },
    body: JSON.stringify({ status }),
  })
  // 409 means the truck is already booked that day.
  if (response.status === 409) return { ok: false, message: (await response.json()).message }
  if (!response.ok) throw new Error(`Server answered ${response.status}`)
  return { ok: true, quote: await response.json() }
}
