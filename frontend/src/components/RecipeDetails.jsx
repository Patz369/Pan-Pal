import { useTranslation } from 'react-i18next';
import { numberLocale } from '../i18n';
import { splitRecipeSteps } from '../services/splitRecipeSteps';
import AllergenSymbols from './AllergenSymbols';
import './RecipeDetails.css';

function RecipeDetails({ ingredients, instructions, portionScale = 1, Heading = 'h3', ingredientAllergens }) {
  const { t } = useTranslation();
  const amountFormat = portionScale === 1 ? undefined : { maximumSignificantDigits: 6 };

  return (
    <div className="recipe-details">
      <div>
        <Heading>{t('recipe.ingredients')}</Heading>
        <ul className="recipe-ingredients" role="list">
          {ingredients?.map((ingredient, index) => (
            <li key={`${ingredient.articleNumber}-${index}`}>
              <span>{(Number(ingredient.amount) * portionScale).toLocaleString(numberLocale(), amountFormat)} {ingredient.unit}</span>
              <span>
                {ingredient.articleName ?? ingredient.articleNumber}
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
