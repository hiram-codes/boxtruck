import type { TimeWindow } from './api'

// Turns "2027-01-15" into "Fri, Jan 15, 2027".
// The time keeps the date from slipping a day in some time zones.
export const formatDate = (date: string) =>
  new Date(`${date}T12:00:00`).toLocaleDateString('en-US', {
    weekday: 'short', month: 'short', day: 'numeric', year: 'numeric',
  })

export const formatWindow = (window: TimeWindow) => (window === 'MORNING' ? 'morning' : 'afternoon')

export const formatPallets = (count: number) => `${count} ${count === 1 ? 'pallet' : 'pallets'}`

// Today in San Diego, as "2027-01-15". The 'sv' (Swedish) style uses that order.
export const today = () => new Date().toLocaleDateString('sv', { timeZone: 'America/Los_Angeles' })
