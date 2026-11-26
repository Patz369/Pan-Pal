import { authHeader } from '../auth/keycloak';

const MEAL_PLANNING_URL = import.meta.env.VITE_MEAL_PLANNING_SERVICE_URL ?? 'http://localhost:8081';
const RECIPE_URL = `${MEAL_PLANNING_URL}/api/recipes`;
const hasText = (value) => typeof value === 'string' && value.trim().length > 0;
const nonNegative = (value) => typeof value === 'number' && Number.isFinite(value) && value >= 0;

export async function fetchNutritionEstimate({ portions, ingredients }) {
  const response = await fetch(`${RECIPE_URL}/nutrition-estimate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...(await authHeader()) },
    body: JSON.stringify({
      portions,
      ingredients: ingredients.map(({ articleNumber, articleName, amount, unit }) =>
        ({ articleNumber, articleName, amount, unit })),
    }),
  });

  if (!response.ok) {
    if (response.status === 409) {
      const problem = await response.json().catch(() => null);
      if (problem?.code === 'PRODUCT_LIST_REQUIRED') {
        throw Object.assign(new Error(problem.detail), { code: problem.code });
      }
    }
    throw new Error(`Näringsberäkningen svarade med status ${response.status}.`);
  }
  const estimate = await response.json();
  if (!estimate?.perPortion || !Array.isArray(estimate.ingredientIssues)) {
    throw new Error('Näringssvaret har ett oväntat format.');
  }
  return estimate;
}

// Kontrollerar receptet och bygger JSON-bodyn. Används både när receptet sparas och när det ändras.
function toRecipeBody(recipe) {
  if (!hasText(recipe.name) || !Number.isInteger(recipe.portions) || recipe.portions <= 0
    || !hasText(recipe.instructions) || !Array.isArray(recipe.ingredients)) {
    throw new Error('Receptet saknar giltigt namn, antal portioner, instruktioner eller ingredienslista.');
  }

  for (const ingredient of recipe.ingredients) {
    if (!ingredient || !hasText(ingredient.articleNumber) || !hasText(ingredient.articleName)
      || !hasText(ingredient.unit) || !nonNegative(ingredient.amount)) {
      throw new Error('En ingrediens saknar giltigt artikelnummer, namn, mängd eller enhet.');
    }
  }

  // Backend hämtar och verifierar produktuppgifterna från avtalslistan.
  const ingredients = recipe.ingredients.map(({ articleNumber, articleName, amount, unit }) => ({
    articleNumber, articleName, amount, unit,
  }));

  return JSON.stringify({ name: recipe.name, portions: recipe.portions, instructions: recipe.instructions, ingredients });
}

// Läser felmeddelandet från backend. Exempelvis en proxy kan svara utan JSON, då blir det undefined.
async function problemDetail(response) {
  try {
    const problem = await response.json();
    return hasText(problem?.detail) ? problem.detail : undefined;
  } catch {
    return undefined;
  }
}

export async function saveRecipe(recipe) {
  const body = toRecipeBody(recipe);

  const response = await fetch(RECIPE_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...(await authHeader()) },
    body,
  });
  if (!response.ok) {
    throw new Error((await problemDetail(response)) ?? `Recepttjänsten svarade med status ${response.status}.`);
  }
  // Endpointen svarar 201 utan body.
}

// Ändrar ett sparat recept. Backend svarar 200 med det uppdaterade receptet,
// eller 404 om receptet inte finns eller tillhör någon annan.
export async function updateRecipe(id, recipe) {
  const body = toRecipeBody(recipe);

  const response = await fetch(`${RECIPE_URL}/${encodeURIComponent(id)}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', ...(await authHeader()) },
    body,
  });
  if (!response.ok) {
    throw new Error((await problemDetail(response)) ?? `Kunde inte spara ändringarna (status ${response.status}).`);
  }
  return response.json();
}

// Utan sökord hämtas alla sparade recept, med sökord bara de vars namn matchar.
export async function fetchSavedRecipes(search = '') {
  const query = search.trim();
  const url = query ? `${RECIPE_URL}?search=${encodeURIComponent(query)}` : RECIPE_URL;

  const response = await fetch(url, {
    method: 'GET',
    headers: { ...(await authHeader()) },
  });

  if (!response.ok) {
    throw new Error(`Kunde inte hämta sparade recept (status ${response.status}).`);
  }

  return response.json();
}

// Tar bort ett sparat recept. Backend svarar 204 utan body, eller 404 om receptet inte finns
// eller tillhör någon annan.
export async function deleteRecipe(id) {
  const response = await fetch(`${RECIPE_URL}/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    headers: { ...(await authHeader()) },
  });

  if (!response.ok) {
    const problem = await response.json().catch(() => null);
    throw new Error(hasText(problem?.detail)
      ? problem.detail
      : `Kunde inte ta bort receptet (status ${response.status}).`);
  }
}
