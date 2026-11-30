import { useTranslation } from 'react-i18next';
import { numberLocale } from '../i18n';
import { splitRecipeSteps } from '../services/splitRecipeSteps';
import AllergenSymbols from './AllergenSymbols';
import './RecipeDetails.css';

function RecipeDetails({ ingredients, instructions, portionScale = 1, Heading = 'h3', ingredientAllergens, language }) {
  const { t } = useTranslation(undefined, { lng: language });
  const locale = numberLocale(language);
  const amountFormat = portionScale === 1 ? undefined : { maximumSignificantDigits: 6 };

  return (
    <div className="recipe-details" lang={language}>
      <div>
        <Heading>{t('recipe.ingredients')}</Heading>
        <ul className="recipe-ingredients" role="list">
          {ingredients?.map((ingredient, index) => (
            <li key={`${ingredient.articleNumber ?? ingredient.name}-${index}`}>
              <span>{(Number(ingredient.amount) * portionScale).toLocaleString(locale, amountFormat)} {ingredient.unit}</span>
              <span>
                {ingredient.articleName ?? ingredient.name ?? ingredient.articleNumber}
                {['REQUIRED_EXTRA', 'OPTIONAL_EXTRA'].includes(ingredient.source) && (
                  <small className="recipe-ingredient-source">{t(`recipe.source.${ingredient.source}`)}</small>
                )}
                {ingredientAllergens?.[index]?.length > 0 && (
                  <AllergenSymbols
                    symbols={ingredientAllergens[index]}
                    label={t('recipe.ingredientAllergenLabel', { name: ingredient.articleName ?? ingredient.articleNumber })}
                  />
                )}
              </span>
            </li>
          ))}
        </ul>
      </div>
      {instructions && (
        <div>
          <Heading>{t('recipe.steps')}</Heading>
          <ol className="recipe-steps">
            {splitRecipeSteps(instructions).map((step, index) => (
              <li key={index}>{step}</li>
            ))}
          </ol>
        </div>
      )}
    </div>
  );
}

export default RecipeDetails;
