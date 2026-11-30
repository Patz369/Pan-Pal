import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import i18n from '../i18n';
import { fetchSavedRecipes } from '../services/recipeService';
import { useAllergenCatalog } from '../hooks/useAllergenCatalog';
import { RECIPE_SORTS, sortRecipes } from '../services/sortRecipes';
import SavedRecipeCard from './SavedRecipeCard';
import RecipeSearchLoader from './RecipeSearchLoader';
import './SavedRecipes.css';

// Visa animationen först om hämtningen tar en stund.
const LOADER_DELAY_MS = 300;
const RECIPES_PER_PAGE = 5;

// position är 'top' eller 'bottom'. Bara den övre läses upp som status, annars hörs sidnumret två gånger.
function RecipePagination({ page, pageCount, onPageChange, position }) {
  const { t } = useTranslation();
  if (pageCount <= 1) return null;

  return (
    <nav className="saved-recipes-pagination" aria-label={t(`saved.pagination.${position}`)}>
      <button type="button" disabled={page === 1} onClick={() => onPageChange(page - 1)}>
        {t('saved.pagination.previous')}
      </button>
      <span role={position === 'top' ? 'status' : undefined}>{t('saved.pagination.page', { page, count: pageCount })}</span>
      <button type="button" disabled={page === pageCount} onClick={() => onPageChange(page + 1)}>
        {t('saved.pagination.next')}
      </button>
    </nav>
  );
}

function SavedRecipes() {
  const { t } = useTranslation();
  const [recipes, setRecipes] = useState([]);
  const [status, setStatus] = useState('loading');
  const [slow, setSlow] = useState(false);
  const [error, setError] = useState('');
  const [searchText, setSearchText] = useState('');
  const [ingredientText, setIngredientText] = useState('');
  const [allOpen, setAllOpen] = useState(false);
  const [page, setPage] = useState(1);
  const [sortBy, setSortBy] = useState('newest');
  const allergensByArticle = useAllergenCatalog(status === 'success');

  useEffect(() => {
    let cancelled = false;

    fetchSavedRecipes()
      .then((data) => {
        if (cancelled) return;
        if (!Array.isArray(data)) {
          throw new Error(i18n.t('saved.unexpected'));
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
  // Sortera efter filtreringen och före sidindelningen, så att ordningen gäller över alla sidor
  const sortedRecipes = sortRecipes(visibleRecipes, sortBy);
  const pageCount = Math.ceil(sortedRecipes.length / RECIPES_PER_PAGE);
  // Om sista receptet på sista sidan tas bort ska vi inte stå kvar på en tom sida
  const currentPage = Math.min(page, Math.max(pageCount, 1));
  const firstResult = (currentPage - 1) * RECIPES_PER_PAGE;
  const pageRecipes = sortedRecipes.slice(firstResult, firstResult + RECIPES_PER_PAGE);

  return (
    <section className="saved-recipes" aria-labelledby="saved-recipes-heading">
      <h2 id="saved-recipes-heading" className="saved-recipes-heading">{t('saved.heading')}</h2>
      <div className="saved-recipes-search" role="search" aria-label={t('saved.searchLabel')}>
        <label>
          {t('saved.nameLabel')}
          <input
            type="search"
            value={searchText}
            onChange={(event) => {
              setSearchText(event.target.value);
              setPage(1);
            }}
            placeholder={t('saved.namePlaceholder')}
          />
        </label>
        <label>
          {t('saved.ingredientsLabel')}
          <input
            type="search"
            value={ingredientText}
            onChange={(event) => {
              setIngredientText(event.target.value);
              setPage(1);
            }}
            placeholder={t('saved.ingredientsPlaceholder')}
            aria-describedby="saved-recipes-ingredient-hint"
          />
        </label>
        <small id="saved-recipes-ingredient-hint">{t('saved.ingredientsHint')}</small>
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
            {allOpen && !hasFilter ? t('saved.hide') : t('saved.showAll', { count: recipes.length })}
          </button>
          {showResults && visibleRecipes.length > 1 && (
            <label className="saved-recipes-sort">
              {t('saved.sortLabel')}
              <select
                value={sortBy}
                onChange={(event) => {
                  setSortBy(event.target.value);
                  setPage(1);
                }}
              >
                {RECIPE_SORTS.map((key) => (
                  <option key={key} value={key}>{t(`saved.sort.${key}`)}</option>
                ))}
              </select>
            </label>
          )}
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
            <p className="saved-recipes-empty-title">{t('saved.noMatches')}</p>
          ) : (
            <>
              <p className="saved-recipes-empty-title">{t('saved.emptyTitle')}</p>
              <p className="saved-recipes-empty-hint">{t('saved.emptyHint')}</p>
            </>
          )}
        </div>
      )}
      {status === 'error' && <p className="error-message" role="alert">{error}</p>}

      <div id="saved-recipes-results" hidden={!showResults}>
        {showResults && status === 'success' && pageRecipes.length > 0 && (
          <>
            <RecipePagination page={currentPage} pageCount={pageCount} onPageChange={setPage} position="top" />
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
            <RecipePagination page={currentPage} pageCount={pageCount} onPageChange={setPage} position="bottom" />
          </>
        )}
      </div>
    </section>
  );
}

export default SavedRecipes;
