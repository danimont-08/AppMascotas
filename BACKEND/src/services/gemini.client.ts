// Cliente mínimo para la API de Gemini (Google AI Studio) usando fetch, sin dependencias extra.
import { env } from '../config/env';
import { ApiError } from '../utils/errors';

export interface GeminiMessage {
  role: 'user' | 'model';
  text: string;
}

const GEMINI_URL = 'https://generativelanguage.googleapis.com/v1beta/models';
const TIMEOUT_MS = 25_000;

export const geminiClient = {
  isConfigured(): boolean {
    return env.geminiApiKey.trim().length > 0;
  },

  async generate(systemPrompt: string, messages: GeminiMessage[]): Promise<string> {
    if (!this.isConfigured()) {
      throw new ApiError(503, 'El asistente todavía no está configurado en el servidor.');
    }

    let response: Response;
    try {
      response = await fetch(`${GEMINI_URL}/${encodeURIComponent(env.geminiModel)}:generateContent`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'x-goog-api-key': env.geminiApiKey,
        },
        body: JSON.stringify({
          systemInstruction: { parts: [{ text: systemPrompt }] },
          contents: messages.map((m) => ({ role: m.role, parts: [{ text: m.text }] })),
          generationConfig: { temperature: 0.6 },
        }),
        signal: AbortSignal.timeout(TIMEOUT_MS),
      });
    } catch (error) {
      console.error('Gemini no respondió:', error);
      throw new ApiError(503, 'El asistente no está disponible en este momento. Intenta de nuevo en un rato.');
    }

    if (response.status === 429) {
      // Se agotó la cuota gratuita (por minuto o por día).
      throw new ApiError(503, 'El asistente está descansando un momento 😺. Intenta de nuevo más tarde.');
    }

    if (!response.ok) {
      const detail = await response.text().catch(() => '');
      console.error(`Gemini respondió ${response.status}: ${detail.slice(0, 500)}`);
      throw new ApiError(503, 'El asistente no está disponible en este momento. Intenta de nuevo en un rato.');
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
