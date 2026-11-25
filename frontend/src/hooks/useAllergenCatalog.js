import { useEffect, useState } from 'react';
import { fetchProducts } from '../services/productService';

export function useAllergenCatalog(enabled) {
  const [allergensByArticle, setAllergensByArticle] = useState(null);

  useEffect(() => {
    if (!enabled) return;
    let active = true;

    fetchProducts()
      .then((products) => {
        if (active) {
          setAllergensByArticle(new Map(products.map(({ articleNumber, articleName, allergens }) =>
            [articleNumber, { articleName, allergens }])));
        }
      })
      .catch(() => {
        if (active) setAllergensByArticle(new Map());
      });

    return () => { active = false; };
  }, [enabled]);

  return allergensByArticle;
}
