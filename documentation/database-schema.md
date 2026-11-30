# Database Schema: kshetra_kredit_android (PostgreSQL)

This database is completely independent and isolated from the original website's MongoDB database.

## Entity-Relationship Diagram

```mermaid
erDiagram
    users ||--o{ loan_requests : "borrowerId"
    users ||--o{ fundings : "lenderId"
    users ||--o{ wallet_transactions : "userId"
    users ||--o{ login_history : "userId"
    users ||--o{ notifications : "userId"
    loan_requests ||--o{ fundings : "loanRequestId"
    loan_requests ||--o{ repayments : "loanRequestId"

    users {
        string id PK "UUID"
        string email UK
        string password "BCrypt Hash"
        string name
        string phone
        string role "BORROWER | LENDER"
        int creditScore "300 - 850"
        int trustScore "0 - 100"
        float walletBalance "INR balance"
        boolean isActive
        boolean emailVerified
        timestamp createdAt
        timestamp updatedAt
    }

    loan_requests {
        string id PK "UUID"
        float amount "₹2,000 - ₹1,00,000"
        string purpose
        int repaymentTerm "1 - 24 months"
        float interestRate "e.g. 7.5% p.a."
        string category "Agriculture | Business | etc."
        string collateral "Land papers, Tractor RC, etc."
        string status "PENDING | FUNDING | FUNDED | REPAID"
        float amountFunded
        string borrowerId FK
        timestamp createdAt
        timestamp updatedAt
    }

    fundings {
        string id PK "UUID"
        float amount
        string lenderId FK
        string loanRequestId FK
        timestamp createdAt
    }

    repayments {
        string id PK "UUID"
        float amount "EMI Amount"
        timestamp dueDate
        timestamp paidDate
        string status "PENDING | PAID | OVERDUE"
        int installmentNo
        string loanRequestId FK
        timestamp createdAt
    }

    wallet_transactions {
        string id PK "UUID"
        string userId FK
        string type "credit | debit"
        float amount
        string description
        string upiApp "PhonePe | GPay | Paytm | etc."
        string upiId "VPA"
        string status "completed | pending"
        timestamp createdAt
    }

    notifications {
        string id PK "UUID"
        string userId FK
        string title
        string message
        boolean isRead
        timestamp createdAt
    }
```

---

## Tables and Fields

### 1. `users`
- `id` (UUID, Primary Key)
- `email` (VARCHAR, Unique, indexed)
- `password` (VARCHAR, BCrypt hashed)
- `name` (VARCHAR)
- `phone` (VARCHAR, Nullable)
- `role` (ENUM: `BORROWER`, `LENDER`)
- `creditScore` (INT, Default: 650)
- `trustScore` (INT, Default: 70)
- `walletBalance` (FLOAT, Default: 10000.0)
- `isActive` (BOOLEAN, Default: true)

### 2. `loan_requests`
- `id` (UUID, Primary Key)
- `amount` (FLOAT, ₹2,000 to ₹1,00,000)
- `purpose` (TEXT)
- `repaymentTerm` (INT, in months)
- `interestRate` (FLOAT, default: 8.0)
- `category` (VARCHAR, Agriculture, Small Business, Education, Healthcare, Personal)
- `collateral` (VARCHAR, e.g. Agricultural Land Documents, Tractor RC, None)
- `status` (ENUM: `PENDING`, `FUNDING`, `FUNDED`, `REPAID`)
- `amountFunded` (FLOAT, Default: 0.0)
- `borrowerId` (UUID, Foreign Key referencing `users(id)`)

### 3. `fundings`
- `id` (UUID, Primary Key)
- `amount` (FLOAT)
- `lenderId` (UUID, Foreign Key referencing `users(id)`)
- `loanRequestId` (UUID, Foreign Key referencing `loan_requests(id)`)

### 4. `repayments`
- `id` (UUID, Primary Key)
- `amount` (FLOAT, Monthly EMI)
- `dueDate` (TIMESTAMP)
- `paidDate` (TIMESTAMP, Nullable)
- `status` (ENUM: `PENDING`, `PAID`, `OVERDUE`)
- `installmentNo` (INT)
- `loanRequestId` (UUID, Foreign Key referencing `loan_requests(id)`)

### 5. `wallet_transactions`
- `id` (UUID, Primary Key)
- `userId` (UUID, Foreign Key referencing `users(id)`)
- `type` (VARCHAR, `credit` or `debit`)
- `amount` (FLOAT)
- `description` (TEXT)
- `upiApp` (VARCHAR, e.g. PhonePe, Google Pay, Paytm)
- `upiId` (VARCHAR, e.g. `user@ybl`)
- `status` (VARCHAR, Default: `completed`)
