# Kshetra Kredit Android REST API Documentation

Base URL: `http://localhost:5001/` (or `http://10.0.2.2:5001/` from Android Emulator)

## 1. Authentication Endpoints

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
- **Response** `200 OK`:
```json
{
  "message": "Login successful",
  "token": "eyJhbGciOi...",
  "user": { ... }
}
```

### Switch Active Role
- **Method**: `POST /api/auth/switch-role`
- **Headers**: `Authorization: Bearer <TOKEN>`
- **Response** `200 OK`: Switches between `BORROWER` and `LENDER`.

---

## 2. Loans & Marketplace Endpoints

### List Marketplace Loans
- **Method**: `GET /api/loans`
- **Query Parameters**:
  - `category` (optional, e.g. "Agriculture", "Small Business")
  - `minInterest` (optional float)
  - `maxInterest` (optional float)
  - `search` (optional string search in purpose or borrower)
- **Response** `200 OK`:
```json
{
  "loans": [
    {
      "id": "uuid",
      "amount": 45000,
      "purpose": "Organic seeds and irrigation equipment",
      "repaymentTerm": 6,
      "interestRate": 7.5,
      "category": "Agriculture",
      "collateral": "Land Lease Agreement",
      "status": "FUNDING",
      "amountFunded": 20000,
      "borrower": {
        "id": "uuid",
        "name": "Ramesh Sharma",
        "trustScore": 88,
        "creditScore": 720
      }
    }
  ]
}
```

### Create Loan Request
- **Method**: `POST /api/loans`
- **Headers**: `Authorization: Bearer <TOKEN>` (Requires `BORROWER` role)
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

### Fund Loan
- **Method**: `POST /api/loans/:id/fund`
- **Headers**: `Authorization: Bearer <TOKEN>` (Requires `LENDER` role)
- **Request Body**:
```json
{
  "amount": 5000
}
```

### Repay Loan Installment
- **Method**: `POST /api/loans/repay`
- **Headers**: `Authorization: Bearer <TOKEN>` (Requires `BORROWER` role)
- **Request Body**:
```json
{
  "repaymentId": "uuid"
}
```

---

## 3. Dashboard Endpoints

- `GET /api/dashboard/my-loans`: Retrieves borrower's loans, active counts, and repayment schedules.
- `GET /api/dashboard/my-investments`: Retrieves lender's investments, funded amounts, and projected earnings.
- `GET /api/dashboard/stats`: Platform-wide stats (total borrowers, volume funded, avg interest rate, default rate).

---

## 4. Wallet & UPI Endpoints

- `GET /api/wallet`: Current INR balance and transaction ledger.
- `POST /api/wallet/topup`: Add funds via UPI simulation.
- `POST /api/wallet/withdraw`: Withdraw funds to a VPA.

---

## 5. Kshetra AI Chatbot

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
