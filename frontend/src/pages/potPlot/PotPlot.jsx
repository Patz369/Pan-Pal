import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import ConfirmDialog from '../../components/ConfirmDialog';
import AllergenSymbols from '../../components/AllergenSymbols';
import RecipeIconButton from '../../components/RecipeIconButton';
import { useAllergenCatalog } from '../../hooks/useAllergenCatalog';
import { getRecipeAllergens, groupAllergens } from '../../services/recipeAllergens';
import { fetchSavedRecipes } from '../../services/recipeService';
import { deleteWeeklyMenu, fetchWeeklyMenu, fetchWeeklyMenus, saveWeeklyMenu } from '../../services/weeklyMenuService';
import { THEMES, newMenu, recipeDragType, weekLabel, withSlot } from './calendar';
import SlotDialog from './SlotDialog';
import WeeklySheet from './WeeklySheet';
import './PotPlot.css';

function ToolButton({ label, ...props }) {
  return (
    <span className="pot-tool-button">
      <RecipeIconButton label={label} {...props} />
      <span className="pot-tool-tip" aria-hidden="true">{label}</span>
    </span>
  );
}

export default function PotPlot() {
  const { t, i18n } = useTranslation();
  const locale = i18n.language === 'en' ? 'en-GB' : 'sv-SE';
  const [menu, setMenu] = useState(() => newMenu(t('potPlot.defaultTitle')));
  const [menus, setMenus] = useState([]);
  const [menusLoading, setMenusLoading] = useState(true);
  const [listError, setListError] = useState(false);
  const [recipes, setRecipes] = useState([]);
  const [recipesLoading, setRecipesLoading] = useState(true);
  const [recipeError, setRecipeError] = useState(false);
  const [query, setQuery] = useState('');
  const [selectedRecipe, setSelectedRecipe] = useState(null);
  const [dragging, setDragging] = useState(false);
  const [target, setTarget] = useState(null);
  const [editor, setEditor] = useState(null);
  const [confirmation, setConfirmation] = useState(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState(null);
  const sheetRef = useRef(null);
  const allergenCatalog = useAllergenCatalog(recipes.length > 0);
  const recipesById = new Map(recipes.map((recipe) => [recipe.id, recipe]));

  useEffect(() => {
    let active = true;
    fetchWeeklyMenus().then((data) => { if (active) setMenus(data); })
      .catch(() => { if (active) setListError(true); })
      .finally(() => { if (active) setMenusLoading(false); });
    fetchSavedRecipes().then((data) => { if (active) setRecipes(data); })
      .catch(() => { if (active) setRecipeError(true); })
      .finally(() => { if (active) setRecipesLoading(false); });
    return () => { active = false; };
  }, []);

  function labelsFor(id, missing) {
    if (id == null) return [];
    const recipe = recipesById.get(id);
    if (recipesLoading || (recipe?.ingredients?.length && allergenCatalog === null)) return [];
    if (missing || !recipe?.ingredients?.length) return groupAllergens([undefined]);
    return getRecipeAllergens(recipe.ingredients, allergenCatalog).summary;
  }

  function changeMenu(changes) {
    setMenu((current) => ({ ...current, ...changes }));
    setNotice(null);
  }

  function closeSlotDialog() {
    if (editor) {
      const { dayOfWeek, mealType } = editor.slot;
      requestAnimationFrame(() => {
        sheetRef.current?.querySelector(`[data-day="${dayOfWeek}"][data-meal="${mealType}"]`)?.focus();
      });
    }
    setEditor(null);
  }

  function setSlot(slot, content) {
    setMenu((current) => withSlot(current, slot, content));
    closeSlotDialog();
    setTarget(null);
    setSelectedRecipe(null);
    setNotice(null);
  }

  function linkRecipe(slot, recipe) {
    if (!recipe) return;
    const keepText = slot.recipeId === recipe.id;
    setSlot(slot, {
      recipeId: recipe.id,
      displayName: keepText ? slot.displayName : recipe.name,
      description: keepText ? slot.description : '',
    });
  }

  function editSlot(slot, mode) {
    setEditor({ slot, mode });
    setTarget(null);
  }

  function selectSlot(slot) {
    if (selectedRecipe !== null) {
      linkRecipe(slot, recipesById.get(selectedRecipe));
    } else if (slot.recipeId != null || slot.customText) {
      editSlot(slot, slot.recipeId != null ? 'recipe' : 'text');
    } else {
      setTarget(target?.dayOfWeek === slot.dayOfWeek && target?.mealType === slot.mealType ? null : slot);
    }
  }

  async function run(operation, errorKey) {
    setNotice(null);
    setBusy(true);
    try {
      await operation();
    } catch (error) {
      setNotice({ key: errorKey, failed: true, detail: error.weeklyMenuError ? error.message : '' });
    } finally {
      setBusy(false);
    }
  }

  function openMenu(value) {
    setEditor(null);
    setTarget(null);
    setSelectedRecipe(null);
    setNotice(null);
    if (value === 'new') {
      setMenu(newMenu(t('potPlot.defaultTitle')));
      return;
    }
    void run(async () => setMenu(await fetchWeeklyMenu(value)), 'open');
  }

  function save() {
    if (!menu.name.trim()) {
      setNotice({ key: 'required' });
      sheetRef.current.querySelector('.pot-title-input').focus();
      return;
    }
    setTarget(null);
    void run(async () => {
      const saved = await saveWeeklyMenu(menu);
      setMenu(saved);
      setMenus((current) => [saved, ...current.filter(({ id }) => id !== saved.id)]
        .sort((a, b) => b.weekStartDate.localeCompare(a.weekStartDate)));
      setNotice({ key: 'saved' });
    }, 'save');
  }

  function remove() {
    setConfirmation(null);
    void run(async () => {
      await deleteWeeklyMenu(menu.id);
      setMenus((current) => current.filter(({ id }) => id !== menu.id));
      setMenu(newMenu(t('potPlot.defaultTitle')));
      setSelectedRecipe(null);
      setTarget(null);
      setNotice({ key: 'deleted' });
    }, 'remove');
  }

  function download() {
    void run(async () => {
      const { downloadWeeklyMenu } = await import('./downloadWeeklyMenu');
      await downloadWeeklyMenu(sheetRef.current, menu.name.trim() || t('potPlot.defaultTitle'));
    }, 'download');
  }

  const filteredRecipes = recipes.filter(({ name }) =>
    name.toLocaleLowerCase(locale).includes(query.trim().toLocaleLowerCase(locale)));

  return (
    <section className="pot-plot" aria-label="Pot Plot" onKeyDown={(event) => {
      if (event.key === 'Escape' && !editor) {
        setTarget(null);
        setSelectedRecipe(null);
      }
    }}>
      <div className="pot-toolbar">
        <select aria-label={t('potPlot.open')} value="" disabled={busy} onChange={(event) => openMenu(event.target.value)}>
          <option value="" disabled>{menusLoading ? t('potPlot.loading') : t('potPlot.open')}</option>
          {menus.map(({ id, name, weekStartDate }) => (
            <option value={id} key={id}>{id === menu.id ? '✓ ' : ''}{name} · {weekLabel(weekStartDate, locale)}</option>
          ))}
          <option value="new">＋ {t('potPlot.new')}</option>
        </select>
        <select aria-label={t('potPlot.theme')} value={menu.theme} disabled={busy}
          onChange={(event) => changeMenu({ theme: event.target.value })}>
          {THEMES.map((theme) => (
            <option key={theme} value={theme}>{t('potPlot.themeValue', { theme: t(`potPlot.themes.${theme}`) })}</option>
          ))}
        </select>
        <div className="pot-tools">
          <ToolButton icon="save" label={t('potPlot.save')} onClick={save} disabled={busy} />
          <ToolButton icon="print" label={t('potPlot.print')} onClick={() => window.print()} disabled={busy} />
          <ToolButton icon="download" label={t('potPlot.download')} onClick={download} disabled={busy} />
          <ToolButton icon="remove" className="recipe-icon-button--remove" label={t('potPlot.remove')}
            onClick={() => setConfirmation(menu.id)} disabled={busy || menu.id == null} />
        </div>
      </div>
      {listError && <p className="pot-message pot-error" role="alert">{t('potPlot.errors.list')}</p>}
      {busy && <p className="pot-message" role="status">{t('potPlot.working')}</p>}
      {notice && <p className={`pot-message${notice.failed || notice.key === 'required' ? ' pot-error' : ''}`}
        role={notice.failed || notice.key === 'required' ? 'alert' : 'status'}>
        {notice.failed ? [t(`potPlot.errors.${notice.key}`), notice.detail].filter(Boolean).join(' ')
          : t(`potPlot.messages.${notice.key}`)}
      </p>}

      <fieldset className="pot-workspace" disabled={busy} aria-label={t('potPlot.sheet')}>
        <aside className="pot-recipes" aria-label={t('potPlot.recipes')}>
          <label className="pot-search">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" aria-hidden="true">
              <circle cx="10" cy="10" r="6" /><path d="m15 15 5 5" />
            </svg>
            <input type="search" aria-label={t('potPlot.search')} placeholder={t('potPlot.search')}
              value={query} onChange={(event) => setQuery(event.target.value)} />
          </label>
          {recipesLoading && <p role="status">{t('potPlot.loading')}</p>}
          {recipeError && <p role="alert">{t('potPlot.errors.recipes')}</p>}
          {!recipeError && !recipesLoading && filteredRecipes.length === 0 && <p>{t('potPlot.noRecipes')}</p>}
          {selectedRecipe !== null && <p className="pot-pick-hint" role="status">{t('potPlot.selectSlot')}</p>}
          <ul>
            {filteredRecipes.map((recipe) => (
              <li key={recipe.id} className="pot-recipe-card" data-selected={selectedRecipe === recipe.id} draggable
                onDragStart={(event) => {
                  event.dataTransfer.setData(recipeDragType, String(recipe.id));
                  event.dataTransfer.effectAllowed = 'copy';
                  setDragging(true);
                  setTarget(null);
                }}
                onDragEnd={() => setDragging(false)}>
                <button type="button" className="pot-recipe-choice" aria-pressed={selectedRecipe === recipe.id}
                  onClick={() => {
                    setTarget(null);
                    setSelectedRecipe(selectedRecipe === recipe.id ? null : recipe.id);
                  }}><strong>{recipe.name}</strong><span aria-hidden="true" className="pot-drag-handle">⠿</span></button>
                <AllergenSymbols symbols={labelsFor(recipe.id)} label={t('potPlot.linkedLabels')} />
              </li>
            ))}
          </ul>
        </aside>
        <WeeklySheet sheetRef={sheetRef} menu={menu} labelsFor={labelsFor} target={target}
          dragging={dragging} picking={selectedRecipe !== null} onChange={changeMenu} onSelect={selectSlot}
          onDrop={(slot, id) => { linkRecipe(slot, recipesById.get(Number(id))); setDragging(false); }} onEdit={editSlot} />
      </fieldset>
      {editor && <SlotDialog key={editor.mode} slot={editor.slot} mode={editor.mode} recipes={recipes}
        recipeError={recipeError} loading={recipesLoading} onClose={closeSlotDialog}
        onEdit={(mode) => editSlot(editor.slot, mode)} onPick={(recipe) => linkRecipe(editor.slot, recipe)}
        onSave={(content) => setSlot(editor.slot, content)} />}
      <ConfirmDialog open={confirmation !== null} title={t('potPlot.confirmTitle')}
        message={t('potPlot.keepRecipes')} cancelLabel={t('potPlot.cancel')} confirmLabel={t('potPlot.delete')}
        onCancel={() => setConfirmation(null)} onConfirm={remove} />
    </section>
  );
}
