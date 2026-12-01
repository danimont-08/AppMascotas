jest.mock('../repositories/pet.repository', () => ({
  petRepository: { findByIdAndUser: jest.fn() },
}));
jest.mock('../repositories/routine.repository', () => ({
  routineRepository: { listByUser: jest.fn() },
}));
jest.mock('../services/gemini.client', () => ({
  geminiClient: { generate: jest.fn(), isConfigured: jest.fn(() => true) },
}));

import { env } from '../config/env';
import { petRepository } from '../repositories/pet.repository';
import { routineRepository } from '../repositories/routine.repository';
import { geminiClient } from '../services/gemini.client';
import { BASE_PROMPT, chatService, resetChatUsage, validateMessages } from '../services/chat.service';
import { PetRecord, RoutineRecord } from '../types';

const petRepo = jest.mocked(petRepository);
const routineRepo = jest.mocked(routineRepository);
const gemini = jest.mocked(geminiClient);

const pet: PetRecord = {
  id: 3,
  user_id: 7,
  name: 'Luna',
  species: 'GATO',
  species_detail: null,
  breed: 'Siamés',
  birth_date: null,
  weight_kg: '4.2',
  photo_url: null,
};

const routine = {
  id: 1,
  pet_id: 3,
  name: 'Alimentar',
  category: 'ALIMENTACION',
  description: null,
  priority: 'MEDIA',
  scheduled_time: '08:00:00',
  frequency: 'DIARIA',
  days_of_week: null,
  start_date: '2026-11-01',
  end_date: null,
  is_active: true,
} as RoutineRecord;

describe('chatService', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    resetChatUsage();
    gemini.generate.mockResolvedValue('¡Hola!');
  });

  it('sends the conversation to Gemini with the base prompt', async () => {
    const result = await chatService.reply(7, {
      messages: [
        { role: 'user', content: 'Hola' },
        { role: 'assistant', content: '¡Hola! ¿En qué te ayudo?' },
        { role: 'user', content: '¿Qué come un gato?' },
      ],
    });

    expect(result).toEqual({ reply: '¡Hola!' });
    expect(gemini.generate).toHaveBeenCalledWith(BASE_PROMPT, [
      { role: 'user', text: 'Hola' },
      { role: 'model', text: '¡Hola! ¿En qué te ayudo?' },
      { role: 'user', text: '¿Qué come un gato?' },
    ]);
  });

  it('adds the pet data and routines when petId belongs to the user', async () => {
    petRepo.findByIdAndUser.mockResolvedValueOnce(pet);
    routineRepo.listByUser.mockResolvedValueOnce([routine]);

    await chatService.reply(7, { petId: 3, messages: [{ role: 'user', content: '¿Está gorda?' }] });

    expect(petRepo.findByIdAndUser).toHaveBeenCalledWith(3, 7);
    const prompt = gemini.generate.mock.calls[0][0];
    expect(prompt).toContain('Nombre: Luna');
    expect(prompt).toContain('Raza: Siamés');
    expect(prompt).toContain('Peso: 4.2 kg');
    expect(prompt).toContain('Alimentar (alimentacion, diaria, 08:00)');
  });

  it('rejects a pet from another user', async () => {
    petRepo.findByIdAndUser.mockResolvedValueOnce(null);
    await expect(
      chatService.reply(7, { petId: 99, messages: [{ role: 'user', content: 'Hola' }] }),
    ).rejects.toMatchObject({ statusCode: 404 });
    expect(gemini.generate).not.toHaveBeenCalled();
  });

  it('limits the number of messages per hour for each user', async () => {
    for (let i = 0; i < env.chatMaxPerHour; i += 1) {
      await chatService.reply(7, { messages: [{ role: 'user', content: 'Hola' }] });
    }
    await expect(
      chatService.reply(7, { messages: [{ role: 'user', content: 'Hola' }] }),
    ).rejects.toMatchObject({ statusCode: 429 });
    // Otro usuario no se ve afectado
    await expect(chatService.reply(8, { messages: [{ role: 'user', content: 'Hola' }] })).resolves.toBeDefined();
  });
});

describe('validateMessages', () => {
  it.each([
    ['not an array', 'hola'],
    ['empty', []],
    ['bad role', [{ role: 'system', content: 'x' }]],
    ['empty content', [{ role: 'user', content: '   ' }]],
    ['too long', [{ role: 'user', content: 'a'.repeat(1001) }]],
    ['ends with assistant', [{ role: 'user', content: 'a' }, { role: 'assistant', content: 'b' }]],
  ])('rejects %s', (_label, raw) => {
    expect(() => validateMessages(raw)).toThrow();
  });

  it('drops a leading assistant greeting and keeps the last 20 messages', () => {
    const many = Array.from({ length: 30 }, (_, i) => ({ role: i % 2 === 0 ? 'assistant' : 'user', content: `m${i}` }));
    const result = validateMessages(many);
    expect(result[0].role).toBe('user');
    expect(result.length).toBeLessThanOrEqual(20);
    expect(result[result.length - 1].content).toBe('m29');
  });
});
