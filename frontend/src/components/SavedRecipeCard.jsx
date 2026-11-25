import { useState } from 'react';
import { useRecipeNutrition } from '../hooks/useRecipeNutrition';
import { getRecipeAllergens } from '../services/recipeAllergens';
import AllergenSymbols from './AllergenSymbols';
import RecipeDetails from './RecipeDetails';
import RecipeNutrition from './RecipeNutrition';

function SavedRecipeCard({ recipe, allergensByArticle }) {
  const savedPortions = String(recipe.portions);
  const [portionInput, setPortionInput] = useState(savedPortions);
  const requestedPortions = Number(portionInput);
  const validPortions = Number.isSafeInteger(requestedPortions) && requestedPortions > 0;
  const portions = validPortions ? requestedPortions : recipe.portions;
  const portionScale = portions / recipe.portions;
  const allergens = getRecipeAllergens(recipe.ingredients, allergensByArticle);
  // Portionsreglaget skalar hela receptet lika mycket, så näringen per portion är densamma.
  const nutrition = useRecipeNutrition(recipe);

  return (
    <li className="saved-recipe-card">
      <header className="saved-recipe-header">
        <div className="recipe-title-with-allergens">
          <h3>{recipe.name}</h3>
          <AllergenSymbols symbols={allergens.summary} label="Allergenuppgifter för receptet" />
        </div>
        <p>Sparat för {recipe.portions} portioner</p>
        {recipe.ingredients?.length > 0 && (
          <RecipeNutrition {...nutrition} ingredients={recipe.ingredients} Heading="h4" />
        )}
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
        ingredientAllergens={allergens.byIngredient}
      />
    </li>
  );
}

export default SavedRecipeCard;
