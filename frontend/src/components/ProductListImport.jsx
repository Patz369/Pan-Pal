import { useId, useRef, useState } from 'react';
import { Trans, useTranslation } from 'react-i18next';
import { createProductList, replaceProductListProducts } from '../services/productService';
import ProductListGuide from './ProductListGuide';
import './ProductListImport.css';

function ProductListImport({ onImported, replacement }) {
  const { t } = useTranslation();
  const [open, setOpen] = useState(false);
  const [file, setFile] = useState(null);
  const [supplier, setSupplier] = useState('');
  const [category, setCategory] = useState('');
  const [status, setStatus] = useState('idle');
  const [message, setMessage] = useState('');
  const fileInput = useRef(null);
  const panelId = useId();
  const fileId = useId();
  const canImport = file && (replacement || (supplier.trim() && category.trim()));

  function clearFile() {
    setFile(null);
    if (fileInput.current) fileInput.current.value = '';
  }

  function close() {
    clearFile();
    setSupplier('');
    setCategory('');
    setStatus('idle');
    setMessage('');
    setOpen(false);
  }

  function handleFileChange(event) {
    setFile(event.target.files[0] ?? null);
    setStatus('idle');
    setMessage('');
  }

  async function handleImport() {
    if (!canImport || status === 'uploading') return;
    setStatus('uploading');
    setMessage('');
    try {
      const result = replacement
        ? await replaceProductListProducts(replacement.id, file)
        : await createProductList(file, { supplier: supplier.trim(), category: category.trim() });
      setStatus('done');
      setMessage(t('productImport.done', { count: result.rowCount, file: file.name }));
      clearFile();
      setSupplier('');
      setCategory('');
      onImported?.(result);
    } catch (importError) {
      setStatus('error');
      setMessage(importError.message);
    }
  }

  return (
    <div className="product-import">
      <div className="product-import-bar">
        <button
          type="button"
          className="product-import-toggle"
          aria-expanded={open}
          aria-controls={panelId}
          disabled={status === 'uploading'}
          onClick={() => (open ? close() : setOpen(true))}
        >
          <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
            <path d="M12 16V4M7 9l5-5 5 5M5 15v4h14v-4" />
          </svg>
          {t(open ? 'productImport.close' : replacement ? 'productImport.replaceOpen' : 'productImport.open')}
        </button>
      </div>

      {open && (
        <div id={panelId} className="product-import-panel">
          {!replacement && (
            <>
              <div className="product-import-help">
                <span>{t('guide.importHint')}</span>
                <ProductListGuide />
              </div>
              <div className="product-list-fields">
                <label>
                  {t('productLists.supplier')}
                  <input value={supplier} maxLength={120} disabled={status === 'uploading'}
                    onChange={(event) => setSupplier(event.target.value)} />
                </label>
                <label>
                  {t('productLists.category')}
                  <input value={category} maxLength={120} disabled={status === 'uploading'}
                    onChange={(event) => setCategory(event.target.value)} />
                </label>
              </div>
            </>
          )}
          <div className="product-import-row">
            <label className="product-import-pick" htmlFor={fileId}>
              {file ? t('productImport.changeFile') : t('productImport.pickFile')}
            </label>
            <input
              ref={fileInput}
              id={fileId}
              className="product-import-input"
              type="file"
              accept=".csv,text/csv"
              disabled={status === 'uploading'}
              onChange={handleFileChange}
            />
            {file && <span className="product-import-filename">{file.name}</span>}
            {file && (status === 'idle' || status === 'error') && (
              <button type="button" className="product-import-start" disabled={!canImport} onClick={() => setStatus('confirm')}>
                {t('productImport.start')}
              </button>
            )}
          </div>

          <div role="status" aria-live="polite">
            {status === 'confirm' && (
              <div className="product-import-confirm">
                <p>
                  {replacement ? t('productImport.replaceConfirm', { supplier: replacement.supplier }) : (
                    <Trans i18nKey="productImport.confirm" components={{ strong: <strong /> }} />
                  )}
                </p>
                <div className="product-import-actions">
                  <button type="button" className="product-import-start" disabled={!canImport} onClick={handleImport}>
                    {t(replacement ? 'productImport.replaceYes' : 'productImport.confirmYes')}
                  </button>
                  <button type="button" className="product-import-cancel" onClick={() => setStatus('idle')}>
                    {t('productImport.cancel')}
                  </button>
                </div>
              </div>
            )}

            {status === 'uploading' && (
              <div className="product-import-progress">
                <svg className="import-crate" viewBox="0 0 120 80" aria-hidden="true" focusable="false">
                  <g className="import-sheet">
                    <rect x="45" y="4" width="30" height="36" rx="3" />
                    <path d="M51 14 H69 M51 21 H69 M51 28 H63" />
                  </g>
                  <path className="import-crate-back" d="M28 44 H92 L86 74 H34 Z" />
                  <path className="import-crate-front" d="M24 44 H96 L90 54 H30 Z" />
                  <path className="import-crate-slats" d="M38 60 H82 M40 67 H80" />
                </svg>
                <p>{t('productImport.uploading')}</p>
              </div>
            )}

            {status === 'done' && <p className="product-import-success">✓ {message}</p>}
          </div>

          {status === 'error' && (
            <p className="error-message product-import-error" role="alert">{message}</p>
          )}
        </div>
      )}
    </div>
  );
}

export default ProductListImport;
