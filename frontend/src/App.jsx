import { useEffect, useMemo, useState } from 'react';
import PromptInput from './components/PromptInput';
import SavedRecipes from './components/SavedRecipes';
import ThemeToggle from './components/ThemeToggle';
import UserMenu from './components/UserMenu';
import { fetchProducts } from './services/productService';
import { filterProducts } from './services/productSearch';

const ALL = 'ALLA';

// Gör om enum-namn till läsbar text, t.ex. FARSKA_GRONSAKER -> "Farska gronsaker"
function formatCategory(value) {
  if (!value) return 'Okänd';
  if (value !== value.toUpperCase()) return value;
  const text = value.replaceAll('_', ' ').toLowerCase();
  return text.charAt(0).toUpperCase() + text.slice(1);
}

function App() {
  const [products, setProducts] = useState([]);
  const [status, setStatus] = useState('loading');
  const [error, setError] = useState('');
  const [category, setCategory] = useState(ALL);
  const [search, setSearch] = useState('');
  const [reloadKey, setReloadKey] = useState(0);

  // Hämta produkterna när sidan laddas, och igen vid "Försök igen"
  useEffect(() => {
    let cancelled = false;

    fetchProducts()
      .then((data) => {
        if (cancelled) return;
        if (!Array.isArray(data)) {
          throw new Error('API:t returnerade ett svar i ett oväntat format.');
        }
        setProducts(data);
        setStatus(data.length === 0 ? 'empty' : 'success');
      })
      .catch((requestError) => {
        if (cancelled) return;
        setError(`Kunde inte hämta produkterna: ${requestError.message}`);
        setStatus('error');
      });

    return () => {
      cancelled = true;
    };
  }, [reloadKey]);

  function retry() {
    setStatus('loading');
    setError('');
    setReloadKey((key) => key + 1);
  }

  // Unika kategorier, sorterade, till dropdownen
  const categories = useMemo(
    () => [...new Set(products.map((product) => product.productCategory))].sort(),
    [products]
  );

  const visibleProducts = filterProducts(products, category, search, ALL);

  return (
    <main>
      <ThemeToggle />
      <UserMenu />
      <h1>Måltidsplanerare</h1>
      <PromptInput />
      <SavedRecipes />

      <section className="products-section" aria-labelledby="products-heading">
        <h2 id="products-heading">Tillgängliga produkter</h2>

        {status === 'loading' && <p role="status">Hämtar produkterna…</p>}
        {status === 'empty' && <p role="status">Det finns inga produkter i avtalslistan.</p>}
        {status === 'error' && (
          <>
            <p className="error-message" role="alert">{error}</p>
            <button type="button" onClick={retry}>Försök igen</button>
          </>
        )}

        {status === 'success' && (
          <>
            <div className="category-filter">
              <label htmlFor="product-search">Sök produkt</label>
              <input
                id="product-search"
                type="search"
                value={search}
                onChange={(event) => setSearch(event.target.value)}
                placeholder="Namn eller artikelnummer"
              />
              <label htmlFor="category">Kategori</label>
              <select id="category" value={category} onChange={(event) => setCategory(event.target.value)}>
                <option value={ALL}>Alla</option>
                {categories.map((value) => (
                  <option key={value} value={value}>{formatCategory(value)}</option>
                ))}
              </select>
              <span role="status">Visar {visibleProducts.length} av {products.length} produkter</span>
            </div>

            {visibleProducts.length === 0 && (
              <p role="status">Inga produkter matchade sökningen eller kategorin.</p>
            )}

            <div className="products-table-wrapper">
              <table className="products-table">
                <thead>
                  <tr>
                    <th>Artikelnummer</th>
                    <th>Produkt</th>
                    <th>Kategori</th>
                    <th>Enhet</th>
                    <th>Mängd</th>
                    <th>Pris (SEK)</th>
                  </tr>
                </thead>
                <tbody>
                  {visibleProducts.map((product) => (
                    <tr key={product.articleNumber}>
                      <td>{product.articleNumber}</td>
                      <td>{product.articleName}</td>
                      <td>{formatCategory(product.productCategory)}</td>
                      <td>{product.unitType}</td>
                      <td>{product.unitQuantity}</td>
                      <td>{product.priceSEK}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </section>
    </main>
  );
}

export default App;
