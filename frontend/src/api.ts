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

export type Quote = NewQuote & { id: number }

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

// Returns null when the username or password is wrong.
export async function getQuotes(username: string, password: string): Promise<Quote[] | null> {
  const bytes = new TextEncoder().encode(`${username}:${password}`)
  const response = await fetch('/quotes', {
    headers: { Authorization: `Basic ${btoa(String.fromCharCode(...bytes))}` },
  })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`Server answered ${response.status}`)
  return response.json()
}
