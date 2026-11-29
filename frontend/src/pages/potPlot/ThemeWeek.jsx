import { useTranslation } from 'react-i18next';
import dinerBooth from './art/diner-booth.webp';
import chalkTomatoes from './art/chalk-tomatoes.webp';
import chalkMushrooms from './art/chalk-mushrooms.webp';
import chalkRosemary from './art/chalk-rosemary.webp';
import bistroVignette from './art/bistro-vignette.webp';
import engravedRosemary from './art/engraved-rosemary.webp';

export function ThemeHeadingArt({ theme }) {
  if (theme === 'RETRO_DINNER') {
    return (
      <>
        <img className="pot-theme-cover" src={dinerBooth} alt="" />
        <span className="pot-diner-sparks" aria-hidden="true" />
      </>
    );
  }
  if (theme === 'RUSTIC_BISTRO') return <img className="pot-theme-cover" src={bistroVignette} alt="" />;
  return (
    <>
      <img className="pot-theme-cover pot-chalk-tomatoes" src={chalkTomatoes} alt="" />
      <img className="pot-theme-cover pot-chalk-herb" src={chalkRosemary} alt="" />
    </>
  );
}

export function ThemeNoteArt({ theme }) {
  if (theme === 'RETRO_DINNER') return null;
  return <img className="pot-theme-note-art" src={theme === 'CHALKBOARD' ? chalkRosemary : engravedRosemary} alt="" />;
}

export function ThemeWeek({ theme, rows, renderSlot }) {
  const { t } = useTranslation();
  const chalk = theme === 'CHALKBOARD';

  return (
    <div className="pot-themed-week">
      {chalk && (
        <div className="pot-themed-week-heading">
          <span>{t('potPlot.meals.LUNCH')}</span>
          <span>{t('potPlot.meals.DINNER')}</span>
        </div>
      )}
      {rows.map(({ day, meals }) => (
        <section className="pot-themed-day" key={day}>
          <h3 className="pot-day-marker">{t(`potPlot.days.${day}`)}</h3>
          {meals.map((meal) => renderSlot(meal, !chalk))}
          {chalk && day === 'TUESDAY' && <img className="pot-chalk-mushrooms" src={chalkMushrooms} alt="" />}
        </section>
      ))}
    </div>
  );
}
