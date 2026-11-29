const paths = {
  list: 'M9 6h12M9 12h12M9 18h12M4 6h.01M4 12h.01M4 18h.01',
  edit: 'm14 6 4 4M4 20l4.5-1 11-11a2.8 2.8 0 0 0-4-4l-11 11L4 20Z',
  meal: 'M4 3v5a3 3 0 0 0 6 0V3M7 3v18m12 0V3c-2.8 0-4 3.5-4 7v2h4',
  link: 'M10 13.5 14 9.5m-6.5 6 1.3-1.3m6.4-4.4 1.3-1.3m-7.6 2.7-2.7 2.7a3 3 0 1 0 4.2 4.2l2.7-2.7m2-2 2.7-2.7a3 3 0 1 0-4.2-4.2l-2.7 2.7',
  close: 'm6 6 12 12M18 6 6 18',
  check: 'm5 12 4 4L19 6',
  remove: 'M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 10v7m4-7v7',
  plus: 'M6 12h12M12 6v12',
};

export default function PotIcon({ icon }) {
  return (
    <svg className="pot-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"
      strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d={paths[icon]} />
    </svg>
  );
}
