import logo from './assets/logo.webp'

// A side view of the truck, wearing the logo.
export function Truck() {
  return (
    <svg className="truck-art" viewBox="0 0 1000 322" aria-hidden="true">
      {/* frame, bumper and folded liftgate */}
      <path d="M52 246H900V262H52z" fill="#2b2f2f" />
      <path d="M34 150h14v112H34z" fill="#2b2f2f" />
      <path d="M26 256h40v9H26z" fill="#090a0a" />
      {/* box */}
      <rect x="48" y="14" width="672" height="234" rx="5" fill="#090a0a" />
      <path d="M48 232H720V241H48z" fill="#ffd071" />
      <image href={logo} x="96" y="48" width="576" height="137" />
      {/* cab */}
      <path d="M730 84h96c13 0 22 5 29 17l37 65 58 15c14 4 20 13 20 27v46H730z" fill="#090a0a" />
      <path d="M746 102h72c9 0 14 3 19 11l29 52H746z" fill="#fcf5df" />
      <path d="M796 102l-22 63h16l22-63z" fill="#fff" />
      <path d="M736 190h22v6h-22z" fill="#ffd071" />
      <path d="M938 196h32v16h-25c-5 0-7-3-7-7z" fill="#fff" />
      <path d="M900 242h78v16h-78z" fill="#2b2f2f" />
      {/* wheels */}
      {[190, 842].map((x) => (
        <g key={x}>
          <path d={`M${x - 58} 254a58 58 0 0 1 116 0z`} fill="#2b2f2f" />
          <circle cx={x} cy="270" r="46" fill="#090a0a" />
          <circle cx={x} cy="270" r="25" fill="#fcf5df" />
          <circle cx={x} cy="270" r="9" fill="#090a0a" />
        </g>
      ))}
    </svg>
  )
}
