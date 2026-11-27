// Adressen till product-service. Utan VITE_PRODUCT_SERVICE_URL används localhost (lokal utveckling).
// I produktion sätts den i Railway och läses in när frontenden byggs.
import { authHeader } from '../auth/keycloak';
import i18n from '../i18n';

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
    throw new Error(i18n.t('products.serverStatus', { status: response.status }));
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
    let code;
    try {
      const problem = await response.json();
      if (typeof problem?.detail === 'string' && problem.detail.trim()) detail = problem.detail;
      if (typeof problem?.code === 'string') code = problem.code;
    } catch {
      // Svaret var inte JSON, t.ex. från en proxy. Visa statusen i stället.
    }
    // Felkoden översätts om den finns i språkfilen, annars visas backendens egen text
    if (detail) throw new Error(code ? i18n.t(`errors.${code}`, { defaultValue: detail }) : detail);
    throw new Error(i18n.t('productImport.serverStatus', { status: response.status }));
  }

  return response.json();
}
