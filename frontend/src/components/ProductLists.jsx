import { useEffect, useId, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { numberLocale } from '../i18n';
import { deleteProductList, fetchProductLists, updateProductList } from '../services/productService';
import ProductListProducts from './ProductListProducts';
import ProductListImport from './ProductListImport';
import ConfirmDialog from './ConfirmDialog';
import RecipeIconButton from './RecipeIconButton';
import './ProductLists.css';

function ProductListRow({ list, onUpdated, onDeleted }) {
  const { t } = useTranslation();
  const [draft, setDraft] = useState(null);
  const [saving, setSaving] = useState(false);
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState('');
  const [expanded, setExpanded] = useState(false);
  const [productsVersion, setProductsVersion] = useState(0);
  const productsId = useId();
  const supplierName = list.supplier;
  const categoryName = list.category;
  const rowCount = list.rowCount.toLocaleString(numberLocale());

  function edit(field) {
    setError('');
    setDraft({ field, value: list[field] });
  }

  async function save(event) {
    event.preventDefault();
    if (saving || !draft.value.trim()) return;
    setSaving(true);
    setError('');
    try {
      onUpdated(await updateProductList(list.id, {
        supplier: list.supplier,
        category: list.category,
        [draft.field]: draft.value.trim(),
      }));
      setDraft(null);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setSaving(false);
    }
  }

  async function remove() {
    if (deleting) return;
    setConfirmDelete(false);
    setDeleting(true);
    setError('');
    try {
      await deleteProductList(list.id);
      onDeleted(list.id);
    } catch (requestError) {
      setError(requestError.message);
      setDeleting(false);
    }
  }

  return (
    <li className="product-list-row">
      <div className="product-list-summary">
        <div>
          <span className="product-list-label">{t('productLists.supplier')}</span>
          <div className="product-list-value">
            <button type="button" className="product-list-toggle" aria-expanded={expanded}
              aria-controls={productsId} disabled={draft !== null || deleting} onClick={() => setExpanded(!expanded)}>
              <span>{supplierName}</span>
              <svg viewBox="0 0 16 16" aria-hidden="true"><path d="m4 6 4 4 4-4" /></svg>
            </button>
            <RecipeIconButton icon="edit" label={t('productLists.editSupplier', { supplier: supplierName })}
              className="product-list-edit" disabled={saving || deleting} onClick={() => edit('supplier')} />
          </div>
        </div>
        <div className="product-list-category">
          <span className="product-list-label">{t('productLists.category')}</span>
          <div className="product-list-value">
            <strong>{categoryName}</strong>
            <RecipeIconButton icon="edit" label={t('productLists.editCategory', { supplier: supplierName })}
              className="product-list-edit" disabled={saving || deleting} onClick={() => edit('category')} />
          </div>
        </div>
        <div className="product-list-count">
          <span className="product-list-label">{t('productLists.rowHeading')}</span>
          <div className="product-list-value">
            <RecipeIconButton icon="remove" label={t(deleting ? 'card.deleting' : 'productLists.deleteLabel', { supplier: supplierName })}
              className="product-list-edit recipe-icon-button--remove" disabled={draft !== null || deleting}
              onClick={() => setConfirmDelete(true)} />
            <strong>{rowCount}</strong>
          </div>
        </div>
      </div>
      {draft && (
        <form onSubmit={save} className="product-list-fields">
          <label>
            {t(`productLists.${draft.field}`)}
            <input maxLength={120} required disabled={saving} value={draft.value}
              onChange={(event) => setDraft({ ...draft, value: event.target.value })} />
          </label>
          <div className="product-list-actions">
            <RecipeIconButton type="submit" icon="check"
              label={t(saving ? 'save.saving' : 'productLists.save')}
              className="product-list-save" disabled={saving || !draft.value.trim()} />
            <RecipeIconButton icon="cancel" label={t('dialog.cancel')}
              className="recipe-icon-button--remove" disabled={saving}
              onClick={() => { setDraft(null); setError(''); }} />
          </div>
        </form>
      )}
      {error && <p className="error-message" role="alert">{error}</p>}
      <div id={productsId} className="product-list-expanded" hidden={!expanded} inert={deleting}>
        {expanded && (
          <>
            <ProductListImport
              replacement={{ id: list.id, supplier: supplierName }}
              onImported={({ rowCount }) => {
                onUpdated({ id: list.id, rowCount });
                setProductsVersion((version) => version + 1);
              }}
            />
            <ProductListProducts key={productsVersion} listId={list.id} />
          </>
        )}
      </div>
      <ConfirmDialog
        open={confirmDelete}
        title={t('productLists.deleteTitle')}
        message={t('productLists.deleteMessage', { supplier: supplierName, count: list.rowCount, rows: rowCount })}
        confirmLabel={t('card.delete')}
        onConfirm={remove}
        onCancel={() => setConfirmDelete(false)}
      />
    </li>
  );
}

export default function ProductLists({ reloadKey }) {
  const { t } = useTranslation();
  const [result, setResult] = useState(null);
  const [retry, setRetry] = useState(0);

  useEffect(() => {
    let active = true;
    fetchProductLists()
      .then((lists) => { if (active) setResult({ lists, error: '' }); })
      .catch((error) => { if (active) setResult((current) => ({ lists: current?.lists ?? [], error: error.message })); });
    return () => { active = false; };
  }, [reloadKey, retry]);

  function updateRow(updated) {
    setResult((current) => ({
      ...current,
      lists: current.lists.map((list) => list.id === updated.id ? { ...list, ...updated } : list),
    }));
  }

  function removeRow(id) {
    setResult((current) => ({ ...current, lists: current.lists.filter((list) => list.id !== id) }));
    setRetry((current) => current + 1);
  }

  if (!result) return <p role="status">{t('products.loading')}</p>;
  if (!result.lists.length && !result.error) {
    return (
      <div className="products-empty">
        <p role="status">{t('products.empty')}</p>
      </div>
    );
  }

  return (
    <section className="product-lists" aria-labelledby="product-lists-heading">
      <h3 id="product-lists-heading">{t('productLists.heading')}</h3>
      {result.error && (
        <>
          <p role="alert" className="error-message">{result.error}</p>
          <button type="button" onClick={() => setRetry((current) => current + 1)}>{t('products.retry')}</button>
        </>
      )}
      <ul role="list">
        {result.lists.map((list) => (
          <ProductListRow key={list.id} list={list} onUpdated={updateRow} onDeleted={removeRow} />
        ))}
      </ul>
    </section>
  );
}
