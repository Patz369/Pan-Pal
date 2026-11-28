import { useTranslation } from 'react-i18next';
import AllergenIcon from '../../components/AllergenIcon';

function Badge({ symbol }) {
  const { kind, icon, name, explanation } = symbol;
  return (
    <span className={`allergen-dot allergen-dot--${kind} allergen-dot--${icon} pot-export-badge`}
      role="img" aria-label={`${name}. ${explanation}.`}>
      <AllergenIcon icon={icon} />
    </span>
  );
}

export function ExportAllergenSymbols({ symbols }) {
  if (!symbols.length) return null;
  return (
    <span className="pot-export-symbols">
      {symbols.map((symbol) => <Badge key={symbol.icon} symbol={symbol} />)}
    </span>
  );
}

export function ExportAllergenLegend({ symbols }) {
  const { t } = useTranslation();
  const unique = [...new Map(symbols.map((symbol) => [`${symbol.kind}:${symbol.icon}`, symbol])).values()];
  if (!unique.length) return null;

  return (
    <section className="pot-allergen-legend pot-export-only" aria-label={t('potPlot.allergenLegend.title')}>
      <h3>{t('potPlot.allergenLegend.title')}</h3>
      <p>{t('potPlot.linkedLabels')}</p>
      <div className="pot-legend-groups">
        {['declared', 'trace', 'unknown'].map((kind) => {
          const group = unique.filter((symbol) => symbol.kind === kind);
          if (group.length === 0) return null;
          return (
            <div className="pot-legend-group" key={kind}>
              <strong>{t(`potPlot.allergenLegend.${kind}`)}</strong>
              <ul>
                {group.map((symbol) => (
                  <li key={symbol.icon}>
                    <Badge symbol={symbol} />
                    {kind !== 'unknown' && <span>{symbol.name}</span>}
                  </li>
                ))}
              </ul>
            </div>
          );
        })}
      </div>
    </section>
  );
}
