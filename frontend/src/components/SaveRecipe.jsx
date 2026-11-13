import { useRef, useState } from 'react';
import { saveRecipe } from '../services/recipeService';
import './SaveRecipe.css';

function SaveRecipe({ recipe }) {
  const [status, setStatus] = useState('idle');
  const [error, setError] = useState('');
  const locked = useRef(false);

  async function handleSave() {
    if (locked.current) return;
    locked.current = true;
    setStatus('saving');
    setError('');
    try {
      await saveRecipe(recipe);
      setStatus('saved');
    } catch (requestError) {
      locked.current = false;
      setStatus('error');
      setError(`Kunde inte spara receptet: ${requestError.message} Försök igen.`);
    }
  }

  return (
    <div className="recipe-save">
      <button type="button" onClick={handleSave} disabled={status === 'saving' || status === 'saved'}>
        {status === 'saving' ? 'Sparar…' : status === 'saved' ? 'Sparat' : 'Spara recept'}
      </button>
      <div role="status" aria-live="polite">
        {status === 'saving' && <p className="save-progress">Sparar receptet…</p>}
        {status === 'saved' && (
          <>
            <div className="save-celebration" aria-hidden="true">
              <svg viewBox="0 0 190 150" focusable="false">
                <ellipse className="bowl-shadow" cx="95" cy="142" rx="43" ry="5" />
                <g className="bowl-bounce">
                  <ellipse className="bowl-inside" cx="95" cy="101" rx="56" ry="12" />
                  <ellipse className="cream-pool" cx="95" cy="101" rx="46" ry="8" />
                  <path className="cream-stream" d="M57 39 C61 52 63 77 70 100" />
                  <g className="whipped-cream">
                    <path className="cream-layer cream-base" d="M48 101 C43 92 52 85 65 86 C66 77 82 77 94 82 C106 74 122 79 125 85 C139 84 146 94 140 101 C124 108 64 109 48 101Z" />
                    <path className="cream-fold cream-base" d="M53 96 C72 104 111 90 136 96" />
                    <path className="cream-layer cream-middle" d="M60 84 C55 76 67 69 78 71 C83 62 98 65 104 69 C116 64 130 72 130 81 C120 90 78 92 60 84Z" />
                    <path className="cream-fold cream-middle" d="M65 79 C83 86 105 75 124 79" />
                    <path className="cream-layer cream-top" d="M76 69 C76 60 85 60 89 55 C94 52 99 56 97 48 C109 52 109 61 104 64 C119 67 118 73 111 75 C98 79 82 78 76 69Z" />
                    <path className="cream-fold cream-top" d="M83 69 C94 73 105 65 102 58" />
                  </g>
                  <g className="balloon-whisk">
                    <path className="whisk-handle" d="M108 26 L102 58" />
                    <path className="whisk-wire" d="M102 57 C82 65 77 93 93 98 C109 103 119 74 102 57Z M102 57 C92 71 86 94 93 98 C101 97 108 73 102 57Z M102 57 L93 98" />
                    <path className="whisk-collar" d="M99 55 L105 57" />
                  </g>
                  <g className="cream-bowl">
                    <path className="bowl-body" d="M39 101 Q43 137 83 140 L107 140 Q147 137 151 101 Q95 117 39 101Z" />
                    <path className="bowl-shade" d="M49 121 Q95 142 141 121 Q129 139 107 140 L83 140 Q61 138 49 121Z" />
                    <path className="bowl-rim" d="M40 101 Q95 118 150 101" />
                    <path className="bowl-highlight" d="M53 114 Q56 122 66 126" />
                  </g>
                  <g className="cherry">
                    <path className="cherry-stem" d="M97 32 Q94 20 104 16" />
                    <path className="cherry-fruit" d="M97 31 C82 25 82 46 93 48 C103 51 112 35 103 31 Q100 29 97 31Z" />
                    <path className="cherry-highlight" d="M91 34 Q88 36 90 39" />
                  </g>
                </g>
                <g className="cream-jug">
                  <path className="jug-handle" d="M31 19 C13 14 15 38 32 34" />
                  <path className="jug-body" d="M29 11 L58 11 L64 18 L57 21 L55 42 Q42 48 31 39Z" />
                  <path className="jug-highlight" d="M36 20 L37 34" />
                </g>
                <g className="ta-da ta-da-left">
                  <path d="M27 80 L17 74 M25 94 L11 94 M28 108 L18 114" />
                  <path className="sparkle-star" d="M53 51 L55 57 L61 59 L55 61 L53 67 L51 61 L45 59 L51 57Z" />
                </g>
                <g className="ta-da ta-da-right">
                  <path d="M163 80 L173 74 M165 94 L179 94 M162 108 L172 114" />
                  <path className="sparkle-star" d="M141 48 L143 54 L149 56 L143 58 L141 64 L139 58 L133 56 L139 54Z" />
                </g>
              </svg>
            </div>
            <p className="save-confirmation">✓ Recept sparat!</p>
          </>
        )}
      </div>
      {error && <p className="error-message" role="alert">{error}</p>}
    </div>
  );
}

export default SaveRecipe;
