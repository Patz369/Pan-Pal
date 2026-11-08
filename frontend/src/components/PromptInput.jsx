import { useState } from 'react';
import { sendPrompt } from '../services/aiService';

function PromptInput() {
  const [text, setText] = useState('');
  const [status, setStatus] = useState('');

  async function handleSubmit(event) {
    event.preventDefault();
    if (!text.trim()) return;

    setStatus('Skickar...');
    try {
      await sendPrompt(text);
      setStatus('Skickat!');
    } catch (error) {
      setStatus(`Kunde inte nå AI-tjänsten: ${error.message}`);
    }
  }

  return (
    <form className="prompt-form" onSubmit={handleSubmit}>
      <label htmlFor="prompt">Vad vill du laga?</label>
      <textarea
        id="prompt"
        value={text}
        onChange={(event) => setText(event.target.value)}
        rows={4}
        maxLength={4000}
      />
      <button type="submit">Skicka</button>
      {status && <p>{status}</p>}
    </form>
  );
}

export default PromptInput;
