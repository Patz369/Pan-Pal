import { useEffect, useState } from 'react';
import { fetchNutritionEstimate } from '../services/recipeService';

export function useRecipeNutrition(recipe) {
  const [estimate, setEstimate] = useState(null);
  const [errorMessage, setErrorMessage] = useState('');

  useEffect(() => {
    if (!Array.isArray(recipe.ingredients) || !recipe.ingredients.length) return;
    let active = true;

    fetchNutritionEstimate(recipe)
      .then((result) => { if (active) setEstimate(result); })
      .catch((error) => {
        if (active) {
          setErrorMessage(error.code === 'PRODUCT_LIST_REQUIRED'
            ? error.message
            : 'Kunde inte hämta näringsuppskattningen.');
        }
      });

    return () => { active = false; };
  }, [recipe]);

  return { estimate, errorMessage };
}
