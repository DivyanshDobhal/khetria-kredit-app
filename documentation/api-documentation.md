# Kshetra Kredit Android REST API Documentation

Base URL: `http://localhost:5001/` (Android Emulator: `http://10.0.2.2:5001/`, configurable via `API_BASE_URL` in Gradle properties)

## 1. Health & Status

- `GET /api` — Backend service metadata & status
- `GET /api/health` — PostgreSQL connection check and latency

---

## 2. Authentication Endpoints

### Register User
- **Method**: `POST /api/auth/register`
- **Request Body**:
```json
{
  "name": "Ramesh Sharma",
  "email": "ramesh@example.com",
  "password": "password123",
  "role": "BORROWER",
  "phone": "+91 98765 43210"
}
```
- **Response** `201 Created`:
```json
{
  "message": "Registration successful",
  "token": "eyJhbGciOi...",
  "user": {
    "id": "c1f7a...",
    "name": "Ramesh Sharma",
    "email": "ramesh@example.com",
    "role": "BORROWER",
    "creditScore": 650,
    "trustScore": 75,
    "walletBalance": 5000.0
  }
}
```

### Login
- **Method**: `POST /api/auth/login`
- **Request Body**:
```json
{
  "email": "ramesh@example.com",
  "password": "password123"
}
```
- **Response** `200 OK`: Returns `{ message, token, user }`. Returns `401` on invalid credentials.

### Current Authenticated User
- **Method**: `GET /api/auth/me`
- **Headers**: `Authorization: Bearer <TOKEN>`
- **Response** `200 OK`: Returns `{ user }`.

### Switch Active Role
- **Method**: `POST /api/auth/switch-role`
- **Headers**: `Authorization: Bearer <TOKEN>`
- **Response** `200 OK`: Switches between `BORROWER` and `LENDER` and issues a refreshed JWT `{ message, token, user }`.

### Logout
- **Method**: `POST /api/auth/logout`
- **Headers**: `Authorization: Bearer <TOKEN>`
- **Response** `200 OK`: `{ "message": "Logged out successfully" }`.

---

## 3. Loans & Marketplace Endpoints

### List Marketplace Loans
- **Method**: `GET /api/loans`
- **Query Parameters**:
  - `category` (optional: `Agriculture`, `Small Business`, `Education`, `Healthcare`, `Personal`)
  - `minInterest` / `maxInterest` (optional float)
  - `minAmount` / `maxAmount` (optional float)
  - `minTerm` / `maxTerm` (optional integer months)
  - `status` (optional: `PENDING`, `FUNDING`, `FUNDED`, `REPAID`, or `All`)
  - `search` (optional string search in purpose, category, or borrower name)
- **Response** `200 OK`: `{ loans: [...] }`

### Get Loan Details
- **Method**: `GET /api/loans/:id`
- **Response** `200 OK`: `{ loan: { ..., borrower, fundings, repayments } }`

### Create Loan Request
- **Method**: `POST /api/loans`
- **Headers**: `Authorization: Bearer <TOKEN>` (Requires `BORROWER` role)
- **Validation**: `amount` (`2000..100000`), `purpose` (`10..500` chars), `repaymentTerm` (`1..24` months), optional `interestRate` (`1..24`)
- **Request Body**:
```json
{
  "amount": 35000,
  "purpose": "Purchase drip irrigation pipes and solar pump",
  "repaymentTerm": 6,
  "category": "Agriculture",
  "collateral": "Tractor RC",
  "interestRate": 8.0
}
```

### Fund Loan (Transactional)
- **Method**: `POST /api/loans/:id/fund`
- **Headers**: `Authorization: Bearer <TOKEN>` (Requires `LENDER` role)
- **Validation**: Minimum ₹100, cannot exceed remaining amount, prevents self-funding and concurrent overfunding via Prisma `$transaction`.
- **Request Body**:
```json
{
  "amount": 5000
}
```

### Repay Loan Installment (Transactional)
- **Method**: `POST /api/loans/repay`
- **Headers**: `Authorization: Bearer <TOKEN>` (Requires `BORROWER` role)
- **Behavior**: Atomically debits borrower, marks installment `PAID`, boosts borrower `trustScore` (+2), distributes repayment share to lenders, and marks loan `REPAID` when all installments are settled.
- **Request Body**:
```json
{
  "repaymentId": "uuid"
}
```

---

## 4. Dashboard Endpoints

- `GET /api/dashboard/my-loans`: (`BORROWER`) Returns borrower's loans, repayment schedules, and `summary` (`totalBorrowed`, `totalFunded`, `outstandingBalance`, `activeCount`, `completedCount`, `pendingCount`).
- `GET /api/dashboard/my-investments`: (`LENDER`) Returns lender's fundings, borrower/repayment progress, and `summary` (`totalInvested`, `activeCount`, `estimatedReturns`).
- `GET /api/dashboard/stats`: (Authenticated) Platform-wide stats (`totalLoans`, `fundedLoans`, `totalBorrowers`, `totalLenders`, `totalVolumeFunded`, `averageInterestRate`, `defaultRatePercentage`, `averageFundingHours`).

---

## 5. Wallet & UPI Endpoints

- `GET /api/wallet`: Current INR balance and transaction ledger (`last 50`).
- `POST /api/wallet/topup`: Add funds via UPI (`{ amount, upiId, upiApp }`).
- `POST /api/wallet/withdraw`: Atomic balance-checked withdrawal to VPA (`{ amount, upiId, upiApp }`).

---

## 6. Notifications Endpoints

- `GET /api/notifications`: Returns `{ notifications, unreadCount }` scoped strictly to the authenticated user.
- `PATCH /api/notifications/:id/read`: Marks a user's notification as read (ownership enforced with `403`).
- `POST /api/notifications/read-all`: Marks all unread notifications for the authenticated user as read.

---

## 7. Kshetra AI Chatbot

- **Method**: `POST /api/chatbot`
- **Request Body**:
```json
{
  "query": "ब्याज दर क्या है?",
  "language": "hi"
}
```
- **Response** `200 OK`:
```json
{
  "message": "क्षेत्र क्रेडिट पर सीधे किसानों और स्थानीय निवेशकों को जोड़ा जाता है...",
  "suggestions": ["लोन कैसे लें?", "ट्रस्ट स्कोर क्या है?", "निवेश कैसे करें?"]
}
```
