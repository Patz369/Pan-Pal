import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'
import { initAuth } from './auth/keycloak'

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
      'Kunde inte ansluta till inloggningen. Kontrollera att Keycloak körs.'
  })
