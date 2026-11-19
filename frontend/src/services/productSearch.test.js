import { describe, expect, it } from 'vitest';
import { filterProducts } from './productSearch';

const products = [
  {
    articleNumber: 'AVT-0001',
    articleName: 'Nötfärs 10 %, kyld',
    productCategory: 'NOTKOTT',
  },
  {
    articleNumber: 'AVT-0099',
    articleName: 'Gul lök',
    productCategory: 'FARSKA_GRONSAKER',
  },
];

describe('filterProducts', () => {
  it('returnerar alla produkter vid tom sökning', () => {
    expect(filterProducts(products, 'ALLA', '')).toHaveLength(2);
    expect(filterProducts(products, 'ALLA', '   ')).toHaveLength(2);
  });

  it('matchar exakt artikelnummer', () => {
    const result = filterProducts(products, 'ALLA', 'avt-0001');

    expect(result).toHaveLength(1);
    expect(result[0].articleNumber).toBe('AVT-0001');
  });

  it('matchar del av produktnamn', () => {
    const result = filterProducts(products, 'ALLA', 'nöt');

    expect(result).toHaveLength(1);
    expect(result[0].articleName).toBe('Nötfärs 10 %, kyld');
  });

  it('matchar inte del av artikelnummer', () => {
    expect(filterProducts(products, 'ALLA', '0001')).toHaveLength(0);
  });

  it('kombinerar kategori och sökning', () => {
    expect(filterProducts(products, 'NOTKOTT', 'nöt')).toHaveLength(1);
    expect(filterProducts(products, 'FARSKA_GRONSAKER', 'nöt')).toHaveLength(0);
  });
});
