import { useState } from 'react';
import PromptInput from './components/PromptInput';

function App() {
  const [products, setProducts] = useState([]);
  const [status, setStatus] = useState('idle');
  const [error, setError] = useState('');

  async function loadProducts() {
    setStatus('loading');
    setError('');

    try {
      const response = await fetch('http://localhost:8082/api/products');
      if (!response.ok) {
        throw new Error(`Servern svarade med status ${response.status}.`);
      }

      const data = await response.json();
      if (!Array.isArray(data)) {
        throw new Error('API:t returnerade ett svar i ett oväntat format.');
      }

      setProducts(data);
      setStatus(data.length === 0 ? 'empty' : 'success');
    } catch (requestError) {
      setError(`Kunde inte hämta avtalsprodukterna: ${requestError.message}`);
      setStatus('error');
    }
  }

  return (
    <main>
      <h1>Måltidsplanerare</h1>
      <PromptInput />

      <section className="products-section" aria-labelledby="products-heading">
        <h2 id="products-heading">Avtalsprodukter</h2>
        <button type="button" onClick={loadProducts} disabled={status === 'loading'}>
          {status === 'loading' ? 'Hämtar produkter…' : 'Visa avtalsprodukter'}
        </button>

        {status === 'loading' && <p role="status">Hämtar avtalsprodukterna från API:t…</p>}
        {status === 'empty' && <p role="status">API:t hittade inga avtalsprodukter.</p>}
        {status === 'error' && <p className="error-message" role="alert">{error}</p>}

        {status === 'success' && (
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
                {products.map((product) => (
                  <tr key={product.articleNumber}>
                    <td>{product.articleNumber}</td>
                    <td>{product.articleName}</td>
                    <td>{product.productCategory}</td>
                    <td>{product.unitType}</td>
                    <td>{product.unitQuantity}</td>
                    <td>{product.priceSEK}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </main>
  );
}

export default App;
