import { Request, Response, NextFunction } from 'express';

interface RateEntry {
  count: number;
  resetAt: number;
}

export const createRateLimiter = (windowMs: number, maxRequests: number) => {
  const store = new Map<string, RateEntry>();

  return (req: Request, res: Response, next: NextFunction): void => {
    if (process.env.NODE_ENV === 'test') {
      next();
      return;
    }

    const key = req.ip || req.socket.remoteAddress || 'unknown';
    const now = Date.now();
    const existing = store.get(key);

    if (!existing || now > existing.resetAt) {
      store.set(key, { count: 1, resetAt: now + windowMs });
      next();
      return;
    }

    if (existing.count >= maxRequests) {
      res.status(429).json({
        message: 'Too many requests. Please wait a moment and try again.'
      });
      return;
    }

    existing.count += 1;
    next();
  };
};
