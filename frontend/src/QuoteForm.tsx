import { useEffect, useRef, useState, type FormEvent, type InputHTMLAttributes } from 'react'
import { FriendlyError, sendQuote, type FieldErrors, type NewQuote, type Quote } from './api'
import { business } from './business'
import { formatDate, formatPallets, formatWindow, today } from './format'
import { TruckBed } from './TruckBed'

const emptyQuote: NewQuote = {
  companyName: '',
  contactName: '',
  phone: '',
  email: '',
  pickupAddress: '',
  deliveryAddress: '',
  pickupDate: '',
  timeWindow: 'MORNING',
  palletCount: 1,
  weightLbs: 0,
  liftgateNeeded: false,
  details: '',
  website: '',
}

// Each step and the fields it contains.
const steps: { name: string; fields: (keyof NewQuote)[] }[] = [
  { name: 'Your load', fields: ['palletCount', 'weightLbs', 'liftgateNeeded', 'details'] },
  { name: 'The trip', fields: ['pickupAddress', 'deliveryAddress', 'pickupDate', 'timeWindow'] },
  { name: 'Your contact info', fields: ['contactName', 'companyName', 'phone', 'email'] },
]

// Quick checks so people see mistakes right away. The server checks everything again.
function findErrors(q: NewQuote): FieldErrors {
  const errors: FieldErrors = {}
  if (q.palletCount < 1) errors.palletCount = 'Please enter at least 1 pallet'
  if (q.palletCount > business.maxPallets)
    errors.palletCount = `Our truck fits up to ${business.maxPallets}. Email us about bigger loads.`
  if (!(q.weightLbs > 0)) errors.weightLbs = 'Please enter the total weight'
  if (q.weightLbs > business.maxWeightLbs)
    errors.weightLbs = `Our limit is ${business.maxWeightLbs.toLocaleString()} lbs. Email us about heavier loads.`
  if (!q.pickupAddress.trim()) errors.pickupAddress = 'Please enter a pickup address'
  if (!q.deliveryAddress.trim()) errors.deliveryAddress = 'Please enter a delivery address'
  if (!q.pickupDate) errors.pickupDate = 'Please choose a pickup date'
  else if (q.pickupDate < today()) errors.pickupDate = 'The pickup date can’t be in the past'
  if (!q.contactName.trim()) errors.contactName = 'Please enter your name'
  if (!q.phone.trim()) errors.phone = 'Please enter a phone number'
  if (!/^\S+@\S+\.\S+$/.test(q.email.trim())) errors.email = 'Please enter a valid email address'
  return errors
}

const firstStepWith = (errors: FieldErrors) => steps.findIndex((s) => s.fields.some((f) => errors[f]))

export function QuoteForm() {
  const [quote, setQuote] = useState(emptyQuote)
  const [step, setStep] = useState(0)
  const [errors, setErrors] = useState<FieldErrors>({})
  const [problem, setProblem] = useState('')
  const [sending, setSending] = useState(false)
  const [sent, setSent] = useState<Quote | null>(null)

  // When the step changes, move the keyboard and screen reader to its heading.
  const heading = useRef<HTMLHeadingElement>(null)
  const firstRender = useRef(true)
  useEffect(() => {
    if (firstRender.current) firstRender.current = false
    else {
      heading.current?.focus({ preventScroll: true })
      document.getElementById('quote')?.scrollIntoView()
    }
  }, [step, sent])

  // Copies the quote with one field changed, and clears that field's error.
  function update<K extends keyof NewQuote>(field: K, value: NewQuote[K]) {
    setQuote((old) => ({ ...old, [field]: value }))
    setErrors((old) => ({ ...old, [field]: undefined }))
  }

  function showErrors(found: FieldErrors) {
    setErrors(found)
    // Wait for the messages to appear, then jump to the first one.
    setTimeout(() => document.querySelector<HTMLElement>('.quote [aria-invalid="true"]')?.focus())
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault() // stop the browser from reloading the page
    setProblem('')

    const found = findErrors(quote)
    const here = Object.fromEntries(Object.entries(found).filter(([f]) => steps[step].fields.includes(f as keyof NewQuote)))
    if (Object.keys(here).length > 0) return showErrors(here)
    if (step < steps.length - 1) return setStep(step + 1)

    setSending(true)
    try {
      const result = await sendQuote({ ...quote, email: quote.email.trim() })
      if (result.ok) {
        setSent(result.quote)
        setQuote(emptyQuote)
        setStep(0)
      } else {
        const badStep = firstStepWith(result.errors)
        if (badStep >= 0) setStep(badStep)
        else setProblem('Something in the request wasn’t accepted. Please check your answers.')
        showErrors(result.errors)
      }
    } catch (error) {
      setProblem(
        error instanceof FriendlyError
          ? error.message
          : `Your request didn’t go through. Your answers are still here, so please try again, or email ${business.email}.`,
      )
    } finally {
      setSending(false)
    }
  }

  if (sent) {
    return (
      <div className="panel sent">
        <h2 ref={heading} tabIndex={-1}>We got your request</h2>
        <p>
          Thanks, {sent.contactName}. We’ll reply to <strong>{sent.email}</strong> about your{' '}
          {formatPallets(sent.palletCount)} on {formatDate(sent.pickupDate)}.
          {sent.id && <> Your request number is <strong>{sent.id}</strong>.</>}
        </p>
        <p>
          Nothing is booked yet. Next, we’ll look at the load and send you a price
          {business.launchingSoon && ' and the earliest date we can run it'}. If you agree, we’ll confirm the pickup.
        </p>
        <button type="button" className="button dark" onClick={() => setSent(null)}>Send another request</button>
      </div>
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
    <form className="panel" onSubmit={handleSubmit} noValidate>
      <div className="form-top">
        <h2>Get a quote</h2>
        <ol className="steps">
          {steps.map(({ name }, i) => (
            <li key={name} className={i <= step ? 'done' : ''} aria-current={i === step ? 'step' : undefined}>
              {i < step ? <button type="button" onClick={() => setStep(i)}>{name}</button> : name}
            </li>
          ))}
        </ol>
      </div>

      <h3 className="hidden" ref={heading} tabIndex={-1}>{steps[step].name}</h3>

      {step === 0 && (
        <div className="load">
          <div>
            <p id="bed-help">Tap a spot to load the truck, or type a number.</p>
            <TruckBed pallets={quote.palletCount} onChange={(n) => update('palletCount', n)} />
          </div>
          <div className="stack">
            <div className="pair">
              <Field id="palletCount" label="Pallets" type="number" inputMode="numeric" min={1} max={business.maxPallets}
                value={quote.palletCount || ''} error={errors.palletCount}
                onChange={(e) => update('palletCount', Math.trunc(Number(e.target.value)))} />
              <Field id="weightLbs" label="Total weight (lbs)" type="number" inputMode="decimal" min={1} max={business.maxWeightLbs}
                value={quote.weightLbs || ''} error={errors.weightLbs}
                onChange={(e) => update('weightLbs', Number(e.target.value))} />
            </div>
            <label className="check">
              <input type="checkbox" checked={quote.liftgateNeeded} onChange={(e) => update('liftgateNeeded', e.target.checked)} />
              I need a liftgate (no loading dock)
            </label>
            <div className="field">
              <label htmlFor="details">What’s on the pallets? (optional)</label>
              <textarea id="details" rows={3} maxLength={1000} value={quote.details} onChange={(e) => update('details', e.target.value)} />
            </div>
          </div>
        </div>
      )}

      {step === 1 && (
        <div className="grid">
          <Field label="Pickup address" autoComplete="off" {...text('pickupAddress')} />
          <Field label="Delivery address" autoComplete="off" {...text('deliveryAddress')} />
          <Field label="Pickup date" type="date" min={today()} {...text('pickupDate')} />
          <fieldset className="field">
            <legend>Pickup time</legend>
            <div className="choices">
              {(['MORNING', 'AFTERNOON'] as const).map((w) => (
                <label key={w}>
                  <input type="radio" name="timeWindow" checked={quote.timeWindow === w} onChange={() => update('timeWindow', w)} />
                  {w === 'MORNING' ? 'Morning' : 'Afternoon'}
                </label>
              ))}
            </div>
          </fieldset>
        </div>
      )}

      {step === 2 && (
        <>
          <div className="grid">
            <Field label="Your name" autoComplete="name" {...text('contactName')} />
            <Field label="Company (optional)" autoComplete="organization" {...text('companyName')} />
            <Field label="Phone" type="tel" autoComplete="tel" {...text('phone')} />
            <Field label="Email" type="email" autoComplete="email" {...text('email')} />
          </div>
          <p className="summary">
            {formatPallets(quote.palletCount)}, {quote.weightLbs.toLocaleString()} lbs, from{' '}
            <strong>{quote.pickupAddress}</strong> to <strong>{quote.deliveryAddress}</strong>, the{' '}
            {formatWindow(quote.timeWindow)} of {quote.pickupDate && formatDate(quote.pickupDate)}
            {quote.liftgateNeeded && ', with a liftgate'}.
          </p>
        </>
      )}

      {/* Spam trap: hidden from people, so only bots fill it in. */}
      <div className="trap" aria-hidden="true">
        <label htmlFor="website">Leave this empty</label>
        <input id="website" tabIndex={-1} autoComplete="off" value={quote.website} onChange={(e) => update('website', e.target.value)} />
      </div>

      {problem && <p className="problem" role="alert">{problem}</p>}

      <div className="actions">
        <button className="button dark" disabled={sending}>
          {step < steps.length - 1 ? 'Continue' : sending ? 'Sending…' : 'Send request'}
        </button>
        {step > 0 && <button type="button" className="link" onClick={() => setStep(step - 1)}>Back</button>}
        {step === 2 && <small>We only use this to handle your request. <a href="/privacy">Privacy</a></small>}
      </div>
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
