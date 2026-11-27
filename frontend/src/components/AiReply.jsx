import { useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import SaveRecipe from './SaveRecipe';
import RecipeDetails from './RecipeDetails';
import RecipeNutrition from './RecipeNutrition';
import AllergenSymbols from './AllergenSymbols';
import RecipeEditor from './RecipeEditor';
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

function GeneratedRecipe({ recipe: generatedRecipe, inspirationVisit, onRegenerate }) {
  const { t } = useTranslation();
  const [recipe, setRecipe] = useState(generatedRecipe);
  const [editing, setEditing] = useState(false);
  const nutrition = useRecipeNutrition(recipe);
  const ingredients = Array.isArray(recipe.ingredients) ? recipe.ingredients : [];
  const allergensByArticle = useAllergenCatalog(ingredients.length > 0);
  const allergens = getRecipeAllergens(ingredients, allergensByArticle);

  return (
    <section className="ai-reply">
      <SaveRecipe
        recipe={recipe}
        inspirationVisit={inspirationVisit}
        editing={editing}
        onEdit={ingredients.length > 0 ? () => setEditing(true) : undefined}
        onRegenerate={() => onRegenerate(generatedRecipe.name)}
        title={(
          <div className="recipe-title-with-allergens">
            <h2>{recipe.name}</h2>
            <AllergenSymbols symbols={allergens.summary} label={t('recipe.allergenLabel')} />
          </div>
        )}
      >
        <div>
          <p>{t('recipe.portions', { count: recipe.portions })}</p>
          {ingredients.length > 0 && (
            <RecipeNutrition {...nutrition} ingredients={ingredients} />
          )}
        </div>
      </SaveRecipe>
      {editing ? (
        <RecipeEditor recipe={recipe} onCancel={() => setEditing(false)} onApply={(editedRecipe) => {
          setRecipe(editedRecipe);
          setEditing(false);
        }} />
      ) : (
        <RecipeDetails
          ingredients={ingredients}
          instructions={recipe.instructions}
          ingredientAllergens={allergens.byIngredient}
        />
      )}
    </section>
  );
}

function AiReply({ text, inspirationVisit, onRegenerate }) {
  const { t } = useTranslation();
  const recipe = useMemo(() => text ? parseRecipe(text) : null, [text]);
  if (!text) return null;

  // Inte JSON: visa texten som den är
  if (!recipe) {
    return (
      <section className="ai-reply">
        <h2>{t('recipe.suggestion')}</h2>
        <p className="ai-reply-text">{text}</p>
      </section>
    );
  }

  if (recipe.error) {
    return (
      <section className="ai-reply">
        <h2>{t('recipe.suggestion')}</h2>
        <p className="error-message">{recipe.error}</p>
      </section>
    );
  }

  return <GeneratedRecipe recipe={recipe} inspirationVisit={inspirationVisit} onRegenerate={onRegenerate} />;
}

export default AiReply;
