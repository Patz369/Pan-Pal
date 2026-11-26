import i18n from '../i18n';

const AMOUNT_PATTERN = /^(?:\d{1,7}(?:\.\d{1,3})?|\.\d{1,3})$/;
export const MAX_RECIPE_PORTIONS = 2147483647;

export function isValidRecipePortions(portions) {
  return Number.isInteger(portions) && portions >= 1 && portions <= MAX_RECIPE_PORTIONS;
}

export function scaleIngredientAmount(amount, fromPortions, toPortions) {
  const text = String(amount).trim().replace(',', '.');
  if (fromPortions === toPortions || !AMOUNT_PATTERN.test(text)) return amount;
  return Number((Number(text) * toPortions / fromPortions).toFixed(3));
}

export function ingredientFromProduct({ articleNumber, articleName, unit }, amount = '') {
  return { articleNumber, articleName, unit, amount };
}

export function replaceIngredient(ingredient, product) {
  return ingredientFromProduct(product, ingredient.unit === product.unit ? ingredient.amount : '');
}

export function formatRecipeSteps(steps) {
  return steps.map((step, index) => {
    const text = step.trim();
    if (!text) throw new Error(i18n.t('validation.emptyStep', { number: index + 1 }));
    return steps.length === 1 ? text : `${index + 1}. ${text}`;
  }).join('\n');
}

export function buildEditedRecipe(recipe, ingredients, instructions) {
  const name = recipe.name?.trim();
  if (!name || name.length > 255) {
    throw new Error(i18n.t('validation.name'));
  }
  if (!isValidRecipePortions(recipe.portions)) {
    throw new Error(i18n.t('validation.portions'));
  }
  if (!ingredients.length) {
    throw new Error(i18n.t('validation.noIngredients'));
  }
  const steps = instructions.trim();
  if (!steps || steps.length > 5000) {
    throw new Error(i18n.t('validation.instructions'));
  }

  return {
    ...recipe,
    name,
    instructions: steps,
    ingredients: ingredients.map(({ amount, articleNumber, articleName, unit }) => {
      const text = String(amount).trim().replace(',', '.');
      const value = Number(text);
      if (!AMOUNT_PATTERN.test(text) || value <= 0) {
        throw new Error(i18n.t('validation.amount', { name: articleName, unit }));
      }
      return { articleNumber, articleName, amount: value, unit };
    }),
  };
}

