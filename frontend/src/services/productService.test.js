import { afterEach, describe, expect, it, vi } from 'vitest';
import { fetchProducts, importProductList } from './productService';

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

describe('importProductList', () => {
  const file = new File(['Artikelnummer;Benämning'], 'avtalslista.csv', { type: 'text/csv' });

  it('skickar filen som multipart med Authorization-header', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ importedProducts: 395 }), { status: 200 })
    );

    const result = await importProductList(file);

    const [url, options] = fetchMock.mock.calls[0];
    expect(url).toBe('http://localhost:8082/api/products/import');
    expect(options.method).toBe('POST');
    expect(options.headers).toEqual({ Authorization: 'Bearer test-token' });
    expect(options.body.get('file').name).toBe('avtalslista.csv');
    expect(result.importedProducts).toBe(395);
  });

  it('visar backendens felmeddelande vid ogiltig fil', async () => {
    const detail = 'Avtalslistan kunde inte läsas: Row 3: fel tal Den gamla listan finns kvar.';
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ detail, code: 'INVALID_PRODUCT_LIST' }), { status: 400 })
    );

    await expect(importProductList(file)).rejects.toThrow(detail);
  });

  it('visar statusen när felet inte är JSON', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response('Bad gateway', { status: 502 }));

    await expect(importProductList(file)).rejects.toThrow('502');
  });
});
