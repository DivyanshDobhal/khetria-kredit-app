import { Router } from 'express';
import { body } from 'express-validator';
import {
  createLoanRequest,
  getMarketplaceLoans,
  getLoanById,
  fundLoan,
  repayLoanInstallment
} from '../controllers/loanController';
import { authMiddleware, requireRole } from '../middleware/authMiddleware';
import { Role } from '@prisma/client';

const router = Router();

router.get('/', getMarketplaceLoans);
router.get('/:id', getLoanById);

router.post(
  '/',
  authMiddleware,
  requireRole([Role.BORROWER]),
  [
    body('amount').isFloat({ min: 2000, max: 100000 }).withMessage('Amount must be between ₹2,000 and ₹1,00,000'),
    body('purpose').trim().isLength({ min: 10, max: 500 }).withMessage('Purpose must be 10-500 characters'),
    body('repaymentTerm').isInt({ min: 1, max: 24 }).withMessage('Term must be 1-24 months'),
    body('interestRate').optional().isFloat({ min: 1, max: 24 }).withMessage('Interest rate must be 1-24%'),
    body('category').optional().isString().trim(),
    body('collateral').optional().isString().trim()
  ],
  createLoanRequest
);

router.post(
  '/:id/fund',
  authMiddleware,
  requireRole([Role.LENDER]),
  [
    body('amount').isFloat({ min: 100 }).withMessage('Minimum funding amount is ₹100')
  ],
  fundLoan
);

router.post(
  '/repay',
  authMiddleware,
  requireRole([Role.BORROWER]),
  [
    body('repaymentId').trim().notEmpty().withMessage('Repayment ID is required')
  ],
  repayLoanInstallment
);

export default router;
