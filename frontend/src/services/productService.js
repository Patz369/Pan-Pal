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

export async function createProductList(file, { supplier, category }) {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('supplier', supplier);
  formData.append('category', category);
  return sendListRequest('/api/product-lists', { method: 'POST', body: formData });
}

export async function fetchProductLists() {
  return sendListRequest('/api/product-lists');
}

export async function fetchProductListProducts(id) {
  return sendListRequest(`/api/product-lists/${encodeURIComponent(id)}/products`);
}

export async function replaceProductListProducts(id, file) {
  const formData = new FormData();
  formData.append('file', file);
  return sendListRequest(`/api/product-lists/${encodeURIComponent(id)}/products`, {
    method: 'PUT',
    body: formData,
  });
}

export async function updateProductList(id, details) {
  return sendListRequest(`/api/product-lists/${encodeURIComponent(id)}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(details),
  });
}

export async function deleteProductList(id) {
  return sendListRequest(`/api/product-lists/${encodeURIComponent(id)}`, { method: 'DELETE' });
}

async function sendListRequest(path, { headers, ...options } = {}) {
  const response = await fetch(`${PRODUCT_SERVICE_URL}${path}`, {
    ...options,
    headers: { ...(await authHeader()), ...headers },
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
    const statusKey = options.method === 'POST' ? 'productImport.serverStatus' : 'productLists.serverStatus';
    throw new Error(i18n.t(statusKey, { status: response.status }));
  }

  return response.status === 204 ? undefined : response.json();
}
