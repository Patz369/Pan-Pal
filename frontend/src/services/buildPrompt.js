// Kostpreferenser som kan väljas med kryssrutor
export const DIET_PREFERENCES = ['vegetarisk', 'vegansk', 'glutenfri', 'laktosfri'];

// Bygger prompten till AI:n av formulärets fält
export function buildPrompt({ wish, preferences, portions, language = 'sv' }) {
  const lines = [wish.trim()];

  if (preferences.length > 0) {
    lines.push(`Kostpreferenser: ${preferences.join(', ')}`);
  }

  lines.push(`Antal portioner: ${portions}`);

  // Användarens språkval i appen avgör receptets språk (se ai-behavior.txt i ai-service)
  lines.push(`Svarsspråk: ${language === 'en' ? 'engelska' : 'svenska'}`);
  return lines.join('\n');
}
