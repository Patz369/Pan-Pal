import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import './MotionToggle.css';

// Användarens sparade val gäller först, annars datorns inställning för minskad rörelse
function getInitialMotion() {
  const saved = localStorage.getItem('motion');
  if (saved === 'on' || saved === 'off') {
    return saved;
  }
  return window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'off' : 'on';
}

function PlayIcon() {
  return (
    <svg viewBox="0 0 24 24" width="12" height="12" fill="currentColor">
      <path d="M8 5.5v13l10-6.5z" />
    </svg>
  );
}

function PauseIcon() {
  return (
    <svg viewBox="0 0 24 24" width="12" height="12" fill="currentColor">
      <rect x="6.5" y="5.5" width="4" height="13" rx="1" />
      <rect x="13.5" y="5.5" width="4" height="13" rx="1" />
    </svg>
  );
}

// Reglage under temaknappen som slår på och av animationerna på sidorna (SideArt)
function MotionToggle() {
  const { t } = useTranslation();
  const [motion, setMotion] = useState(getInitialMotion);
  const isOn = motion === 'on';

  // Sätter data-motion på <html>, som SideArt.css läser av
  useEffect(() => {
    document.documentElement.dataset.motion = motion;
  }, [motion]);

  function toggleMotion() {
    const nextMotion = isOn ? 'off' : 'on';
    setMotion(nextMotion);
    localStorage.setItem('motion', nextMotion);
  }

  return (
    <button
      type="button"
      role="switch"
      aria-checked={isOn}
      className={isOn ? 'theme-toggle motion-toggle is-on' : 'theme-toggle motion-toggle'}
      onClick={toggleMotion}
      title={t('motion.toggle')}
    >
      <span className="theme-toggle__track" aria-hidden="true">
        <span className="theme-toggle__thumb">
          {isOn ? <PlayIcon /> : <PauseIcon />}
        </span>
      </span>
      <span className="visually-hidden">{t('motion.toggle')}</span>
    </button>
  );
}

export default MotionToggle;
