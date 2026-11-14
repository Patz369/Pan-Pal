import { authHeader } from '../auth/keycloak';

// Adressen till ai-service. Sätts i .env lokalt och i Railway i produktion.
const AI_SERVICE_URL = import.meta.env.VITE_AI_SERVICE_URL ?? 'http://localhost:8081';

const PROMPT_ENDPOINT = '/api/ai/chat';

export async function sendPrompt(text) {
  const response = await fetch(`${AI_SERVICE_URL}${PROMPT_ENDPOINT}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...(await authHeader()) },
    body: JSON.stringify({ message: text }),
  });

  if (!response.ok) {
    throw new Error(`AI-tjänsten svarade med status ${response.status}`);
  }

  return response.json();
}
