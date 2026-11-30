import { useTranslation } from 'react-i18next';
import ProductListGuide from './ProductListGuide';
import './SidePanels.css';

const CONTACT_EMAIL = 'patrik.wennerberg.java25@edu.edugrade.se';

// Fyra tomma kort, två i mitten av varje sidoyta mellan de gröna kilarna (SideArt).
// Platshållare för framtida innehåll, t.ex. guider eller data från ett mat-API.
// Rubrik och text finns i språkfilerna under sidePanels.<textKey>
const PANELS = [
  { id: 'genvagar', side: 'left', position: 'top', textKey: 'shortcuts' },
  { id: 'guider', side: 'right', position: 'top', textKey: 'guides' },
  { id: 'matdata', side: 'left', position: 'bottom', textKey: 'foodData' },
  { id: 'om', side: 'right', position: 'bottom', textKey: 'about' },
];

function SidePanels() {
  const { t } = useTranslation();
  return (
    <>
      {PANELS.map(({ id, side, position, textKey }) => (
        <aside key={id} className={`side-panel side-panel--${side} side-panel--${position}`} aria-label={t(`sidePanels.${textKey}.title`)}>
          <div className="side-panel__inner">
            <h2>{t(`sidePanels.${textKey}.title`)}</h2>
            <p className="side-panel__placeholder">{t(`sidePanels.${textKey}.text`)}</p>
            {textKey === 'guides' && <ProductListGuide />}
            {textKey === 'about' && (
              <div className="side-panel__contact">
                <p>{t('sidePanels.about.emailLabel')} <a href={`mailto:${CONTACT_EMAIL}`}>{CONTACT_EMAIL}</a></p>
                <p>{t('sidePanels.about.exampleAddress')}</p>
                <p>{t('sidePanels.about.examplePhone')}</p>
              </div>
            )}
          </div>
        </aside>
      ))}
    </>
  );
}

export default SidePanels;
