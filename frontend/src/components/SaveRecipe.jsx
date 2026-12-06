import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { saveRecipe } from '../services/recipeService';
import { ProduceCrate } from './RecipeFeedback';
import RecipeIconButton from './RecipeIconButton';
import './SaveRecipe.css';

const SAVE_CONFIRMATION_MS = 3000;

function SaveRecipe({ recipe, title, applied, inspirationVisit, editing, onEdit, onRegenerate }) {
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
              <RecipeIconButton showLabel icon="edit" label={t('save.edit')} disabled={editing || status === 'saving'}
                onClick={() => {
                  setError('');
                  setStatus('idle');
                  onEdit();
                }} />
            )}
            <RecipeIconButton showLabel
              icon="refresh"
              label={t('save.regenerate')}
              onClick={onRegenerate}
              disabled={editing || status === 'saving'}
            />
            <RecipeIconButton showLabel
              icon={saved ? "check" : "bookmark"}
              label={saveLabel}
              className={saved ? 'recipe-save-button recipe-save-button--saved' : 'recipe-save-button'}
              onClick={handleSave}
              disabled={editing || status === 'saving' || saved}
            />
          </div>
        )}
      </div>
      <ProduceCrate pending={status === 'saving'} message={
        status === 'saving' ? t('save.progress') : showCelebration ? t('save.saved')
          : applied && status === 'idle' ? t('panPal.applied') : ''
      } />
      {error && <p className="error-message" role="alert">{error}</p>}
    </header>
  );
}

export default SaveRecipe;
