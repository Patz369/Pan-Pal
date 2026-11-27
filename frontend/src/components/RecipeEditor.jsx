import { useEffect, useId, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { fetchProducts } from '../services/productService';
import {
  buildEditedRecipe, formatRecipeSteps, ingredientFromProduct, isValidRecipePortions,
  MAX_RECIPE_PORTIONS, replaceIngredient, scaleIngredientAmount,
} from '../services/recipeEdits';
import { splitRecipeSteps } from '../services/splitRecipeSteps';
import RecipeIconButton from './RecipeIconButton';
import './RecipeEditor.css';

const PRODUCT_SEARCH_DELAY_MS = 300;
const RECIPE_UNITS = new Set(['kg', 'L', 'st']);

function IngredientPicker({ excludedArticleNumber, onSelect }) {
  const { t } = useTranslation();
  const [search, setSearch] = useState('');
  const [result, setResult] = useState(null);
  const query = search.trim();
  const current = result?.query === query ? result : null;

  useEffect(() => {
    if (!query) return;
    let active = true;
    const timer = setTimeout(() => {
      fetchProducts(query)
        .then((products) => {
          if (active) {
            setResult({
              query,
              products: products.filter((product) =>
                product.articleNumber !== excludedArticleNumber
                && RECIPE_UNITS.has(product.unit)
                && product.allergens?.status !== 'NOT_FOOD'
              ),
            });
          }
        })
        .catch(() => {
          if (active) setResult({ query, error: true });
        });
    }, PRODUCT_SEARCH_DELAY_MS);

    return () => {
      active = false;
      clearTimeout(timer);
    };
  }, [excludedArticleNumber, query]);

  return (
    <div className="recipe-editor-picker">
      <label>
        {t('editor.picker.search')}
        <input type="search" value={search} onChange={(event) => {
          setSearch(event.target.value);
          if (event.target.value.trim() !== query) setResult(null);
        }} onKeyDown={(event) => {
          if (event.key === 'Enter') event.preventDefault();
        }} placeholder={t('editor.picker.placeholder')} />
      </label>
      {query && !current && <p role="status">{t('editor.picker.searching')}</p>}
      {current?.error && <p role="alert">{t('editor.picker.error')}</p>}
      {current?.products?.length === 0 && <p role="status">{t('editor.picker.noMatches')}</p>}
      {current?.products?.length > 0 && (
        <label>
          {t('editor.picker.choose')}
          <select value="" onChange={(event) => {
            const product = current.products.find(({ articleNumber }) => articleNumber === event.target.value);
            if (product) onSelect(product);
          }}>
            <option value="" disabled>{t('editor.picker.chooseProduct')}</option>
            {current.products.map(({ articleNumber, articleName, unit }) => (
              <option key={articleNumber} value={articleNumber}>{articleName} · {articleNumber} ({unit})</option>
            ))}
          </select>
        </label>
      )}
    </div>
  );
}

function RecipeEditor({ recipe, onApply, onCancel }) {
  const { t } = useTranslation();
  const [name, setName] = useState(recipe.name);
  const [portionInput, setPortionInput] = useState(String(recipe.portions));
  const requestedPortions = Number(portionInput);
  const portions = isValidRecipePortions(requestedPortions) ? requestedPortions : recipe.portions;
  const [ingredients, setIngredients] = useState(() =>
    recipe.ingredients.map((ingredient, editorId) => ({ ...ingredient, editorId, amountPortions: recipe.portions }))
  );
  const nextIngredientId = useRef(recipe.ingredients.length);
  const [editedSteps, setEditedSteps] = useState(null);
  const [ingredientPicker, setIngredientPicker] = useState(null);
  const [error, setError] = useState('');
  const originalInstructions = recipe.instructions ?? '';
  const [originalSteps] = useState(() => {
    const texts = splitRecipeSteps(originalInstructions);
    return (texts.length ? texts : ['']).map((text, id) => ({ id, text }));
  });
  const nextStepId = useRef(originalSteps.length);
  const stepFieldPrefix = useId();
  const steps = editedSteps ?? originalSteps;
  const scaledIngredients = ingredients.map((ingredient) => ({
    ...ingredient,
    amount: scaleIngredientAmount(ingredient.amount, ingredient.amountPortions, portions),
  }));

  function updateSteps(update) {
    setEditedSteps((current) => update(current ?? originalSteps));
    setError('');
  }

  function addStep() {
    const id = nextStepId.current++;
    updateSteps((current) => [...current, { id, text: '' }]);
  }

  function updateIngredient(editorId, update) {
    setIngredients((current) => current.map((ingredient) =>
      ingredient.editorId === editorId ? { ...ingredient, ...update(ingredient) } : ingredient
    ));
    setError('');
  }

  function toggleIngredientPicker(row) {
    setIngredientPicker((current) => current === row ? null : row);
  }

  function addIngredient(product) {
    const ingredient = {
      ...ingredientFromProduct(product), editorId: nextIngredientId.current++, amountPortions: portions,
    };
    setIngredients((current) => [...current, ingredient]);
    setIngredientPicker(null);
    setError('');
  }

  function removeIngredient(editorId) {
    setIngredients((current) => current.length > 1
      ? current.filter((ingredient) => ingredient.editorId !== editorId)
      : current);
    setIngredientPicker((current) => current === editorId ? null : current);
    setError('');
  }

  function handleSubmit(event) {
    event.preventDefault();
    try {
      const instructions = editedSteps ? formatRecipeSteps(editedSteps.map(({ text }) => text)) : originalInstructions;
      onApply(buildEditedRecipe({ ...recipe, name, portions: requestedPortions }, scaledIngredients, instructions));
    } catch (invalidRecipe) {
      setError(invalidRecipe.message);
    }
  }

  return (
    <form className="recipe-editor" aria-label={t('editor.formLabel')} onSubmit={handleSubmit}>
      <h3>{t('editor.formLabel')}</h3>
      <div className="recipe-editor-metadata">
        <label>
          {t('editor.name')}
          <input type="text" value={name} maxLength={255} required onChange={(event) => {
            setName(event.target.value);
            setError('');
          }} />
        </label>
        <label>
          {t('editor.portions')}
          <input
            type="number"
            min={1}
            max={MAX_RECIPE_PORTIONS}
            step={1}
            required
            value={portionInput}
            aria-describedby="recipe-editor-portions-hint"
            onChange={(event) => {
              setPortionInput(event.target.value);
              setError('');
            }}
          />
        </label>
        <small id="recipe-editor-portions-hint">{t('editor.portionsHint')}</small>
      </div>
      <fieldset className="recipe-editor-group">
        <legend>{t('editor.ingredients')}</legend>
        <ul className="recipe-editor-ingredients" role="list">
          {scaledIngredients.map((ingredient) => (
            <li key={ingredient.editorId}>
              <div className="recipe-editor-row">
                <strong>{ingredient.articleName}</strong>
                <label>
                  {t('editor.amount', { unit: ingredient.unit })}
                  <input
                    type="text"
                    inputMode="decimal"
                    value={ingredient.amount}
                    aria-label={t('editor.amountLabel', { name: ingredient.articleName, unit: ingredient.unit })}
                    onChange={(event) => updateIngredient(ingredient.editorId, (current) => ({
                      ...current, amount: event.target.value, amountPortions: portions,
                    }))}
                  />
                </label>
                <div className="recipe-editor-row-actions">
                  <RecipeIconButton
                    icon="swap"
                    label={t('editor.replace')}
                    aria-label={t('editor.replaceLabel', { name: ingredient.articleName })}
                    aria-expanded={ingredientPicker === ingredient.editorId}
                    onClick={() => toggleIngredientPicker(ingredient.editorId)}
                  />
                  <RecipeIconButton
                    icon="remove"
                    label={t('editor.remove')}
                    className="recipe-icon-button--remove"
                    aria-label={t('editor.removeLabel', { name: ingredient.articleName })}
                    disabled={ingredients.length === 1}
                    onClick={() => removeIngredient(ingredient.editorId)}
                  />
                </div>
              </div>
              {ingredientPicker === ingredient.editorId && (
                <IngredientPicker excludedArticleNumber={ingredient.articleNumber} onSelect={(product) => {
                  updateIngredient(ingredient.editorId, (current) => replaceIngredient(current, product));
                  setIngredientPicker(null);
                }} />
              )}
            </li>
          ))}
        </ul>
        <div>
          <RecipeIconButton
            icon="add"
            label={t('editor.addIngredient')}
            aria-expanded={ingredientPicker === 'new'}
            onClick={() => toggleIngredientPicker('new')}
          />
          {ingredientPicker === 'new' && <IngredientPicker onSelect={addIngredient} />}
        </div>
      </fieldset>
      <fieldset className="recipe-editor-group recipe-editor-steps" aria-describedby="recipe-editor-instructions-hint">
        <legend>{t('editor.instructions')}</legend>
        <small id="recipe-editor-instructions-hint">{t('editor.instructionsHint')}</small>
        {steps.map(({ id, text }, index) => (
          <div className="recipe-editor-step" key={id}>
            <div className="recipe-editor-step-heading">
              <label htmlFor={`${stepFieldPrefix}-${id}`}>{t('editor.step', { number: index + 1 })}</label>
              <RecipeIconButton
                icon="remove"
                label={t('editor.remove')}
                className="recipe-icon-button--remove"
                disabled={steps.length === 1}
                aria-label={t('editor.removeStep', { number: index + 1 })}
                onClick={() => updateSteps((current) => current.filter((step) => step.id !== id))}
              />
            </div>
            <textarea
              id={`${stepFieldPrefix}-${id}`}
              rows={2}
              maxLength={5000}
              value={text}
              onChange={(event) => {
                const value = event.target.value;
                updateSteps((current) => current.map((step) => step.id === id ? { ...step, text: value } : step));
              }}
            />
          </div>
        ))}
        <RecipeIconButton icon="add" label={t('editor.addStep')} className="recipe-editor-add-step" onClick={addStep} />
      </fieldset>
      {error && <p className="error-message" role="alert">{error}</p>}
      <div className="recipe-editor-actions">
        <button type="button" onClick={onCancel}>{t('editor.cancel')}</button>
        <button type="submit">{t('editor.apply')}</button>
      </div>
    </form>
  );
}

export default RecipeEditor;
