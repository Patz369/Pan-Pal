import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { sendPrompt } from '../services/aiService';
import { buildPrompt, DIET_PREFERENCES } from '../services/buildPrompt';
import AiReply from './AiReply';
import AllergenIcon from './AllergenIcon';
import RecipeTooltip from './RecipeTooltip';
import studentHelpStill from './student-help-still.webp';
import './PromptInput.css';

const MIN_PORTIONS = 1;
const MAX_PORTIONS = 1000;

function PromptInput({ inspirationVisit }) {
  const { t, i18n } = useTranslation();
  const [wish, setWish] = useState('');
  const [studentMode, setStudentMode] = useState(false);
  const [preferences, setPreferences] = useState([]);
  const [portions, setPortions] = useState(4);
  const [isGenerating, setIsGenerating] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [reply, setReply] = useState(null);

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

  // dietPreferences följer med till ai-service, som tar bort produkter som inte passar ur avtalslistan
  async function generateRecipe(prompt, dietPreferences, studentOptions, previousRecipeName) {
    if (isGenerating) return;

    setIsGenerating(true);
    setErrorMessage('');
    if (!previousRecipeName) setReply(null);
    try {
      const message = previousRecipeName
        ? `${prompt}\n${t('prompt.tryDifferent', { name: previousRecipeName.slice(0, 45) })}`
        : prompt;
      const data = await sendPrompt(message, dietPreferences, studentOptions);
      setReply((current) => ({
        text: data.response, prompt, preferences: dietPreferences, studentOptions, id: (current?.id ?? 0) + 1,
      }));
    } catch (error) {
      const showDetail = ['PRODUCT_LIST_REQUIRED', 'AI_INPUT_TOO_LARGE', 'AI_INVALID_RECIPE'].includes(error.code);
      setErrorMessage(showDetail ? error.message : t('prompt.aiError', { message: error.message }));
    } finally {
      setIsGenerating(false);
    }
  }

  function handleSubmit(event) {
    event.preventDefault();
    if (!wish.trim()) return;
    const language = i18n.language;
    if (studentMode) {
      generateRecipe(wish.trim(), preferences, { portions, language });
    } else {
      generateRecipe(buildPrompt({ wish, preferences, portions, language }), preferences);
    }
  }

  return (
    <>
      <form className="prompt-form" onSubmit={handleSubmit}>
        <div className="prompt-wish">
          <label htmlFor="prompt">{t('prompt.label')}</label>
          <textarea
            id="prompt"
            value={wish}
            onChange={(event) => setWish(event.target.value)}
            placeholder={studentMode ? t('prompt.studentPlaceholder') : undefined}
            rows={3}
            maxLength={3800}
          />
        </div>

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
            <div className="student-mode">
              <label>
                <input type="checkbox" checked={studentMode} onChange={(event) => setStudentMode(event.target.checked)} />
                {t('prompt.studentMode')}
              </label>
              <RecipeTooltip className="student-help-button" label={t('prompt.studentHelpLabel')} describe allowAbove content={(
                <>
                  <span>{t('prompt.studentHelp')}</span>
                  <img className="student-help-image" src={studentHelpStill} width="220" height="176" alt="" />
                </>
              )}>
                <AllergenIcon icon="unknown" />
              </RecipeTooltip>
            </div>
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
      {reply && (
        <div hidden={isGenerating}>
          <AiReply
            key={reply.id}
            text={reply.text}
            studentMode={Boolean(reply.studentOptions)}
            recipeLanguage={reply.studentOptions?.language}
            inspirationVisit={inspirationVisit}
            onRegenerate={(recipeName) => generateRecipe(reply.prompt, reply.preferences, reply.studentOptions, recipeName)}
          />
        </div>
      )}
    </>
  );
}

export default PromptInput;
