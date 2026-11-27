import { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import i18n, { numberLocale } from '../i18n';
import { useRecipeNutrition } from '../hooks/useRecipeNutrition';
import { downloadRecipe } from '../services/downloadRecipe';
import { deleteRecipe, updateRecipe } from '../services/recipeService';
import { getRecipeAllergens } from '../services/recipeAllergens';
import AllergenSymbols from './AllergenSymbols';
import ConfirmDialog from './ConfirmDialog';
import RecipeDetails from './RecipeDetails';
import RecipeEditor from './RecipeEditor';
import RecipeIconButton from './RecipeIconButton';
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
  if (declared.length > 0) parts.push(i18n.t('print.contains', { names: declared.join(', ') }));
  if (traces.length > 0) parts.push(i18n.t('print.traces', { names: traces.join(', ') }));
  if (symbols.some((symbol) => symbol.kind === 'unknown')) {
    parts.push(i18n.t('print.unknown'));
  }
  return parts.join(' ');
}

function SavedRecipeCard({ recipe, allergensByArticle, onDeleted, onUpdated }) {
  const { t } = useTranslation();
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
  const [downloadError, setDownloadError] = useState('');
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState('');
  const cardRef = useRef(null);
  const allergenText = printAllergenText(allergens.summary);
  const costText = recipe.totalCost == null ? '' : t('card.total', {
    amount: (Number(recipe.totalCost) * portionScale).toLocaleString(numberLocale(), { maximumFractionDigits: 2 }),
  }) + (recipe.costPerPortion == null ? '' : t('card.perPortion', {
    amount: Number(recipe.costPerPortion).toLocaleString(numberLocale()),
  }));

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

  async function handleDownload() {
    setDownloadError('');
    try {
      await downloadRecipe(recipe, { portions, allergenText, estimate: nutrition.estimate, costText });
    } catch {
      setDownloadError(t('card.downloadError'));
    }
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
        <div className="saved-recipe-heading">
          <div className="recipe-title-with-allergens">
            <h3>{recipe.name}</h3>
            <AllergenSymbols symbols={allergens.summary} label={t('recipe.allergenLabel')} />
          </div>
          <div className="saved-recipe-actions">
            <RecipeIconButton icon="edit" label={t('card.edit')} onClick={() => setEditing(true)} disabled={editing || deleting} />
            <RecipeIconButton icon="print" label={t('card.print')} onClick={handlePrint} disabled={editing || deleting} />
            <RecipeIconButton
              icon="download"
              label={t('card.download')}
              onClick={handleDownload}
              disabled={editing || deleting}
            />
            <RecipeIconButton
              icon="remove"
              label={deleting ? t('card.deleting') : t('card.delete')}
              className="recipe-icon-button--remove"
              onClick={() => setConfirmOpen(true)}
              disabled={editing || deleting}
            />
          </div>
        </div>
        {deleteError && <p className="error-message" role="alert">{deleteError}</p>}
        {downloadError && <p className="error-message" role="alert">{downloadError}</p>}
        <p>{t('card.savedFor', { count: recipe.portions })}</p>
        {allergenText && <p className="recipe-print-allergens">{allergenText}</p>}
        {recipe.ingredients?.length > 0 && (
          <RecipeNutrition {...nutrition} ingredients={recipe.ingredients} Heading="h4" />
        )}
        <div className="saved-recipe-portions">
          <label>
            {t('card.showPortions')}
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
            {t('card.reset')}
          </button>
        </div>
        {costText && <p>{costText}</p>}
      </header>

      {editing ? (
        <>
          <RecipeEditor recipe={recipe} onCancel={closeEditor} onApply={handleApply} />
          {saving && <p className="saved-recipe-saving" role="status">{t('card.savingChanges')}</p>}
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
        title={t('card.confirmTitle')}
        message={t('card.confirmMessage', { name: recipe.name })}
        confirmLabel={t('card.delete')}
        onConfirm={handleDelete}
        onCancel={() => setConfirmOpen(false)}
      />
    </li>
  );
}

export default SavedRecipeCard;
