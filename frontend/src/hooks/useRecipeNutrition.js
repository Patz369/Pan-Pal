import { useEffect, useState } from 'react';
import i18n from '../i18n';
import { fetchNutritionEstimate } from '../services/recipeService';

export function useRecipeNutrition(recipe) {
  const [result, setResult] = useState(null);

  useEffect(() => {
    if (!Array.isArray(recipe.ingredients) || !recipe.ingredients.length) return;
    let active = true;

    fetchNutritionEstimate(recipe)
      .then((estimate) => { if (active) setResult({ recipe, estimate }); })
      .catch((error) => {
        if (active) {
          const errorMessage = error.code === 'PRODUCT_LIST_REQUIRED'
            ? error.message
            : i18n.t('nutrition.fetchError');
          setResult({ recipe, errorMessage });
        }
      });

    return () => { active = false; };
  }, [recipe]);

  return result?.recipe === recipe
    ? { estimate: result.estimate, errorMessage: result.errorMessage }
    : { estimate: null, errorMessage: '' };
}
