import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { saveRecipe } from '../services/recipeService';
import RecipeIconButton from './RecipeIconButton';
import './SaveRecipe.css';

const SAVE_CONFIRMATION_MS = 3000;

function SaveRecipe({ recipe, title, children, inspirationVisit, editing, onEdit, onRegenerate }) {
  const { t } = useTranslation();
  const [status, setStatus] = useState('idle');
  const [error, setError] = useState('');
  const [celebrationVisit, setCelebrationVisit] = useState(null);
  const locked = useRef(false);
  const showCelebration = celebrationVisit !== null && inspirationVisit === celebrationVisit;
  const saved = status === 'saved';
  const saveLabel = saved ? t('save.saved') : status === 'saving' ? t('save.saving') : t('save.save');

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
      setError(t('save.error', { message: requestError.message }));
    }
  }

  return (
    <header className="recipe-save">
      <div className="recipe-card-header">
        {title}
        {recipe.name && (
          <div className="recipe-card-actions">
            {onEdit && !saved && (
              <RecipeIconButton icon="edit" label={t('save.edit')} disabled={editing || status === 'saving'}
                onClick={() => {
                  setError('');
                  onEdit();
                }} />
            )}
            <RecipeIconButton
              icon="refresh"
              label={t('save.regenerate')}
              onClick={onRegenerate}
              disabled={editing || status === 'saving'}
            />
            <RecipeIconButton
              icon="check"
              label={saveLabel}
              className={saved ? 'recipe-save-button recipe-save-button--saved' : 'recipe-save-button'}
              onClick={handleSave}
              disabled={editing || status === 'saving' || saved}
            />
          </div>
        )}
      </div>
      <div className="recipe-save-summary">
        {children}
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
      </div>
      <div className="recipe-save-status" role="status" aria-live="polite">
        {status === 'saving' && <p className="save-progress">{t('save.progress')}</p>}
        {showCelebration && <span className="visually-hidden">{t('save.celebration')}</span>}
      </div>
      {error && <p className="error-message" role="alert">{error}</p>}
    </header>
  );
}

export default SaveRecipe;
