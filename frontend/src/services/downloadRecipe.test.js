import { expect, it, vi } from 'vitest';
import { Buffer } from 'node:buffer';
import i18n from '../i18n';
import { downloadRecipe } from './downloadRecipe';

it.each([
  ['sv', 'recept', '2 portioner', '0,25 kg', 'Gör så här', '35,5 g', 'Delsumma', 'Ingredienser'],
  ['en', 'recipe', '2 servings', '0.25 kg', 'Method', '35.5 g', 'Subtotal', 'Ingredients'],
])('downloads a localized PDF for %s', async (language, suffix, servings, amount, method, protein, subtotal, ingredients) => {
  const link = { click: vi.fn(), remove: vi.fn() };
  const createUrl = vi.spyOn(URL, 'createObjectURL').mockReturnValue('blob:recipe');
  const revokeUrl = vi.spyOn(URL, 'revokeObjectURL').mockImplementation(() => {});
  vi.stubGlobal('document', { documentElement: {}, createElement: () => link, body: { append: vi.fn() } });
  vi.useFakeTimers();

  try {
    await i18n.changeLanguage(language);
    await downloadRecipe({
      name: 'Soppa / gryta',
      portions: 4,
      ingredients: [{ articleName: 'Lök', amount: 0.5, unit: 'kg' }],
      instructions: 'Koka soppan.',
    }, {
      portions: 2,
      allergenText: 'Kan innehålla spår av Selleri.',
      costText: '40 kr totalt · 20 kr/portion',
      estimate: {
        status: 'PARTIAL',
        perPortion: {
          energyKcal: { value: 481, complete: true },
          proteinG: { value: 35.5, complete: false },
        },
      },
    });

    expect(link.download).toBe(`Soppa - gryta-${suffix}.pdf`);
    expect(link.click).toHaveBeenCalledOnce();
    const [file] = createUrl.mock.calls[0];
    expect(file.type).toBe('application/pdf');
    const content = Buffer.from(await file.arrayBuffer()).toString('latin1');
    expect(content).toMatch(/^%PDF-/);
    expect(content).toContain('/WinAnsiEncoding');
    expect(content).toContain(`(${servings})`);
    expect(content).toContain(`(${amount})`);
    expect(content).toContain('(Lök)');
    expect(content).toContain(`(${method})`);
    expect(content).toContain('(1.)');
    expect(content).toContain('(Koka soppan.)');
    expect(content).toContain('(Kan innehålla spår av Selleri.)');
    expect(content).toContain('(481 kcal)');
    expect(content).toContain(`(${protein})`);
    expect(content).toContain(`(${subtotal})`);
    expect(content).toContain('(40 kr totalt · 20 kr/portion)');
    expect(content.indexOf('(Kan innehålla spår av Selleri.)')).toBeLessThan(content.indexOf(`(${ingredients})`));
    vi.runAllTimers();
    expect(revokeUrl).toHaveBeenCalledWith('blob:recipe');
  } finally {
    vi.useRealTimers();
    vi.restoreAllMocks();
    vi.unstubAllGlobals();
    await i18n.changeLanguage('sv');
  }
});
