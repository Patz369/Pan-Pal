// Vilka kolumner som går att sortera, och om de jämförs som text eller tal
const SORT_TYPES = { articleNumber: 'text', articleName: 'text', priceSEK: 'number' };

// Svensk ordning (å, ä, ö efter z) och naturlig sifferordning (AVT-2 före AVT-10)
const collator = new Intl.Collator('sv', { numeric: true, sensitivity: 'base' });

// Klick på samma kolumn växlar riktning, klick på ny kolumn börjar stigande
export function nextSort(current, key) {
  if (current.key === key) {
    return { key, direction: current.direction === 'asc' ? 'desc' : 'asc' };
  }
  return { key, direction: 'asc' };
}

// Returnerar en sorterad kopia. Originallistan ändras aldrig.
export function sortProducts(products, sort) {
  if (!sort.key) return products;
  const factor = sort.direction === 'desc' ? -1 : 1;
  const compare = SORT_TYPES[sort.key] === 'number'
    ? (a, b) => Number(a[sort.key]) - Number(b[sort.key])
    : (a, b) => collator.compare(String(a[sort.key] ?? ''), String(b[sort.key] ?? ''));
  return [...products].sort((a, b) => factor * compare(a, b));
}
