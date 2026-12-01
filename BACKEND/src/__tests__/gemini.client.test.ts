import { env } from '../config/env';
import { cleanApiKey, geminiClient } from '../services/gemini.client';

const okResponse = (text: string) =>
  new Response(JSON.stringify({ candidates: [{ content: { parts: [{ text }] } }] }), { status: 200 });

describe('geminiClient', () => {
  const originalKey = env.geminiApiKey;
  const fetchMock = jest.fn();

  beforeEach(() => {
    env.geminiApiKey = ' "AQ.test-key" ';
    global.fetch = fetchMock as unknown as typeof fetch;
    fetchMock.mockReset();
    jest.spyOn(console, 'error').mockImplementation(() => undefined);
  });

  afterAll(() => {
    env.geminiApiKey = originalKey;
  });

  it('cleans spaces and quotes around the key', () => {
    expect(cleanApiKey(' "AQ.abc" ')).toBe('AQ.abc');
    expect(cleanApiKey("'AIza123'")).toBe('AIza123');
  });

  it('returns the text from Gemini', async () => {
    fetchMock.mockResolvedValueOnce(okResponse('¡Hola!'));
    await expect(geminiClient.generate('sys', [{ role: 'user', text: 'hola' }])).resolves.toBe('¡Hola!');
    expect(fetchMock.mock.calls[0][1].headers['x-goog-api-key']).toBe('AQ.test-key');
  });

  it('retries with the key as a query parameter when the header is rejected', async () => {
    fetchMock
      .mockResolvedValueOnce(new Response('{"error":{"code":401}}', { status: 401 }))
      .mockResolvedValueOnce(okResponse('ok'));
    await expect(geminiClient.generate('sys', [{ role: 'user', text: 'hola' }])).resolves.toBe('ok');
    expect(fetchMock.mock.calls[1][0]).toContain('?key=AQ.test-key');
  });

  it('falls back to another model when the configured one does not exist', async () => {
    fetchMock
      .mockResolvedValueOnce(new Response('{}', { status: 404 }))
      .mockResolvedValueOnce(okResponse('ok'));
    await geminiClient.generate('sys', [{ role: 'user', text: 'hola' }]);
    expect(fetchMock.mock.calls[1][0]).toContain('gemini-flash-lite-latest');
  });

  it('tries the next free model when Gemini is overloaded', async () => {
    fetchMock
      .mockResolvedValueOnce(new Response('{"error":{"code":503}}', { status: 503 }))
      .mockResolvedValueOnce(new Response('{"error":{"code":503}}', { status: 503 }))
      .mockResolvedValueOnce(okResponse('ok'));
    await expect(geminiClient.generate('sys', [{ role: 'user', text: 'hola' }])).resolves.toBe('ok');
    expect(fetchMock.mock.calls[2][0]).toContain('gemini-2.5-flash');
  });

  it('explains when every model is overloaded', async () => {
    fetchMock.mockImplementation(async () => new Response('{}', { status: 503 }));
    await expect(geminiClient.generate('sys', [{ role: 'user', text: 'x' }])).rejects.toThrow(/muy ocupado/);
    expect(fetchMock).toHaveBeenCalledTimes(4);
  });

  it('explains an invalid key and an exhausted quota', async () => {
    fetchMock.mockResolvedValue(new Response('{}', { status: 401 }));
    await expect(geminiClient.generate('sys', [{ role: 'user', text: 'x' }])).rejects.toThrow(/rechazó la clave/);
    fetchMock.mockReset();
    fetchMock.mockImplementation(async () => new Response('{}', { status: 429 }));
    await expect(geminiClient.generate('sys', [{ role: 'user', text: 'x' }])).rejects.toThrow(/descansando/);
  });
});
