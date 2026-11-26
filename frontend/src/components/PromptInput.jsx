import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { sendPrompt } from '../services/aiService';
import { buildPrompt, DIET_PREFERENCES } from '../services/buildPrompt';
import AiReply from './AiReply';
import './PromptInput.css';

const MIN_PORTIONS = 1;
const MAX_PORTIONS = 1000;

function PromptInput({ inspirationVisit }) {
  const { t, i18n } = useTranslation();
  const [wish, setWish] = useState('');
  const [preferences, setPreferences] = useState([]);
  const [portions, setPortions] = useState(4);
  const [isGenerating, setIsGenerating] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [reply, setReply] = useState('');

  function togglePreference(preference) {
    setPreferences((current) =>
      current.includes(preference)
        ? current.filter((p) => p !== preference)
        : [...current, preference]
    );
  }

  function handlePortionsChange(event) {
    const value = Number(event.target.value) || MIN_PORTIONS;
    setPortions(Math.min(MAX_PORTIONS, Math.max(MIN_PORTIONS, value)));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    if (isGenerating || !wish.trim()) return;

    setIsGenerating(true);
    setErrorMessage('');
    setReply('');
    try {
      const data = await sendPrompt(buildPrompt({ wish, preferences, portions, language: i18n.language }));
      setReply(data.response);
    } catch (error) {
      const showDetail = error.code === 'PRODUCT_LIST_REQUIRED' || error.code === 'AI_INPUT_TOO_LARGE';
      setErrorMessage(showDetail ? error.message : t('prompt.aiError', { message: error.message }));
    } finally {
      setIsGenerating(false);
    }
  }

  return (
    <>
      <form className="prompt-form" onSubmit={handleSubmit}>
        <label htmlFor="prompt">{t('prompt.label')}</label>
        <textarea
          id="prompt"
          value={wish}
          onChange={(event) => setWish(event.target.value)}
          rows={3}
          maxLength={3800}
        />

        <fieldset className="diet-preferences">
          <legend>{t('prompt.legend')}</legend>
          <div className="diet-options">
            {DIET_PREFERENCES.map((preference) => (
              <label key={preference}>
                <input
                  type="checkbox"
                  checked={preferences.includes(preference)}
                  onChange={() => togglePreference(preference)}
                />
                {/* Värdet skickas på svenska till AI:n, bara etiketten översätts */}
                {t(`prompt.diet.${preference}`)}
              </label>
            ))}
          </div>
          <div className="portions-field">
            <label htmlFor="portions">{t('prompt.portions')}</label>
            <input
              id="portions"
              type="number"
              min={MIN_PORTIONS}
              max={MAX_PORTIONS}
              value={portions}
              onChange={handlePortionsChange}
            />
          </div>
        </fieldset>
        <button className="prompt-submit" type="submit" disabled={isGenerating}>{t('prompt.submit')}</button>
        <div role="status">
          {isGenerating && (
            <p className="recipe-generation-status">
              <span className="recipe-generation-pot" aria-hidden="true">
                <img className="recipe-generation-pot-lid" src="/pot-patrol-polismossa.png" alt="" />
                <span className="recipe-generation-pot-body">
                  <img src="/pot-patrol-polismossa.png" alt="" />
                </span>
              </span>
              {t('prompt.generating')}
            </p>
          )}
          {errorMessage && <p>{errorMessage}</p>}
        </div>
      </form>
      <AiReply text={reply} inspirationVisit={inspirationVisit} />
    </>
  );
}

export default PromptInput;
