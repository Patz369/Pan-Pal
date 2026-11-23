import { useRef, useState } from 'react';
import { importProductList } from '../services/productService';
import './ProductListImport.css';

// Liten knapp som öppnar en panel där användaren kan ladda upp en ny avtalslista (CSV)
function ProductListImport({ onImported }) {
  const [open, setOpen] = useState(false);
  const [file, setFile] = useState(null);
  const [status, setStatus] = useState('idle');
  const [message, setMessage] = useState('');
  const fileInput = useRef(null);

  function clearFile() {
    setFile(null);
    if (fileInput.current) fileInput.current.value = '';
  }

  function close() {
    clearFile();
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
    setStatus('uploading');
    setMessage('');
    try {
      const result = await importProductList(file);
      setStatus('done');
      setMessage(`${result.importedProducts} produkter importerades från ${file.name}.`);
      clearFile();
      onImported?.();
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
          aria-controls="product-import-panel"
          onClick={() => (open ? close() : setOpen(true))}
        >
          <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
            <path d="M12 16V4M7 9l5-5 5 5M5 15v4h14v-4" />
          </svg>
          {open ? 'Stäng import' : 'Importera avtalslista'}
        </button>
      </div>

      {open && (
        <div id="product-import-panel" className="product-import-panel">
          <div className="product-import-row">
            <label className="product-import-pick" htmlFor="product-import-file">
              {file ? 'Byt fil' : 'Välj CSV-fil'}
            </label>
            <input
              ref={fileInput}
              id="product-import-file"
              className="product-import-input"
              type="file"
              accept=".csv,text/csv"
              onChange={handleFileChange}
            />
            {file && <span className="product-import-filename">{file.name}</span>}
            {file && (status === 'idle' || status === 'error') && (
              <button type="button" className="product-import-start" onClick={() => setStatus('confirm')}>
                Importera
              </button>
            )}
          </div>

          <div role="status" aria-live="polite">
            {status === 'confirm' && (
              <div className="product-import-confirm">
                <p>
                  Den nya listan ersätter <strong>hela</strong> avtalslistan. Sparade recept påverkas inte.
                </p>
                <div className="product-import-actions">
                  <button type="button" className="product-import-start" onClick={handleImport}>
                    Ja, ersätt listan
                  </button>
                  <button type="button" className="product-import-cancel" onClick={() => setStatus('idle')}>
                    Avbryt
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
                <p>Läser in den nya avtalslistan…</p>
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
