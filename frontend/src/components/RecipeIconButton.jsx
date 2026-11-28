import './RecipeIconButton.css';

const iconPaths = {
  edit: 'm14 6 4 4M4 20l4.5-1 11-11a2.8 2.8 0 0 0-4-4l-11 11L4 20Z',
  check: 'm5 12 4 4L19 6',
  refresh: 'M20 10a8 8 0 1 0-.4 5M20 4v6h-6',
  swap: 'M4 8h16m-4-4 4 4-4 4M20 16H4m4-4-4 4 4 4',
  remove: 'M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 10v7m4-7v7',
  add: 'M12 5v14M5 12h14',
  save: 'M4 3h13l3 3v15H4zM8 3v6h8V3M8 21v-8h8v8',
  print: 'M6 9V3h12v6M6 17H3V9h18v8h-3M6 14h12v7H6zM17 12h1',
  download: 'M12 3v12m-5-5 5 5 5-5M4 16v5h16v-5',
};

function RecipeIconButton({ icon, label, className = '', ...props }) {
  return (
    <button type="button" className={`recipe-icon-button ${className}`} title={label} aria-label={label} {...props}>
      <svg viewBox="0 0 24 24" aria-hidden="true">
        <path d={iconPaths[icon]} />
      </svg>
    </button>
  );
}

export default RecipeIconButton;
