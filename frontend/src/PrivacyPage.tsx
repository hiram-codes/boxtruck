import { business } from './business'
import { Footer, Header } from './Layout'

export function PrivacyPage() {
  return (
    <>
      <Header />
      <main className="wrap privacy">
        <h1>Privacy</h1>
        <h2>What we collect</h2>
        <p>
          When you request a quote, we save what you type into the form: your name, company, phone,
          email, addresses, and details about your load. Our server also sees your internet address,
          which we use briefly to block spam.
        </p>
        <h2>How we use it</h2>
        <p>
          We use it to price your load, contact you about it, and run the job if you book. We don’t sell
          it, and we don’t use it for advertising.
        </p>
        <h2>Who else handles it</h2>
        <p>
          The companies that host this website and send our email store or process this information for
          us. This site has no ads or tracking cookies.
        </p>
        <h2>Your choices</h2>
        <p>
          To see, correct, or delete your information, email{' '}
          <a href={`mailto:${business.email}`}>{business.email}</a>.
        </p>
      </main>
      <Footer />
    </>
  )
}
