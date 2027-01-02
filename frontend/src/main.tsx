import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import '@fontsource-variable/archivo/wdth.css'
import '@fontsource-variable/archivo/wdth-italic.css'
import './styles.css'
import { AdminPage } from './AdminPage'
import { HomePage } from './HomePage'
import { PrivacyPage } from './PrivacyPage'

const pages: Record<string, () => React.JSX.Element> = { '/admin': AdminPage, '/privacy': PrivacyPage }
const Page = pages[window.location.pathname] ?? HomePage

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <Page />
  </StrictMode>,
)
