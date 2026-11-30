import { Router } from 'express';
import { chatWithBot } from '../controllers/chatbotController';

const router = Router();

router.post('/', chatWithBot);

export default router;
