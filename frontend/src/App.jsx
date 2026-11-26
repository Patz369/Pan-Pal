import { useEffect, useState } from 'react';
import ProductList from './pages/ProductList';
import PromptInput from './components/PromptInput';
import SavedRecipes from './components/SavedRecipes';
import MotionToggle from './components/MotionToggle';
import SideArt from './components/SideArt';
import SidePanels from './components/SidePanels';
import ThemeToggle from './components/ThemeToggle';
import UserMenu from './components/UserMenu';

const pages = [
  { id: 'inspiration', label: 'Inspiration' },
  { id: 'sparade-recept', label: 'Sparade recept' },
  { id: 'avtalslista', label: 'Avtalslista' },
];

function currentPage() {
  const hash = window.location.hash.slice(1);
  return pages.find(({ id }) => id === hash)?.id ?? pages[0].id;
}

function App() {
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
            <ThemeToggle />
            <MotionToggle />
          </div>
        </div>
        <img className="app-logo" src="/pot-patrol-polismossa.png" alt="" />
        <h1>Pot Patrol</h1>
        <nav className="app-nav" aria-label="Huvudmeny">
          {pages.map(({ id, label }) => (
            <a key={id} href={`#${id}`} aria-current={page === id ? 'page' : undefined}>
              {label}
            </a>
          ))}
        </nav>
      </header>
      <main className="app-content">
        <div hidden={page !== 'inspiration'}>
          <PromptInput inspirationVisit={page === 'inspiration' ? visit : null} />
        </div>
        {page === 'sparade-recept' && <SavedRecipes />}
        {page === 'avtalslista' && <ProductList />}
      </main>
    </>
  );
}

export default App;
