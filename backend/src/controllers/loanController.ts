import { Request, Response } from 'express';
import { validationResult } from 'express-validator';
import { prisma } from '../utils/prisma';
import { AuthRequest } from '../middleware/authMiddleware';
import { LoanStatus, RepaymentStatus } from '@prisma/client';

export const createLoanRequest = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      res.status(400).json({ errors: errors.array() });
      return;
    }

    const { amount, purpose, repaymentTerm, category, collateral, interestRate } = req.body;
    const borrowerId = req.user!.id;

    const rate = interestRate ? parseFloat(interestRate) : 8.0;

    const loan = await prisma.loanRequest.create({
      data: {
        amount: parseFloat(amount),
        purpose,
        repaymentTerm: parseInt(repaymentTerm),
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

    // Create notification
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
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};

export const getMarketplaceLoans = async (req: Request, res: Response): Promise<void> => {
  try {
    const { category, minInterest, maxInterest, status, search, minAmount, maxAmount } = req.query;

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

    if (search && typeof search === 'string') {
      where.OR = [
        { purpose: { contains: search, mode: 'insensitive' } },
        { category: { contains: search, mode: 'insensitive' } },
        { borrower: { name: { contains: search, mode: 'insensitive' } } }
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
    res.status(500).json({ message: 'Internal server error', error: error.message });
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
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};

export const fundLoan = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      res.status(400).json({ errors: errors.array() });
      return;
    }

    const { id } = req.params;
    const { amount } = req.body;
    const lenderId = req.user!.id;
    const fundAmount = parseFloat(amount);

    const lender = await prisma.user.findUnique({
      where: { id: lenderId }
    });

    if (!lender) {
      res.status(404).json({ message: 'Lender not found' });
      return;
    }

    if (lender.walletBalance < fundAmount) {
      res.status(400).json({
        message: 'Insufficient wallet balance. Please add funds using UPI.'
      });
      return;
    }

    const loan = await prisma.loanRequest.findUnique({
      where: { id }
    });

    if (!loan) {
      res.status(404).json({ message: 'Loan request not found' });
      return;
    }

    if (loan.status === LoanStatus.FUNDED || loan.status === LoanStatus.REPAID) {
      res.status(400).json({ message: 'Loan is already fully funded or closed' });
      return;
    }

    const remainingToFund = loan.amount - loan.amountFunded;
    if (fundAmount > remainingToFund) {
      res.status(400).json({
        message: `Maximum allowed funding for this loan is ₹${remainingToFund}`
      });
      return;
    }

    const newAmountFunded = loan.amountFunded + fundAmount;
    const isFullyFunded = newAmountFunded >= loan.amount;
    const newStatus = isFullyFunded ? LoanStatus.FUNDED : LoanStatus.FUNDING;

    // Run transaction
    const result = await prisma.$transaction(async (tx) => {
      // 1. Deduct from lender wallet
      await tx.user.update({
        where: { id: lenderId },
        data: { walletBalance: { decrement: fundAmount } }
      });

      // 2. Record debit transaction
      await tx.walletTransaction.create({
        data: {
          userId: lenderId,
          type: 'debit',
          amount: fundAmount,
          description: `Funded Loan #${loan.id.substring(0, 8)} (${loan.purpose})`
        }
      });

      // 3. Create Funding entry
      const funding = await tx.funding.create({
        data: {
          amount: fundAmount,
          lenderId,
          loanRequestId: loan.id
        }
      });

      // 4. Update Loan Request
      const updatedLoan = await tx.loanRequest.update({
        where: { id: loan.id },
        data: {
          amountFunded: newAmountFunded,
          status: newStatus
        }
      });

      // 5. If fully funded, credit borrower and generate repayment schedule
      if (isFullyFunded) {
        await tx.user.update({
          where: { id: loan.borrowerId },
          data: { walletBalance: { increment: loan.amount } }
        });

        await tx.walletTransaction.create({
          data: {
            userId: loan.borrowerId,
            type: 'credit',
            amount: loan.amount,
            description: `Loan fully funded: ₹${loan.amount}`
          }
        });

        // Generate monthly repayment schedule
        const monthlyInterest = (loan.interestRate / 100) / 12;
        const totalAmountWithInterest = loan.amount * (1 + (loan.interestRate / 100) * (loan.repaymentTerm / 12));
        const monthlyInstallment = Math.round((totalAmountWithInterest / loan.repaymentTerm) * 100) / 100;

        const now = new Date();
        for (let i = 1; i <= loan.repaymentTerm; i++) {
          const dueDate = new Date(now.getFullYear(), now.getMonth() + i, 15);
          await tx.repayment.create({
            data: {
              amount: monthlyInstallment,
              dueDate,
              status: RepaymentStatus.PENDING,
              installmentNo: i,
              loanRequestId: loan.id
            }
          });
        }

        // Notify borrower
        await tx.notification.create({
          data: {
            userId: loan.borrowerId,
            title: 'Your Loan is Fully Funded! 🚀',
            message: `Congratulations! Your loan of ₹${loan.amount} is fully funded and credited to your wallet.`
          }
        });
      }

      // Notify lender
      await tx.notification.create({
        data: {
          userId: lenderId,
          title: 'Investment Successful 🎉',
          message: `You invested ₹${fundAmount} in Loan #${loan.id.substring(0, 8)} at ${loan.interestRate}% p.a.`
        }
      });

      return { funding, updatedLoan };
    });

    res.json({
      message: isFullyFunded ? 'Loan fully funded!' : 'Funding recorded successfully',
      result
    });
  } catch (error: any) {
    console.error('Fund loan error:', error);
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};

export const repayLoanInstallment = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const { repaymentId } = req.body;
    const borrowerId = req.user!.id;

    const repayment = await prisma.repayment.findUnique({
      where: { id: repaymentId },
      include: { loanRequest: true }
    });

    if (!repayment) {
      res.status(404).json({ message: 'Repayment not found' });
      return;
    }

    if (repayment.loanRequest.borrowerId !== borrowerId) {
      res.status(403).json({ message: 'Unauthorized repayment attempt' });
      return;
    }

    if (repayment.status === RepaymentStatus.PAID) {
      res.status(400).json({ message: 'Installment already paid' });
      return;
    }

    const borrower = await prisma.user.findUnique({ where: { id: borrowerId } });
    if (!borrower || borrower.walletBalance < repayment.amount) {
      res.status(400).json({ message: 'Insufficient wallet balance to pay repayment' });
      return;
    }

    await prisma.$transaction(async (tx) => {
      // Deduct from borrower
      await tx.user.update({
        where: { id: borrowerId },
        data: {
          walletBalance: { decrement: repayment.amount },
          trustScore: { increment: 2 } // Boost trust score on timely repayment!
        }
      });

      await tx.walletTransaction.create({
        data: {
          userId: borrowerId,
          type: 'debit',
          amount: repayment.amount,
          description: `Repaid installment #${repayment.installmentNo} for Loan #${repayment.loanRequestId.substring(0, 8)}`
        }
      });

      // Mark repayment paid
      await tx.repayment.update({
        where: { id: repaymentId },
        data: {
          status: RepaymentStatus.PAID,
          paidDate: new Date()
        }
      });

      // Check if all repayments for loan are completed
      const remainingUnpaid = await tx.repayment.count({
        where: {
          loanRequestId: repayment.loanRequestId,
          status: RepaymentStatus.PENDING
        }
      });

      if (remainingUnpaid === 0) {
        await tx.loanRequest.update({
          where: { id: repayment.loanRequestId },
          data: { status: LoanStatus.REPAID }
        });

        await tx.notification.create({
          data: {
            userId: borrowerId,
            title: 'Loan Completed! 🏆',
            message: `Congratulations! You have fully repaid your loan #${repayment.loanRequestId.substring(0, 8)}.`
          }
        });
      }
    });

    res.json({ message: 'Repayment installment processed successfully' });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};
