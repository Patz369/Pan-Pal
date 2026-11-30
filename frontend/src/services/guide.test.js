import { describe, it, expect } from 'vitest';
import { guideUrl, resolveGuideLink, TEMPLATE_URL } from './guide';

describe('guideUrl', () => {

  it('visar den engelska guiden när appen är på engelska', () => {
    expect(guideUrl('en')).toBe('/guide/product-list-guide-en.md');
  });

  it('visar den svenska guiden för svenska och okända språk', () => {
    expect(guideUrl('sv')).toBe('/guide/product-list-guide-sv.md');
    expect(guideUrl('de')).toBe('/guide/product-list-guide-sv.md');
  });
});

describe('resolveGuideLink', () => {

  it('pekar relativa länkar till guidens mapp', () => {
    expect(resolveGuideLink('product-list-template.csv')).toBe(TEMPLATE_URL);
  });

  it('lämnar fullständiga adresser, absoluta sökvägar och ankare oförändrade', () => {
    expect(resolveGuideLink('https://example.com')).toBe('https://example.com');
    expect(resolveGuideLink('/annan/fil.csv')).toBe('/annan/fil.csv');
    expect(resolveGuideLink('#kategorier')).toBe('#kategorier');
  });
});
