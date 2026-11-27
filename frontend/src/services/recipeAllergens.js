import i18n from '../i18n';

// Allergennamnen kommer från produktdatan i avtalslistan och översätts inte
const ALLERGEN_SYMBOLS = new Map([
  ['Spannmål som innehåller gluten', 'wheat'],
  ['Kräftdjur', 'crustacean'],
  ['Ägg', 'egg'],
  ['Fisk', 'fish'],
  ['Jordnötter', 'peanut'],
  ['Soja', 'soy'],
  ['Mjölk', 'milk'],
  ['Nötter', 'nut'],
  ['Selleri', 'celery'],
  ['Senap', 'mustard'],
  ['Sesamfrön', 'sesame'],
  ['Svaveldioxid och sulfiter', 'sulfites'],
  ['Lupin', 'lupin'],
  ['Blötdjur', 'mollusc'],
]);

export function groupAllergens(declarations) {
  const declared = new Set();
  const traces = new Set();
  let unknown = false;

  for (const allergens of declarations) {
    if (allergens?.status === 'NONE_DECLARED' || allergens?.status === 'NOT_FOOD') continue;
    if (allergens?.status !== 'DECLARED') {
      unknown = true;
      continue;
    }

    for (const name of allergens.contains) declared.add(name);
    for (const name of allergens.mayContain) traces.add(name);
  }

  const symbols = [];
  for (const [name, icon] of ALLERGEN_SYMBOLS) {
    if (declared.has(name)) {
      symbols.push({ name, icon, kind: 'declared', explanation: i18n.t('allergens.declared') });
    } else if (traces.has(name)) {
      symbols.push({ name, icon, kind: 'trace', explanation: i18n.t('allergens.trace') });
    }
  }
  unknown ||= [...declared, ...traces].some((name) => !ALLERGEN_SYMBOLS.has(name));
  if (unknown) {
    symbols.push({
      name: i18n.t('allergens.unknownName'), icon: 'unknown', kind: 'unknown',
      explanation: i18n.t('allergens.unknownExplanation'),
    });
  }
  return symbols;
}

export function getRecipeAllergens(ingredients, allergensByArticle) {
  const declarations = allergensByArticle
    ? ingredients?.map(({ articleNumber, articleName }) => {
      const product = allergensByArticle.get(articleNumber);
      return articleName && product?.articleName === articleName ? product.allergens : undefined;
    }) ?? []
    : [];
  return {
    summary: groupAllergens(declarations),
    byIngredient: declarations.map((declaration) => groupAllergens([declaration])),
  };
}
