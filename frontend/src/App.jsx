import { useEffect, useMemo, useState } from 'react';
import ProductListImport from './components/ProductListImport';
import PromptInput from './components/PromptInput';
import SavedRecipes from './components/SavedRecipes';
import ThemeToggle from './components/ThemeToggle';
import UserMenu from './components/UserMenu';
import { fetchProducts } from './services/productService';
import { nextSort, sortProducts } from './services/sortProducts';

const ALL = 'ALLA';
const SEARCH_DEBOUNCE_MS = 300;

// Gör om enum-namn till läsbar text, t.ex. FARSKA_GRONSAKER -> "Farska gronsaker"
function formatCategory(value) {
  if (!value) return 'Okänd';
  if (value !== value.toUpperCase()) return value;
  const text = value.replaceAll('_', ' ').toLowerCase();
  return text.charAt(0).toUpperCase() + text.slice(1);
}

// Klickbar kolumnrubrik med pil som visar sorteringsriktningen
function SortableHeader({ label, sortKey, sort, onSort }) {
  const active = sort.key === sortKey;
  const arrow = active ? (sort.direction === 'asc' ? '▲' : '▼') : '↕';
  return (
    // aria-sort talar om för skärmläsare hur kolumnen är sorterad
    <th aria-sort={active ? (sort.direction === 'asc' ? 'ascending' : 'descending') : 'none'}>
      <button type="button" className="sort-button" onClick={() => onSort(sortKey)}>
        {label}
        <span className="sort-arrow" aria-hidden="true">{arrow}</span>
      </button>
    </th>
  );
}

function App() {
  const [products, setProducts] = useState([]);
  const [status, setStatus] = useState('loading');
  const [error, setError] = useState('');
  const [category, setCategory] = useState(ALL);
  const [search, setSearch] = useState('');
  const [sort, setSort] = useState({ key: null, direction: 'asc' });
  const [reloadKey, setReloadKey] = useState(0);

  // Hämta produkterna när sidan laddas, och igen vid "Försök igen" eller nytt sökord
  useEffect(() => {
    let cancelled = false;
    const term = search.trim();
    const timer = setTimeout(() => {
      fetchProducts(term)
        .then((data) => {
          if (cancelled) return;
          if (!Array.isArray(data)) {
            throw new Error('API:t returnerade ett svar i ett oväntat format.');
          }
          setProducts(data);
          setStatus(data.length === 0 && !term ? 'empty' : 'success');
        })
        .catch((requestError) => {
          if (cancelled) return;
          setError(`Kunde inte hämta produkterna: ${requestError.message}`);
          setStatus('error');
        });
    }, term ? SEARCH_DEBOUNCE_MS : 0);

    return () => {
      cancelled = true;
      clearTimeout(timer);
    };
  }, [reloadKey, search]);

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

  const filteredProducts = category === ALL
    ? products
    : products.filter((product) => product.productCategory === category);
  const visibleProducts = sortProducts(filteredProducts, sort);

  function handleSort(key) {
    setSort((current) => nextSort(current, key));
  }

  return (
    <main>
      <ThemeToggle />
      <UserMenu />
      <h1>Måltidsplanerare</h1>
      <PromptInput />
      <SavedRecipes />

      <section className="products-section" aria-labelledby="products-heading">
        <h2 id="products-heading">Tillgängliga produkter</h2>
        <ProductListImport onImported={retry} />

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
                onChange={(event) => {
                  setSearch(event.target.value);
                  setCategory(ALL);
                }}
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
                    <SortableHeader label="Artikelnummer" sortKey="articleNumber" sort={sort} onSort={handleSort} />
                    <SortableHeader label="Produkt" sortKey="articleName" sort={sort} onSort={handleSort} />
                    <th>Kategori</th>
                    <th>Enhet</th>
                    <th>Mängd</th>
                    <SortableHeader label="Pris (SEK)" sortKey="priceSEK" sort={sort} onSort={handleSort} />
                  </tr>
                </thead>
                <tbody>
                  {visibleProducts.map((product) => (
                    <tr key={product.articleNumber}>
                      <td>{product.articleNumber}</td>
                      <td>{product.articleName}</td>
                      <td>{formatCategory(product.productCategory)}</td>
                      <td>{product.unit}</td>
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
