import { useEffect, useState } from 'react';
import { fetchSavedRecipes } from '../services/recipeService';
import RecipeSearchLoader from './RecipeSearchLoader';
import './SavedRecipes.css';

// Animationen visas bara om hämtningen tar längre tid än så här, så att snabba sökningar inte blinkar
const LOADER_DELAY_MS = 300;

function SavedRecipes() {
  const [recipes, setRecipes] = useState([]);
  const [status, setStatus] = useState('idle');
  const [slow, setSlow] = useState(false);
  const [error, setError] = useState('');
  const [searchText, setSearchText] = useState('');
  const [query, setQuery] = useState('');
  const [open, setOpen] = useState(false);

  // Recepten hämtas först när användaren öppnar sina sparade recept
  useEffect(() => {
    if (!open) return undefined;
    let cancelled = false;

    fetchSavedRecipes(query)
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
  }, [open, query]);

  // Starta en timer när en hämtning börjar. Är den inte klar efter LOADER_DELAY_MS visas animationen.
  useEffect(() => {
    if (status !== 'loading') return undefined;
    const timer = setTimeout(() => setSlow(true), LOADER_DELAY_MS);
    return () => clearTimeout(timer);
  }, [status]);

  function startLoading() {
    setSlow(false);
    setStatus('loading');
  }

  function toggleOpen() {
    if (!open) startLoading();
    setOpen(!open);
  }

  function handleSearch(event) {
    event.preventDefault();
    const nextQuery = searchText.trim();
    // Samma sökning igen: resultatet visas redan, så ingen ny hämtning behövs
    if (nextQuery === query) return;
    startLoading();
    setQuery(nextQuery);
  }

  function showAll() {
    setSearchText('');
    if (query === '') return;
    startLoading();
    setQuery('');
  }

  return (
    <section className="saved-recipes" aria-labelledby="saved-recipes-heading">
      <h2 id="saved-recipes-heading" className="saved-recipes-heading">
        <button
          type="button"
          className="saved-recipes-toggle"
          aria-expanded={open}
          aria-controls="saved-recipes-panel"
          onClick={toggleOpen}
        >
          Mina sparade recept
          <span className="saved-recipes-chevron" aria-hidden="true">▾</span>
        </button>
      </h2>

      {open && (
        <div id="saved-recipes-panel" className="saved-recipes-panel">
          <form className="saved-recipes-search" role="search" onSubmit={handleSearch}>
            <label htmlFor="saved-recipes-search-input">Sök bland sparade recept</label>
            <div className="saved-recipes-search-row">
              <input
                id="saved-recipes-search-input"
                type="search"
                value={searchText}
                onChange={(event) => setSearchText(event.target.value)}
                placeholder="t.ex. gryta"
              />
              <button type="submit">Sök</button>
            </div>
          </form>

          {status === 'loading' && slow && <RecipeSearchLoader />}
          {status === 'empty' && (
            <div className="saved-recipes-empty" role="status">
              <svg className="empty-plate" viewBox="0 0 120 80" aria-hidden="true" focusable="false">
                <ellipse className="empty-plate-shadow" cx="60" cy="70" rx="34" ry="4" />
                <ellipse className="empty-plate-rim" cx="60" cy="56" rx="36" ry="12" />
                <ellipse className="empty-plate-inner" cx="60" cy="55" rx="24" ry="7" />
                <path className="empty-plate-cutlery" d="M14 34 V66 M10 34 V44 Q14 48 18 44 V34 M106 34 Q112 44 106 52 V66" />
                <text className="empty-plate-question" x="60" y="34" textAnchor="middle">?</text>
              </svg>
              {query ? (
                <>
                  <p className="saved-recipes-empty-title">
                    Inget recept matchar <strong>”{query}”</strong>
                  </p>
                  <p className="saved-recipes-empty-hint">
                    Sökningen letar i receptens namn. Testa ett annat ord, till exempel ”gryta” eller ”soppa”.
                  </p>
                  <button type="button" className="saved-recipes-show-all" onClick={showAll}>
                    Visa alla sparade recept
                  </button>
                </>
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

          {status === 'success' && (
            <ul className="saved-recipes-list">
              {recipes.map((recipe) => (
                <li key={recipe.id} className="saved-recipe-card">
                  <h3>{recipe.name}</h3>
                  <p>{recipe.portions} portioner</p>
                  {recipe.instructions && <p>{recipe.instructions}</p>}

                  {recipe.totalCost != null && (
                    <p>
                      {Number(recipe.totalCost).toLocaleString('sv-SE')} kr totalt
                      {recipe.costPerPortion != null
                        && ` · ${Number(recipe.costPerPortion).toLocaleString('sv-SE')} kr/portion`}
                    </p>
                  )}

                  <h4>Ingredienser</h4>
                  <ul>
                    {recipe.ingredients?.map((ingredient) => (
                      <li key={ingredient.articleNumber}>
                        {Number(ingredient.amount).toLocaleString('sv-SE')} {ingredient.unit}{' '}
                        {ingredient.articleName}
                      </li>
                    ))}
                  </ul>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </section>
  );
}

export default SavedRecipes;
