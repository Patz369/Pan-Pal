import { useEffect, useId, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import AllergenSymbols from '../../components/AllergenSymbols';
import { ExportAllergenLegend, ExportAllergenSymbols } from './ExportAllergens';
import PaperOrnament, { PaperAccent, PaperNoteIllustration } from './PaperOrnament';
import PotIcon from './PotIcon';
import { ThemeHeadingArt, ThemeNoteArt, ThemeWeek } from './ThemeWeek';
import WeekPicker from './WeekPicker';
import { DAYS, ILLUSTRATED_THEMES, MEALS, getSlot, recipeDragType, weekLabel } from './calendar';
import './WeeklyThemes.css';

function Slot({ as: Cell = 'td', showMealLabel, slot, labels, target, picking, dragging, onSelect, onDrop, onEdit }) {
  const { t } = useTranslation();
  const { dayOfWeek, mealType, recipeId, customText, displayName, description, recipeMissing } = slot;
  const name = recipeId != null ? displayName : customText;
  const empty = recipeId == null && !customText;
  const position = `${t(`potPlot.days.${dayOfWeek}`)}, ${t(`potPlot.meals.${mealType}`)}`;
  const open = target?.dayOfWeek === dayOfWeek && target?.mealType === mealType;
  const optionsId = useId();
  const optionsRef = useRef(null);
  const triggerRef = useRef(null);

  useEffect(() => {
    if (open && !picking) optionsRef.current?.querySelector('button')?.focus();
  }, [open, picking]);

  return (
    <Cell className="pot-slot" data-empty={empty} data-droppable={dragging || picking}
      onDragOver={(event) => {
        if (!event.dataTransfer.types.includes(recipeDragType)) return;
        event.preventDefault();
        event.dataTransfer.dropEffect = 'copy';
        event.currentTarget.classList.add('pot-drop-active');
      }}
      onDragLeave={(event) => {
        if (!event.currentTarget.contains(event.relatedTarget)) event.currentTarget.classList.remove('pot-drop-active');
      }}
      onDrop={(event) => {
        const id = event.dataTransfer.getData(recipeDragType);
        if (!id) return;
        event.preventDefault();
        event.currentTarget.classList.remove('pot-drop-active');
        onDrop(slot, id);
      }}>
      {showMealLabel && <div className="pot-meal-label">{t(`potPlot.meals.${mealType}`)}</div>}
      <button type="button" className="pot-slot-edit pot-screen-only" ref={triggerRef}
        data-day={dayOfWeek} data-meal={mealType}
        aria-label={empty ? t('potPlot.addTo', { position }) : t('potPlot.editIn', { position, name })}
        aria-expanded={empty ? open : undefined}
        aria-controls={open && !picking ? optionsId : undefined}
        onClick={() => onSelect(slot)}>
        {empty ? (
          <span className="pot-slot-plus" aria-hidden="true"><span><PotIcon icon="plus" /></span></span>
        ) : (
          <>
            <strong>{name}</strong>
            {description && <em>{description}</em>}
            {recipeMissing && <span className="pot-missing"><span aria-hidden="true">⚠ </span>{t('potPlot.missing')}</span>}
          </>
        )}
      </button>
      <div className="pot-export-only pot-slot-copy">
        <strong>{name}</strong>
        {description && <em>{description}</em>}
        {recipeMissing && <span className="pot-missing">{t('potPlot.missing')}</span>}
        <ExportAllergenSymbols symbols={labels} />
      </div>
      {labels.length > 0 && (
        <div className="pot-slot-allergens pot-screen-only">
          <AllergenSymbols symbols={labels} label={t('potPlot.linkedLabels')} />
        </div>
      )}
      {recipeMissing && (
        <button type="button" className="pot-replace-missing pot-screen-only"
          onClick={() => onEdit(slot, 'pick')}>{t('potPlot.replaceRecipe')}</button>
      )}
      {open && !picking && (
        <div className="pot-slot-options pot-screen-only" id={optionsId} ref={optionsRef}
          onKeyDown={(event) => {
            if (event.key === 'Escape') triggerRef.current?.focus();
          }}>
          <button type="button" onClick={() => onEdit(slot, 'pick')}>
            <PotIcon icon="list" />{t('potPlot.chooseRecipe')}
          </button>
          <button type="button" onClick={() => onEdit(slot, 'text')}>
            <PotIcon icon="edit" />{t('potPlot.writeText')}
          </button>
        </div>
      )}
    </Cell>
  );
}

export default function WeeklySheet({
  sheetRef, menu, labelsFor, onChange, onSelect, onDrop, onEdit, target, picking, dragging,
}) {
  const { t, i18n } = useTranslation();
  const locale = i18n.language === 'en' ? 'en-GB' : 'sv-SE';
  const illustrated = ILLUSTRATED_THEMES.includes(menu.theme);
  const rows = DAYS.map((day) => ({
    day,
    meals: MEALS.map((meal) => {
      const slot = getSlot(menu, day, meal);
      return { slot, labels: labelsFor(slot.recipeId, slot.recipeMissing) };
    }),
  }));
  const slotProps = { target, dragging, picking, onSelect, onDrop, onEdit };

  return (
    <article className={`pot-sheet${illustrated ? ' pot-illustrated-sheet' : ''}`}
      data-menu-theme={menu.theme} ref={sheetRef} aria-label={t('potPlot.sheet')}>
      {!illustrated && <PaperOrnament theme={menu.theme} />}
      <header className="pot-sheet-heading">
        {illustrated ? <ThemeHeadingArt theme={menu.theme} /> : (
          <div className="pot-paper-brand">
            <svg className="pot-paper-art" viewBox="0 0 36 28" fill="none" stroke="currentColor"
              strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <path d="M7 11h22l-1.8 10.5Q26.5 25 23 25H13q-3.5 0-4.2-3.5Z" fill="currentColor" fillOpacity=".12" />
              <path d="M7 12H4a2 2 0 0 0 0 4h4m21-4h3a2 2 0 0 1 0 4h-4M5 11h26M7 10q2-5 11-5t11 5M15.5 5V3h5v2M12 16l.55 5" />
            </svg>
            <span>Pot Patrol</span>
          </div>
        )}
        <h2>
          <span className="pot-title-editor pot-screen-only">
            <span className="pot-title-sizer" aria-hidden="true">{menu.name || t('potPlot.defaultTitle')}</span>
            <textarea rows={1} className="pot-title-input" required maxLength={255}
              value={menu.name} aria-label={t('potPlot.title')} placeholder={t('potPlot.defaultTitle')}
              onChange={(event) => onChange({ name: event.target.value.replace(/[\r\n]/g, '') })} />
          </span>
          <span className="pot-export-only">{menu.name || t('potPlot.defaultTitle')}</span>
        </h2>
        {!illustrated && <PaperAccent theme={menu.theme} />}
        <WeekPicker weekStartDate={menu.weekStartDate} locale={locale}
          onApply={(weekStartDate) => onChange({ weekStartDate })} />
        <div className="pot-date pot-export-only">{weekLabel(menu.weekStartDate, locale)}</div>
      </header>

      {illustrated ? (
        <ThemeWeek theme={menu.theme} rows={rows} renderSlot={(meal, showMealLabel) => (
          <Slot key={meal.slot.mealType} as="div" showMealLabel={showMealLabel} {...meal} {...slotProps} />
        )} />
      ) : (
        <table className="pot-week-table" aria-label={t('potPlot.sheet')}>
          <colgroup><col className="pot-day-column" /><col /><col /></colgroup>
          <thead>
            <tr><td aria-hidden="true" />{MEALS.map((meal) => (
              <th scope="col" key={meal}><span>{t(`potPlot.meals.${meal}`)}</span></th>
            ))}</tr>
          </thead>
          <tbody>
            {rows.map(({ day, meals }) => (
              <tr key={day}>
                <th scope="row"><span className="pot-day-marker">{t(`potPlot.days.${day}`)}</span></th>
                {meals.map(({ slot, labels }) => (
                  <Slot key={slot.mealType} slot={slot} labels={labels} {...slotProps} />
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <div className="pot-note">
        <label htmlFor="pot-plot-note">{t('potPlot.note')}</label>
        <textarea id="pot-plot-note" rows={3} maxLength={255} value={menu.note ?? ''}
          className="pot-screen-only" onChange={(event) => onChange({ note: event.target.value })} />
        <div className="pot-export-only pot-note-copy">{menu.note}</div>
        {illustrated ? <ThemeNoteArt theme={menu.theme} /> : <PaperNoteIllustration theme={menu.theme} />}
      </div>
      <ExportAllergenLegend symbols={rows.flatMap(({ meals }) => meals.flatMap(({ labels }) => labels))} />
    </article>
  );
}
