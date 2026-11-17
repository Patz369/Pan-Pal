import { useEffect, useState } from 'react';
import { fetchSavedRecipes } from '../services/recipeService';
import './SavedRecipes.css';

function SavedRecipes() {
  const [recipes, setRecipes] = useState([]);
  const [status, setStatus] = useState('loading');
  const [error, setError] = useState('');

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

  return (
    <section className="saved-recipes" aria-labelledby="saved-recipes-heading">
      <h2 id="saved-recipes-heading">Sparade recept</h2>

      {status === 'loading' && <p role="status">Hämtar sparade recept…</p>}
      {status === 'empty' && <p role="status">Du har inga sparade recept än.</p>}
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
    </section>
  );
}

export default SavedRecipes;
