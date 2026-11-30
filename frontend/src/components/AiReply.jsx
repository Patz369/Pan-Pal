import { useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import SaveRecipe from './SaveRecipe';
import RecipeDetails from './RecipeDetails';
import RecipeNutrition from './RecipeNutrition';
import AllergenSymbols from './AllergenSymbols';
import RecipeEditor from './RecipeEditor';
import RecipeIconButton from './RecipeIconButton';
import { useAllergenCatalog } from '../hooks/useAllergenCatalog';
import { useRecipeNutrition } from '../hooks/useRecipeNutrition';
import { getRecipeAllergens } from '../services/recipeAllergens';
import { downloadRecipe } from '../services/downloadRecipe';
import { printRecipe } from '../services/printRecipe';
import './RecipePrint.css';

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

function HomeRecipe({ recipe, language, onRegenerate }) {
  const { t, i18n } = useTranslation();
  const recipeText = i18n.getFixedT(language ?? i18n.language);
  const cardRef = useRef(null);
  const [downloadError, setDownloadError] = useState(false);

  async function handleDownload() {
    setDownloadError(false);
    try {
      await downloadRecipe(recipe, { studentMode: true, language });
    } catch {
      setDownloadError(true);
    }
  }

  return (
    <section className="ai-reply student-recipe" ref={cardRef}>
      <header className="recipe-card-header">
        <h2 lang={language}>{recipe.name}</h2>
        <div className="recipe-card-actions">
          <RecipeIconButton icon="refresh" label={t('save.regenerate')} onClick={() => onRegenerate(recipe.name)} />
          <RecipeIconButton icon="print" label={t('card.print')} onClick={() => printRecipe(cardRef.current)} />
          <RecipeIconButton icon="download" label={t('card.downloadPdf')} onClick={handleDownload} />
        </div>
      </header>
      {downloadError && <p className="error-message" role="alert">{t('card.downloadError')}</p>}
      <p lang={language}>{recipeText('recipe.portions', { count: recipe.portions })}</p>
      <RecipeDetails ingredients={recipe.ingredients} instructions={recipe.instructions} language={language} />
    </section>
  );
}

function AiReply({ text, studentMode, recipeLanguage, inspirationVisit, onRegenerate }) {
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

  if (studentMode) return <HomeRecipe recipe={recipe} language={recipeLanguage} onRegenerate={onRegenerate} />;
  return <GeneratedRecipe recipe={recipe} inspirationVisit={inspirationVisit} onRegenerate={onRegenerate} />;
}

export default AiReply;
