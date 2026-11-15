// Adressen till product-service. Utan VITE_PRODUCT_SERVICE_URL används localhost (lokal utveckling).
// I produktion sätts den i Railway och läses in när frontenden byggs.
import { authHeader } from '../auth/keycloak';

const PRODUCT_SERVICE_URL = import.meta.env.VITE_PRODUCT_SERVICE_URL ?? 'http://localhost:8082';

export async function fetchProducts() {
  const response = await fetch(`${PRODUCT_SERVICE_URL}/api/products`, {
    headers: await authHeader(),
  });

  if (!response.ok) {
    throw new Error(`Servern svarade med status ${response.status}.`);
  }

  return response.json();
}
