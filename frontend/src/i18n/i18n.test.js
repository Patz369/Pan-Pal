import { createElement } from 'react';
import { renderToStaticMarkup } from 'react-dom/server';
import { afterEach, describe, expect, it, vi } from 'vitest';
import i18n from './index';
import en from './en.json';
import sv from './sv.json';
import { createProductList, fetchProducts } from '../services/productService';
import { buildEditedRecipe } from '../services/recipeEdits';
import RecipeNutrition from '../components/RecipeNutrition';

vi.mock('../auth/keycloak', () => ({
  authHeader: vi.fn(async () => ({})),
}));

// Plockar ut alla nycklar, t.ex. "products.columns.unit"
function keys(object, prefix = '') {
  return Object.entries(object).flatMap(([key, value]) =>
    typeof value === 'object' ? keys(value, `${prefix}${key}.`) : [`${prefix}${key}`]);
}

afterEach(async () => {
  vi.restoreAllMocks();
  await i18n.changeLanguage('sv');
});

describe('språkfilerna', () => {
  it('har samma nycklar på svenska och engelska, utom felkoderna', () => {
    const englishKeys = keys(en).filter((key) => !key.startsWith('errors.'));
    expect(englishKeys.sort()).toEqual(keys(sv).sort());
  });

  it('visar svenska som standard och engelska efter byte', async () => {
    expect(i18n.t('products.columns.amount')).toBe('Mängd');
    await i18n.changeLanguage('en');
    expect(i18n.t('products.columns.amount')).toBe('Amount');
  });
});

describe('felmeddelanden på valt språk', () => {
  it('översätter felstatusen till engelska', async () => {
    await i18n.changeLanguage('en');
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response('', { status: 500 }));

    await expect(fetchProducts()).rejects.toThrow('The server responded with status 500.');
  });

  it('översätter backendens fel via code på engelska och visar backendens text på svenska', async () => {
    const detail = 'Avtalslistan kunde inte läsas: Row 3: fel tal Den gamla listan finns kvar.';
    const file = new File(['x'], 'avtalslista.csv', { type: 'text/csv' });
    const problem = () => new Response(JSON.stringify({ detail, code: 'INVALID_PRODUCT_LIST' }), { status: 400 });
    vi.spyOn(globalThis, 'fetch').mockImplementation(async () => problem());

    const details = { supplier: 'Gården', category: 'Grönsaker' };
    await expect(createProductList(file, details)).rejects.toThrow(detail);
    await i18n.changeLanguage('en');
    await expect(createProductList(file, details)).rejects.toThrow('The product list could not be read.');
  });
});

describe('komponenter och validering på engelska', () => {
  it('visar näringen med engelska rubriker och engelskt talformat', async () => {
    await i18n.changeLanguage('en');
    const estimate = {
      status: 'COMPLETE',
      perPortion: {
        energyKcal: { value: 1200, complete: true },
        proteinG: { value: null, complete: false },
        carbohydratesG: { value: 28.5, complete: true },
        fatG: { value: 0, complete: true },
      },
      ingredientIssues: [],
    };

    const html = renderToStaticMarkup(createElement(RecipeNutrition, { estimate, ingredients: [] }));
    expect(html).toContain('Nutrition per serving · estimate');
    expect(html).toContain('<dt>Protein</dt><dd>Missing</dd>');
    expect(html).toContain('<dt>Fat</dt><dd>0.0 g</dd>');
    expect(html).toContain('1,200 kcal');
  });

  it('ger valideringsfel på engelska', async () => {
    await i18n.changeLanguage('en');
    const recipe = { name: 'Soup', portions: 4 };
    const ingredient = { articleNumber: 'AVT-1', articleName: 'Carrot', amount: '', unit: 'kg' };

    expect(() => buildEditedRecipe(recipe, [ingredient], 'Boil.')).toThrow('Enter a positive amount for Carrot (kg)');
  });
});
