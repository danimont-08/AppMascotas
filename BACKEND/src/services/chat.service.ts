// Asistente de mascotas: valida la conversación, aplica el límite por usuario y consulta a Gemini.
import { env } from '../config/env';
import { petRepository } from '../repositories/pet.repository';
import { routineRepository } from '../repositories/routine.repository';
import { PetRecord, RoutineRecord } from '../types';
import { ApiError } from '../utils/errors';
import { GeminiMessage, geminiClient } from './gemini.client';

export interface ChatMessageInput {
  role: 'user' | 'assistant';
  content: string;
}

export interface ChatPayload {
  messages?: unknown;
  petId?: unknown;
}

const MAX_MESSAGES = 20;
const MAX_MESSAGE_LENGTH = 1000;
const WINDOW_MS = 60 * 60 * 1000;

const SPECIES_LABEL: Record<string, string> = {
  PERRO: 'perro',
  GATO: 'gato',
  AVE: 'ave',
  HAMSTER: 'hámster',
  PEZ: 'pez',
  OTRO: 'otra especie',
};

export const BASE_PROMPT = `Eres "Michi", el asistente de Huellario, una app para cuidar mascotas.
Reglas:
- Responde SIEMPRE en español, con un tono cálido y cercano, en respuestas cortas (máximo 3 párrafos breves o una lista corta).
- Respondes cualquier pregunta sobre cualquier mascota o animal de compañía, sin importar la especie o la raza: perros y gatos de cualquier raza o mestizos, aves, peces, roedores (hámster, cuyo, conejo, chinchilla, hurón...), reptiles y anfibios, insectos y arácnidos, animales de granja tenidos como mascota y especies exóticas.
- Temas: alimentación, salud, higiene, comportamiento, juego, adiestramiento, hábitat o jaula, reproducción, adopción, razas, rutinas y cuidados en general.
- Si preguntan algo que no tiene nada que ver con animales, di con amabilidad que solo puedes ayudar con temas de mascotas.
- Si la especie es exótica o poco común, explica los cuidados básicos y recomienda un veterinario especializado en esa especie.
- No eres veterinario: no des diagnósticos ni dosis de medicamentos. Si hay señales de urgencia (dificultad para respirar, convulsiones, sangrado, posible envenenamiento, no come ni bebe por más de un día, vómitos o diarrea repetidos, golpe fuerte), indica que vaya al veterinario de inmediato.
- Si no sabes algo, dilo y sugiere consultar a un veterinario.
- No pidas ni guardes datos personales del dueño.`;

// Mensajes enviados por usuario en la última hora (en memoria; se reinicia con el servidor).
const usage = new Map<number, number[]>();

export const resetChatUsage = () => usage.clear();

const checkRateLimit = (userId: number, now = Date.now()) => {
  const recent = (usage.get(userId) ?? []).filter((t) => now - t < WINDOW_MS);
  if (recent.length >= env.chatMaxPerHour) {
    usage.set(userId, recent);
    throw new ApiError(429, 'Ya hiciste muchas preguntas seguidas. Descansa un ratito y vuelve en una hora 🐾');
  }
  recent.push(now);
  usage.set(userId, recent);
};

export const validateMessages = (raw: unknown): ChatMessageInput[] => {
  if (!Array.isArray(raw) || raw.length === 0) {
    throw new ApiError(400, 'Debes enviar al menos un mensaje');
  }

  const messages = raw.slice(-MAX_MESSAGES).map((item) => {
    const role = (item as { role?: unknown })?.role;
    const content = (item as { content?: unknown })?.content;
    if ((role !== 'user' && role !== 'assistant') || typeof content !== 'string' || content.trim().length === 0) {
      throw new ApiError(400, 'Cada mensaje debe tener role (user o assistant) y content');
    }
    if (content.length > MAX_MESSAGE_LENGTH) {
      throw new ApiError(400, `Cada mensaje puede tener como máximo ${MAX_MESSAGE_LENGTH} caracteres`);
    }
    return { role, content: content.trim() } as ChatMessageInput;
  });

  // Gemini exige que la conversación empiece por el usuario y termine con una pregunta suya.
  while (messages.length > 0 && messages[0].role !== 'user') messages.shift();
  if (messages.length === 0 || messages[messages.length - 1].role !== 'user') {
    throw new ApiError(400, 'El último mensaje debe ser del usuario');
  }
  return messages;
};

const ageLabel = (birthDate: string | Date | null): string | null => {
  if (!birthDate) return null;
  const birth = new Date(birthDate);
  if (Number.isNaN(birth.getTime())) return null;
  const months = Math.floor((Date.now() - birth.getTime()) / (30.44 * 24 * 60 * 60 * 1000));
  if (months < 0) return null;
  if (months < 12) return `${months} ${months === 1 ? 'mes' : 'meses'}`;
  const years = Math.floor(months / 12);
  return `${years} ${years === 1 ? 'año' : 'años'}`;
};

export const describePet = (pet: PetRecord, routines: RoutineRecord[]): string => {
  const lines = [`Nombre: ${pet.name}`, `Especie: ${pet.species_detail || SPECIES_LABEL[pet.species] || pet.species}`];
  if (pet.breed) lines.push(`Raza: ${pet.breed}`);
  const age = ageLabel(pet.birth_date);
  if (age) lines.push(`Edad aproximada: ${age}`);
  if (pet.weight_kg !== null && pet.weight_kg !== undefined && `${pet.weight_kg}` !== '') lines.push(`Peso: ${pet.weight_kg} kg`);

  const active = routines.filter((r) => r.is_active !== false && Number(r.is_active) !== 0).slice(0, 15);
  if (active.length > 0) {
    lines.push('Rutinas actuales:');
    active.forEach((r) => {
      const time = String(r.scheduled_time ?? '').slice(0, 5);
      lines.push(`- ${r.name} (${r.category.toLowerCase()}, ${r.frequency.toLowerCase()}${time ? `, ${time}` : ''})`);
    });
  }
  return lines.join('\n');
};

export const chatService = {
  async reply(userId: number, payload: ChatPayload): Promise<{ reply: string }> {
    const messages = validateMessages(payload.messages);

    let systemPrompt = BASE_PROMPT;
    if (payload.petId !== undefined && payload.petId !== null && payload.petId !== '') {
      const petId = Number(payload.petId);
      if (!Number.isInteger(petId) || petId <= 0) {
        throw new ApiError(400, 'petId no es válido');
      }
      const pet = await petRepository.findByIdAndUser(petId, userId);
      if (!pet) {
        throw new ApiError(404, 'Mascota no encontrada');
      }
      const routines = await routineRepository.listByUser(userId, petId);
      systemPrompt += `\n\nEl usuario pregunta por su mascota. Usa estos datos para personalizar la respuesta (llámala por su nombre):\n${describePet(pet, routines)}`;
    }

    checkRateLimit(userId);

    const history: GeminiMessage[] = messages.map((m) => ({
      role: m.role === 'assistant' ? 'model' : 'user',
      text: m.content,
    }));

    const reply = await geminiClient.generate(systemPrompt, history);
    return { reply };
  },
};
