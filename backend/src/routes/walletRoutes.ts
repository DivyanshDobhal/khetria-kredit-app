import { Router } from 'express';
import { body } from 'express-validator';
import { getWalletData, topupWalletUPI, withdrawWalletUPI } from '../controllers/walletController';
import { authMiddleware } from '../middleware/authMiddleware';

const router = Router();

router.use(authMiddleware);

router.get('/', getWalletData);
router.post(
  '/topup',
  [
    body('amount').isFloat({ gt: 0 }).withMessage('Valid positive amount required'),
    body('upiId').optional().isString().trim()
  ],
  topupWalletUPI
);
router.post(
  '/withdraw',
  [
    body('amount').isFloat({ gt: 0 }).withMessage('Valid positive amount required'),
    body('upiId').trim().notEmpty().withMessage('UPI ID is required for withdrawal')
  ],
  withdrawWalletUPI
);

export default router;
