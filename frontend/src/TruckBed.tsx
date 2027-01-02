import { business } from './business'

type Props = { pallets: number; onChange: (pallets: number) => void }

// A top-down view of the truck. Click a spot to load pallets up to there.
export function TruckBed({ pallets, onChange }: Props) {
  const spots = Array.from({ length: business.maxPallets }, (_, i) => i + 1)

  return (
    <div className="truck">
      <div className="cab" aria-hidden="true" />
      <div className="bed" role="group" aria-label="Choose the number of pallets">
        {spots.map((spot) => (
          <button
            key={spot}
            type="button"
            className={spot <= pallets ? 'spot loaded' : 'spot'}
            aria-label={`${spot} ${spot === 1 ? 'pallet' : 'pallets'}`}
            aria-pressed={spot === pallets}
            onClick={() => onChange(spot)}
          >
            {spot}
          </button>
        ))}
      </div>
    </div>
  )
}
