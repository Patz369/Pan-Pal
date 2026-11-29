import { useEffect, useId, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import AllergenIcon from '../../components/AllergenIcon';
import PotIcon from './PotIcon';

export default function SlotDialog({ slot, mode, recipes, recipeError, loading, onClose, onPick, onSave, onEdit }) {
  const { t, i18n } = useTranslation();
  const ref = useRef(null);
  const headingId = useId();
  const [name, setName] = useState(slot.displayName ?? '');
  const [description, setDescription] = useState(slot.description ?? '');
  const [customText, setCustomText] = useState(slot.customText ?? '');
  const [query, setQuery] = useState('');
  const currentRecipe = recipes.find(({ id }) => id === slot.recipeId);
  const hasContent = slot.recipeId != null || Boolean(slot.customText);
  const filtered = recipes.filter(({ name }) =>
    name.toLocaleLowerCase(i18n.language).includes(query.trim().toLocaleLowerCase(i18n.language)));

  useEffect(() => {
    const dialog = ref.current;
    dialog.showModal();
    return () => dialog.close();
  }, []);

  return (
    <dialog className="pot-dialog" ref={ref} aria-labelledby={headingId}
      onCancel={(event) => { event.preventDefault(); onClose(); }}>
      <button type="button" className="pot-dialog-close" aria-label={t('potPlot.close')}
        onClick={onClose}><PotIcon icon="close" /></button>
      <h2 id={headingId}>
        <PotIcon icon={mode === 'pick' ? 'list' : 'meal'} />
        {t(mode === 'pick' ? 'potPlot.dialog.pick' : 'potPlot.dialog.edit')}
      </h2>
      {mode === 'pick' ? (
        <>
          <input type="search" aria-label={t('potPlot.search')} placeholder={t('potPlot.search')}
            value={query} onChange={(event) => setQuery(event.target.value)} autoFocus />
          {recipeError && <p role="alert">{t('potPlot.errors.recipes')}</p>}
          {loading && <p role="status">{t('potPlot.loading')}</p>}
          {!recipeError && !loading && filtered.length === 0 && <p>{t('potPlot.noRecipes')}</p>}
          <ul className="pot-picker">
            {filtered.map((recipe) => (
              <li key={recipe.id}><button type="button" onClick={() => onPick(recipe)}>{recipe.name}</button></li>
            ))}
          </ul>
        </>
      ) : (
        <form onSubmit={(event) => {
          event.preventDefault();
          onSave(mode === 'text' ? { customText }
            : { recipeId: slot.recipeId, recipeMissing: slot.recipeMissing, displayName: name, description });
        }}>
          {mode === 'recipe' && (
            <>
              <p className="pot-linked-recipe">
                <PotIcon icon="link" />
                {slot.recipeMissing ? t('potPlot.missing') : (
                  <><span className="visually-hidden">{t('potPlot.linkedRecipe')}</span>{currentRecipe?.name ?? slot.displayName}</>
                )}
              </p>
              <label>{t('potPlot.displayName')}
                <input value={name} maxLength={255} onChange={(event) => setName(event.target.value)} autoFocus />
              </label>
              <label>{t('potPlot.description')}
                <textarea value={description} maxLength={255} rows={3}
                  onChange={(event) => setDescription(event.target.value)} />
              </label>
              <p className="pot-dialog-hint"><AllergenIcon icon="info" />{t('potPlot.linkedLabels')}</p>
              <div className="pot-dialog-actions pot-dialog-actions--secondary">
                <button type="button" onClick={() => onEdit('pick')}>{t('potPlot.replaceRecipe')}</button>
                <button type="button" onClick={() => onEdit('text')}>{t('potPlot.writeText')}</button>
              </div>
            </>
          )}
          {mode === 'text' && (
            <>
              <label>{t('potPlot.customText')}
                <textarea value={customText} maxLength={255} rows={3}
                  onChange={(event) => setCustomText(event.target.value)} autoFocus />
              </label>
              <div className="pot-dialog-actions pot-dialog-actions--secondary">
                {['leftovers', 'closed'].map((preset) => (
                  <button type="button" key={preset} onClick={() => setCustomText(t(`potPlot.${preset}`))}>
                    {t(`potPlot.${preset}`)}
                  </button>
                ))}
                <button type="button" onClick={() => onEdit('pick')}>{t('potPlot.chooseRecipe')}</button>
              </div>
              <p className="pot-dialog-hint"><AllergenIcon icon="info" />{t('potPlot.noCustomLabels')}</p>
            </>
          )}
          <div className="pot-dialog-actions pot-dialog-actions--footer">
            <button className="pot-primary" type="submit"><PotIcon icon="check" />{t('potPlot.saveSlot')}</button>
            {hasContent && (
              <button type="button" onClick={() => onSave({})}>
                <PotIcon icon="remove" />{t('potPlot.clearSlot')}
              </button>
            )}
          </div>
        </form>
      )}
    </dialog>
  );
}
