import './RecipeIconButton.css';

const iconPaths = {
  edit: 'm14 6 4 4M4 20l4.5-1 11-11a2.8 2.8 0 0 0-4-4l-11 11L4 20Z',
  check: 'm5 12 4 4L19 6',
  cancel: 'M6 6l12 12M18 6 6 18',
  refresh: 'M20 10a8 8 0 1 0-.4 5M20 4v6h-6',
  swap: 'M4 8h16m-4-4 4 4-4 4M20 16H4m4-4-4 4 4 4',
  remove: 'M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 10v7m4-7v7',
  add: 'M12 5v14M5 12h14',
  bookmark: 'M6 3h12v18l-6-4-6 4Z',
  save: 'M4 3h13l3 3v15H4zM8 3v6h8V3M8 21v-8h8v8',
  print: 'M6 9V3h12v6M6 17H3V9h18v8h-3M6 14h12v7H6zM17 12h1',
  download: 'M12 3v12m-5-5 5 5 5-5M4 16v5h16v-5',
  dice: 'M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2ZM8 8h.01M16 8h.01M12 12h.01M8 16h.01M16 16h.01',
};

export function RecipeIcon({ icon }) {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      <path d={iconPaths[icon]} />
    </svg>
  );
}

function RecipeIconButton({ icon, label, showLabel = false, className = '', ...props }) {
  return (
    <button type="button" className={`recipe-icon-button ${className}`} title={label} aria-label={label} {...props}>
      <RecipeIcon icon={icon} />
      {showLabel && <span>{label}</span>}
    </button>
  );
}

export default RecipeIconButton;
