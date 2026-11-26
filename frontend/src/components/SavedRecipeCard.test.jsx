import { renderToStaticMarkup } from 'react-dom/server';
import { expect, it } from 'vitest';
import SavedRecipeCard from './SavedRecipeCard';

const recipe = {
  name: 'Sparad gryta',
  portions: 4,
  instructions: '1. Koka grytan.',
  ingredients: [
    { articleNumber: 'AVT-1', articleName: 'Sparat namn', amount: 0.5, unit: 'kg' },
    { articleNumber: 'AVT-1', articleName: 'Sparat namn', amount: 1, unit: 'kg' },
    { articleNumber: 'AVT-2', articleName: 'Produkt utan uppgift', amount: 1, unit: 'kg' },
    { articleNumber: 'AVT-3', articleName: 'Borttagen produkt', amount: 1, unit: 'kg' },
    { articleNumber: 'AVT-4', articleName: 'Gul lök', amount: 1, unit: 'kg' },
    { articleNumber: 'AVT-5', articleName: 'Ostronsås', amount: 1, unit: 'kg' },
  ],
};

it('visar aktuella allergener från artikelnumret vid både titel och ingredienser', () => {
  const allergensByArticle = new Map([
    ['AVT-1', { articleName: 'Sparat namn', allergens: { status: 'DECLARED', contains: ['Mjölk'], mayContain: ['Soja'] } }],
    ['AVT-2', { articleName: 'Produkt utan uppgift', allergens: { status: 'UNKNOWN', contains: [], mayContain: [] } }],
    ['AVT-4', { articleName: 'Gul lök', allergens: { status: 'NONE_DECLARED', contains: [], mayContain: [] } }],
    ['AVT-5', { articleName: 'Basilikapesto', allergens: { status: 'DECLARED', contains: ['Nötter'], mayContain: [] } }],
  ]);
  const html = renderToStaticMarkup(<SavedRecipeCard recipe={recipe} allergensByArticle={allergensByArticle} />);
  const [header, details] = html.split('</header>');

  expect(header).toContain('<h3>Sparad gryta</h3>');
  expect(header.match(/aria-label="Mjölk\. Deklarerat i produktdata\."/g)).toHaveLength(1);
  expect(header.match(/aria-label="Soja\. Kan innehålla spår\."/g)).toHaveLength(1);
  expect(header.match(/aria-label="Okänd allergeninformation\./g)).toHaveLength(1);
  expect(details.match(/allergen-dot--trace/g)).toHaveLength(2);
  expect(details).toContain('Allergenuppgifter för Sparat namn');
  expect(details).toContain('Allergenuppgifter för Produkt utan uppgift');
  expect(details).toContain('Allergenuppgifter för Borttagen produkt');
  expect(details.match(/aria-label="Okänd allergeninformation\./g)).toHaveLength(3);
  expect(details).not.toContain('Allergenuppgifter för Gul lök');
  expect(details).toContain('Allergenuppgifter för Ostronsås');
  expect(html).not.toContain('Nötter');
});

it('behåller receptet och visar okända uppgifter om katalogen inte går att läsa', () => {
  const html = renderToStaticMarkup(<SavedRecipeCard recipe={recipe} allergensByArticle={new Map()} />);
  expect(html).toContain('Koka grytan.');
  expect(html).toContain('Okänd allergeninformation');
  expect(html).not.toContain('allergen-dot--declared');
});

it('har en utskriftsknapp och skriver allergenerna som text på papper', () => {
  const allergensByArticle = new Map([
    ['AVT-1', { articleName: 'Sparat namn', allergens: { status: 'DECLARED', contains: ['Mjölk'], mayContain: ['Soja'] } }],
    ['AVT-2', { articleName: 'Produkt utan uppgift', allergens: { status: 'UNKNOWN', contains: [], mayContain: [] } }],
  ]);
  const html = renderToStaticMarkup(<SavedRecipeCard recipe={recipe} allergensByArticle={allergensByArticle} />);

  expect(html).toContain('Skriv ut');
  expect(html).toContain('class="recipe-print-allergens"');
  expect(html).toContain('Innehåller Mjölk.');
  expect(html).toContain('Kan innehålla spår av Soja.');
  expect(html).toContain('Allergeninformation saknas för vissa ingredienser.');
});

it('har samma näringsrubrik som AI-receptet direkt efter portionsuppgiften', () => {
  const html = renderToStaticMarkup(<SavedRecipeCard recipe={recipe} />);
  expect(html).toContain('<p>Sparat för 4 portioner</p><section class="recipe-nutrition"');
  expect(html).toContain('<h4>Näring per portion · uppskattning</h4>');
  expect(html).toContain('Hämtar näringsvärden…');
});
