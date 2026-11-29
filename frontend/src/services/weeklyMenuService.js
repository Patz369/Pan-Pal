import { authHeader } from '../auth/keycloak';
import i18n from '../i18n';

const baseUrl = import.meta.env.VITE_MEAL_PLANNING_SERVICE_URL ?? 'http://localhost:8081';
const menuUrl = `${baseUrl}/api/weekly-menus`;

async function request({ id, method = 'GET', body }) {
  const url = id == null ? menuUrl : `${menuUrl}/${encodeURIComponent(id)}`;
  const headers = await authHeader();
  const response = await fetch(url, {
    method,
    headers: body ? { ...headers, 'Content-Type': 'application/json' } : headers,
    body: body ? JSON.stringify(body) : undefined,
  });
  if (!response.ok) {
    const problem = await response.json().catch(() => null);
    const fallback = i18n.t('potPlot.errors.status', { status: response.status });
    const message = i18n.t(`potPlot.errors.${problem?.code}`, { defaultValue: fallback });
    throw Object.assign(new Error(message), { weeklyMenuError: true });
  }
  return response.status === 204 ? undefined : response.json();
}

export const fetchWeeklyMenus = () => request({});
export const fetchWeeklyMenu = (id) => request({ id });
export const deleteWeeklyMenu = (id) => request({ id, method: 'DELETE' });

export function saveWeeklyMenu({ id, name, weekStartDate, theme, note, slots }) {
  return request({
    id,
    method: id == null ? 'POST' : 'PUT',
    body: {
      name, weekStartDate, theme, note,
      slots: slots.flatMap(({ dayOfWeek, mealType, recipeId, displayName, description, customText }) => {
        if (recipeId != null) return [{ dayOfWeek, mealType, recipeId, displayName, description }];
        return customText?.trim() ? [{ dayOfWeek, mealType, customText }] : [];
      }),
    },
  });
}
