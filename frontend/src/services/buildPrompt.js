// Kostpreferenser som kan väljas med kryssrutor
export const DIET_PREFERENCES = ['vegetarisk', 'vegansk', 'glutenfri', 'laktosfri'];

// Bygger prompten till AI:n av formulärets fält
export function buildPrompt({ wish, preferences, portions, language = 'sv' }) {
  const lines = [wish.trim()];

  if (preferences.length > 0) {
    lines.push(`Kostpreferenser: ${preferences.join(', ')}`);
  }

  lines.push(`Antal portioner: ${portions}`);

  // Engelska i gränssnittet ger ett engelskt recept. Utan raden svarar AI:n på svenska.
  if (language === 'en') {
    lines.push('Skriv receptet på engelska.');
  }
  return lines.join('\n');
}
