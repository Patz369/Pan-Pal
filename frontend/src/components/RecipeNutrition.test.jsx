import { renderToStaticMarkup } from 'react-dom/server';
import { expect, it } from 'vitest';
import RecipeNutrition from './RecipeNutrition';
import AllergenSymbols from './AllergenSymbols';
import RecipeDetails from './RecipeDetails';
import { groupAllergens } from '../services/recipeAllergens';

const ingredients = [
  { articleNumber: 'AVT-1', articleName: 'Ris', amount: 0.5, unit: 'kg' },
  { articleNumber: 'AVT-2', articleName: 'Sojasås', amount: 0.2, unit: 'L' },
];

it('visar en delsumma, skiljer noll från saknat värde och anger orsaken', () => {
  const estimate = {
    status: 'PARTIAL',
    perPortion: {
      energyKcal: { value: 120, complete: false },
      proteinG: { value: null, complete: false },
      carbohydratesG: { value: 28.5, complete: false },
      fatG: { value: 0, complete: true },
    },
    ingredientIssues: [{ ingredientNumber: 2, articleNumber: 'AVT-2', reason: 'INCOMPATIBLE_BASIS' }],
  };

  const html = renderToStaticMarkup(<RecipeNutrition estimate={estimate} ingredients={ingredients} />);
  expect(html).toContain('120 kcal');
  expect(html).toContain('Delsumma');
  expect(html).toContain('<dt>Protein</dt><dd>Saknas</dd>');
  expect(html).toContain('<dt>Fett</dt><dd>0,0 g</dd>');
  expect(html).toContain('aria-label="Ofullständig uppskattning"');
  expect(html).not.toContain('<details');
  expect(html).toContain('Sojasås – Produktens näringsvärden går inte att räkna om från receptets enhet.');
});

it('visar ett begripligt meddelande vid näringsfel', () => {
  expect(renderToStaticMarkup(<RecipeNutrition errorMessage="Kunde inte hämta näringsuppskattningen." ingredients={ingredients} />))
    .toContain('Kunde inte hämta näringsuppskattningen.');
});

it('samlar receptets allergener utan dubbletter och lämnar möjliga spår som spår', () => {
  const symbols = groupAllergens([
    { status: 'DECLARED', contains: ['Soja'], mayContain: ['Nötter'] },
    { status: 'DECLARED', contains: ['Soja'], mayContain: ['Soja', 'Nötter'] },
    { status: 'UNKNOWN' },
    undefined,
    { status: 'NONE_DECLARED' },
    { status: 'NOT_FOOD' },
  ]);
  expect(symbols.map(({ icon, kind }) => [icon, kind]))
    .toEqual([['soy', 'declared'], ['nut', 'trace'], ['unknown', 'unknown']]);
  const html = renderToStaticMarkup(<AllergenSymbols symbols={symbols} label="Receptets allergener" />);
  expect(html).toContain('aria-label="Nötter. Kan innehålla spår');
  expect(html).toContain('aria-label="Okänd allergeninformation.');
  expect(html.match(/<button/g)).toHaveLength(3);
  expect(html.match(/<svg/g)).toHaveLength(3);
});

it('har en egen symbol för var och en av de 14 grupperna', () => {
  const symbols = groupAllergens([{ status: 'DECLARED', mayContain: [], contains: [
    'Spannmål som innehåller gluten', 'Kräftdjur', 'Ägg', 'Fisk', 'Jordnötter', 'Soja', 'Mjölk', 'Nötter',
    'Selleri', 'Senap', 'Sesamfrön', 'Svaveldioxid och sulfiter', 'Lupin', 'Blötdjur',
  ] }]);
  expect(symbols).toHaveLength(14);
  expect(new Set(symbols.map(({ icon }) => icon)).size).toBe(14);
  expect(symbols.every(({ kind }) => kind === 'declared')).toBe(true);
  const html = renderToStaticMarkup(<AllergenSymbols symbols={symbols} label="Receptets allergener" />);
  expect(html.match(/<svg/g)).toHaveLength(14);
});

it('visar små allergenknappar bara på berörda ingrediensrader', () => {
  const ingredientAllergens = [
    groupAllergens([{ status: 'NONE_DECLARED' }]),
    groupAllergens([{ status: 'DECLARED', contains: [], mayContain: ['Soja'] }]),
  ];
  const html = renderToStaticMarkup(<RecipeDetails ingredients={ingredients} ingredientAllergens={ingredientAllergens} />);
  expect(html).not.toContain('Allergenuppgifter för Ris');
  expect(html).toContain('Allergenuppgifter för Sojasås');
  expect(html).toContain('allergen-dot--trace');
  expect(html.match(/<button/g)).toHaveLength(1);
});
