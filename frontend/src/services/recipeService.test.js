import { afterEach, describe, expect, it, vi } from 'vitest';
import { deleteRecipe, fetchNutritionEstimate, fetchSavedRecipes, saveRecipe, updateRecipe } from './recipeService';

// Keycloak finns inte i testerna: ersätt inloggningen med en fast testtoken
vi.mock('../auth/keycloak', () => ({
  authHeader: vi.fn(async () => ({ Authorization: 'Bearer test-token' })),
}));

const recipe = {
  name: 'Soppa', portions: 4, instructions: '1. Koka.',
  ingredients: [{ articleNumber: 'AVT-1', articleName: 'Mjölk', amount: 0.5, unit: 'L' }],
};
afterEach(() => vi.restoreAllMocks());

describe('fetchNutritionEstimate', () => {
  it('skickar mängderna för det osparade receptet och bevarar null och noll i svaret', async () => {
    const estimate = {
      status: 'PARTIAL',
      perPortion: { proteinG: { value: null, complete: false }, fatG: { value: 0, complete: true } },
      ingredientIssues: [],
    };
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json(estimate));

    await expect(fetchNutritionEstimate(recipe)).resolves.toEqual(estimate);
    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8081/api/recipes/nutrition-estimate', {
      method: 'POST', headers: { 'Content-Type': 'application/json', Authorization: 'Bearer test-token' },
      body: JSON.stringify({
        portions: 4, ingredients: [{ articleNumber: 'AVT-1', articleName: 'Mjölk', amount: 0.5, unit: 'L' }],
      }),
    });
  });

  it('rapporterar ett misslyckat anrop', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response('', { status: 503 }));
    await expect(fetchNutritionEstimate(recipe)).rejects.toThrow('503');
  });

  it('förmedlar instruktionen att ladda upp en avtalslista', async () => {
    const problem = { code: 'PRODUCT_LIST_REQUIRED', detail: 'Ladda upp en avtalslista i Produktlista först.' };
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json(problem, { status: 409 }));
    await expect(fetchNutritionEstimate(recipe)).rejects.toMatchObject({ code: problem.code, message: problem.detail });
  });

  it('avvisar ett ofullständigt API-svar', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json({}));
    await expect(fetchNutritionEstimate(recipe)).rejects.toThrow('oväntat format');
  });
});

describe('saveRecipe', () => {
  it('sparar ingrediensens artikelnummer utan att kopiera produktens allergenuppgifter', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 201 }));
    const input = {
      ...recipe,
      extra: 'utelämnas',
      ingredients: [{
        ...recipe.ingredients[0], packageSize: 10, packagePrice: 120,
        allergens: { status: 'DECLARED', contains: ['Mjölk'], mayContain: [] },
      }],
    };
    await saveRecipe(input);
    expect(fetchMock).toHaveBeenCalledTimes(1);
    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8081/api/recipes', {
      method: 'POST', headers: { 'Content-Type': 'application/json', Authorization: 'Bearer test-token' }, body: JSON.stringify(recipe),
    });
    expect(input.ingredients[0].packagePrice).toBe(120);
  });

  it('avvisar saknade obligatoriska fält utan nätverksanrop', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch');
    await expect(saveRecipe({ ...recipe, portions: undefined })).rejects.toThrow('Receptet saknar');
    await expect(saveRecipe({ ...recipe, ingredients: [{ ...recipe.ingredients[0], amount: null }] })).rejects.toThrow('En ingrediens');
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it.each([
    [422, 'Artikel AVT-1 saknas i avtalslistan.'],
    [422, 'Artikel AVT-1 kräver enheten kg.'],
    [503, 'Kunde inte nå product-service.'],
  ])('visar backendens begripliga fel (%s)', async (status, detail) => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(JSON.stringify({ detail }), { status }));
    await expect(saveRecipe(recipe)).rejects.toThrow(detail);
  });

  it('hanterar fel utan JSON och tillåter nytt försök', async () => {
    vi.spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce(new Response('Bad gateway', { status: 502 }))
      .mockResolvedValueOnce(new Response(null, { status: 201 }));
    await expect(saveRecipe(recipe)).rejects.toThrow('502');
    await expect(saveRecipe(recipe)).resolves.toBeUndefined();
  });

  it('rapporterar nätverksfel', async () => {
    vi.spyOn(globalThis, 'fetch').mockRejectedValue(new TypeError('Failed to fetch'));
    await expect(saveRecipe(recipe)).rejects.toThrow('Failed to fetch');
  });
});

describe('fetchSavedRecipes', () => {
  it('hämtar sparade recept med Authorization-header', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify([{ id: 1, name: 'Köttfärssås' }]), { status: 200 })
    );

    const recipes = await fetchSavedRecipes();

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8081/api/recipes', {
      method: 'GET',
      headers: { Authorization: 'Bearer test-token' },
    });
    expect(recipes).toHaveLength(1);
  });

  it('skickar sökordet som query-parameter', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify([]), { status: 200 })
    );

    await fetchSavedRecipes('  färs  ');

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8081/api/recipes?search=f%C3%A4rs', {
      method: 'GET',
      headers: { Authorization: 'Bearer test-token' },
    });
  });

  it('hämtar alla sparade recept när sökordet är tomt', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify([]), { status: 200 })
    );

    await fetchSavedRecipes('   ');

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8081/api/recipes', {
      method: 'GET',
      headers: { Authorization: 'Bearer test-token' },
    });
  });

  it('kastar fel vid felstatus', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response('', { status: 500 }));
    await expect(fetchSavedRecipes()).rejects.toThrow('500');
  });
});

describe('deleteRecipe', () => {
  it('skickar DELETE till receptets adress med Authorization-header', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 204 }));

    await deleteRecipe(42);

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8081/api/recipes/42', {
      method: 'DELETE',
      headers: { Authorization: 'Bearer test-token' },
    });
  });

  it('visar felmeddelandet från backend när receptet inte finns', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(
      JSON.stringify({ status: 404, detail: 'Recept finns ej', code: 'RECIPE_NOT_FOUND' }),
      { status: 404 }
    ));

    await expect(deleteRecipe(42)).rejects.toThrow('Recept finns ej');
  });
});

describe('updateRecipe', () => {
  it('skickar PUT med det ändrade receptet och returnerar svaret', async () => {
    const updated = { id: 42, ...recipe };
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json(updated));

    await expect(updateRecipe(42, { ...recipe, id: 42, totalCost: 52 })).resolves.toEqual(updated);
    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8081/api/recipes/42', {
      method: 'PUT', headers: { 'Content-Type': 'application/json', Authorization: 'Bearer test-token' },
      body: JSON.stringify(recipe),
    });
  });

  it('visar felmeddelandet från backend när receptet inte finns', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json(
      { status: 404, detail: 'Recept finns ej', code: 'RECIPE_NOT_FOUND' }, { status: 404 }
    ));

    await expect(updateRecipe(42, recipe)).rejects.toThrow('Recept finns ej');
  });
});
