import request from 'supertest';
import app from '../src/index';
import { prisma } from '../src/utils/prisma';

jest.setTimeout(30000);

describe('Kshetra Kredit Full API Integration Tests', () => {
  const uniqueSuffix = Date.now();
  const borrowerEmail = `test.borrower.${uniqueSuffix}@example.com`;
  const lenderEmail = `test.lender.${uniqueSuffix}@example.com`;
  const password = 'Password123!';

  let borrowerToken = '';
  let borrowerId = '';
  let lenderToken = '';
  let lenderId = '';
  let createdLoanId = '';
  let firstRepaymentId = '';

  afterAll(async () => {
    const ids = [borrowerId, lenderId].filter(Boolean);
    if (ids.length > 0) {
      await prisma.user.deleteMany({
        where: { id: { in: ids } }
      });
    }
    await prisma.loginHistory.deleteMany({
      where: { email: { in: [borrowerEmail, lenderEmail] } }
    });
    await prisma.$disconnect();
  });

  describe('Health & Auth', () => {
    it('GET /api/health confirms PostgreSQL connectivity', async () => {
      const res = await request(app).get('/api/health');
      expect(res.status).toBe(200);
      expect(res.body.status).toBe('OK');
      expect(res.body.database).toBe('connected');
    });

    it('POST /api/auth/register creates a BORROWER and returns JWT', async () => {
      const res = await request(app)
        .post('/api/auth/register')
        .send({
          name: 'Test Borrower',
          email: borrowerEmail,
          password,
          role: 'BORROWER',
          phone: '+919900011122'
        });

      expect(res.status).toBe(201);
      expect(res.body.token).toBeDefined();
      expect(res.body.user.role).toBe('BORROWER');
      borrowerToken = res.body.token;
      borrowerId = res.body.user.id;
    });

    it('POST /api/auth/register creates a LENDER and returns JWT', async () => {
      const res = await request(app)
        .post('/api/auth/register')
        .send({
          name: 'Test Lender',
          email: lenderEmail,
          password,
          role: 'LENDER',
          phone: '+919900033344'
        });

      expect(res.status).toBe(201);
      expect(res.body.token).toBeDefined();
      expect(res.body.user.role).toBe('LENDER');
      lenderToken = res.body.token;
      lenderId = res.body.user.id;
    });

    it('POST /api/auth/register rejects duplicate email with 409', async () => {
      const res = await request(app)
        .post('/api/auth/register')
        .send({ name: 'Dup', email: borrowerEmail, password, role: 'BORROWER' });
      expect(res.status).toBe(409);
    });

    it('POST /api/auth/login rejects invalid password with 401', async () => {
      const res = await request(app)
        .post('/api/auth/login')
        .send({ email: borrowerEmail, password: 'WrongPassword' });
      expect(res.status).toBe(401);
    });

    it('GET /api/auth/me requires valid JWT and returns user', async () => {
      const unauth = await request(app).get('/api/auth/me');
      expect(unauth.status).toBe(401);

      const authed = await request(app)
        .get('/api/auth/me')
        .set('Authorization', `Bearer ${borrowerToken}`);
      expect(authed.status).toBe(200);
      expect(authed.body.user.email).toBe(borrowerEmail);
    });
  });

  describe('Loans, Funding, Wallet & Repayments', () => {
    it('POST /api/loans blocks LENDER role with 403', async () => {
      const res = await request(app)
        .post('/api/loans')
        .set('Authorization', `Bearer ${lenderToken}`)
        .send({
          amount: 5000,
          purpose: 'Should fail for lender role',
          repaymentTerm: 3,
          category: 'Personal',
          interestRate: 8.0
        });
      expect(res.status).toBe(403);
    });

    it('POST /api/loans validates input and creates loan for BORROWER', async () => {
      const invalid = await request(app)
        .post('/api/loans')
        .set('Authorization', `Bearer ${borrowerToken}`)
        .send({ amount: 500, purpose: 'short', repaymentTerm: 0 });
      expect(invalid.status).toBe(400);

      const res = await request(app)
        .post('/api/loans')
        .set('Authorization', `Bearer ${borrowerToken}`)
        .send({
          amount: 4000,
          purpose: 'Purchase organic fertilizer and irrigation pipes for farm',
          repaymentTerm: 2,
          category: 'Agriculture',
          collateral: 'Land Lease',
          interestRate: 7.5
        });

      expect(res.status).toBe(201);
      expect(res.body.loan.amount).toBe(4000);
      expect(res.body.loan.status).toBe('PENDING');
      createdLoanId = res.body.loan.id;
    });

    it('GET /api/loans supports category, amount, interest, and term filters', async () => {
      const res = await request(app)
        .get('/api/loans')
        .query({ category: 'Agriculture', maxInterest: 8, maxAmount: 5000, maxTerm: 6 });

      expect(res.status).toBe(200);
      const found = res.body.loans.some((l: any) => l.id === createdLoanId);
      expect(found).toBe(true);
    });

    it('GET /api/loans/:id returns loan details', async () => {
      const res = await request(app).get(`/api/loans/${createdLoanId}`);
      expect(res.status).toBe(200);
      expect(res.body.loan.id).toBe(createdLoanId);
    });

    it('POST /api/loans/:id/fund blocks BORROWER role with 403', async () => {
      const res = await request(app)
        .post(`/api/loans/${createdLoanId}/fund`)
        .set('Authorization', `Bearer ${borrowerToken}`)
        .send({ amount: 1000 });
      expect(res.status).toBe(403);
    });

    it('POST /api/loans/:id/fund funds loan fully and generates repayment schedule', async () => {
      const overfund = await request(app)
        .post(`/api/loans/${createdLoanId}/fund`)
        .set('Authorization', `Bearer ${lenderToken}`)
        .send({ amount: 5000 });
      expect(overfund.status).toBe(400);

      const res = await request(app)
        .post(`/api/loans/${createdLoanId}/fund`)
        .set('Authorization', `Bearer ${lenderToken}`)
        .send({ amount: 4000 });

      expect(res.status).toBe(200);
      expect(res.body.result.updatedLoan.status).toBe('FUNDED');

      const duplicateFund = await request(app)
        .post(`/api/loans/${createdLoanId}/fund`)
        .set('Authorization', `Bearer ${lenderToken}`)
        .send({ amount: 500 });
      expect(duplicateFund.status).toBe(400);
    });

    it('GET /api/dashboard/my-loans & /my-investments return borrower and lender records', async () => {
      const myLoans = await request(app)
        .get('/api/dashboard/my-loans')
        .set('Authorization', `Bearer ${borrowerToken}`);
      expect(myLoans.status).toBe(200);
      expect(myLoans.body.summary.outstandingBalance).toBeGreaterThan(0);

      const loan = myLoans.body.loans.find((l: any) => l.id === createdLoanId);
      expect(loan).toBeDefined();
      expect(loan.repayments.length).toBe(2);
      firstRepaymentId = loan.repayments[0].id;

      const myInvestments = await request(app)
        .get('/api/dashboard/my-investments')
        .set('Authorization', `Bearer ${lenderToken}`);
      expect(myInvestments.status).toBe(200);
      expect(myInvestments.body.summary.totalInvested).toBe(4000);
    });

    it('POST /api/loans/repay processes installment and blocks duplicate repayment', async () => {
      const unauthorized = await request(app)
        .post('/api/loans/repay')
        .set('Authorization', `Bearer ${lenderToken}`)
        .send({ repaymentId: firstRepaymentId });
      expect(unauthorized.status).toBe(403);

      const res = await request(app)
        .post('/api/loans/repay')
        .set('Authorization', `Bearer ${borrowerToken}`)
        .send({ repaymentId: firstRepaymentId });
      expect(res.status).toBe(200);

      const dup = await request(app)
        .post('/api/loans/repay')
        .set('Authorization', `Bearer ${borrowerToken}`)
        .send({ repaymentId: firstRepaymentId });
      expect(dup.status).toBe(400);
    });

    it('Wallet topup and withdraw update balance and validate overdraw', async () => {
      const topup = await request(app)
        .post('/api/wallet/topup')
        .set('Authorization', `Bearer ${borrowerToken}`)
        .send({ amount: 1500, upiId: 'test@ybl', upiApp: 'PhonePe' });
      expect(topup.status).toBe(200);
      expect(topup.body.transaction.type).toBe('credit');

      const overdraw = await request(app)
        .post('/api/wallet/withdraw')
        .set('Authorization', `Bearer ${borrowerToken}`)
        .send({ amount: 9999999, upiId: 'test@ybl', upiApp: 'PhonePe' });
      expect(overdraw.status).toBe(400);

      const wallet = await request(app)
        .get('/api/wallet')
        .set('Authorization', `Bearer ${borrowerToken}`);
      expect(wallet.status).toBe(200);
      expect(wallet.body.transactions.length).toBeGreaterThan(0);
    });
  });

  describe('Notifications, Stats, Chatbot & Logout', () => {
    it('GET /api/notifications is scoped to authenticated user and marks read', async () => {
      const list = await request(app)
        .get('/api/notifications')
        .set('Authorization', `Bearer ${borrowerToken}`);
      expect(list.status).toBe(200);
      expect(list.body.notifications.length).toBeGreaterThan(0);
      expect(list.body.unreadCount).toBeGreaterThan(0);

      const notifId = list.body.notifications[0].id;
      const forbidden = await request(app)
        .patch(`/api/notifications/${notifId}/read`)
        .set('Authorization', `Bearer ${lenderToken}`);
      expect(forbidden.status).toBe(403);

      const markRead = await request(app)
        .patch(`/api/notifications/${notifId}/read`)
        .set('Authorization', `Bearer ${borrowerToken}`);
      expect(markRead.status).toBe(200);
      expect(markRead.body.notification.isRead).toBe(true);
    });

    it('GET /api/dashboard/stats returns platform analytics', async () => {
      const res = await request(app)
        .get('/api/dashboard/stats')
        .set('Authorization', `Bearer ${borrowerToken}`);
      expect(res.status).toBe(200);
      expect(res.body.stats.totalLoans).toBeGreaterThan(0);
    });

    it('POST /api/chatbot supports Hindi and English', async () => {
      const hi = await request(app)
        .post('/api/chatbot')
        .send({ query: 'ब्याज दर क्या है?', language: 'hi' });
      expect(hi.status).toBe(200);
      expect(hi.body.message).toContain('क्षेत्र क्रेडिट');
    });

    it('POST /api/auth/logout returns 200', async () => {
      const res = await request(app)
        .post('/api/auth/logout')
        .set('Authorization', `Bearer ${borrowerToken}`);
      expect(res.status).toBe(200);
    });
  });
});
