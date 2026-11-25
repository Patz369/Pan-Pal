const icons = {
  wheat: <><path d="M12 21V7m0 2c-5 0-7-3-7-6 4 0 7 2 7 6Zm0 4c-5 0-7-2-7-5m7 9c-5 0-7-2-7-5m7-3c5 0 7-3 7-6-4 0-7 2-7 6Zm0 4c5 0 7-2 7-5m-7 9c5 0 7-2 7-5"/><path d="M12 7c-2-2-2-4 0-6 2 2 2 4 0 6Z"/></>,
  crustacean: <><path d="M4 10c0-4 4-7 9-6 6 1 9 5 7 10-1 4-5 6-9 4l-2 3-2-5 5-1-1 3m3-6c0-3-2-5-5-5v5H4m2-5L3 4m4 2L6 2m7 3-1 4m6-1-3 3m5 3-5-1"/><path d="M7 9h.01"/></>,
  egg: <path d="M19 14c0 4-3 7-7 7s-7-3-7-7c0-5 4-11 7-11s7 6 7 11Z"/>,
  fish: <><path d="M3 12c4-5 10-6 15-2l4-3v10l-4-3c-5 4-11 3-15-2Z"/><path d="M7 12h.01M10 8c2 2 2 6 0 8m2-8 3-3 2 4"/></>,
  peanut: <><path d="M20 4c3 3 0 7-3 9-3 1-4 6-7 7-3 2-7 0-7-4 0-3 4-5 6-6 3-2 4-7 8-7 1 0 2 0 3 1Z"/><path d="m7 16 1-1m2 3 1-1m1-5 1-1m2 3 1-1m0-6 1-1m1 3 1-1"/></>,
  soy: <><path d="M21 3c-1 2 0 6-2 7-2 1-1 4-4 6-3 1-4 4-7 3-2 0-3 2-5 2 1-2 0-4 1-6 0-3 4-4 5-6 2-3 5-2 7-4 1-1 3-1 5-2Z"/><path d="M7 15c1 1 3 1 4-1m1-3c1 1 3 1 4-1"/></>,
  milk: <><path d="M8 3h8v4l3 4v10H5V11l3-4V3Zm0 4h8m-11 4h14m-4 0v10m-7-6h4"/></>,
  nut: <><path d="M12 2c5 3 8 8 8 12 0 4-3 7-8 8-5-1-8-4-8-8 0-4 3-9 8-12Z"/><path d="M12 4c-4 5-6 11 0 16 6-5 4-11 0-16Zm0 2v12"/></>,
  celery: <><path d="M7 21c3 1 4 0 5-2l4-9c2 0 4-2 3-4 1-2-2-4-4-2-2-2-4 0-4 2-2 1-2 3-1 4l-4 9c0 1 0 2 1 2Z"/><path d="m9 19 5-11m0 0 1-3m-1 3 3-2"/></>,
  mustard: <><path d="M10 7V4l2-2 2 2v3m-5 0h6v4l3 3v7H6v-7l3-3V7Zm-3 8h12m-12 4h12"/></>,
  sesame: <><path d="M9 4c-2 0-4 2-4 4s2 3 4 2 3-4 0-6Zm9 4c-2-1-4 0-4 2s2 4 4 4 2-5 0-6ZM6 13c-2 0-3 1-3 3s2 3 4 2 1-5-1-5Zm8 3c-2 0-4 2-3 4 1 2 4 2 5 0s0-4-2-4Z"/></>,
  sulfites: <text x="12" y="15.5" textAnchor="middle" fill="currentColor" stroke="none" fontSize="9" fontWeight="800">SO₂</text>,
  lupin: <><path d="M12 22V5m0 14c-3 0-5-1-6-3 3-1 5 1 6 3Zm0 0c3 0 5-1 6-3-3-1-5 1-6 3Z"/><path d="M12 14C7 14 5 11 7 9c1-1 3 0 5 3 2-3 4-4 5-3 2 2 0 5-5 5Zm0-5c-3-3-3-5 0-7 3 2 3 4 0 7Z"/></>,
  mollusc: <><path d="M12 21C7 21 3 16 2 12c0-2 1-3 3-3-1-3 1-5 4-4 1-4 5-4 6 0 3-1 5 1 4 4 2 0 3 1 3 3-1 4-5 9-10 9Z"/><path d="m5 9 5 9M9 5l2 13m4-13-2 13m6-9-5 9m-5 1h6"/></>,
  unknown: <path d="M9 8a3 3 0 1 1 5 2c-2 1-2 2-2 4m0 4h.01"/>,
  info: <><circle cx="12" cy="12" r="9"/><path d="M12 11v5m0-8h.01"/></>,
};

export default function AllergenIcon({ icon }) {
  return (
    <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor"
      strokeWidth="1.65" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true" focusable="false">
      {icons[icon]}
    </svg>
  );
}
