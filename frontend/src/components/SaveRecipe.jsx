import { useRef, useState } from 'react';
import { saveRecipe } from '../services/recipeService';
import './SaveRecipe.css';

function SaveRecipe({ recipe }) {
  const [status, setStatus] = useState('idle');
  const [error, setError] = useState('');
  const locked = useRef(false);

  async function handleSave() {
    if (locked.current) return;
    locked.current = true;
    setStatus('saving');
    setError('');
    try {
      await saveRecipe(recipe);
      setStatus('saved');
    } catch (requestError) {
      locked.current = false;
      setStatus('error');
      setError(`Kunde inte spara receptet: ${requestError.message} Försök igen.`);
    }
  }

  return (
    <div className="recipe-save">
      <button type="button" onClick={handleSave} disabled={status === 'saving' || status === 'saved'}>
        {status === 'saving' ? 'Sparar…' : status === 'saved' ? 'Sparat' : 'Spara recept'}
      </button>
      <div role="status" aria-live="polite">
        {status === 'saving' && <p className="save-progress">Sparar receptet…</p>}
        {status === 'saved' && (
          <>
            <div className="save-celebration" aria-hidden="true">
              <img className="save-pot-lid" src="/pot-patrol-polismossa.png" alt="" />
              <span className="save-pot-vegetable save-pot-carrot">🥕</span>
              <span className="save-pot-vegetable save-pot-tomato">🍅</span>
              <span className="save-pot-vegetable save-pot-broccoli">🥦</span>
              <img className="save-pot-body" src="/pot-patrol-polismossa.png" alt="" />
              <span className="save-pot-tongue" />
            </div>
            <p className="save-confirmation">✓ Recept sparat!</p>
          </>
        )}
      </div>
      {error && <p className="error-message" role="alert">{error}</p>}
    </div>
  );
}

export default SaveRecipe;
