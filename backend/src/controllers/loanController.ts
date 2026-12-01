import { Request, Response } from 'express';
import { validationResult } from 'express-validator';
import { prisma } from '../utils/prisma';
import { AuthRequest } from '../middleware/authMiddleware';
import { LoanStatus, RepaymentStatus } from '@prisma/client';

class HttpError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

export const createLoanRequest = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      res.status(400).json({ message: errors.array()[0].msg, errors: errors.array() });
      return;
    }

    const { amount, purpose, repaymentTerm, category, collateral, interestRate } = req.body;
    const borrowerId = req.user!.id;

    const rate = interestRate ? parseFloat(interestRate) : 8.0;

    const loan = await prisma.loanRequest.create({
      data: {
        amount: parseFloat(amount),
        purpose: purpose.trim(),
        repaymentTerm: parseInt(repaymentTerm, 10),
        interestRate: rate,
        category: category || 'Personal',
        collateral: collateral || 'None',
        borrowerId,
        status: LoanStatus.PENDING,
        amountFunded: 0
      },
      include: {
        borrower: {
          select: { id: true, name: true, creditScore: true, trustScore: true }
        }
      }
    });

    await prisma.notification.create({
      data: {
        userId: borrowerId,
        title: 'Loan Request Created',
        message: `Your loan request for ₹${loan.amount} has been submitted to the marketplace.`
      }
    });

    res.status(201).json({
      message: 'Loan request created successfully',
      loan
    });
  } catch (error: any) {
    console.error('Create loan error:', error);
    res.status(500).json({ message: 'Internal server error' });
  }
};

export const getMarketplaceLoans = async (req: Request, res: Response): Promise<void> => {
  try {
    const {
      category,
      minInterest,
      maxInterest,
      status,
      search,
      minAmount,
      maxAmount,
      minTerm,
      maxTerm
    } = req.query;

    const where: any = {};

    if (category && typeof category === 'string' && category !== 'All') {
      where.category = category;
    }

    if (status && typeof status === 'string' && status !== 'All') {
      where.status = status as LoanStatus;
    } else {
      where.status = { in: [LoanStatus.PENDING, LoanStatus.FUNDING] };
    }

    if (minInterest || maxInterest) {
      where.interestRate = {};
      if (minInterest) where.interestRate.gte = parseFloat(minInterest as string);
      if (maxInterest) where.interestRate.lte = parseFloat(maxInterest as string);
    }

    if (minAmount || maxAmount) {
      where.amount = {};
      if (minAmount) where.amount.gte = parseFloat(minAmount as string);
      if (maxAmount) where.amount.lte = parseFloat(maxAmount as string);
    }

    if (minTerm || maxTerm) {
      where.repaymentTerm = {};
      if (minTerm) where.repaymentTerm.gte = parseInt(minTerm as string, 10);
      if (maxTerm) where.repaymentTerm.lte = parseInt(maxTerm as string, 10);
    }

    if (search && typeof search === 'string' && search.trim().length > 0) {
      const q = search.trim();
      where.OR = [
        { purpose: { contains: q, mode: 'insensitive' } },
        { category: { contains: q, mode: 'insensitive' } },
        { borrower: { name: { contains: q, mode: 'insensitive' } } }
      ];
    }

    const loans = await prisma.loanRequest.findMany({
      where,
      orderBy: { createdAt: 'desc' },
      include: {
        borrower: {
          select: {
            id: true,
            name: true,
            phone: true,
            creditScore: true,
            trustScore: true
          }
        },
        fundings: {
          include: {
            lender: {
              select: { id: true, name: true }
            }
          }
        }
      }
    });

    res.json({ loans });
  } catch (error: any) {
    console.error('Get marketplace loans error:', error);
    res.status(500).json({ message: 'Internal server error' });
  }
};

export const getLoanById = async (req: Request, res: Response): Promise<void> => {
  try {
    const { id } = req.params;

    const loan = await prisma.loanRequest.findUnique({
      where: { id },
      include: {
        borrower: {
          select: {
            id: true,
            name: true,
            phone: true,
            creditScore: true,
            trustScore: true
          }
        },
        fundings: {
          include: {
            lender: {
              select: { id: true, name: true }
            }
          }
        },
        repayments: {
          orderBy: { installmentNo: 'asc' }
        }
      }
    });

    if (!loan) {
      res.status(404).json({ message: 'Loan request not found' });
      return;
    }

    res.json({ loan });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error' });
  }
};

export const fundLoan = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      res.status(400).json({ message: errors.array()[0].msg, errors: errors.array() });
      return;
    }

    const { id } = req.params;
    const { amount } = req.body;
    const lenderId = req.user!.id;
    const fundAmount = parseFloat(amount);

    const txResult = await prisma.$transaction(async (tx) => {
      const loan = await tx.loanRequest.findUnique({ where: { id } });
      if (!loan) {
        throw new HttpError(404, 'Loan request not found');
      }

      if (loan.borrowerId === lenderId) {
        throw new HttpError(400, 'You cannot fund your own loan request');
      }

      if (loan.status === LoanStatus.FUNDED || loan.status === LoanStatus.REPAID) {
        throw new HttpError(400, 'Loan is already fully funded or closed');
      }

      const remainingToFund = Math.round((loan.amount - loan.amountFunded) * 100) / 100;
      if (fundAmount > remainingToFund) {
        throw new HttpError(400, `Maximum allowed funding for this loan is ₹${remainingToFund}`);
      }

      const debited = await tx.user.updateMany({
        where: {
          id: lenderId,
          walletBalance: { gte: fundAmount }
        },
        data: { walletBalance: { decrement: fundAmount } }
      });

      if (debited.count === 0) {
        throw new HttpError(400, 'Insufficient wallet balance. Please add funds using UPI.');
      }

      const newAmountFunded = Math.round((loan.amountFunded + fundAmount) * 100) / 100;
      const isFullyFunded = newAmountFunded >= loan.amount;
      const newStatus = isFullyFunded ? LoanStatus.FUNDED : LoanStatus.FUNDING;

      const loanUpdated = await tx.loanRequest.updateMany({
        where: {
          id: loan.id,
          amountFunded: loan.amountFunded,
          status: { in: [LoanStatus.PENDING, LoanStatus.FUNDING] }
        },
        data: {
          amountFunded: newAmountFunded,
          status: newStatus
        }
      });

      if (loanUpdated.count === 0) {
        throw new HttpError(409, 'Loan funding state changed concurrently. Please retry.');
      }

      const updatedLoan = await tx.loanRequest.findUnique({ where: { id: loan.id } });

      const walletTransactionsData: Array<{
        userId: string;
        type: string;
        amount: number;
        description: string;
      }> = [
        {
          userId: lenderId,
          type: 'debit',
          amount: fundAmount,
          description: `Funded Loan #${loan.id.substring(0, 8)} (${loan.purpose})`
        }
      ];

      const notificationsData: Array<{
        userId: string;
        title: string;
        message: string;
      }> = [
        {
          userId: lenderId,
          title: 'Investment Successful 🎉',
          message: `You invested ₹${fundAmount} in Loan #${loan.id.substring(0, 8)} at ${loan.interestRate}% p.a.`
        }
      ];

      const funding = await tx.funding.create({
        data: {
          amount: fundAmount,
          lenderId,
          loanRequestId: loan.id
        }
      });

      if (isFullyFunded) {
        await tx.user.update({
          where: { id: loan.borrowerId },
          data: { walletBalance: { increment: loan.amount } }
        });

        walletTransactionsData.push({
          userId: loan.borrowerId,
          type: 'credit',
          amount: loan.amount,
          description: `Loan fully funded: ₹${loan.amount}`
        });

        const totalAmountWithInterest = loan.amount * (1 + (loan.interestRate / 100) * (loan.repaymentTerm / 12));
        const monthlyInstallment = Math.round((totalAmountWithInterest / loan.repaymentTerm) * 100) / 100;

        const now = new Date();
        const repaymentsData = Array.from({ length: loan.repaymentTerm }, (_, idx) => {
          const i = idx + 1;
          return {
            amount: monthlyInstallment,
            dueDate: new Date(now.getFullYear(), now.getMonth() + i, 15),
            status: RepaymentStatus.PENDING,
            installmentNo: i,
            loanRequestId: loan.id
          };
        });

        await tx.repayment.createMany({ data: repaymentsData });

        notificationsData.push({
          userId: loan.borrowerId,
          title: 'Your Loan is Fully Funded! 🚀',
          message: `Congratulations! Your loan of ₹${loan.amount} is fully funded and credited to your wallet.`
        });
      }

      await tx.walletTransaction.createMany({ data: walletTransactionsData });
      await tx.notification.createMany({ data: notificationsData });

      return { funding, updatedLoan, isFullyFunded };
    }, {
      maxWait: 10000,
      timeout: 20000
    });

    res.json({
      message: txResult.isFullyFunded ? 'Loan fully funded!' : 'Funding recorded successfully',
      result: {
        funding: txResult.funding,
        updatedLoan: txResult.updatedLoan
      }
    });
  } catch (error: any) {
    if (error instanceof HttpError) {
      res.status(error.status).json({ message: error.message });
      return;
    }
    console.error('Fund loan error:', error);
    res.status(500).json({ message: 'Internal server error' });
  }
};

export const repayLoanInstallment = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      res.status(400).json({ message: errors.array()[0].msg, errors: errors.array() });
      return;
    }

    const { repaymentId } = req.body;
    const borrowerId = req.user!.id;

    await prisma.$transaction(async (tx) => {
      const repayment = await tx.repayment.findUnique({
        where: { id: repaymentId },
        include: {
          loanRequest: {
            include: {
              fundings: true
            }
          }
        }
      });

      if (!repayment) {
        throw new HttpError(404, 'Repayment not found');
      }

      if (repayment.loanRequest.borrowerId !== borrowerId) {
        throw new HttpError(403, 'Unauthorized repayment attempt');
      }

      if (repayment.status === RepaymentStatus.PAID) {
        throw new HttpError(400, 'Installment already paid');
      }

      const paidGuard = await tx.repayment.updateMany({
        where: {
          id: repaymentId,
          status: { in: [RepaymentStatus.PENDING, RepaymentStatus.OVERDUE] }
        },
        data: {
          status: RepaymentStatus.PAID,
          paidDate: new Date()
        }
      });

      if (paidGuard.count === 0) {
        throw new HttpError(400, 'Installment already paid');
      }

      const debited = await tx.user.updateMany({
        where: {
          id: borrowerId,
          walletBalance: { gte: repayment.amount }
        },
        data: {
          walletBalance: { decrement: repayment.amount },
          trustScore: { increment: 2 }
        }
      });

      if (debited.count === 0) {
        throw new HttpError(400, 'Insufficient wallet balance to pay repayment');
      }

      const walletTransactionsData: Array<{
        userId: string;
        type: string;
        amount: number;
        description: string;
      }> = [
        {
          userId: borrowerId,
          type: 'debit',
          amount: repayment.amount,
          description: `Repaid installment #${repayment.installmentNo} for Loan #${repayment.loanRequestId.substring(0, 8)}`
        }
      ];

      const notificationsData: Array<{
        userId: string;
        title: string;
        message: string;
      }> = [];

      const loanAmount = repayment.loanRequest.amount;
      if (loanAmount > 0 && repayment.loanRequest.fundings.length > 0) {
        const lenderTotals = new Map<string, number>();
        for (const f of repayment.loanRequest.fundings) {
          lenderTotals.set(f.lenderId, (lenderTotals.get(f.lenderId) || 0) + f.amount);
        }

        for (const [lenderId, fundedAmt] of lenderTotals.entries()) {
          const share = Math.round(((fundedAmt / loanAmount) * repayment.amount) * 100) / 100;
          if (share > 0) {
            await tx.user.update({
              where: { id: lenderId },
              data: { walletBalance: { increment: share } }
            });
            walletTransactionsData.push({
              userId: lenderId,
              type: 'credit',
              amount: share,
              description: `Repayment share from Loan #${repayment.loanRequestId.substring(0, 8)} (EMI #${repayment.installmentNo})`
            });
            notificationsData.push({
              userId: lenderId,
              title: 'Repayment Received 💰',
              message: `Installment #${repayment.installmentNo} share of ₹${share} credited to your wallet.`
            });
          }
        }
      }

      const remainingUnpaid = await tx.repayment.count({
        where: {
          loanRequestId: repayment.loanRequestId,
          status: { in: [RepaymentStatus.PENDING, RepaymentStatus.OVERDUE] }
        }
      });

      if (remainingUnpaid === 0) {
        await tx.loanRequest.update({
          where: { id: repayment.loanRequestId },
          data: { status: LoanStatus.REPAID }
        });

        notificationsData.push({
          userId: borrowerId,
          title: 'Loan Completed! 🏆',
          message: `Congratulations! You have fully repaid your loan #${repayment.loanRequestId.substring(0, 8)}.`
        });
      }

      await tx.walletTransaction.createMany({ data: walletTransactionsData });
      if (notificationsData.length > 0) {
        await tx.notification.createMany({ data: notificationsData });
      }
    }, {
      maxWait: 10000,
      timeout: 20000
    });

    res.json({ message: 'Repayment installment processed successfully' });
  } catch (error: any) {
    if (error instanceof HttpError) {
      res.status(error.status).json({ message: error.message });
      return;
    }
    console.error('Repay installment error:', error);
    res.status(500).json({ message: 'Internal server error' });
  }
};
