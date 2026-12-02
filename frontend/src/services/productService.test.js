import { afterEach, describe, expect, it, vi } from 'vitest';
import { createProductList, deleteProductList, fetchProducts, replaceProductListProducts, updateProductList } from './productService';

vi.mock('../auth/keycloak', () => ({
  authHeader: vi.fn(async () => ({ Authorization: 'Bearer test-token' })),
}));

afterEach(() => vi.restoreAllMocks());

describe('fetchProducts', () => {
  it('hämtar alla produkter utan sökord', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify([]), { status: 200 })
    );

    await fetchProducts();

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8082/api/products', {
      headers: { Authorization: 'Bearer test-token' },
    });
  });

  it('skickar sökordet som query-parameter', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify([]), { status: 200 })
    );

    await fetchProducts('  nöt  ');

    expect(fetchMock).toHaveBeenCalledWith(
      'http://localhost:8082/api/products?search=n%C3%B6t',
      { headers: { Authorization: 'Bearer test-token' } }
    );
  });

  it('kastar fel vid felstatus', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response('', { status: 500 }));

    await expect(fetchProducts()).rejects.toThrow('500');
  });
});

describe('createProductList', () => {
  const file = new File(['Artikelnummer;Benämning'], 'avtalslista.csv', { type: 'text/csv' });
  const details = { supplier: 'Gården', category: 'Grönsaker' };

  it('visar backendens felmeddelande vid ogiltig fil', async () => {
    const detail = 'Avtalslistan kunde inte läsas: Row 3: fel tal Den gamla listan finns kvar.';
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ detail, code: 'INVALID_PRODUCT_LIST' }), { status: 400 })
    );

    await expect(createProductList(file, details)).rejects.toThrow(detail);
  });

  it('visar statusen när felet inte är JSON', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response('Bad gateway', { status: 502 }));

    await expect(createProductList(file, details)).rejects.toThrow('502');
  });
});

it('skickar en separat avtalslista med leverantör och kategori och läser radantalet från svaret', async () => {
  const file = new File(['csv'], 'gronsaker.csv');
  const details = { supplier: 'Gården', category: 'Grönsaker' };
  const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
    Response.json({ id: 'list-1', ...details, rowCount: 12 }, { status: 201 })
  );

  await expect(createProductList(file, details)).resolves.toMatchObject({ rowCount: 12 });
  const [url, options] = fetchMock.mock.calls[0];
  expect(url).toBe('http://localhost:8082/api/product-lists');
  expect(options.method).toBe('POST');
  expect(options.headers).toEqual({ Authorization: 'Bearer test-token' });
  expect(options.body.get('file').name).toBe('gronsaker.csv');
  expect(options.body.get('supplier')).toBe('Gården');
  expect(options.body.get('category')).toBe('Grönsaker');
});

it('uppdaterar listans metadata utan att skicka ett radantal', async () => {
  const details = { supplier: 'Ny gård', category: 'Grönsaker' };
  const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
    Response.json({ id: 'list-1', ...details, rowCount: 12 })
  );

  await updateProductList('list-1', details);
  expect(fetchMock).toHaveBeenCalledWith('http://localhost:8082/api/product-lists/list-1', {
    method: 'PUT',
    headers: { Authorization: 'Bearer test-token', 'Content-Type': 'application/json' },
    body: JSON.stringify(details),
  });
});

it('skickar en ersättningsfil till den valda listan', async () => {
  const file = new File(['csv'], 'uppdaterad.csv');
  const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
    Response.json({ id: 'list-1', supplier: 'Gården', category: 'Grönsaker', rowCount: 2 })
  );

  await expect(replaceProductListProducts('list-1', file)).resolves.toMatchObject({ rowCount: 2 });
  const [url, options] = fetchMock.mock.calls[0];
  expect(url).toBe('http://localhost:8082/api/product-lists/list-1/products');
  expect(options.method).toBe('PUT');
  expect(options.headers).toEqual({ Authorization: 'Bearer test-token' });
  expect([...options.body.keys()]).toEqual(['file']);
});

it('tar bort den valda listan och hanterar ett tomt 204-svar', async () => {
  const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 204 }));

  await expect(deleteProductList('list-1')).resolves.toBeUndefined();
  expect(fetchMock).toHaveBeenCalledWith('http://localhost:8082/api/product-lists/list-1', {
    method: 'DELETE',
    headers: { Authorization: 'Bearer test-token' },
  });
});
