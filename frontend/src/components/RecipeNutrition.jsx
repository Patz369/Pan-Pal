import AllergenIcon from './AllergenIcon';
import RecipeTooltip from './RecipeTooltip';
import './RecipeNutrition.css';

const NUTRIENTS = [
  ['energyKcal', 'Energi', 'kcal', 0],
  ['proteinG', 'Protein', 'g', 1],
  ['carbohydratesG', 'Kolhydrater', 'g', 1],
  ['fatG', 'Fett', 'g', 1],
];
const REASONS = {
  UNKNOWN_ARTICLE: 'Artikeln finns inte i avtalslistan.',
  ARTICLE_NAME_MISMATCH: 'Artikelnumret har ett annat produktnamn i den aktuella avtalslistan.',
  UNIT_MISMATCH: 'Receptets enhet stämmer inte med produktens.',
  MISSING_NUTRITION_ESTIMATE: 'Produkten saknar näringsvärden i avtalslistan.',
  INCOMPATIBLE_BASIS: 'Produktens näringsvärden går inte att räkna om från receptets enhet.',
  MISSING_NUTRIENT_VALUES: 'Näringsvärden saknas för',
};

function issueText(issue) {
  if (issue.reason === 'MISSING_NUTRIENT_VALUES') {
    const missing = NUTRIENTS.filter(([key]) => issue.missingNutrients.includes(key))
      .map(([, name]) => name.toLowerCase());
    return `${REASONS.MISSING_NUTRIENT_VALUES} ${missing.join(', ')}.`;
  }
  return REASONS[issue.reason] ?? 'Näringsunderlag saknas.';
}

export default function RecipeNutrition({ estimate, errorMessage, ingredients, Heading = 'h3' }) {
  const statusLabel = estimate?.status === 'UNAVAILABLE' ? 'Näringsunderlag saknas' : 'Ofullständig uppskattning';
  return (
    <section className="recipe-nutrition" aria-label="Näring per portion · uppskattning" aria-live="polite">
      <div className="recipe-nutrition-heading">
        <Heading>Näring per portion · uppskattning</Heading>
        {estimate && estimate.status !== 'COMPLETE' && (
          <RecipeTooltip className="recipe-nutrition-info" label={statusLabel} describe
            content={(
              <>
                <strong>{statusLabel}</strong>
                {estimate.ingredientIssues.map((issue) => (
                  <span className="recipe-nutrition-issue" key={issue.ingredientNumber}>
                    {ingredients[issue.ingredientNumber - 1]?.articleName ?? issue.articleNumber}
                    {' – '}{issueText(issue)}
                  </span>
                ))}
              </>
            )}>
            <AllergenIcon icon="info" />
          </RecipeTooltip>
        )}
      </div>
      {errorMessage && <p className="recipe-nutrition-status">{errorMessage}</p>}
      {!errorMessage && !estimate && <p className="recipe-nutrition-status">Hämtar näringsvärden…</p>}
      {estimate && (
        <>
          <dl className="recipe-nutrients">
            {NUTRIENTS.map(([key, name, unit, decimals]) => {
              const nutrient = estimate.perPortion[key];
              const value = nutrient?.value;
              const hasValue = typeof value === 'number';
              return (
                <div key={key}>
                  <dt>{name}</dt>
                  <dd>{hasValue ? `${value.toLocaleString('sv-SE', {
                    minimumFractionDigits: decimals, maximumFractionDigits: decimals,
                  })} ${unit}` : 'Saknas'}</dd>
                  {hasValue && !nutrient.complete && <dd className="recipe-nutrient-partial">Delsumma</dd>}
                </div>
              );
            })}
          </dl>
        </>
      )}
    </section>
  );
}
