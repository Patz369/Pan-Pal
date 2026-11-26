import { useState } from 'react';
import { useRecipeNutrition } from '../hooks/useRecipeNutrition';
import { deleteRecipe, updateRecipe } from '../services/recipeService';
import { getRecipeAllergens } from '../services/recipeAllergens';
import AllergenSymbols from './AllergenSymbols';
import ConfirmDialog from './ConfirmDialog';
import RecipeDetails from './RecipeDetails';
import RecipeEditor from './RecipeEditor';
import RecipeNutrition from './RecipeNutrition';

function SavedRecipeCard({ recipe, allergensByArticle, onDeleted, onUpdated }) {
  const savedPortions = String(recipe.portions);
  const [portionInput, setPortionInput] = useState(savedPortions);
  const requestedPortions = Number(portionInput);
  const validPortions = Number.isSafeInteger(requestedPortions) && requestedPortions > 0;
  const portions = validPortions ? requestedPortions : recipe.portions;
  const portionScale = portions / recipe.portions;
  const allergens = getRecipeAllergens(recipe.ingredients, allergensByArticle);
  // Portionsreglaget skalar hela receptet lika mycket, så näringen per portion är densamma.
  const nutrition = useRecipeNutrition(recipe);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [deleteError, setDeleteError] = useState('');
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState('');

  // Sparar ändringarna från redigeraren. Vid fel står redigeraren kvar så att ändringarna inte försvinner.
  async function handleApply(editedRecipe) {
    if (saving) return;
    setSaving(true);
    setSaveError('');
    try {
      const updated = await updateRecipe(recipe.id, editedRecipe);
      setEditing(false);
      setPortionInput(String(updated.portions));
      onUpdated?.(updated);
    } catch (requestError) {
      setSaveError(requestError.message);
    } finally {
      setSaving(false);
    }
  }

  function closeEditor() {
    setEditing(false);
    setSaveError('');
  }

  // Körs först när användaren har bekräftat i rutan, eftersom borttagningen inte går att ångra
  async function handleDelete() {
    setConfirmOpen(false);
    setDeleting(true);
    setDeleteError('');
    try {
      await deleteRecipe(recipe.id);
      onDeleted?.(recipe.id);
    } catch (requestError) {
      setDeleteError(requestError.message);
      setDeleting(false);
    }
  }

  return (
    <li className="saved-recipe-card">
      <header className="saved-recipe-header">
        <div className="saved-recipe-actions">
          <button type="button" className="saved-recipe-edit" onClick={() => setEditing(true)} disabled={editing || deleting}>
            Redigera
          </button>
          <button type="button" className="saved-recipe-delete" onClick={() => setConfirmOpen(true)} disabled={editing || deleting}>
            {deleting ? 'Tar bort…' : 'Ta bort'}
          </button>
          {deleteError && <p className="error-message" role="alert">{deleteError}</p>}
        </div>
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

      {editing ? (
        <>
          <RecipeEditor recipe={recipe} onCancel={closeEditor} onApply={handleApply} />
          {saving && <p className="saved-recipe-saving" role="status">Sparar ändringar…</p>}
          {saveError && <p className="error-message" role="alert">{saveError}</p>}
        </>
      ) : (
        <RecipeDetails
          ingredients={recipe.ingredients}
          instructions={recipe.instructions}
          portionScale={portionScale}
          Heading="h4"
          ingredientAllergens={allergens.byIngredient}
        />
      )}

      <ConfirmDialog
        open={confirmOpen}
        title="Är du säker?"
        message={`”${recipe.name}” tas bort från dina sparade recept. Det går inte att ångra.`}
        confirmLabel="Ta bort"
        onConfirm={handleDelete}
        onCancel={() => setConfirmOpen(false)}
      />
    </li>
  );
}

export default SavedRecipeCard;
