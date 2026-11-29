export const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
export const MEALS = ['LUNCH', 'DINNER'];
export const ILLUSTRATED_THEMES = ['RETRO_DINNER', 'CHALKBOARD', 'RUSTIC_BISTRO'];
export const THEMES = ['SPRING', 'SUMMER', 'AUTUMN', 'WINTER', 'CLASSIC', ...ILLUSTRATED_THEMES];
export const recipeDragType = 'application/x-pot-plot-recipe';

export function mondayOf(date) {
  const day = date.getUTCDay();
  date.setUTCDate(date.getUTCDate() - (day + 6) % 7);
  return date.toISOString().slice(0, 10);
}

export function newMenu(name) {
  const today = new Date();
  return {
    name,
    weekStartDate: mondayOf(new Date(Date.UTC(today.getFullYear(), today.getMonth(), today.getDate()))),
    theme: 'CLASSIC',
    note: '',
    slots: [],
  };
}

export function weekLabel(startDate, locale) {
  const start = new Date(`${startDate}T00:00:00Z`);
  const end = new Date(start);
  end.setUTCDate(end.getUTCDate() + 6);
  return new Intl.DateTimeFormat(locale, {
    day: 'numeric', month: 'short', year: 'numeric', timeZone: 'UTC',
  }).formatRange(start, end);
}

export function getSlot(menu, dayOfWeek, mealType) {
  return menu.slots.find((slot) => slot.dayOfWeek === dayOfWeek && slot.mealType === mealType)
    ?? { dayOfWeek, mealType };
}

export function withSlot(menu, { dayOfWeek, mealType }, content) {
  return {
    ...menu,
    slots: [
      ...menu.slots.filter((slot) => slot.dayOfWeek !== dayOfWeek || slot.mealType !== mealType),
      { dayOfWeek, mealType, ...content },
    ],
  };
}
