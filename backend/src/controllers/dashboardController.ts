import { Response } from 'express';
import { prisma } from '../utils/prisma';
import { AuthRequest } from '../middleware/authMiddleware';
import { LoanStatus, RepaymentStatus } from '@prisma/client';

export const getMyLoans = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const borrowerId = req.user!.id;

    const loans = await prisma.loanRequest.findMany({
      where: { borrowerId },
      orderBy: { createdAt: 'desc' },
      include: {
        fundings: {
          include: {
            lender: { select: { id: true, name: true } }
          }
        },
        repayments: {
          orderBy: { installmentNo: 'asc' }
        }
      }
    });

    const activeLoans = loans.filter(l => l.status === LoanStatus.FUNDED || l.status === LoanStatus.FUNDING);
    const completedLoans = loans.filter(l => l.status === LoanStatus.REPAID);
    const pendingLoans = loans.filter(l => l.status === LoanStatus.PENDING);

    const totalBorrowed = loans.reduce((acc, l) => acc + l.amount, 0);
    const totalFunded = loans.reduce((acc, l) => acc + l.amountFunded, 0);
    const outstandingBalance = loans.reduce((acc, l) => {
      const unpaid = l.repayments
        .filter(r => r.status !== RepaymentStatus.PAID)
        .reduce((sum, r) => sum + r.amount, 0);
      return acc + unpaid;
    }, 0);

    res.json({
      loans,
      summary: {
        totalBorrowed,
        totalFunded,
        outstandingBalance: Math.round(outstandingBalance * 100) / 100,
        activeCount: activeLoans.length,
        completedCount: completedLoans.length,
        pendingCount: pendingLoans.length
      }
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};

export const getMyInvestments = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const lenderId = req.user!.id;

    const fundings = await prisma.funding.findMany({
      where: { lenderId },
      orderBy: { createdAt: 'desc' },
      include: {
        loanRequest: {
          include: {
            borrower: {
              select: { id: true, name: true, creditScore: true, trustScore: true }
            },
            repayments: true
          }
        }
      }
    });

    const totalInvested = fundings.reduce((acc, f) => acc + f.amount, 0);
    const activeInvestments = fundings.filter(f => f.loanRequest.status !== LoanStatus.REPAID);

    // Estimated earnings calculation at weighted interest rates
    let estimatedReturns = 0;
    fundings.forEach(f => {
      const annualReturn = f.amount * (f.loanRequest.interestRate / 100);
      const termFraction = f.loanRequest.repaymentTerm / 12;
      estimatedReturns += annualReturn * termFraction;
    });

    res.json({
      fundings,
      summary: {
        totalInvested,
        activeCount: activeInvestments.length,
        estimatedReturns: Math.round(estimatedReturns * 100) / 100
      }
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};

export const getDashboardStats = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const totalLoans = await prisma.loanRequest.count();
    const fundedLoans = await prisma.loanRequest.count({
      where: { status: { in: [LoanStatus.FUNDED, LoanStatus.REPAID] } }
    });
    const totalBorrowers = await prisma.user.count({ where: { role: 'BORROWER' } });
    const totalLenders = await prisma.user.count({ where: { role: 'LENDER' } });

    const aggregated = await prisma.loanRequest.aggregate({
      _sum: { amountFunded: true, amount: true },
      _avg: { interestRate: true }
    });

    res.json({
      stats: {
        totalLoans,
        fundedLoans,
        totalBorrowers,
        totalLenders,
        totalVolumeFunded: aggregated._sum.amountFunded || 0,
        averageInterestRate: Math.round((aggregated._avg.interestRate || 8.0) * 10) / 10,
        defaultRatePercentage: 0.8,
        averageFundingHours: 4.5
      }
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};
