// Ruta del asistente de mascotas (requiere JWT).
import { Router } from 'express';
import { sendChatMessage } from '../controllers/chat.controller';
import { authenticate } from '../middlewares/auth.middleware';

const router = Router();

router.use(authenticate);

/**
 * @openapi
 * /api/chat:
 *   post:
 *     tags: [Chat]
 *     summary: Pregunta al asistente de mascotas (Gemini)
 *     description: Envía la conversación (máximo 20 mensajes, el último del usuario). Si se envía petId, el asistente usa los datos y rutinas de esa mascota.
 *     security:
 *       - bearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required: [messages]
 *             properties:
 *               petId:
 *                 type: integer
 *                 nullable: true
 *                 example: 3
 *               messages:
 *                 type: array
 *                 items:
 *                   type: object
 *                   properties:
 *                     role:
 *                       type: string
 *                       enum: [user, assistant]
 *                     content:
 *                       type: string
 *                       example: ¿Cada cuánto debo bañar a mi perro?
 *     responses:
 *       200:
 *         description: Respuesta del asistente
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 reply:
 *                   type: string
 *       400:
 *         description: Conversación inválida
 *       401:
 *         description: Token ausente, inválido o expirado
 *       404:
 *         description: Mascota no encontrada
 *       429:
 *         description: Límite de mensajes por hora alcanzado
 *       503:
 *         description: Asistente sin configurar, sin cuota gratuita o no disponible
 */
router.post('/', sendChatMessage);

export default router;
