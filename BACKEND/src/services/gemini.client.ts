// Cliente mínimo para la API de Gemini (Google AI Studio) usando fetch, sin dependencias extra.
import { env } from '../config/env';
import { ApiError } from '../utils/errors';

export interface GeminiMessage {
  role: 'user' | 'model';
  text: string;
}

const GEMINI_URL = 'https://generativelanguage.googleapis.com/v1beta/models';
const FALLBACK_MODEL = 'gemini-2.5-flash';
const TIMEOUT_MS = 25_000;

const UNAVAILABLE = 'El asistente no está disponible en este momento. Intenta de nuevo en un rato.';

/** Quita espacios y comillas que a veces quedan al pegar la clave en .env. */
export const cleanApiKey = (raw: string): string => raw.trim().replace(/^['"]|['"]$/g, '').trim();

type KeyMode = 'header' | 'query';

const callGemini = async (model: string, keyMode: KeyMode, body: string): Promise<Response> => {
  const key = cleanApiKey(env.geminiApiKey);
  const base = `${GEMINI_URL}/${encodeURIComponent(model)}:generateContent`;
  const url = keyMode === 'query' ? `${base}?key=${encodeURIComponent(key)}` : base;
  const headers: Record<string, string> = { 'Content-Type': 'application/json' };
  if (keyMode === 'header') headers['x-goog-api-key'] = key;
  return fetch(url, { method: 'POST', headers, body, signal: AbortSignal.timeout(TIMEOUT_MS) });
};

export const geminiClient = {
  isConfigured(): boolean {
    return cleanApiKey(env.geminiApiKey).length > 0;
  },

  async generate(systemPrompt: string, messages: GeminiMessage[]): Promise<string> {
    if (!this.isConfigured()) {
      throw new ApiError(503, 'El asistente todavía no está configurado en el servidor (falta GEMINI_API_KEY).');
    }

    const body = JSON.stringify({
      systemInstruction: { parts: [{ text: systemPrompt }] },
      contents: messages.map((m) => ({ role: m.role, parts: [{ text: m.text }] })),
      generationConfig: { temperature: 0.6 },
    });

    let model = env.geminiModel;
    let keyMode: KeyMode = 'header';
    let response: Response | null = null;
    let detail = '';

    // Hasta 3 intentos: si el modelo no existe se usa otro, y si Google rechaza la clave
    // en la cabecera se prueba enviándola como ?key= (las claves nuevas "AQ." a veces lo necesitan).
    for (let attempt = 0; attempt < 3; attempt += 1) {
      try {
        response = await callGemini(model, keyMode, body);
      } catch (error) {
        console.error('[asistente] No se pudo conectar con Gemini:', error);
        throw new ApiError(503, UNAVAILABLE);
      }
      if (response.ok) break;

      detail = await response.text().catch(() => '');
      console.error(`[asistente] Gemini respondió ${response.status} (modelo ${model}, clave por ${keyMode}): ${detail.slice(0, 800)}`);

      if (response.status === 404 && model !== FALLBACK_MODEL) {
        model = FALLBACK_MODEL;
        continue;
      }
      if ((response.status === 401 || response.status === 403) && keyMode === 'header') {
        keyMode = 'query';
        continue;
      }
      break;
    }

    if (!response || !response.ok) {
      const status = response?.status ?? 0;
      if (status === 429) {
        // Se agotó la cuota gratuita (por minuto o por día).
        throw new ApiError(503, 'El asistente está descansando un momento 😺. Intenta de nuevo más tarde.');
      }
      if (status === 400 && /API_KEY_INVALID|API key not valid/i.test(detail)) {
        throw new ApiError(503, 'La clave de Gemini del servidor no es válida. Revisa GEMINI_API_KEY en el .env del backend.');
      }
      if (status === 401 || status === 403) {
        throw new ApiError(503, 'Google rechazó la clave de Gemini del servidor. Revisa GEMINI_API_KEY en el .env del backend.');
      }
      if (status === 400 && /location is not supported|FAILED_PRECONDITION/i.test(detail)) {
        throw new ApiError(503, 'Gemini no está disponible para esta cuenta o país en el nivel gratuito.');
      }
      throw new ApiError(503, UNAVAILABLE);
    }

    const data = (await response.json()) as {
      candidates?: Array<{ content?: { parts?: Array<{ text?: string; thought?: boolean }> } }>;
    };
    const text = (data.candidates?.[0]?.content?.parts ?? [])
      .filter((p) => !p.thought && typeof p.text === 'string')
      .map((p) => p.text)
      .join('')
      .trim();

    if (!text) {
      return 'Mmm, no supe qué responder a eso. ¿Me lo preguntas de otra forma? 🐾';
    }
    return text;
  },
};
