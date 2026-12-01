import { useTranslation } from 'react-i18next';
import FoodTidbits from './FoodTidbits';
import ProductListGuide from './ProductListGuide';
import './SidePanels.css';

const CONTACT_EMAIL = 'patrik.wennerberg.java25@edu.edugrade.se';

// Två kort på varje sida, mellan de gröna kilarna (SideArt).
// Matbutiker i bokstavsordning, så att ingen kedja lyfts fram framför en annan.
// Namnen är egennamn och översätts inte.
const GROCERY_LINKS = [
  { name: 'City Gross', url: 'https://www.citygross.se' },
  { name: 'Coop', url: 'https://www.coop.se' },
  { name: 'Hemköp', url: 'https://www.hemkop.se' },
  { name: 'ICA', url: 'https://www.ica.se' },
  { name: 'Lidl', url: 'https://www.lidl.se' },
  { name: 'Mathem', url: 'https://www.mathem.se' },
  { name: 'Martin & Servera', url: 'https://www.martinservera.se' },
  { name: 'Willys', url: 'https://www.willys.se' },
];

// Liten varukorg i samma linjestil som menyikonerna
function CartIcon() {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"
      strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d="M3 4h2l2.4 11h10.2L20 8H6.2M10 20h.01M17 20h.01" />
    </svg>
  );
}

// Rubrik och text finns i språkfilerna under sidePanels.<textKey>. Kort med links visar länkar i stället för text.
const PANELS = [
  { id: 'genvagar', side: 'left', position: 'top', textKey: 'shortcuts', links: GROCERY_LINKS },
  { id: 'guider', side: 'right', position: 'top', textKey: 'guides' },
  { id: 'matdata', side: 'left', position: 'bottom', textKey: 'foodData' },
  { id: 'om', side: 'right', position: 'bottom', textKey: 'about' },
];

function SidePanels() {
  const { t } = useTranslation();
  return (
    <>
      {PANELS.map(({ id, side, position, textKey, links }) => {
        const foodPanel = id === 'matdata';
        const title = t(`sidePanels.${textKey}.title`);
        return (
          <aside key={id}
            className={`side-panel side-panel--${side} side-panel--${position}${foodPanel ? ' side-panel--food' : ''}`}
            aria-label={title}
          >
            <div className="side-panel__inner">
              {foodPanel ? <FoodTidbits /> : (
                <>
                  <h2>{title}</h2>
                  {links ? (
                    <ul className="side-panel__links">
                      {links.map(({ name, url }) => (
                        <li key={url}>
                          <a className="side-panel__link" href={url} target="_blank" rel="noopener noreferrer">
                            <CartIcon />
                            {name}
                            <span className="visually-hidden"> ({t('sidePanels.newTab')})</span>
                          </a>
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p className="side-panel__placeholder">{t(`sidePanels.${textKey}.text`)}</p>
                  )}
                  {textKey === 'guides' && <ProductListGuide />}
                  {textKey === 'about' && (
                    <div className="side-panel__contact">
                      <p>{t('sidePanels.about.emailLabel')} <a href={`mailto:${CONTACT_EMAIL}`}>{CONTACT_EMAIL}</a></p>
                      <p>{t('sidePanels.about.exampleAddress')}</p>
                      <p>{t('sidePanels.about.examplePhone')}</p>
                    </div>
                  )}
                </>
              )}
            </div>
          </aside>
        );
      })}
    </>
  );
}

export default SidePanels;
