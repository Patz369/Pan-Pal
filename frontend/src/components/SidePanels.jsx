import './SidePanels.css';

// Fyra tomma kort, två i mitten av varje sidoyta mellan de gröna kilarna (SideArt).
// Platshållare för framtida innehåll, t.ex. guider eller data från ett mat-API.
const PANELS = [
  { id: 'genvagar', side: 'left', position: 'top', title: 'Snabblänkar',
    text: 'Plats för genvägar, t.ex. till andra sidor eller verktyg.' },
  { id: 'guider', side: 'right', position: 'top', title: 'Guider',
    text: 'Plats för guider och tutorials, t.ex. hur avtalslistan fungerar.' },
  { id: 'matdata', side: 'left', position: 'bottom', title: 'Matdata',
    text: 'Plats för data från ett matrelaterat API, t.ex. säsongens råvaror.' },
  { id: 'om', side: 'right', position: 'bottom', title: 'Om',
    text: 'Plats för information om Pot Patrol och kontaktuppgifter.' },
];

function SidePanels() {
  return (
    <>
      {PANELS.map(({ id, side, position, title, text }) => (
        <aside key={id} className={`side-panel side-panel--${side} side-panel--${position}`} aria-label={title}>
          <div className="side-panel__inner">
            <h2>{title}</h2>
            <p className="side-panel__placeholder">{text}</p>
          </div>
        </aside>
      ))}
    </>
  );
}

export default SidePanels;
