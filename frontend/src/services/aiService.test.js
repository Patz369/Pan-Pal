import { describe, it, expect, vi, afterEach } from 'vitest';
import { sendPrompt } from './aiService';

afterEach(() => {
  vi.restoreAllMocks();
});

describe('sendPrompt', () => {

  it('skickar meddelandet som JSON till ai-servicens chat-endpoint', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ reply: 'ok' }), { status: 200 })
    );

    await sendPrompt('Vad kan jag laga med kyckling?');

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringMatching(/\/api\/ai\/chat$/),
      expect.objectContaining({
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: 'Vad kan jag laga med kyckling?' }),
      })
    );
  });

  it('kastar ett fel när ai-service svarar med felstatus', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response('', { status: 400 })
    );

    await expect(sendPrompt('test')).rejects.toThrow('400');
  });
});
