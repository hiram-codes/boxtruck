import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import '@fontsource-variable/overpass'
import './styles.css'
import { AdminPage } from './AdminPage'
import { HomePage } from './HomePage'

const isAdmin = window.location.pathname === '/admin'

createRoot(document.getElementById('root')!).render(
  <StrictMode>{isAdmin ? <AdminPage /> : <HomePage />}</StrictMode>,
)
