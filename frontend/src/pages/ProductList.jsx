import { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import i18n from '../i18n';
import ProductListImport from '../components/ProductListImport';
import ProductListGuide from '../components/ProductListGuide';
import { fetchProducts } from '../services/productService';
import { nextSort, sortProducts } from '../services/sortProducts';

const ALL = 'ALLA';
const SEARCH_DEBOUNCE_MS = 300;

// Gör om enum-namn till läsbar text, t.ex. FARSKA_GRONSAKER -> "Farska gronsaker"
function formatCategory(value, unknownLabel) {
  if (!value) return unknownLabel;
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

function ProductList() {
  const { t } = useTranslation();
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
            throw new Error(i18n.t('products.unexpectedFormat'));
          }
          setProducts(data);
          setStatus(data.length === 0 && !term ? 'empty' : 'success');
        })
        .catch((requestError) => {
          if (cancelled) return;
          setError(requestError.message);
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
    <section className="products-section" aria-labelledby="products-heading">
      <h2 id="products-heading">{t('products.heading')}</h2>
      <ProductListImport onImported={retry} />

      {status === 'loading' && <p role="status">{t('products.loading')}</p>}
      {/* En ny användare börjar med tom lista: visa direkt var guiden finns */}
      {status === 'empty' && (
        <div className="products-empty">
          <p role="status">{t('products.empty')}</p>
          <ProductListGuide />
        </div>
      )}
      {status === 'error' && (
        <>
          <p className="error-message" role="alert">{t('products.loadError', { message: error })}</p>
          <button type="button" onClick={retry}>{t('products.retry')}</button>
        </>
      )}

      {status === 'success' && (
        <>
          <div className="category-filter">
            <label htmlFor="product-search">{t('products.searchLabel')}</label>
            <input
              id="product-search"
              type="search"
              value={search}
              onChange={(event) => {
                setSearch(event.target.value);
                setCategory(ALL);
              }}
              placeholder={t('products.searchPlaceholder')}
            />
            <label htmlFor="category">{t('products.categoryLabel')}</label>
            <select id="category" value={category} onChange={(event) => setCategory(event.target.value)}>
              <option value={ALL}>{t('products.allCategories')}</option>
              {categories.map((value) => (
                <option key={value} value={value}>{formatCategory(value, t('products.unknownCategory'))}</option>
              ))}
            </select>
            <span role="status">{t('products.showing', { visible: visibleProducts.length, total: products.length })}</span>
          </div>

          {visibleProducts.length === 0 && (
            <p role="status">{t('products.noMatches')}</p>
          )}

          <div className="products-table-wrapper">
            <table className="products-table">
              <thead>
                <tr>
                  <SortableHeader label={t('products.columns.articleNumber')} sortKey="articleNumber" sort={sort} onSort={handleSort} />
                  <SortableHeader label={t('products.columns.name')} sortKey="articleName" sort={sort} onSort={handleSort} />
                  <th>{t('products.columns.category')}</th>
                  <th>{t('products.columns.amount')}</th>
                  <th>{t('products.columns.unit')}</th>
                  <SortableHeader label={t('products.columns.price')} sortKey="priceSEK" sort={sort} onSort={handleSort} />
                </tr>
              </thead>
              <tbody>
                {visibleProducts.map((product) => (
                  <tr key={product.articleNumber}>
                    <td>{product.articleNumber}</td>
                    <td>{product.articleName}</td>
                    <td>{formatCategory(product.productCategory, t('products.unknownCategory'))}</td>
                    <td>{product.unitQuantity}</td>
                    <td>{product.unit}</td>
                    <td>{product.priceSEK}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </section>
  );
}

export default ProductList;
