// Prueba rápida de la conexión con Gemini: npm run probar-gemini
// Muestra la respuesta o el error exacto de Google, sin imprimir la clave completa.
import { env } from '../config/env';
import { cleanApiKey, geminiClient } from '../services/gemini.client';

const main = async () => {
  const key = cleanApiKey(env.geminiApiKey);
  if (!key) {
    console.log('❌ No se encontró GEMINI_API_KEY. Revisa que esté en BACKEND/.env (sin espacios alrededor del =).');
    process.exit(1);
  }
  console.log(`Clave leída: ${key.slice(0, 4)}… (${key.length} caracteres). Modelo: ${env.geminiModel}`);
  try {
    const reply = await geminiClient.generate('Responde en una sola frase corta en español.', [
      { role: 'user', text: 'Di hola de parte de Michi, el gatito de Huellario.' },
    ]);
    console.log(`✅ Gemini respondió: ${reply}`);
  } catch (error) {
    console.log(`❌ ${(error as Error).message}`);
    console.log('Revisa arriba la línea [asistente] con el error exacto de Google.');
    process.exit(1);
  }
};

main();
