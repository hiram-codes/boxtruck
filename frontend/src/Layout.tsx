import logo from './assets/logo.webp'
import { business } from './business'

export function Header() {
  return (
    <header className="header">
      <div className="wrap">
        <a href="/" className="logo">
          <img src={logo} alt={business.name} width="1100" height="261" />
        </a>
        <nav aria-label="Main">
          <a href="/#services">Services</a>
          <a href="/#area">Service area</a>
          <a href="/#questions">Questions</a>
        </nav>
        <a className="button" href="/#quote">Get a quote</a>
      </div>
    </header>
  )
}

export function Footer() {
  return (
    <footer className="footer">
      <div className="wrap">
        <img src={logo} alt={business.name} width="1100" height="261" loading="lazy" />
        <div>
          <p>Box truck freight in San Diego, California</p>
          <p><a href={`mailto:${business.email}`}>{business.email}</a></p>
          {business.phone && <p><a href={`tel:${business.phone}`}>{business.phone}</a></p>}
          {business.usdot && <p>USDOT {business.usdot}</p>}
          {business.mc && <p>MC {business.mc}</p>}
          <p><a href="/privacy">Privacy</a></p>
        </div>
      </div>
    </footer>
  )
}
