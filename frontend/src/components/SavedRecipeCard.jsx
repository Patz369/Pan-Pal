import { useState } from 'react';
import RecipeDetails from './RecipeDetails';

function SavedRecipeCard({ recipe }) {
  const savedPortions = String(recipe.portions);
  const [portionInput, setPortionInput] = useState(savedPortions);
  const requestedPortions = Number(portionInput);
  const validPortions = Number.isSafeInteger(requestedPortions) && requestedPortions > 0;
  const portions = validPortions ? requestedPortions : recipe.portions;
  const portionScale = portions / recipe.portions;

  return (
    <li className="saved-recipe-card">
      <header className="saved-recipe-header">
        <h3>{recipe.name}</h3>
        <p>Sparat för {recipe.portions} portioner</p>
        <div className="saved-recipe-portions">
          <label>
            Visa antal portioner
            <input
              type="number"
              min={1}
              step={1}
              value={portionInput}
              placeholder={savedPortions}
              onChange={(event) => setPortionInput(event.target.value)}
              onBlur={() => {
                if (!validPortions) setPortionInput(savedPortions);
              }}
            />
          </label>
          <button type="button" onClick={() => setPortionInput(savedPortions)} disabled={portionInput === savedPortions}>
            Återställ
          </button>
        </div>
        {recipe.totalCost != null && (
          <p>
            {(Number(recipe.totalCost) * portionScale).toLocaleString('sv-SE', { maximumFractionDigits: 2 })} kr totalt
            {recipe.costPerPortion != null
              && ` · ${Number(recipe.costPerPortion).toLocaleString('sv-SE')} kr/portion`}
          </p>
        )}
      </header>

      <RecipeDetails
        ingredients={recipe.ingredients}
        instructions={recipe.instructions}
        portionScale={portionScale}
        Heading="h4"
      />
    </li>
  );
}

export default SavedRecipeCard;
