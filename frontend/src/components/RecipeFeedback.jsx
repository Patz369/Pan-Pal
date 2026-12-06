import { useTranslation } from 'react-i18next';
import ChefMascot from './ChefMascot';

export function PortionStub({ portions, language }) {
  const { t } = useTranslation(undefined, { lng: language });
  return (
    <div className="portion-stub" lang={language}>
      <span>{t('panPal.servings')}</span>
      <strong>{portions}</strong>
      <ChefMascot />
    </div>
  );
}

export function ProduceCrate({ message, pending = false }) {
  return (
    <div className="produce-feedback" role="status">
      {message && <>
        <svg viewBox="0 0 60 41" width="48" height="33" aria-hidden="true">
          <g className="crate-produce" stroke="#532e25" strokeWidth="1.4" strokeLinejoin="round">
            <path fill="#f58936" d="M13 11q5-4 8 1l-5 19Z"/><path fill="#688647" d="m15 12-6-7 6 2 1-6 4 5 4-3-3 8Z"/>
            <circle fill="#e24f32" cx="30" cy="18" r="8"/><path fill="#47713a" d="m25 11 4 1 1-6 2 5 5-2-3 5Z"/>
            <path fill="#729444" d="m41 14-4-7 6 2 2-7 3 7 4-3-6 10Z"/>
            <path fill="#da5270" d="M40 14q12-4 11 5-1 5-8 9l-3 3 1-5q-8-8-1-12Z"/>
          </g>
          <path fill="#cc945c" stroke="#694329" strokeWidth="2" d="M4 20h51l-3 17H7Z"/>
          <path stroke="#80512f" strokeWidth="2" d="M6 25h46M7 31h45"/>
          {!pending && <g className="crate-check"><circle cx="49" cy="29" r="10" fill="#367547"/><path d="m44 29 3 3 7-8" fill="none" stroke="#fff9df" strokeWidth="2.6" strokeLinecap="round"/></g>}
        </svg>
        <span>{message}</span>
      </>}
    </div>
  );
}
