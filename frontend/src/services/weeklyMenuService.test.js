import { afterEach, expect, it, vi } from 'vitest';
import i18n from '../i18n';
import { deleteWeeklyMenu, fetchWeeklyMenu, saveWeeklyMenu } from './weeklyMenuService';

vi.mock('../auth/keycloak', () => ({
  authHeader: vi.fn(async () => ({ Authorization: 'Bearer test-token' })),
}));

const url = 'http://localhost:8081/api/weekly-menus';
const draft = { name: 'Veckans meny', weekStartDate: '2026-11-30', theme: 'WINTER', note: '', slots: [] };

afterEach(async () => {
  vi.restoreAllMocks();
  await i18n.changeLanguage('sv');
});

it('skapar ett utkast med POST och behåller svarets id', async () => {
  const saved = { ...draft, id: 12 };
  const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json(saved, { status: 201 }));

  await expect(saveWeeklyMenu(draft)).resolves.toEqual(saved);
  expect(fetchMock).toHaveBeenCalledWith(url, {
    method: 'POST',
    headers: { Authorization: 'Bearer test-token', 'Content-Type': 'application/json' },
    body: JSON.stringify(draft),
  });
});

it('skickar alla ifyllda rutor vid PUT, även länken och menytexten för ett raderat recept', async () => {
  const linked = {
    dayOfWeek: 'MONDAY', mealType: 'LUNCH', recipeId: 17, displayName: 'Gryta', description: 'Med ris',
  };
  const custom = { dayOfWeek: 'TUESDAY', mealType: 'DINNER', customText: 'Rester' };
  const slots = [
    { ...linked, recipeMissing: true },
    { dayOfWeek: 'MONDAY', mealType: 'DINNER', recipeId: null, customText: ' ' },
    custom,
  ];
  const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json({ id: 12, slots }));

  await saveWeeklyMenu({ ...draft, id: 12, slots });
  expect(fetchMock).toHaveBeenCalledWith(`${url}/12`, {
    method: 'PUT',
    headers: { Authorization: 'Bearer test-token', 'Content-Type': 'application/json' },
    body: JSON.stringify({ ...draft, slots: [linked, custom] }),
  });
});

it('översätter veckomenyns felkod på valt språk', async () => {
  await i18n.changeLanguage('en');
  vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json({
    code: 'WEEKLY_MENU_NOT_FOUND', detail: 'Matsedeln finns inte.',
  }, { status: 404 }));

  await expect(fetchWeeklyMenu(12)).rejects.toThrow('The menu could not be found.');
});

it('hanterar DELETE utan svarsinnehåll', async () => {
  const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 204 }));

  await expect(deleteWeeklyMenu(12)).resolves.toBeUndefined();
  expect(fetchMock).toHaveBeenCalledWith(`${url}/12`, expect.objectContaining({
    method: 'DELETE', headers: { Authorization: 'Bearer test-token' },
  }));
});
