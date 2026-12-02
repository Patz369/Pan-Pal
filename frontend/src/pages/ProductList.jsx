import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import ProductLists from '../components/ProductLists';
import ProductListImport from '../components/ProductListImport';

export default function ProductList() {
  const { t } = useTranslation();
  const [reloadKey, setReloadKey] = useState(0);

  return (
    <section className="products-section" aria-labelledby="products-heading">
      <h2 id="products-heading">{t('products.heading')}</h2>
      <ProductListImport onImported={() => setReloadKey((key) => key + 1)} />
      <ProductLists reloadKey={reloadKey} />
    </section>
  );
}
