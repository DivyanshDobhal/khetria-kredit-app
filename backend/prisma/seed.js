"use strict";
var __importDefault = (this && this.__importDefault) || function (mod) {
    return (mod && mod.__esModule) ? mod : { "default": mod };
};
Object.defineProperty(exports, "__esModule", { value: true });
const client_1 = require("@prisma/client");
const bcryptjs_1 = __importDefault(require("bcryptjs"));
const prisma = new client_1.PrismaClient();
async function main() {
    console.log('🌱 Starting database seeding for kshetra_kredit_android...');
    // Clean existing tables
    await prisma.notification.deleteMany();
    await prisma.walletTransaction.deleteMany();
    await prisma.loginHistory.deleteMany();
    await prisma.repayment.deleteMany();
    await prisma.funding.deleteMany();
    await prisma.loanRequest.deleteMany();
    await prisma.user.deleteMany();
    const hashedPassword = await bcryptjs_1.default.hash('password123', 10);
    // 1. Create Borrowers
    const borrower1 = await prisma.user.create({
        data: {
            name: 'Ramesh Sharma',
            email: 'ramesh@example.com',
            password: hashedPassword,
            phone: '+91 98765 43210',
            role: client_1.Role.BORROWER,
            creditScore: 720,
            trustScore: 88,
            walletBalance: 25000.0,
            emailVerified: true
        }
    });
    const borrower2 = await prisma.user.create({
        data: {
            name: 'Sunita Devi',
            email: 'sunita@example.com',
            password: hashedPassword,
            phone: '+91 98123 45678',
            role: client_1.Role.BORROWER,
            creditScore: 680,
            trustScore: 76,
            walletBalance: 12000.0,
            emailVerified: true
        }
    });
    const borrower3 = await prisma.user.create({
        data: {
            name: 'Amit Patel',
            email: 'amit@example.com',
            password: hashedPassword,
            phone: '+91 97234 56789',
            role: client_1.Role.BORROWER,
            creditScore: 640,
            trustScore: 65,
            walletBalance: 5000.0,
            emailVerified: true
        }
    });
    // 2. Create Lenders
    const lender1 = await prisma.user.create({
        data: {
            name: 'Priya Verma',
            email: 'priya@example.com',
            password: hashedPassword,
            phone: '+91 99887 76655',
            role: client_1.Role.LENDER,
            creditScore: 790,
            trustScore: 95,
            walletBalance: 150000.0,
            emailVerified: true
        }
    });
    const lender2 = await prisma.user.create({
        data: {
            name: 'Vikram Singh',
            email: 'vikram@example.com',
            password: hashedPassword,
            phone: '+91 98711 22334',
            role: client_1.Role.LENDER,
            creditScore: 750,
            trustScore: 90,
            walletBalance: 85000.0,
            emailVerified: true
        }
    });
    // 3. Create Loan Requests
    const loan1 = await prisma.loanRequest.create({
        data: {
            amount: 45000,
            purpose: 'Purchase high-yield organic seeds and irrigation equipment for wheat harvest',
            repaymentTerm: 6,
            interestRate: 7.5,
            category: 'Agriculture',
            collateral: 'Agricultural Land Lease Agreement',
            status: client_1.LoanStatus.FUNDING,
            amountFunded: 20000,
            borrowerId: borrower1.id
        }
    });
    const loan2 = await prisma.loanRequest.create({
        data: {
            amount: 30000,
            purpose: 'Expand local grocery store inventory with festive season dairy and spices',
            repaymentTerm: 4,
            interestRate: 8.0,
            category: 'Small Business',
            collateral: 'Shop Inventory Lien',
            status: client_1.LoanStatus.PENDING,
            amountFunded: 0,
            borrowerId: borrower2.id
        }
    });
    const loan3 = await prisma.loanRequest.create({
        data: {
            amount: 60000,
            purpose: 'College tuition fees for daughter studying Agricultural Engineering',
            repaymentTerm: 12,
            interestRate: 6.8,
            category: 'Education',
            collateral: 'Fixed Deposit Receipt',
            status: client_1.LoanStatus.FUNDED,
            amountFunded: 60000,
            borrowerId: borrower1.id
        }
    });
    const loan4 = await prisma.loanRequest.create({
        data: {
            amount: 25000,
            purpose: 'Purchase drip irrigation pipes and solar water pump starter kit',
            repaymentTerm: 6,
            interestRate: 8.5,
            category: 'Agriculture',
            collateral: 'Tractor RC Copy',
            status: client_1.LoanStatus.PENDING,
            amountFunded: 5000,
            borrowerId: borrower3.id
        }
    });
    // 4. Create Fundings
    await prisma.funding.create({
        data: {
            amount: 20000,
            lenderId: lender1.id,
            loanRequestId: loan1.id
        }
    });
    await prisma.funding.create({
        data: {
            amount: 40000,
            lenderId: lender1.id,
            loanRequestId: loan3.id
        }
    });
    await prisma.funding.create({
        data: {
            amount: 20000,
            lenderId: lender2.id,
            loanRequestId: loan3.id
        }
    });
    await prisma.funding.create({
        data: {
            amount: 5000,
            lenderId: lender2.id,
            loanRequestId: loan4.id
        }
    });
    // 5. Create Repayments for Loan 3
    const now = new Date();
    for (let i = 1; i <= 6; i++) {
        const dueDate = new Date(now.getFullYear(), now.getMonth() + i, 15);
        await prisma.repayment.create({
            data: {
                amount: 10340,
                dueDate,
                paidDate: i === 1 ? new Date(now.getFullYear(), now.getMonth() + 1, 14) : null,
                status: i === 1 ? client_1.RepaymentStatus.PAID : client_1.RepaymentStatus.PENDING,
                installmentNo: i,
                loanRequestId: loan3.id
            }
        });
    }
    // 6. Create Wallet Transactions
    await prisma.walletTransaction.create({
        data: {
            userId: borrower1.id,
            type: 'credit',
            amount: 25000,
            description: 'UPI Add Money via PhonePe',
            upiApp: 'PhonePe',
            upiId: 'ramesh@ybl',
            status: 'completed'
        }
    });
    await prisma.walletTransaction.create({
        data: {
            userId: lender1.id,
            type: 'debit',
            amount: 60000,
            description: 'Funded Loans #1 and #3',
            upiApp: 'Google Pay',
            upiId: 'priya@okaxis',
            status: 'completed'
        }
    });
    // 7. Create Notifications
    await prisma.notification.create({
        data: {
            userId: borrower1.id,
            title: 'Loan Funded Successfully! 🎉',
            message: 'Your loan request for Education (₹60,000) has been fully funded by community lenders.'
        }
    });
    await prisma.notification.create({
        data: {
            userId: lender1.id,
            title: 'Repayment Received 💰',
            message: 'Installment #1 of ₹10,340 for Loan #3 has been paid and credited to your account.'
        }
    });
    console.log('✅ Seeding completed successfully!');
    console.log('👤 Seed Users:');
    console.log('   Borrower: ramesh@example.com / password123');
    console.log('   Lender:   priya@example.com / password123');
}
main()
    .catch((e) => {
    console.error('❌ Seeding failed:', e);
    process.exit(1);
})
    .finally(async () => {
    await prisma.$disconnect();
});
