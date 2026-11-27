import i18n from '../i18n';
import Keycloak from 'keycloak-js';

// Värdena kommer från keycloak/README.md. Utan VITE_-variabler används lokala standardvärden.
const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8084',
  realm: import.meta.env.VITE_KEYCLOAK_REALM ?? 'meal-planner',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID ?? 'meal-planner-frontend',
});

// Skickar användaren till Keycloaks inloggningssida om hen inte redan är inloggad
export function initAuth() {
  return keycloak.init({
    onLoad: 'login-required',
    pkceMethod: 'S256',
    checkLoginIframe: false,
  });
}

// Authorization-header för anrop till backend. Förnyar token om den går ut inom 30 sekunder.
export async function authHeader() {
  try {
    await keycloak.updateToken(30);
  } catch {
    keycloak.login();
    throw new Error(i18n.t('app.sessionExpired'));
  }
  return { Authorization: `Bearer ${keycloak.token}` };
}

export function username() {
  return keycloak.tokenParsed?.preferred_username ?? '';
}

export function logout() {
  return keycloak.logout({ redirectUri: window.location.origin });
}
