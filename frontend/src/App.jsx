import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import ProductList from './pages/ProductList';
import PotPlot from './pages/potPlot/PotPlot';
import PromptInput from './components/PromptInput';
import SavedRecipes from './components/SavedRecipes';
import LanguageToggle from './components/LanguageToggle';
import MotionToggle from './components/MotionToggle';
import SidePanels from './components/SidePanels';
import ThemeToggle from './components/ThemeToggle';
import UserMenu from './components/UserMenu';

const pages = [
  { id: 'inspiration', labelKey: 'app.nav.inspiration' },
  { id: 'sparade-recept', labelKey: 'app.nav.saved' },
  { id: 'pot-plot', labelKey: 'app.nav.potPlot' },
  { id: 'avtalslista', labelKey: 'app.nav.products' },
];

function currentPage() {
  const hash = window.location.hash.slice(1);
  return pages.find(({ id }) => id === hash)?.id ?? pages[0].id;
}

function App() {
  const { t } = useTranslation();
  const [{ page, visit }, setNavigation] = useState(() => ({ page: currentPage(), visit: 0 }));

  useEffect(() => {
    function handleHashChange() {
      const nextPage = currentPage();
      setNavigation((current) => current.page === nextPage
        ? current
        : { page: nextPage, visit: current.visit + 1 });
    }

    window.addEventListener('hashchange', handleHashChange);
    return () => window.removeEventListener('hashchange', handleHashChange);
  }, []);

  return (
    <>
      <header className="app-header">
        <a className="pan-brand" href="#inspiration"><img src="/pan-pal.svg" alt="" width="78" height="62" />Pan Pal</a>
        <nav className="app-nav" aria-label={t('app.navLabel')}>
          {pages.map(({ id, labelKey }) => (
            <a key={id} href={`#${id}`} aria-current={page === id ? 'page' : undefined}>
              {t(labelKey)}
            </a>
          ))}
        </nav>
        <details className="pan-settings" onKeyDown={(event) => {
          if (event.key === 'Escape') {
            event.currentTarget.open = false;
            event.currentTarget.querySelector('summary').focus();
          }
        }}>
          <summary aria-label={t('panPal.settings')} title={t('panPal.settings')}>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" aria-hidden="true">
              <path d="M3 6h7m4 0h7M3 12h11m4 0h3M3 18h3m4 0h11"/><circle cx="12" cy="6" r="2"/><circle cx="16" cy="12" r="2"/><circle cx="8" cy="18" r="2"/>
            </svg>
          </summary>
          <div className="pan-settings-menu">
            <UserMenu />
            <div>{t('panPal.language')} <LanguageToggle /></div>
            <div>{t('panPal.theme')} <ThemeToggle /></div>
            <div>{t('panPal.motion')} <MotionToggle /></div>
          </div>
        </details>
      </header>
      <main className="app-content">
        <div className="inspiration-page" hidden={page !== 'inspiration'}>
          <h1 className="pan-heading">{t('app.nav.inspiration')}<span className="pan-rays" aria-hidden="true" /></h1>
          <PromptInput inspirationVisit={page === 'inspiration' ? visit : null} />
        </div>
        {page === 'sparade-recept' && <SavedRecipes />}
        {page === 'pot-plot' && <PotPlot />}
        {page === 'avtalslista' && <ProductList />}
      </main>
      <footer className="pan-panels"><SidePanels /></footer>
    </>
  );
}

export default App;
