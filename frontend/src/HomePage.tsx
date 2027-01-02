import { useEffect, useState } from 'react'
import { getServices } from './api'
import { business } from './business'
import { QuoteForm } from './QuoteForm'

const descriptions: Record<string, string> = {
  'Local Freight Delivery': 'One pickup, one drop-off, straight there.',
  'Palletized Freight': `Up to ${business.maxPallets} standard pallets in one load.`,
  'Dedicated Routes': 'Regular runs on a schedule you set.',
}

export function HomePage() {
  const [services, setServices] = useState<string[]>([])

  // Runs once when the page opens. If it fails, the section stays hidden.
  useEffect(() => {
    getServices().then(setServices).catch(() => setServices([]))
  }, [])

  return (
    <>
      <header className="sign">
        <div className="wrap">
          <div className="topbar">
            <strong>{business.name}</strong>
            {business.phone && <a href={`tel:${business.phone}`}>{business.phone}</a>}
          </div>
          <h1>Your pallets, picked up and delivered.</h1>
          <p>
            We haul local freight in a {business.truckLength} box truck. Tell us what you're moving and
            where it's going, and we'll get back to you with a price.
          </p>
        </div>
      </header>

      <main className="wrap">
        <QuoteForm />

        {services.length > 0 && (
          <section aria-labelledby="services-title">
            <h2 id="services-title">What we haul</h2>
            <ul className="services">
              {services.map((service) => (
                <li key={service}>
                  <h3>{service}</h3>
                  <p>{descriptions[service]}</p>
                </li>
              ))}
            </ul>
          </section>
        )}
      </main>

      <footer className="wrap">
        {business.name}
        {business.email && <a href={`mailto:${business.email}`}>{business.email}</a>}
      </footer>
    </>
  )
}
