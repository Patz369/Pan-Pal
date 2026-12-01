import { authHeader } from '../auth/keycloak';
import i18n, { translateError } from '../i18n';

// Adressen till ai-service. Sätts i .env lokalt och i Railway i produktion.
const AI_SERVICE_URL = import.meta.env.VITE_AI_SERVICE_URL ?? 'http://localhost:8081';

const PROMPT_ENDPOINT = '/api/ai/chat';

export async function fetchFoodTidbit(tab, previousText) {
  const path = tab === 'facts' ? 'trivia' : 'jokes';
  const headers = await authHeader();

  async function getText() {
    const response = await fetch(`${AI_SERVICE_URL}/api/food/${path}`, { headers, cache: 'no-store' });
    if (!response.ok) throw new Error('Food content unavailable');
    const { text } = await response.json();
    if (typeof text !== 'string' || !text.trim()) throw new Error('Invalid food content');
    return text;
  }

  const text = await getText();
  return text === previousText ? getText() : text;
}

// preferences är de ikryssade kostpreferenserna. ai-service filtrerar avtalslistan efter dem
// innan den skickas till AI-modellen (docs/contracts/recipe.md, Anrop till AI-tjänsten).
export async function sendPrompt(text, preferences = [], studentOptions = null) {
  const body = { message: text, studentMode: Boolean(studentOptions) };
  if (preferences.length > 0) body.preferences = preferences;
  if (studentOptions) {
    const { portions, language } = studentOptions;
    Object.assign(body, { portions, language });
  }
  const response = await fetch(`${AI_SERVICE_URL}${PROMPT_ENDPOINT}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...(await authHeader()) },
    body: JSON.stringify(body),
  });

  if (!response.ok) {
    if (response.status === 409 || response.status === 422) {
      const problem = await response.json().catch(() => null);
      if (['PRODUCT_LIST_REQUIRED', 'AI_INPUT_TOO_LARGE', 'AI_INVALID_RECIPE'].includes(problem?.code)) {
        throw Object.assign(new Error(translateError(problem.code, problem.detail)), { code: problem.code });
      }
    }
    throw new Error(i18n.t('prompt.serverStatus', { status: response.status }));
  }

  return response.json();
}
