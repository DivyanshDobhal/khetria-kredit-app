import { Router } from 'express';
import { getWalletData, topupWalletUPI, withdrawWalletUPI } from '../controllers/walletController';
import { authMiddleware } from '../middleware/authMiddleware';

const router = Router();

router.use(authMiddleware);

router.get('/', getWalletData);
router.post('/topup', topupWalletUPI);
router.post('/withdraw', withdrawWalletUPI);

export default router;
