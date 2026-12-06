import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import i18n from './i18n'
import App from './App.jsx'
import { initAuth } from './auth/keycloak'
import './pan-pal.css'

// Logga in via Keycloak först, rita sedan appen
initAuth()
  .then(() => {
    createRoot(document.getElementById('root')).render(
      <StrictMode>
        <App />
      </StrictMode>,
    )
  })
  .catch((error) => {
    console.error('Keycloak-inloggningen misslyckades', error)
    document.getElementById('root').textContent =
      i18n.t('app.authError')
  })
