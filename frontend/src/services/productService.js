// Adressen till product-service. Utan VITE_PRODUCT_SERVICE_URL används localhost (lokal utveckling).
// I produktion sätts den i Railway och läses in när frontenden byggs.
import { authHeader } from '../auth/keycloak';

const PRODUCT_SERVICE_URL = import.meta.env.VITE_PRODUCT_SERVICE_URL ?? 'http://localhost:8082';

export async function fetchProducts(search = '') {
  const query = search.trim();
  const url = query
    ? `${PRODUCT_SERVICE_URL}/api/products?search=${encodeURIComponent(query)}`
    : `${PRODUCT_SERVICE_URL}/api/products`;

  const response = await fetch(url, {
    headers: await authHeader(),
  });

  if (!response.ok) {
    throw new Error(`Servern svarade med status ${response.status}.`);
  }

  return response.json();
}

// Skickar en ny avtalslista (CSV) som ersätter hela produktlistan. Svarar med { importedProducts }.
export async function importProductList(file) {
  const formData = new FormData();
  formData.append('file', file);

  // Ingen Content-Type här: webbläsaren sätter multipart/form-data med rätt boundary själv
  const response = await fetch(`${PRODUCT_SERVICE_URL}/api/products/import`, {
    method: 'POST',
    headers: await authHeader(),
    body: formData,
  });

  if (!response.ok) {
    let detail;
    try {
      const problem = await response.json();
      if (typeof problem?.detail === 'string' && problem.detail.trim()) detail = problem.detail;
    } catch {
      // Svaret var inte JSON, t.ex. från en proxy. Visa statusen i stället.
    }
    throw new Error(detail ?? `Importen misslyckades (status ${response.status}).`);
  }

  return response.json();
}
