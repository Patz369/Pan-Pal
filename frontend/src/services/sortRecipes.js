// Sorteringsalternativen för sparade recept, i den ordning de visas i listan
export const RECIPE_SORTS = ['newest', 'oldest', 'name', 'costPerPortion'];

// Svensk ordning (å, ä, ö efter z) och naturlig sifferordning (Gryta 2 före Gryta 10)
const collator = new Intl.Collator('sv', { numeric: true, sensitivity: 'base' });

// Recept utan kostnad hamnar sist
function compareCost(a, b) {
  const costA = a.costPerPortion == null ? Infinity : Number(a.costPerPortion);
  const costB = b.costPerPortion == null ? Infinity : Number(b.costPerPortion);
  if (costA === costB) return 0;
  return costA < costB ? -1 : 1;
}

// Receptens id ökar för varje sparat recept, så högst id är det senast sparade
const newestFirst = (a, b) => b.id - a.id;

const COMPARE = {
  newest: newestFirst,
  oldest: (a, b) => a.id - b.id,
  name: (a, b) => collator.compare(a.name ?? '', b.name ?? '') || newestFirst(a, b),
  costPerPortion: (a, b) => compareCost(a, b) || newestFirst(a, b),
};

// Returnerar en sorterad kopia. Originallistan ändras aldrig.
export function sortRecipes(recipes, sortBy) {
  const compare = COMPARE[sortBy];
  if (!compare) return recipes;
  return [...recipes].sort(compare);
}
