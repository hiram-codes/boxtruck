import { useState, type FormEvent, type InputHTMLAttributes } from 'react'
import { sendQuote, type FieldErrors, type NewQuote, type Quote } from './api'
import { business } from './business'
import { TruckBed } from './TruckBed'

const emptyQuote: NewQuote = {
  companyName: '',
  contactName: '',
  phone: '',
  email: '',
  pickupAddress: '',
  deliveryAddress: '',
  pickupDate: '',
  palletCount: 1,
  weightLbs: 0,
  liftgateNeeded: false,
}

export function QuoteForm() {
  const [quote, setQuote] = useState(emptyQuote)
  const [errors, setErrors] = useState<FieldErrors>({})
  const [problem, setProblem] = useState('')
  const [sending, setSending] = useState(false)
  const [sent, setSent] = useState<Quote | null>(null)

  // Copies the quote with one field changed, and clears that field's error.
  function update<K extends keyof NewQuote>(field: K, value: NewQuote[K]) {
    setQuote((old) => ({ ...old, [field]: value }))
    setErrors((old) => ({ ...old, [field]: undefined }))
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault() // stop the browser from reloading the page
    setSending(true)
    setProblem('')
    try {
      const result = await sendQuote(quote)
      if (result.ok) {
        setSent(result.quote)
        setQuote(emptyQuote)
        setErrors({})
      } else {
        setErrors(result.errors)
        setProblem('Some details need fixing. Check the messages above.')
      }
    } catch {
      setProblem("Your request didn't go through. Nothing was lost, so please try again in a minute.")
    } finally {
      setSending(false)
    }
  }

  if (sent) {
    return (
      <section className="card" role="status">
        <h2>Request #{sent.id} received</h2>
        <p>
          Thanks, {sent.contactName}. We'll contact you at {sent.phone} or {sent.email} about your{' '}
          {sent.palletCount}-pallet load.
        </p>
        <button type="button" className="primary" onClick={() => setSent(null)}>
          Request another quote
        </button>
      </section>
    )
  }

  // Builds the value, error and onChange for a text box, so we write it once.
  const text = (
    field: 'companyName' | 'contactName' | 'phone' | 'email' | 'pickupAddress' | 'deliveryAddress' | 'pickupDate',
  ) => ({
    id: field,
    value: quote[field],
    error: errors[field],
    maxLength: 255,
    onChange: (event: { target: HTMLInputElement }) => update(field, event.target.value),
  })

  return (
    <form className="card" onSubmit={handleSubmit} noValidate>
      <h2>Request a quote</h2>

      <fieldset>
        <legend>The load</legend>
        <TruckBed pallets={quote.palletCount} onChange={(n) => update('palletCount', n)} />
        <div className="grid">
          <Field
            id="palletCount"
            label="Pallets"
            type="number"
            min={1}
            max={business.maxPallets}
            value={quote.palletCount || ''}
            error={errors.palletCount}
            onChange={(e) => update('palletCount', Math.trunc(Number(e.target.value)))}
          />
          <Field
            id="weightLbs"
            label="Total weight (lbs)"
            type="number"
            min={1}
            max={business.maxWeightLbs}
            value={quote.weightLbs || ''}
            error={errors.weightLbs}
            onChange={(e) => update('weightLbs', Number(e.target.value))}
          />
        </div>
        <label className="check">
          <input
            type="checkbox"
            checked={quote.liftgateNeeded}
            onChange={(e) => update('liftgateNeeded', e.target.checked)}
          />
          I need a liftgate (there's no loading dock)
        </label>
      </fieldset>

      <fieldset>
        <legend>The trip</legend>
        <div className="grid">
          <Field label="Pickup address" {...text('pickupAddress')} />
          <Field label="Delivery address" {...text('deliveryAddress')} />
          <Field label="Pickup date" type="date" {...text('pickupDate')} />
        </div>
      </fieldset>

      <fieldset>
        <legend>How to reach you</legend>
        <div className="grid">
          <Field label="Your name" autoComplete="name" {...text('contactName')} />
          <Field label="Company (optional)" autoComplete="organization" {...text('companyName')} />
          <Field label="Phone" type="tel" autoComplete="tel" {...text('phone')} />
          <Field label="Email" type="email" autoComplete="email" {...text('email')} />
        </div>
      </fieldset>

      {problem && <p className="problem" role="alert">{problem}</p>}
      <button className="primary" disabled={sending}>
        {sending ? 'Sending…' : 'Request quote'}
      </button>
    </form>
  )
}

type FieldProps = InputHTMLAttributes<HTMLInputElement> & { id: string; label: string; error?: string }

// A label, a text box, and its error message.
function Field({ id, label, error, ...input }: FieldProps) {
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <input id={id} aria-invalid={!!error} aria-describedby={error ? `${id}-error` : undefined} {...input} />
      {error && <p className="error" id={`${id}-error`}>{error}</p>}
    </div>
  )
}
