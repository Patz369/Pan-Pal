export function filterProducts(products, category, search, allCategory = 'ALLA') {
  const term = search.trim().toLowerCase();

  return products.filter((product) => {
    if (category !== allCategory && product.productCategory !== category) {
      return false;
    }

    if (!term) {
      return true;
    }

    const articleNumber = (product.articleNumber ?? '').toLowerCase();
    const articleName = (product.articleName ?? '').toLowerCase();

    return articleNumber === term || articleName.includes(term);
  });
}
