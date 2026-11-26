import { useTranslation } from 'react-i18next';
import './RecipeSearchLoader.css';

// Ett förstoringsglas som letar runt i en liten hög med receptkort medan sökningen pågår
function RecipeSearchLoader() {
  const { t } = useTranslation();
  return (
    <div className="recipe-search-loader" role="status">
      <svg className="recipe-search-art" viewBox="0 0 140 100" aria-hidden="true" focusable="false">
        <g className="search-card search-card-back">
          <rect x="34" y="16" width="62" height="72" rx="7" />
        </g>
        <g className="search-card search-card-front">
          <rect x="42" y="10" width="62" height="72" rx="7" />
          <path className="search-card-title" d="M51 24 H86" />
          <path className="search-card-line search-card-line-1" d="M51 36 H95" />
          <path className="search-card-line search-card-line-2" d="M51 46 H89" />
          <path className="search-card-line search-card-line-3" d="M51 56 H93" />
          <path className="search-card-line search-card-line-4" d="M51 66 H80" />
        </g>

        <path className="search-sparkle search-sparkle-1" d="M24 30 L26 36 L32 38 L26 40 L24 46 L22 40 L16 38 L22 36Z" />
        <path className="search-sparkle search-sparkle-2" d="M118 62 L119.5 66.5 L124 68 L119.5 69.5 L118 74 L116.5 69.5 L112 68 L116.5 66.5Z" />
        <path className="search-sparkle search-sparkle-3" d="M114 14 L115 17 L118 18 L115 19 L114 22 L113 19 L110 18 L113 17Z" />

        <g className="search-magnifier">
          <g className="search-magnifier-wobble">
            <path className="search-magnifier-handle" d="M10 10 L24 24" />
            <circle className="search-magnifier-lens" cx="0" cy="0" r="13" />
            <path className="search-magnifier-shine" d="M-7 -4 A8 8 0 0 1 -3 -8" />
          </g>
        </g>
      </svg>
      <p className="recipe-search-text">
        {t('saved.loading')}
        <span className="recipe-search-dots" aria-hidden="true">
          <span>.</span><span>.</span><span>.</span>
        </span>
      </p>
    </div>
  );
}

export default RecipeSearchLoader;
