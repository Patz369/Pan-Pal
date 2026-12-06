import { describe, it, expect, vi, afterEach } from 'vitest';
import { fetchFoodTidbit, sendPrompt } from './aiService';

// Keycloak finns inte i testerna: ersätt inloggningen med en fast testtoken
vi.mock('../auth/keycloak', () => ({
  authHeader: vi.fn(async () => ({ Authorization: 'Bearer test-token' })),
}));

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
        headers: { 'Content-Type': 'application/json', Authorization: 'Bearer test-token' },
        body: JSON.stringify({ message: 'Vad kan jag laga med kyckling?', studentMode: false }),
      })
    );
  });

  it('skickar med ikryssade kostpreferenser så att ai-service kan filtrera avtalslistan', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ response: 'ok' }), { status: 200 })
    );

    await sendPrompt('Lasagne', ['vegansk', 'glutenfri', 'laktosfri']);

    const body = JSON.parse(fetchMock.mock.calls[0][1].body);
    expect(body).toEqual({ message: 'Lasagne', studentMode: false, preferences: ['vegansk', 'glutenfri', 'laktosfri'] });
  });

  it('skickar Studentläge, portioner och språk som egna fält', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json({ response: '{}' }));
    await sendPrompt('Jag har pasta, tomater och ägg', ['vegetarisk', 'laktosfri'], { portions: 2, language: 'sv' });

    expect(JSON.parse(fetchMock.mock.calls[0][1].body)).toEqual({
      message: 'Jag har pasta, tomater och ägg',
      preferences: ['vegetarisk', 'laktosfri'],
      studentMode: true,
      portions: 2,
      language: 'sv',
    });
  });

  it('kastar ett fel när ai-service svarar med felstatus', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response('', { status: 400 })
    );

    await expect(sendPrompt('test')).rejects.toThrow('400');
  });

  it('förmedlar instruktionen att ladda upp en avtalslista', async () => {
    const problem = { code: 'PRODUCT_LIST_REQUIRED', detail: 'Ladda upp en avtalslista i Produktlista först.' };
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json(problem, { status: 409 }));
    await expect(sendPrompt('Gör en gryta')).rejects.toMatchObject({ code: problem.code, message: problem.detail });
  });
});

describe('fetchFoodTidbit', () => {
  it('hämtar text från backend med autentisering och utan cache', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(Response.json({ text: 'Livefakta' }));

    await expect(fetchFoodTidbit('facts')).resolves.toBe('Livefakta');
    expect(fetchMock).toHaveBeenCalledOnce();
    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringMatching(/\/api\/food\/trivia$/),
      { headers: { Authorization: 'Bearer test-token' }, cache: 'no-store' },
    );
  });

  it('försöker bara en gång till när samma text kommer tillbaka', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce(Response.json({ text: 'Samma skämt' }))
      .mockResolvedValueOnce(Response.json({ text: 'Samma skämt' }));

    await expect(fetchFoodTidbit('jokes', 'Samma skämt')).resolves.toBe('Samma skämt');
    expect(fetchMock).toHaveBeenCalledTimes(2);
    expect(fetchMock.mock.calls.every(([url]) => url.endsWith('/api/food/jokes'))).toBe(true);
  });

  it('propagerar fel utan att försöka igen', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 502 }));

    await expect(fetchFoodTidbit('jokes')).rejects.toThrow();
    expect(fetchMock).toHaveBeenCalledOnce();
  });
});
