// Recibe la conversación del asistente y devuelve la respuesta generada.
import { NextFunction, Request, Response } from 'express';
import { AuthenticatedRequest } from '../types';
import { chatService } from '../services/chat.service';

export const sendChatMessage = async (req: Request, res: Response, next: NextFunction) => {
  try {
    const authReq = req as AuthenticatedRequest;
    const result = await chatService.reply(Number(authReq.user?.id), req.body ?? {});
    res.status(200).json(result);
  } catch (error) {
    next(error);
  }
};
