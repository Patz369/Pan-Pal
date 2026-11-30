// Ikoner för huvudmenyn, i samma stil som CalendarIcon i veckoplaneraren
function NavIcon({ children }) {
  return (
    <svg className="app-nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"
      strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      {children}
    </svg>
  );
}

// Glödlampa för Inspiration
export function InspirationIcon() {
  return <NavIcon><path d="M9 18h6M10 21h4M12 3a6 6 0 0 0-4 10.5c.7.7 1 1.5 1 2.5h6c0-1 .3-1.8 1-2.5A6 6 0 0 0 12 3Z" /></NavIcon>;
}

// Bokmärke för Sparade recept
export function SavedRecipesIcon() {
  return <NavIcon><path d="M6 3h12v18l-6-4-6 4Z" /></NavIcon>;
}

// Lista på skrivplatta för Avtalslista
export function ProductListIcon() {
  return (
    <NavIcon>
      <rect x="5" y="4" width="14" height="17" rx="2" />
      <path d="M9 4V3h6v1M9 10h6M9 14h6M9 18h4" />
    </NavIcon>
  );
}
