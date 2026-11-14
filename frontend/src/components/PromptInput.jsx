import { useState } from 'react';
import { sendPrompt } from '../services/aiService';
import { buildPrompt, DIET_PREFERENCES } from '../services/buildPrompt';
import AiReply from './AiReply';

const MIN_PORTIONS = 1;
const MAX_PORTIONS = 1000;

function PromptInput() {
  const [wish, setWish] = useState('');
  const [preferences, setPreferences] = useState([]);
  const [portions, setPortions] = useState(4);
  const [status, setStatus] = useState('');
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
    if (!wish.trim()) return;

    setStatus('Genererar receptförslag...');
    setReply('');
    try {
      const data = await sendPrompt(buildPrompt({ wish, preferences, portions }));
      setReply(data.response);
      setStatus('');
    } catch (error) {
      setStatus(`Kunde inte nå AI-tjänsten: ${error.message}`);
    }
  }

  return (
    <>
      <form className="prompt-form" onSubmit={handleSubmit}>
        <label htmlFor="prompt">Vad vill du laga?</label>
        <textarea
          id="prompt"
          value={wish}
          onChange={(event) => setWish(event.target.value)}
          rows={3}
          maxLength={3800}
        />

        <fieldset className="diet-preferences">
          <legend>Kostpreferenser</legend>
          {DIET_PREFERENCES.map((preference) => (
            <label key={preference}>
              <input
                type="checkbox"
                checked={preferences.includes(preference)}
                onChange={() => togglePreference(preference)}
              />
              {preference.charAt(0).toUpperCase() + preference.slice(1)}
            </label>
          ))}
        </fieldset>

        <div className="portions-field">
          <label htmlFor="portions">Antal portioner</label>
          <input
            id="portions"
            type="number"
            min={MIN_PORTIONS}
            max={MAX_PORTIONS}
            value={portions}
            onChange={handlePortionsChange}
          />
        </div>

        <button type="submit">Skicka</button>
        {status && <p>{status}</p>}
      </form>
      <AiReply text={reply} />
    </>
  );
}

export default PromptInput;
