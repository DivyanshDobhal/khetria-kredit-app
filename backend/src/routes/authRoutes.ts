import { Router } from 'express';
import { body } from 'express-validator';
import { register, login, getCurrentUser, switchRole, logout } from '../controllers/authController';
import { authMiddleware } from '../middleware/authMiddleware';
import { createRateLimiter } from '../middleware/rateLimitMiddleware';

const router = Router();
const authRateLimiter = createRateLimiter(60 * 1000, 30);

router.post(
  '/register',
  authRateLimiter,
  [
    body('name').trim().notEmpty().withMessage('Name is required'),
    body('email').isEmail().withMessage('Valid email is required'),
    body('password').isLength({ min: 6 }).withMessage('Password must be at least 6 characters'),
    body('role').optional().isIn(['BORROWER', 'LENDER']).withMessage('Role must be BORROWER or LENDER')
  ],
  register
);

router.post(
  '/login',
  authRateLimiter,
  [
    body('email').isEmail().withMessage('Valid email is required'),
    body('password').notEmpty().withMessage('Password is required')
  ],
  login
);

router.get('/me', authMiddleware, getCurrentUser);
router.post('/switch-role', authMiddleware, switchRole);
router.post('/logout', authMiddleware, logout);

export default router;
