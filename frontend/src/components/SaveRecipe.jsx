import { useEffect, useRef, useState } from 'react';
import { saveRecipe } from '../services/recipeService';
import './SaveRecipe.css';

const SAVE_CONFIRMATION_MS = 3000;

function SaveRecipe({ recipe, children, inspirationVisit, editing, onEdit }) {
  const [status, setStatus] = useState('idle');
  const [error, setError] = useState('');
  const [celebrationVisit, setCelebrationVisit] = useState(null);
  const locked = useRef(false);
  const showCelebration = celebrationVisit !== null && inspirationVisit === celebrationVisit;

  useEffect(() => {
    if (!showCelebration) return;
    const timeout = setTimeout(() => setCelebrationVisit(null), SAVE_CONFIRMATION_MS);
    return () => clearTimeout(timeout);
  }, [showCelebration]);

  async function handleSave() {
    if (locked.current || editing) return;
    locked.current = true;
    setStatus('saving');
    setError('');
    try {
      await saveRecipe(recipe);
      setCelebrationVisit(inspirationVisit);
      setStatus('saved');
    } catch (requestError) {
      locked.current = false;
      setStatus('error');
      setError(`Kunde inte spara receptet: ${requestError.message} Försök igen.`);
    }
  }

  return (
    <header className="recipe-save">
      <div className="recipe-card-header">
        {children}
        {recipe.name && (
          <div className="recipe-card-actions">
            {onEdit && status !== 'saved' && (
              <button type="button" className="recipe-edit-button" disabled={editing || status === 'saving'}
                onClick={() => {
                  setError('');
                  onEdit();
                }}>
                Redigera
              </button>
            )}
            <button type="button" onClick={handleSave} disabled={editing || status === 'saving' || status === 'saved'}>
              {status === 'saving' ? 'Sparar…' : status === 'saved' ? 'Sparat' : 'Spara recept'}
            </button>
          </div>
        )}
      </div>
      <div className="recipe-save-status" role="status" aria-live="polite">
        {status === 'saving' && <p className="save-progress">Sparar receptet…</p>}
        {showCelebration && (
          <div className="save-celebration" aria-hidden="true">
            <img
              className="save-pot-lid"
              src="/pot-patrol-polismossa.png"
              alt=""
            />
            <span className="save-pot-vegetable save-pot-carrot">🥕</span>
            <span className="save-pot-vegetable save-pot-tomato">🍅</span>
            <span className="save-pot-vegetable save-pot-broccoli">🥦</span>
            <img className="save-pot-body" src="/pot-patrol-polismossa.png" alt="" />
            <span className="save-pot-tongue" />
          </div>
        )}
        {showCelebration && <span className="visually-hidden">Recept sparat!</span>}
      </div>
      {error && <p className="error-message" role="alert">{error}</p>}
    </header>
  );
}

export default SaveRecipe;
