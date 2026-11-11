import { useState } from 'react';
import { sendPrompt } from '../services/aiService';
import AiReply from './AiReply';

function PromptInput() {
  const [text, setText] = useState('');
  const [status, setStatus] = useState('');
  const [reply, setReply] = useState('');

  async function handleSubmit(event) {
    event.preventDefault();
    if (!text.trim()) return;

    setStatus('Genererar receptförslag...');
    setReply('');
    try {
      const data = await sendPrompt(text);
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
          value={text}
          onChange={(event) => setText(event.target.value)}
          rows={4}
          maxLength={4000}
        />
        <button type="submit">Skicka</button>
        {status && <p>{status}</p>}
      </form>
      <AiReply text={reply} />
    </>
  );
}

export default PromptInput;
