export const NUTRIENTS = [
  ['energyKcal', 'kcal', 0],
  ['proteinG', 'g', 1],
  ['carbohydratesG', 'g', 1],
  ['fatG', 'g', 1],
];

export function formatNutrient(nutrient, unit, decimals, locale, missing) {
  return typeof nutrient?.value === 'number'
    ? `${nutrient.value.toLocaleString(locale, {
      minimumFractionDigits: decimals, maximumFractionDigits: decimals,
    })} ${unit}`
    : missing;
}
