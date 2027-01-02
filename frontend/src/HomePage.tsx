import { AreaMap } from './AreaMap'
import { business } from './business'
import { Footer, Header } from './Layout'
import { QuoteForm } from './QuoteForm'
import { Truck } from './Truck'

const services = [
  {
    name: 'Local freight delivery',
    text: 'One pickup and one drop-off, anywhere in our area. Good for store restocks, equipment, and job sites.',
  },
  {
    name: 'Palletized freight',
    text: `Up to ${business.maxPallets} standard pallets on the floor of a ${business.truckLength} box truck.`,
  },
  {
    name: 'Dedicated routes',
    text: 'The same run every day or every week, on a schedule we set together.',
  },
]

const questions = [
  {
    question: 'What does it cost?',
    answer:
      'It depends on the distance, the weight, and the number of pallets. Send us the details and we’ll reply with a price. Asking is free, and nothing is booked until you agree to it.',
  },
  {
    question: 'What if I don’t have a loading dock?',
    answer:
      'Check the liftgate box in the quote form. A liftgate is a platform on the back of the truck that lowers pallets to the ground.',
  },
  {
    question: 'My load is bigger than your limit. Can you still help?',
    answer: `Email us at ${business.email} with the details. We may be able to split it into more than one trip.`,
  },
  {
    question: 'What should I have ready?',
    answer:
      'Both addresses, the number of pallets, and the total weight. If you don’t know the exact weight, your best estimate is fine. Tell us if anything is fragile or hazardous.',
  },
]

export function HomePage() {
  return (
    <>
      <a className="skip" href="#quote">Skip to the quote form</a>
      <Header />
      <main>
        <section className="hero">
          <div className="wrap">
            <h1>San Diego freight, moved by the pallet.</h1>
            <div className="hero-text">
              <p>
                Box truck delivery across San Diego, Chula Vista, and Otay Mesa. Tell us what you’re
                moving and we’ll send you a price.
              </p>
              <div className="actions">
                <a className="button dark" href="#quote">Get a quote</a>
                {business.phone ? (
                  <a href={`tel:${business.phone}`}>Call {business.phone}</a>
                ) : (
                  <a href={`mailto:${business.email}`}>Email us</a>
                )}
              </div>
            </div>
          </div>
          <div className="road" aria-hidden="true">
            <div className="drive">
              <i /><i /><i />
              <Truck />
            </div>
          </div>
        </section>

        {business.launchingSoon && (
          <p className="notice">
            <span className="wrap">
              We’re getting ready to launch. Send your request now and we’ll tell you when we can run it.
            </span>
          </p>
        )}

        <section id="quote" className="quote">
          <div className="wrap">
            <QuoteForm />
          </div>
        </section>

        <section id="services" className="services">
          <div className="wrap">
            <h2>What we haul</h2>
            <dl>
              {services.map((service) => (
                <div key={service.name}>
                  <dt>{service.name}</dt>
                  <dd>{service.text}</dd>
                </div>
              ))}
            </dl>
          </div>
        </section>

        <section id="area" className="area">
          <div className="wrap">
            <div>
              <h2>Where we go</h2>
              <p>
                We’re based in San Diego and cover Chula Vista, Otay Mesa, and the cities around them.
                Not sure if you’re in range? Send the addresses and we’ll let you know.
              </p>
              <a className="button dark" href="#quote">Get a quote</a>
            </div>
            <AreaMap />
          </div>
        </section>

        <section id="questions" className="questions">
          <div className="wrap">
            <h2>Good to know</h2>
            <div>
              {questions.map(({ question, answer }) => (
                <details key={question}>
                  <summary>{question}</summary>
                  <p>{answer}</p>
                </details>
              ))}
            </div>
          </div>
        </section>
      </main>
      <Footer />
    </>
  )
}
