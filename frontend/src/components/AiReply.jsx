import { useMemo } from 'react';
import SaveRecipe from './SaveRecipe';
import RecipeDetails from './RecipeDetails';
import RecipeNutrition from './RecipeNutrition';
import AllergenSymbols from './AllergenSymbols';
import { useAllergenCatalog } from '../hooks/useAllergenCatalog';
import { useRecipeNutrition } from '../hooks/useRecipeNutrition';
import { getRecipeAllergens } from '../services/recipeAllergens';

// Tar bort eventuella ```json-block runt svaret och tolkar JSON:en
function parseRecipe(text) {
  try {
    const cleaned = text.trim().replace(/^```(?:json)?\s*/i, '').replace(/```$/, '').trim();
    return JSON.parse(cleaned);
  } catch {
    return null;
  }
}

function GeneratedRecipe({ recipe, inspirationVisit }) {
  const nutrition = useRecipeNutrition(recipe);
  const ingredients = Array.isArray(recipe.ingredients) ? recipe.ingredients : [];
  const allergensByArticle = useAllergenCatalog(ingredients.length > 0);
  const allergens = getRecipeAllergens(ingredients, allergensByArticle);

  return (
    <section className="ai-reply">
      <SaveRecipe recipe={recipe} inspirationVisit={inspirationVisit}>
        <div>
          <div className="recipe-title-with-allergens">
            <h2>{recipe.name}</h2>
            <AllergenSymbols symbols={allergens.summary} label="Allergenuppgifter för receptet" />
          </div>
          <p>{recipe.portions} portioner</p>
          {ingredients.length > 0 && (
            <RecipeNutrition {...nutrition} ingredients={ingredients} />
          )}
        </div>
      </SaveRecipe>
      <RecipeDetails
        ingredients={ingredients}
        instructions={recipe.instructions}
        ingredientAllergens={allergens.byIngredient}
      />
    </section>
  );
}

function AiReply({ text, inspirationVisit }) {
  const recipe = useMemo(() => text ? parseRecipe(text) : null, [text]);
  if (!text) return null;

  // Inte JSON: visa texten som den är
  if (!recipe) {
    return (
      <section className="ai-reply">
        <h2>Receptförslag</h2>
        <p className="ai-reply-text">{text}</p>
      </section>
    );
  }

  if (recipe.error) {
    return (
      <section className="ai-reply">
        <h2>Receptförslag</h2>
        <p className="error-message">{recipe.error}</p>
      </section>
    );
  }

  return <GeneratedRecipe key={text} recipe={recipe} inspirationVisit={inspirationVisit} />;
}

export default AiReply;
