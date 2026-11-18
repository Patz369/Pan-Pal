import { describe, it, expect } from 'vitest';
import { nextSort, sortProducts } from './sortProducts';

const products = [
  { articleNumber: 'AVT-0010', articleName: 'Äpple', priceSEK: 25 },
  { articleNumber: 'AVT-0002', articleName: 'Zucchini', priceSEK: 100 },
  { articleNumber: 'AVT-0001', articleName: 'Banan', priceSEK: 9.5 },
];

const names = (list) => list.map((product) => product.articleName);

describe('sortProducts', () => {

  it('sorterar pris som tal, stigande och fallande', () => {
    expect(names(sortProducts(products, { key: 'priceSEK', direction: 'asc' })))
      .toEqual(['Banan', 'Äpple', 'Zucchini']);
    expect(names(sortProducts(products, { key: 'priceSEK', direction: 'desc' })))
      .toEqual(['Zucchini', 'Äpple', 'Banan']);
  });

  it('sorterar namn i svensk ordning med å, ä och ö efter z', () => {
    expect(names(sortProducts(products, { key: 'articleName', direction: 'asc' })))
      .toEqual(['Banan', 'Zucchini', 'Äpple']);
  });

  it('växlar riktning vid klick på samma kolumn', () => {
    expect(nextSort({ key: 'priceSEK', direction: 'asc' }, 'priceSEK'))
      .toEqual({ key: 'priceSEK', direction: 'desc' });
  });
});
