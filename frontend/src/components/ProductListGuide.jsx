import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import Markdown from 'react-markdown';
import remarkGfm from 'remark-gfm';
import { guideUrl, resolveGuideLink, TEMPLATE_URL } from '../services/guide';
import './ProductListGuide.css';

// Länkar i guiden: relativa länkar pekar på guidens mapp och CSV-filer laddas ner direkt
function GuideLink({ href, children }) {
  const url = resolveGuideLink(href);
  return (
    <a href={url} download={url?.endsWith('.csv') ? '' : undefined}>
      {children}
    </a>
  );
}

// Guiden visas i en <dialog>, som ger fokusfälla, Esc och mörk bakgrund direkt från webbläsaren
function GuideDialog({ open, onClose }) {
  const { t, i18n } = useTranslation();
  const dialogRef = useRef(null);
  const language = i18n.language;
  // Guiden hämtas när rutan öppnas och när språket byts. Svaret sparas med sitt språk.
  const [result, setResult] = useState(null);
  const current = result?.language === language ? result : null;

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;
    if (open && !dialog.open) dialog.showModal();
    if (!open && dialog.open) dialog.close();
  }, [open]);

  useEffect(() => {
    if (!open) return undefined;
    let active = true;

    fetch(guideUrl(language))
      .then((response) => {
        if (!response.ok) throw new Error(`status ${response.status}`);
        return response.text();
      })
      .then((text) => {
        if (active) setResult({ language, text });
      })
      .catch(() => {
        if (active) setResult({ language, error: true });
      });

    return () => {
      active = false;
    };
  }, [open, language]);

  // Esc: låt React styra stängningen i stället för webbläsaren
  function handleEscape(event) {
    event.preventDefault();
    onClose();
  }

  // Klick på den mörka bakgrunden utanför rutan stänger guiden
  function handleBackdropClick(event) {
    if (event.target === dialogRef.current) onClose();
  }

  return (
    <dialog
      ref={dialogRef}
      className="guide-dialog"
      aria-label={t('guide.title')}
      onCancel={handleEscape}
      onClick={handleBackdropClick}
    >
      <div className="guide-dialog-bar">
        <a className="guide-dialog-template" href={TEMPLATE_URL} download>
          {t('guide.template')}
        </a>
        <button type="button" className="guide-dialog-close" onClick={onClose} autoFocus>
          {t('guide.close')}
        </button>
      </div>
      <div className="guide-dialog-content">
        {!current && <p role="status">{t('guide.loading')}</p>}
        {current?.error && <p className="error-message" role="alert">{t('guide.error')}</p>}
        {current?.text && (
          <Markdown remarkPlugins={[remarkGfm]} components={{ a: GuideLink }}>
            {current.text}
          </Markdown>
        )}
      </div>
    </dialog>
  );
}

// Knapp som öppnar guiden om avtalslistan. Används i Guider-panelen, vid tom lista och i importpanelen.
function ProductListGuide() {
  const { t } = useTranslation();
  const [open, setOpen] = useState(false);

  return (
    <>
      <button type="button" className="guide-button" onClick={() => setOpen(true)}>
        <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
          <path d="M4 5a2 2 0 0 1 2-2h12v16H6a2 2 0 0 0-2 2zM4 5v16M8 7h6M8 11h6" />
        </svg>
        {t('guide.open')}
      </button>
      <GuideDialog open={open} onClose={() => setOpen(false)} />
    </>
  );
}

export default ProductListGuide;
