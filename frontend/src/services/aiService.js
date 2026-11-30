import { authHeader } from '../auth/keycloak';
import i18n, { translateError } from '../i18n';

// Adressen till ai-service. Sätts i .env lokalt och i Railway i produktion.
const AI_SERVICE_URL = import.meta.env.VITE_AI_SERVICE_URL ?? 'http://localhost:8081';

const PROMPT_ENDPOINT = '/api/ai/chat';

// preferences är de ikryssade kostpreferenserna. ai-service filtrerar avtalslistan efter dem
// innan den skickas till AI-modellen (docs/contracts/recipe.md, Anrop till AI-tjänsten).
export async function sendPrompt(text, preferences = []) {
  const response = await fetch(`${AI_SERVICE_URL}${PROMPT_ENDPOINT}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...(await authHeader()) },
    body: JSON.stringify(preferences.length > 0 ? { message: text, preferences } : { message: text }),
  });

  if (!response.ok) {
    if (response.status === 409 || response.status === 422) {
      const problem = await response.json().catch(() => null);
      if (problem?.code === 'PRODUCT_LIST_REQUIRED' || problem?.code === 'AI_INPUT_TOO_LARGE') {
        throw Object.assign(new Error(translateError(problem.code, problem.detail)), { code: problem.code });
      }
    }
    throw new Error(i18n.t('prompt.serverStatus', { status: response.status }));
  }

  return response.json();
}
