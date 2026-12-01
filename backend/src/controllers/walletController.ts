import { Response } from 'express';
import { validationResult } from 'express-validator';
import { prisma } from '../utils/prisma';
import { AuthRequest } from '../middleware/authMiddleware';

export const getWalletData = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const userId = req.user!.id;

    const user = await prisma.user.findUnique({
      where: { id: userId },
      select: { walletBalance: true }
    });

    const transactions = await prisma.walletTransaction.findMany({
      where: { userId },
      orderBy: { createdAt: 'desc' },
      take: 50
    });

    res.json({
      balance: user?.walletBalance || 0,
      transactions
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error' });
  }
};

export const topupWalletUPI = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      res.status(400).json({ message: errors.array()[0].msg, errors: errors.array() });
      return;
    }

    const userId = req.user!.id;
    const { amount, upiId, upiApp } = req.body;
    const numAmount = parseFloat(amount);

    if (!numAmount || numAmount <= 0 || numAmount > 500000) {
      res.status(400).json({ message: 'Amount must be between ₹1 and ₹5,00,000' });
      return;
    }

    const result = await prisma.$transaction(async (tx) => {
      const updatedUser = await tx.user.update({
        where: { id: userId },
        data: { walletBalance: { increment: numAmount } }
      });

      const txRecord = await tx.walletTransaction.create({
        data: {
          userId,
          type: 'credit',
          amount: numAmount,
          description: `UPI Add Money via ${upiApp || 'UPI'} (${upiId || 'Direct'})`,
          upiApp: upiApp || 'UPI',
          upiId: upiId || 'Direct',
          status: 'completed'
        }
      });

      await tx.notification.create({
        data: {
          userId,
          title: 'Wallet Credited 💳',
          message: `₹${numAmount} successfully added to your Kshetra Wallet via ${upiApp || 'UPI'}.`
        }
      });

      return { newBalance: updatedUser.walletBalance, transaction: txRecord };
    }, {
      maxWait: 10000,
      timeout: 20000
    });

    res.json({
      message: 'Funds added successfully',
      ...result
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error' });
  }
};

export const withdrawWalletUPI = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      res.status(400).json({ message: errors.array()[0].msg, errors: errors.array() });
      return;
    }

    const userId = req.user!.id;
    const { amount, upiId, upiApp } = req.body;
    const numAmount = parseFloat(amount);

    if (!numAmount || numAmount <= 0) {
      res.status(400).json({ message: 'Valid positive amount required' });
      return;
    }

    const result = await prisma.$transaction(async (tx) => {
      const debited = await tx.user.updateMany({
        where: {
          id: userId,
          walletBalance: { gte: numAmount }
        },
        data: { walletBalance: { decrement: numAmount } }
      });

      if (debited.count === 0) {
        return null;
      }

      const updatedUser = await tx.user.findUnique({
        where: { id: userId },
        select: { walletBalance: true }
      });

      const txRecord = await tx.walletTransaction.create({
        data: {
          userId,
          type: 'debit',
          amount: numAmount,
          description: `UPI Withdrawal to ${upiId} (${upiApp || 'Bank'})`,
          upiApp: upiApp || 'Bank',
          upiId,
          status: 'completed'
        }
      });

      await tx.notification.create({
        data: {
          userId,
          title: 'Withdrawal Successful 🏦',
          message: `₹${numAmount} withdrawn to your UPI ID ${upiId}.`
        }
      });

      return { newBalance: updatedUser?.walletBalance ?? 0, transaction: txRecord };
    }, {
      maxWait: 10000,
      timeout: 20000
    });

    if (!result) {
      res.status(400).json({ message: 'Insufficient wallet balance for withdrawal' });
      return;
    }

    res.json({
      message: 'Withdrawal processed successfully',
      ...result
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error' });
  }
};
