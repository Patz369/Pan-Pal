import { afterEach, describe, expect, it, vi } from 'vitest';
import { fetchProducts } from './productService';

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
