import { splitRecipeSteps } from '../services/splitRecipeSteps';
import AllergenSymbols from './AllergenSymbols';
import './RecipeDetails.css';

function RecipeDetails({ ingredients, instructions, portionScale = 1, Heading = 'h3', ingredientAllergens }) {
  const amountFormat = portionScale === 1 ? undefined : { maximumSignificantDigits: 6 };

  return (
    <div className="recipe-details">
      <div>
        <Heading>Ingredienser</Heading>
        <ul className="recipe-ingredients" role="list">
          {ingredients?.map((ingredient, index) => (
            <li key={`${ingredient.articleNumber}-${index}`}>
              <span>{(Number(ingredient.amount) * portionScale).toLocaleString('sv-SE', amountFormat)} {ingredient.unit}</span>
              <span>
                {ingredient.articleName ?? ingredient.articleNumber}
                {ingredientAllergens?.[index]?.length > 0 && (
                  <AllergenSymbols
                    symbols={ingredientAllergens[index]}
                    label={`Allergenuppgifter för ${ingredient.articleName ?? ingredient.articleNumber}`}
                  />
                )}
              </span>
            </li>
          ))}
        </ul>
      </div>
      {instructions && (
        <div>
          <Heading>Gör så här</Heading>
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
