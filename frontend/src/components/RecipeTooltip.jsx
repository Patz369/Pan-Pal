import { useId, useRef, useState } from 'react';
import './AllergenSymbols.css';

export default function RecipeTooltip({ className, label, content, describe = false, allowAbove = false, onClick, ariaDisabled, children }) {
  const id = useId();
  const tooltip = useRef(null);
  const [pinned, setPinned] = useState(false);
  const [dismissed, setDismissed] = useState(false);

  function positionTooltip() {
    const tip = tooltip.current;
    tip.style.removeProperty('--tip-shift');
    tip.removeAttribute('data-opens-up');
    const bounds = tip.getBoundingClientRect();
    const shift = Math.max(8 - bounds.left, 0) - Math.max(bounds.right + 8 - document.documentElement.clientWidth, 0);
    tip.style.setProperty('--tip-shift', `${shift}px`);
    if (allowAbove && bounds.bottom > document.documentElement.clientHeight - 8
        && tip.parentElement.getBoundingClientRect().top >= bounds.height + 8) {
      tip.dataset.opensUp = 'true';
    }
  }

  function show() {
    positionTooltip();
    setDismissed(false);
  }

  function dismiss() {
    setPinned(false);
    setDismissed(true);
  }

  return (
    <span className="recipe-tooltip" data-pinned={pinned} data-dismissed={dismissed} onPointerEnter={show}>
      <button type="button" className={className} aria-label={label} aria-describedby={describe ? id : undefined}
        aria-disabled={ariaDisabled || undefined}
        onFocus={show} onBlur={dismiss}
        onClick={ariaDisabled ? undefined : onClick ?? (() => {
          positionTooltip();
          setDismissed(pinned);
          setPinned(!pinned);
        })}
        onKeyDown={(event) => {
          if (event.key === 'Escape') dismiss();
        }}
      >
        {children}
      </button>
      <span id={id} ref={tooltip} className="recipe-tooltip-content" role="tooltip" aria-hidden={describe ? undefined : true}>
        {content}
      </span>
    </span>
  );
}
