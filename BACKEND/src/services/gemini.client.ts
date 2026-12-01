// Cliente mínimo para la API de Gemini (Google AI Studio) usando fetch, sin dependencias extra.
import { env } from '../config/env';
import { ApiError } from '../utils/errors';

export interface GeminiMessage {
  role: 'user' | 'model';
  text: string;
}

const GEMINI_URL = 'https://generativelanguage.googleapis.com/v1beta/models';
// Modelos gratuitos de respaldo: si uno está saturado (503), sin cuota (429) o no existe (404), se prueba el siguiente.
const FALLBACK_MODELS = ['gemini-flash-lite-latest', 'gemini-2.5-flash', 'gemini-2.5-flash-lite'];
const TIMEOUT_MS = 12_000;
const RETRY_DELAY_MS = 800;

const wait = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms));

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

    const models = [env.geminiModel, ...FALLBACK_MODELS.filter((m) => m !== env.geminiModel)];
    let keyMode: KeyMode = 'header';
    let response: Response | null = null;
    let detail = '';

    // Recorre los modelos: si Google rechaza la clave en la cabecera se repite con ?key= (claves nuevas "AQ."),
    // y si el modelo está saturado, sin cuota o no existe, se pasa al siguiente modelo gratuito.
    for (let i = 0; i < models.length; i += 1) {
      const model = models[i];
      try {
        response = await callGemini(model, keyMode, body);
      } catch (error) {
        console.error(`[asistente] No se pudo conectar con Gemini (modelo ${model}):`, error);
        response = null;
        detail = '';
        if (i < models.length - 1) await wait(RETRY_DELAY_MS);
        continue;
      }
      if (response.ok) break;

      detail = await response.text().catch(() => '');
      console.error(`[asistente] Gemini respondió ${response.status} (modelo ${model}, clave por ${keyMode}): ${detail.slice(0, 800)}`);

      if ((response.status === 401 || response.status === 403) && keyMode === 'header') {
        keyMode = 'query';
        i -= 1; // mismo modelo, otra forma de enviar la clave
        continue;
      }
      if ([404, 429, 500, 503].includes(response.status) && i < models.length - 1) {
        if (response.status !== 404) await wait(RETRY_DELAY_MS);
        continue;
      }
      break;
    }

    if (!response || !response.ok) {
      const status = response?.status ?? 0;
      if (status === 0) {
        throw new ApiError(503, UNAVAILABLE);
      }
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
      if (status === 503 || status === 500) {
        throw new ApiError(503, 'Gemini está muy ocupado en este momento 😿. Intenta de nuevo en unos minutos.');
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
