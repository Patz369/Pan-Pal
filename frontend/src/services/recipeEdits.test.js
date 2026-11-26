import { expect, it } from 'vitest';
import {
  buildEditedRecipe, formatRecipeSteps, ingredientFromProduct, replaceIngredient, scaleIngredientAmount,
} from './recipeEdits';
import { splitRecipeSteps } from './splitRecipeSteps';

const ingredient = { articleNumber: 'AVT-1', articleName: 'Morot', amount: 0.5, unit: 'kg' };
const recipe = { name: 'Soppa', portions: 4, instructions: 'Koka moroten.', ingredients: [ingredient] };

it('skickar artikeluppgifter från ersättningsvaran och mängden som ett tal', () => {
  const replacement = replaceIngredient(ingredient, {
    articleNumber: 'AVT-2', articleName: 'Palsternacka', unit: 'kg', priceSEK: 10,
  });
  expect(replacement.amount).toBe(0.5);
  expect(buildEditedRecipe(recipe, [{ ...replacement, amount: '0,75' }], ' Koka palsternackan. ')).toEqual({
    name: 'Soppa',
    portions: 4,
    instructions: 'Koka palsternackan.',
    ingredients: [{ articleNumber: 'AVT-2', articleName: 'Palsternacka', amount: 0.75, unit: 'kg' }],
  });
  expect(recipe.ingredients[0]).toBe(ingredient);
});

it('kräver en ny mängd vid byte av enhet', () => {
  const replacement = replaceIngredient(ingredient, { articleNumber: 'AVT-3', articleName: 'Buljong', unit: 'L' });
  expect(replacement.amount).toBe('');
  expect(() => buildEditedRecipe(recipe, [replacement], 'Häll i buljongen.')).toThrow('Buljong (L)');
});

it('lägger till en råvara med avtalslistans enhet när användaren angett mängden', () => {
  const added = ingredientFromProduct({ articleNumber: 'AVT-4', articleName: 'Grädde', unit: 'L', priceSEK: 20 });

  expect(() => buildEditedRecipe(recipe, [ingredient, added], recipe.instructions)).toThrow('Grädde (L)');
  const edited = buildEditedRecipe(recipe, [ingredient, { ...added, amount: '0,25' }], recipe.instructions);
  expect(edited.ingredients).toEqual([
    ingredient,
    { articleNumber: 'AVT-4', articleName: 'Grädde', unit: 'L', amount: 0.25 },
  ]);
});

it.each(['0', '-1', '1,2345', '10000000'])('avvisar mängden %s enligt receptkontraktet', (amount) => {
  expect(() => buildEditedRecipe(recipe, [{ ...ingredient, amount }], recipe.instructions)).toThrow('positiv mängd');
});

it('kan redigera ett enskilt steg och fortfarande skicka instruktionerna som en sträng', () => {
  const steps = splitRecipeSteps('1. Hacka moroten. 2. Fräs den. 3. Servera.');
  steps[1] = ' Koka den i 10 minuter. ';

  const edited = buildEditedRecipe(recipe, [ingredient], formatRecipeSteps(steps));

  expect(edited.instructions).toBe('1. Hacka moroten.\n2. Koka den i 10 minuter.\n3. Servera.');
  expect(splitRecipeSteps(edited.instructions)).toEqual(['Hacka moroten.', 'Koka den i 10 minuter.', 'Servera.']);
});

it('anger vilket steg som saknar instruktion', () => {
  expect(() => formatRecipeSteps(['Hacka moroten.', '  '])).toThrow('steg 2');
});

it('kräver minst en råvara i receptförslaget', () => {
  expect(() => buildEditedRecipe(recipe, [], recipe.instructions)).toThrow('minst en råvara');
});

it('sparar det redigerade namnet, portionsantalet och den omräknade mängden', () => {
  const portions = 8;
  const amount = scaleIngredientAmount(ingredient.amount, recipe.portions, portions);
  expect(buildEditedRecipe({ ...recipe, name: ' Morotssoppa ', portions }, [
    { ...ingredient, amount, editorId: 5, amountPortions: recipe.portions },
  ], recipe.instructions)).toEqual({
    ...recipe,
    name: 'Morotssoppa',
    portions: 8,
    ingredients: [{ ...ingredient, amount: 1 }],
  });
});

it('avrundar beräknade mängder till tre decimaler och låter tomma fält vara tomma', () => {
  expect(scaleIngredientAmount('0,5', 3, 1)).toBe(0.167);
  expect(scaleIngredientAmount('0,5', 3, 6)).toBe(1);
  expect(scaleIngredientAmount('', 3, 6)).toBe('');
});

it('avvisar tomt receptnamn och ogiltigt portionsantal', () => {
  expect(() => buildEditedRecipe({ ...recipe, name: ' ' }, [ingredient], recipe.instructions)).toThrow('receptnamn');
  expect(() => buildEditedRecipe({ ...recipe, portions: 1.5 }, [ingredient], recipe.instructions)).toThrow('portioner');
});
