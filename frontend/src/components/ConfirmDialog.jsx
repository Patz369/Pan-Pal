import { useEffect, useId, useRef } from 'react';
import './ConfirmDialog.css';

// Bekräftelseruta i appens stil. Bygger på <dialog>, som ger fokusfälla, Esc och mörk bakgrund
// direkt från webbläsaren.
function ConfirmDialog({ open, title, message, confirmLabel, cancelLabel = 'Avbryt', onConfirm, onCancel }) {
  const dialogRef = useRef(null);
  const titleId = useId();
  const messageId = useId();

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;
    if (open && !dialog.open) dialog.showModal();
    if (!open && dialog.open) dialog.close();
  }, [open]);

  // Esc: låt React styra stängningen i stället för webbläsaren
  function handleEscape(event) {
    event.preventDefault();
    onCancel();
  }

  // Klick på den mörka bakgrunden utanför rutan räknas som Avbryt
  function handleBackdropClick(event) {
    if (event.target === dialogRef.current) onCancel();
  }

  return (
    <dialog
      ref={dialogRef}
      className="confirm-dialog"
      aria-labelledby={titleId}
      aria-describedby={messageId}
      onCancel={handleEscape}
      onClick={handleBackdropClick}
    >
      <div className="confirm-dialog-content">
        <h2 id={titleId}>{title}</h2>
        <p id={messageId}>{message}</p>
        <div className="confirm-dialog-actions">
          <button type="button" className="confirm-dialog-cancel" onClick={onCancel} autoFocus>
            {cancelLabel}
          </button>
          <button type="button" className="confirm-dialog-confirm" onClick={onConfirm}>
            {confirmLabel}
          </button>
        </div>
      </div>
    </dialog>
  );
}

export default ConfirmDialog;
