import { useTranslation } from 'react-i18next';
import { numberLocale } from '../i18n';
import AllergenIcon from './AllergenIcon';
import RecipeTooltip from './RecipeTooltip';
import './RecipeNutrition.css';

// Namnen finns i språkfilerna under nutrition.nutrients.<nyckel>
const NUTRIENTS = [
  ['energyKcal', 'kcal', 0],
  ['proteinG', 'g', 1],
  ['carbohydratesG', 'g', 1],
  ['fatG', 'g', 1],
];
// Orsaker från backend som har en egen text under nutrition.reasons
const REASONS = new Set([
  'UNKNOWN_ARTICLE', 'ARTICLE_NAME_MISMATCH', 'UNIT_MISMATCH', 'MISSING_NUTRITION_ESTIMATE', 'INCOMPATIBLE_BASIS',
]);

function issueText(issue, t) {
  if (issue.reason === 'MISSING_NUTRIENT_VALUES') {
    const missing = NUTRIENTS.filter(([key]) => issue.missingNutrients.includes(key))
      .map(([key]) => t(`nutrition.nutrients.${key}`).toLowerCase());
    return t('nutrition.reasons.MISSING_NUTRIENT_VALUES', { nutrients: missing.join(', ') });
  }
  return REASONS.has(issue.reason) ? t(`nutrition.reasons.${issue.reason}`) : t('nutrition.reasons.default');
}

export default function RecipeNutrition({ estimate, errorMessage, ingredients, Heading = 'h3' }) {
  const { t } = useTranslation();
  const statusLabel = estimate?.status === 'UNAVAILABLE' ? t('nutrition.unavailable') : t('nutrition.partial');
  return (
    <section className="recipe-nutrition" aria-label={t('nutrition.heading')} aria-live="polite">
      <div className="recipe-nutrition-heading">
        <Heading>{t('nutrition.heading')}</Heading>
        {estimate && estimate.status !== 'COMPLETE' && (
          <RecipeTooltip className="recipe-nutrition-info" label={statusLabel} describe
            content={(
              <>
                <strong>{statusLabel}</strong>
                {estimate.ingredientIssues.map((issue) => (
                  <span className="recipe-nutrition-issue" key={issue.ingredientNumber}>
                    {ingredients[issue.ingredientNumber - 1]?.articleName ?? issue.articleNumber}
                    {' – '}{issueText(issue, t)}
                  </span>
                ))}
              </>
            )}>
            <AllergenIcon icon="info" />
          </RecipeTooltip>
        )}
      </div>
      {errorMessage && <p className="recipe-nutrition-status">{errorMessage}</p>}
      {!errorMessage && !estimate && <p className="recipe-nutrition-status">{t('nutrition.loading')}</p>}
      {estimate && (
        <>
          <dl className="recipe-nutrients">
            {NUTRIENTS.map(([key, unit, decimals]) => {
              const nutrient = estimate.perPortion[key];
              const value = nutrient?.value;
              const hasValue = typeof value === 'number';
              return (
                <div key={key}>
                  <dt>{t(`nutrition.nutrients.${key}`)}</dt>
                  <dd>{hasValue ? `${value.toLocaleString(numberLocale(), {
                    minimumFractionDigits: decimals, maximumFractionDigits: decimals,
                  })} ${unit}` : t('nutrition.missing')}</dd>
                  {hasValue && !nutrient.complete && <dd className="recipe-nutrient-partial">{t('nutrition.subtotal')}</dd>}
                </div>
              );
            })}
          </dl>
        </>
      )}
    </section>
  );
}
