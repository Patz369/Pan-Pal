import { useTranslation } from 'react-i18next';
import FoodTidbits from './FoodTidbits';
import ProductListGuide from './ProductListGuide';
import './SidePanels.css';

// Två kort på varje sida, mellan de gröna kilarna (SideArt).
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
      {PANELS.map(({ id, side, position, textKey }) => {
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
                  <p className="side-panel__placeholder">{t(`sidePanels.${textKey}.text`)}</p>
                  {textKey === 'guides' && <ProductListGuide />}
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
