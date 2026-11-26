import { useEffect, useState } from 'react';
import { fetchSavedRecipes } from '../services/recipeService';
import { useAllergenCatalog } from '../hooks/useAllergenCatalog';
import SavedRecipeCard from './SavedRecipeCard';
import RecipeSearchLoader from './RecipeSearchLoader';
import './SavedRecipes.css';

// Visa animationen först om hämtningen tar en stund.
const LOADER_DELAY_MS = 300;
const RECIPES_PER_PAGE = 5;

function RecipePagination({ page, pageCount, onPageChange, position }) {
  if (pageCount <= 1) return null;

  return (
    <nav className="saved-recipes-pagination" aria-label={`Receptsidor ${position}`}>
      <button type="button" disabled={page === 1} onClick={() => onPageChange(page - 1)}>
        Föregående
      </button>
      <span role={position === 'ovanför listan' ? 'status' : undefined}>Sida {page} av {pageCount}</span>
      <button type="button" disabled={page === pageCount} onClick={() => onPageChange(page + 1)}>
        Nästa
      </button>
    </nav>
  );
}

function SavedRecipes() {
  const [recipes, setRecipes] = useState([]);
  const [status, setStatus] = useState('loading');
  const [slow, setSlow] = useState(false);
  const [error, setError] = useState('');
  const [searchText, setSearchText] = useState('');
  const [ingredientText, setIngredientText] = useState('');
  const [allOpen, setAllOpen] = useState(false);
  const [page, setPage] = useState(1);
  const allergensByArticle = useAllergenCatalog(status === 'success');

  useEffect(() => {
    let cancelled = false;

    fetchSavedRecipes()
      .then((data) => {
        if (cancelled) return;
        if (!Array.isArray(data)) {
          throw new Error('API:t returnerade ett oväntat svar.');
        }
        setRecipes(data);
        setStatus(data.length === 0 ? 'empty' : 'success');
      })
      .catch((requestError) => {
        if (cancelled) return;
        setError(requestError.message);
        setStatus('error');
      });

    return () => {
      cancelled = true;
    };
  }, []);

  // Starta en timer när en hämtning börjar. Är den inte klar efter LOADER_DELAY_MS visas animationen.
  useEffect(() => {
    if (status !== 'loading') return undefined;
    const timer = setTimeout(() => setSlow(true), LOADER_DELAY_MS);
    return () => clearTimeout(timer);
  }, [status]);

  // Ta bort receptet ur listan direkt, utan att hämta om alla recept
  function handleDeleted(id) {
    const remaining = recipes.filter((recipe) => recipe.id !== id);
    setRecipes(remaining);
    if (remaining.length === 0) setStatus('empty');
  }

  // Byt ut det ändrade receptet i listan med svaret från backend, utan att hämta om alla recept
  function handleUpdated(updated) {
    setRecipes((current) => current.map((recipe) => (recipe.id === updated.id ? updated : recipe)));
  }

  function showAll() {
    setSearchText('');
    setIngredientText('');
    setAllOpen(true);
    setPage(1);
  }

  const nameQuery = searchText.trim().toLocaleLowerCase('sv-SE');
  const ingredientTerms = ingredientText.trim().toLocaleLowerCase('sv-SE').split(/\s*,\s*/).filter(Boolean);
  const visibleRecipes = recipes.filter((recipe) =>
    (!nameQuery || recipe.name?.toLocaleLowerCase('sv-SE').includes(nameQuery))
    && ingredientTerms.every((term) => recipe.ingredients?.some(({ articleName }) =>
      articleName?.toLocaleLowerCase('sv-SE').includes(term)
    ))
  );
  const hasFilter = Boolean(nameQuery || ingredientTerms.length);
  const showResults = hasFilter || allOpen;
  const showEmpty = status === 'empty' || (status === 'success' && visibleRecipes.length === 0);
  const pageCount = Math.ceil(visibleRecipes.length / RECIPES_PER_PAGE);
  // Om sista receptet på sista sidan tas bort ska vi inte stå kvar på en tom sida
  const currentPage = Math.min(page, Math.max(pageCount, 1));
  const firstResult = (currentPage - 1) * RECIPES_PER_PAGE;
  const pageRecipes = visibleRecipes.slice(firstResult, firstResult + RECIPES_PER_PAGE);

  return (
    <section className="saved-recipes" aria-labelledby="saved-recipes-heading">
      <h2 id="saved-recipes-heading" className="saved-recipes-heading">Dina sparade recept</h2>
      <div className="saved-recipes-search" role="search" aria-label="Sparade recept">
        <label>
          Receptnamn
          <input
            type="search"
            value={searchText}
            onChange={(event) => {
              setSearchText(event.target.value);
              setPage(1);
            }}
            placeholder="Ex: Gryta"
          />
        </label>
        <label>
          Råvaror
          <input
            type="search"
            value={ingredientText}
            onChange={(event) => {
              setIngredientText(event.target.value);
              setPage(1);
            }}
            placeholder="Ex: Morot, Lök"
            aria-describedby="saved-recipes-ingredient-hint"
          />
        </label>
        <small id="saved-recipes-ingredient-hint">Separera råvaror med kommatecken för att matcha alla.</small>
      </div>

      {status === 'success' && (
        <div className="saved-recipes-summary">
          <button
            type="button"
            className="saved-recipes-show-all"
            aria-expanded={showResults}
            aria-controls="saved-recipes-results"
            onClick={() => {
              if (allOpen && !hasFilter) {
                setAllOpen(false);
                setPage(1);
              } else {
                showAll();
              }
            }}
          >
            {allOpen && !hasFilter ? 'Dölj recept' : `Visa alla (${recipes.length})`}
          </button>
        </div>
      )}

      {status === 'loading' && slow && <RecipeSearchLoader />}
      {showEmpty && (
        <div className="saved-recipes-empty" role="status">
          <svg className="empty-plate" viewBox="0 0 120 80" aria-hidden="true" focusable="false">
            <ellipse className="empty-plate-shadow" cx="60" cy="70" rx="34" ry="4" />
            <ellipse className="empty-plate-rim" cx="60" cy="56" rx="36" ry="12" />
            <ellipse className="empty-plate-inner" cx="60" cy="55" rx="24" ry="7" />
            <path className="empty-plate-cutlery" d="M14 34 V66 M10 34 V44 Q14 48 18 44 V34 M106 34 Q112 44 106 52 V66" />
            <text className="empty-plate-question" x="60" y="34" textAnchor="middle">?</text>
          </svg>
          {hasFilter ? (
            <p className="saved-recipes-empty-title">Inga recept matchar dina filter</p>
          ) : (
            <>
              <p className="saved-recipes-empty-title">Du har inga sparade recept än</p>
              <p className="saved-recipes-empty-hint">
                Hämta inspiration och tryck på ”Spara recept”, så hamnar receptet här.
              </p>
            </>
          )}
        </div>
      )}
      {status === 'error' && <p className="error-message" role="alert">{error}</p>}

      <div id="saved-recipes-results" hidden={!showResults}>
        {showResults && status === 'success' && pageRecipes.length > 0 && (
          <>
            <RecipePagination page={currentPage} pageCount={pageCount} onPageChange={setPage} position="ovanför listan" />
            <ul className="saved-recipes-list">
              {pageRecipes.map((recipe) => (
                <SavedRecipeCard
                  key={recipe.id}
                  recipe={recipe}
                  allergensByArticle={allergensByArticle}
                  onDeleted={handleDeleted}
                  onUpdated={handleUpdated}
                />
              ))}
            </ul>
            <RecipePagination page={currentPage} pageCount={pageCount} onPageChange={setPage} position="under listan" />
          </>
        )}
      </div>
    </section>
  );
}

export default SavedRecipes;
