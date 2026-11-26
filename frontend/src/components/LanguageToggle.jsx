import { useTranslation } from 'react-i18next';
import './LanguageToggle.css';

// Svenska flaggan, kvadratisk så att den kan klippas rund i knoppen
function SwedishFlag() {
  return (
    <svg viewBox="0 0 20 20" aria-hidden="true">
      <rect width="20" height="20" fill="#006aa7" />
      <rect x="6" width="3" height="20" fill="#fecc02" />
      <rect y="8.5" width="20" height="3" fill="#fecc02" />
    </svg>
  );
}

// Förenklad brittisk flagga i samma format
function BritishFlag() {
  return (
    <svg viewBox="0 0 60 60" aria-hidden="true">
      <rect width="60" height="60" fill="#012169" />
      <path d="M0 0L60 60M60 0L0 60" stroke="#fff" strokeWidth="12" />
      <path d="M0 0L60 60M60 0L0 60" stroke="#c8102e" strokeWidth="4" />
      <path d="M30 0V60M0 30H60" stroke="#fff" strokeWidth="20" />
      <path d="M30 0V60M0 30H60" stroke="#c8102e" strokeWidth="12" />
    </svg>
  );
}

// Reglage bredvid tema- och animationsreglagen som byter mellan svenska och engelska.
// Valet sparas i localStorage av i18n/index.js.
function LanguageToggle() {
  const { t, i18n } = useTranslation();
  const isEnglish = i18n.language === 'en';

  function toggleLanguage() {
    i18n.changeLanguage(isEnglish ? 'sv' : 'en');
  }

  return (
    <button
      type="button"
      role="switch"
      aria-checked={isEnglish}
      className={isEnglish ? 'theme-toggle language-toggle is-on' : 'theme-toggle language-toggle'}
      onClick={toggleLanguage}
      title={t('language.toggle')}
    >
      <span className="theme-toggle__track" aria-hidden="true">
        <span className="theme-toggle__thumb">{isEnglish ? <BritishFlag /> : <SwedishFlag />}</span>
      </span>
      <span className="visually-hidden">{t('language.toggle')}</span>
    </button>
  );
}

export default LanguageToggle;
