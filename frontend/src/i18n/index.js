import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import en from './en.json';
import sv from './sv.json';

// Språken användaren kan välja mellan. Svenska är standard.
export const LANGUAGES = ['sv', 'en'];
const STORAGE_KEY = 'language';

// Användarens sparade val gäller först, annars svenska
function getInitialLanguage() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (LANGUAGES.includes(saved)) return saved;
  } catch {
    // localStorage saknas, t.ex. i tester
  }
  return 'sv';
}

// Sätter lang på <html> så att skärmläsare läser upp texten på rätt språk
function syncHtmlLang(language) {
  if (typeof document !== 'undefined') document.documentElement.lang = language;
}

i18n.use(initReactI18next).init({
  resources: {
    sv: { translation: sv },
    en: { translation: en },
  },
  lng: getInitialLanguage(),
  fallbackLng: 'sv',
  // Texterna finns redan i filerna, så ingen väntan på laddning behövs
  initAsync: false,
  initImmediate: false,
  // React skyddar redan mot HTML-injektion
  interpolation: { escapeValue: false },
});

syncHtmlLang(i18n.language);

i18n.on('languageChanged', (language) => {
  syncHtmlLang(language);
  try {
    localStorage.setItem(STORAGE_KEY, language);
  } catch {
    // Valet sparas inte, men språket byts ändå
  }
});

// Talformat för valt språk, t.ex. 0,5 på svenska och 0.5 på engelska
export function numberLocale(language = i18n.language) {
  return language === 'en' ? 'en-GB' : 'sv-SE';
}

// Översätter ett fel från backend via dess code. Saknas koden i språkfilen visas backendens egen text.
export function translateError(code, detail) {
  return code ? i18n.t(`errors.${code}`, { defaultValue: detail }) : detail;
}

export default i18n;
