// Guiden och mallen ligger i frontend/public/guide och serveras som vanliga filer
const GUIDE_FOLDER = `${import.meta.env.BASE_URL}guide/`;

export const TEMPLATE_URL = `${GUIDE_FOLDER}product-list-template.csv`;

// Svensk guide är standard, engelsk när appen visas på engelska
export function guideUrl(language) {
  return `${GUIDE_FOLDER}product-list-guide-${language === 'en' ? 'en' : 'sv'}.md`;
}

// Relativa länkar i guiden (t.ex. till mallen) pekar på filer i samma mapp som guiden.
// Fullständiga adresser, absoluta sökvägar och ankare lämnas som de är.
export function resolveGuideLink(href) {
  if (!href || /^([a-z][a-z0-9+.-]*:|\/|#)/i.test(href)) return href;
  return GUIDE_FOLDER + href;
}
