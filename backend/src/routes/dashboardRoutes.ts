import { Router } from 'express';
import { getMyLoans, getMyInvestments, getDashboardStats } from '../controllers/dashboardController';
import { authMiddleware, requireRole } from '../middleware/authMiddleware';
import { Role } from '@prisma/client';

const router = Router();

router.use(authMiddleware);

router.get('/my-loans', requireRole([Role.BORROWER]), getMyLoans);
router.get('/my-investments', requireRole([Role.LENDER]), getMyInvestments);
router.get('/stats', getDashboardStats);

export default router;
