// A simple map drawn from real coordinates: [name, latitude, longitude, label side]
const places: [string, number, number, 'left' | 'right'][] = [
  ['San Diego', 32.716, -117.161, 'left'],
  ['Chula Vista', 32.64, -117.084, 'right'],
  ['National City', 32.678, -117.099, 'right'],
  ['San Ysidro', 32.552, -117.043, 'left'],
  ['La Mesa', 32.768, -117.023, 'right'],
  ['El Cajon', 32.795, -116.963, 'right'],
  ['Kearny Mesa', 32.833, -117.145, 'right'],
  ['Miramar', 32.894, -117.12, 'right'],
  ['Poway', 32.963, -117.036, 'right'],
]
const coast: [number, number][] = [
  [33.01, -117.281], [32.96, -117.268], [32.92, -117.26], [32.85, -117.28], [32.8, -117.262],
  [32.75, -117.255], [32.665, -117.243], [32.69, -117.215], [32.68, -117.18], [32.63, -117.14],
  [32.58, -117.133], [32.534, -117.124],
]

// Turns a latitude and longitude into a spot on the 560 x 620 drawing.
const x = (lon: number) => (lon + 117.33) * 0.842 * 1290
const y = (lat: number) => (33.005 - lat) * 1290
const point = ([lat, lon]: [number, number]) => `${x(lon).toFixed(1)},${y(lat).toFixed(1)}`

const hub = { x: x(-116.94), y: y(32.56) }

// A streak like the ones on the logo: a sharp tip that widens toward Otay Mesa.
function streak(toX: number, toY: number) {
  const length = Math.hypot(toX - hub.x, toY - hub.y)
  const sideX = (-(toY - hub.y) / length) * 5
  const sideY = ((toX - hub.x) / length) * 5
  return `${toX},${toY} ${hub.x + sideX},${hub.y + sideY} ${hub.x - sideX},${hub.y - sideY}`
}

export function AreaMap() {
  return (
    <svg className="map" viewBox="0 0 560 620" role="img" aria-label="Map of San Diego County showing the cities listed here">
      <rect width="560" height="620" fill="#fcf5df" />
      <polygon points={`0,0 ${coast.map(point).join(' ')} 0,${y(32.534)}`} fill="#ecdcb4" />
      <polygon points={`0,${y(32.534)} ${point([32.534, -117.124])} 560,${y(32.557)} 560,620 0,620`} fill="#d9d2bd" />
      <text x="36" y="330" className="map-quiet">Pacific</text>
      <text x="330" y="612" className="map-quiet">Mexico</text>
      {places.map(([name, lat, lon]) => (
        <polygon key={name} points={streak(x(lon), y(lat))} fill="#ffd071" />
      ))}
      {places.map(([name, lat, lon, side]) => (
        <g key={name}>
          <circle cx={x(lon)} cy={y(lat)} r="5" fill="#090a0a" />
          <text x={x(lon) + (side === 'left' ? -12 : 12)} y={y(lat) + 6} textAnchor={side === 'left' ? 'end' : 'start'}>
            {name}
          </text>
        </g>
      ))}
      <circle cx={hub.x} cy={hub.y} r="11" fill="#090a0a" />
      <text x={hub.x + 2} y={hub.y - 20} className="map-hub" textAnchor="middle">Otay Mesa</text>
    </svg>
  )
}
