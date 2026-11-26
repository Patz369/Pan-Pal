import { useEffect, useId, useRef, useState } from 'react';
import { fetchProducts } from '../services/productService';
import {
  buildEditedRecipe, formatRecipeSteps, ingredientFromProduct, isValidRecipePortions,
  MAX_RECIPE_PORTIONS, replaceIngredient, scaleIngredientAmount,
} from '../services/recipeEdits';
import { splitRecipeSteps } from '../services/splitRecipeSteps';
import './RecipeEditor.css';

const PRODUCT_SEARCH_DELAY_MS = 300;
const RECIPE_UNITS = new Set(['kg', 'L', 'st']);

function IngredientPicker({ excludedArticleNumber, onSelect }) {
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
        Sök råvara i avtalslistan
        <input type="search" value={search} onChange={(event) => {
          setSearch(event.target.value);
          if (event.target.value.trim() !== query) setResult(null);
        }} onKeyDown={(event) => {
          if (event.key === 'Enter') event.preventDefault();
        }} placeholder="Namn eller artikelnummer" />
      </label>
      {query && !current && <p role="status">Söker i avtalslistan…</p>}
      {current?.error && <p role="alert">Kunde inte söka i avtalslistan. Ändra sökordet för att försöka igen.</p>}
      {current?.products?.length === 0 && <p role="status">Inga råvaror matchade sökningen.</p>}
      {current?.products?.length > 0 && (
        <label>
          Välj råvara
          <select value="" onChange={(event) => {
            const product = current.products.find(({ articleNumber }) => articleNumber === event.target.value);
            if (product) onSelect(product);
          }}>
            <option value="" disabled>Välj produkt</option>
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
    <form className="recipe-editor" aria-label="Redigera receptförslag" onSubmit={handleSubmit}>
      <h3>Redigera receptförslag</h3>
      <div className="recipe-editor-metadata">
        <label>
          Receptnamn
          <input type="text" value={name} maxLength={255} required onChange={(event) => {
            setName(event.target.value);
            setError('');
          }} />
        </label>
        <label>
          Antal portioner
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
        <small id="recipe-editor-portions-hint">Mängderna räknas om automatiskt. Se över tillagningstider och temperaturer vid behov.</small>
      </div>
      <fieldset className="recipe-editor-group">
        <legend>Ingredienser</legend>
        <ul className="recipe-editor-ingredients" role="list">
          {scaledIngredients.map((ingredient) => (
            <li key={ingredient.editorId}>
              <div className="recipe-editor-row">
                <strong>{ingredient.articleName}</strong>
                <label>
                  Mängd ({ingredient.unit})
                  <input
                    type="text"
                    inputMode="decimal"
                    value={ingredient.amount}
                    aria-label={`Mängd för ${ingredient.articleName} i ${ingredient.unit}`}
                    onChange={(event) => updateIngredient(ingredient.editorId, (current) => ({
                      ...current, amount: event.target.value, amountPortions: portions,
                    }))}
                  />
                </label>
                <div className="recipe-editor-row-actions">
                  <button
                    type="button"
                    aria-label={`Byt ut ${ingredient.articleName}`}
                    aria-expanded={ingredientPicker === ingredient.editorId}
                    onClick={() => toggleIngredientPicker(ingredient.editorId)}
                  >
                    Byt råvara
                  </button>
                  <button
                    type="button"
                    aria-label={`Ta bort ${ingredient.articleName}`}
                    disabled={ingredients.length === 1}
                    onClick={() => removeIngredient(ingredient.editorId)}
                  >
                    Ta bort
                  </button>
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
          <button type="button" aria-expanded={ingredientPicker === 'new'} onClick={() => toggleIngredientPicker('new')}>
            Lägg till råvara
          </button>
          {ingredientPicker === 'new' && <IngredientPicker onSelect={addIngredient} />}
        </div>
      </fieldset>
      <fieldset className="recipe-editor-group recipe-editor-steps" aria-describedby="recipe-editor-instructions-hint">
        <legend>Tillagningsinstruktioner</legend>
        <small id="recipe-editor-instructions-hint">Se över instruktionerna när du ändrar ingredienserna.</small>
        {steps.map(({ id, text }, index) => (
          <div className="recipe-editor-step" key={id}>
            <div className="recipe-editor-step-heading">
              <label htmlFor={`${stepFieldPrefix}-${id}`}>Steg {index + 1}</label>
              <button
                type="button"
                disabled={steps.length === 1}
                aria-label={`Ta bort steg ${index + 1}`}
                onClick={() => updateSteps((current) => current.filter((step) => step.id !== id))}
              >
                Ta bort
              </button>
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
        <button className="recipe-editor-add-step" type="button" onClick={addStep}>Lägg till steg</button>
      </fieldset>
      {error && <p className="error-message" role="alert">{error}</p>}
      <div className="recipe-editor-actions">
        <button type="button" onClick={onCancel}>Avbryt</button>
        <button type="submit">Tillämpa ändringar</button>
      </div>
    </form>
  );
}

export default RecipeEditor;
