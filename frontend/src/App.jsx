import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import ProductList from './pages/ProductList';
import PotPlot from './pages/potPlot/PotPlot';
import CalendarIcon from './pages/potPlot/CalendarIcon';
import { InspirationIcon, ProductListIcon, SavedRecipesIcon } from './components/NavIcons';
import PromptInput from './components/PromptInput';
import SavedRecipes from './components/SavedRecipes';
import LanguageToggle from './components/LanguageToggle';
import MotionToggle from './components/MotionToggle';
import SideArt from './components/SideArt';
import SidePanels from './components/SidePanels';
import ThemeToggle from './components/ThemeToggle';
import UserMenu from './components/UserMenu';

const pages = [
  { id: 'inspiration', labelKey: 'app.nav.inspiration', icon: InspirationIcon },
  { id: 'sparade-recept', labelKey: 'app.nav.saved', icon: SavedRecipesIcon },
  { id: 'pot-plot', labelKey: 'app.nav.potPlot', icon: CalendarIcon },
  { id: 'avtalslista', labelKey: 'app.nav.products', icon: ProductListIcon },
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
      <SideArt />
      <SidePanels />
      <header className="app-header">
        <div className="app-controls">
          <UserMenu />
          <div className="app-toggles">
            <LanguageToggle />
            <ThemeToggle />
            <MotionToggle />
          </div>
        </div>
        <img className="app-logo" src="/pot-patrol-polismossa.png" alt="" />
        <h1>Pot Patrol</h1>
        <nav className="app-nav" aria-label={t('app.navLabel')}>
          {pages.map(({ id, labelKey, icon: Icon }) => (
            <a key={id} href={`#${id}`} aria-current={page === id ? 'page' : undefined}>
              {Icon && <Icon />}
              {t(labelKey)}
            </a>
          ))}
        </nav>
      </header>
      <main className="app-content">
        <div hidden={page !== 'inspiration'}>
          <PromptInput inspirationVisit={page === 'inspiration' ? visit : null} />
        </div>
        {page === 'sparade-recept' && <SavedRecipes />}
        {page === 'pot-plot' && <PotPlot />}
        {page === 'avtalslista' && <ProductList />}
      </main>
    </>
  );
}

export default App;
