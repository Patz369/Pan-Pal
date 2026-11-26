import { useRef, useState } from 'react';
import { useRecipeNutrition } from '../hooks/useRecipeNutrition';
import { deleteRecipe, updateRecipe } from '../services/recipeService';
import { getRecipeAllergens } from '../services/recipeAllergens';
import AllergenSymbols from './AllergenSymbols';
import ConfirmDialog from './ConfirmDialog';
import RecipeDetails from './RecipeDetails';
import RecipeEditor from './RecipeEditor';
import RecipeNutrition from './RecipeNutrition';
import './RecipePrint.css';

// Allergenikonerna går inte att läsa på papper, så utskriften får en textrad i stället
function printAllergenText(symbols) {
  const namesOfKind = (kind) => symbols
    .filter((symbol) => symbol.kind === kind)
    .map((symbol) => symbol.name);
  const declared = namesOfKind('declared');
  const traces = namesOfKind('trace');
  const parts = [];
  if (declared.length > 0) parts.push(`Innehåller ${declared.join(', ')}.`);
  if (traces.length > 0) parts.push(`Kan innehålla spår av ${traces.join(', ')}.`);
  if (symbols.some((symbol) => symbol.kind === 'unknown')) {
    parts.push('Allergeninformation saknas för vissa ingredienser.');
  }
  return parts.join(' ');
}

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
  const cardRef = useRef(null);
  const allergenText = printAllergenText(allergens.summary);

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

  // Skriver ut bara det här kortet. Klasserna styr utskriftsreglerna i RecipePrint.css.
  function handlePrint() {
    const card = cardRef.current;
    if (!card) return;
    // Städa bort en markering som blev kvar om webbläsaren inte skickade afterprint
    card.parentElement
      ?.querySelectorAll('.is-printing')
      .forEach((element) => element.classList.remove('is-printing'));
    card.classList.add('is-printing');
    document.body.classList.add('printing-recipe');
    const cleanup = () => {
      card.classList.remove('is-printing');
      document.body.classList.remove('printing-recipe');
      window.removeEventListener('afterprint', cleanup);
    };
    window.addEventListener('afterprint', cleanup);
    window.print();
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
    <li className="saved-recipe-card" ref={cardRef}>
      <header className="saved-recipe-header">
        <div className="saved-recipe-actions">
          <button type="button" className="saved-recipe-edit" onClick={() => setEditing(true)} disabled={editing || deleting}>
            Redigera
          </button>
          <button type="button" className="saved-recipe-print" onClick={handlePrint} disabled={editing || deleting}>
            Skriv ut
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
        {allergenText && <p className="recipe-print-allergens">{allergenText}</p>}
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
