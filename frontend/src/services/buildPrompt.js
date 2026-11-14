// Kostpreferenser som kan väljas med kryssrutor
export const DIET_PREFERENCES = ['vegetarisk', 'vegansk', 'glutenfri', 'laktosfri'];

// Bygger prompten till AI:n av formulärets fält
export function buildPrompt({ wish, preferences, portions }) {
  const lines = [wish.trim()];

  if (preferences.length > 0) {
    lines.push(`Kostpreferenser: ${preferences.join(', ')}`);
  }

  lines.push(`Antal portioner: ${portions}`);
  return lines.join('\n');
}
