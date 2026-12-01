# Kshetra Kredit - Native Android Application & Backend

> Peer-to-Peer Community Lending in Indian Rupees (INR)

Official Repository: [https://github.com/DivyanshDobhal/Khetria-kredit-app](https://github.com/DivyanshDobhal/Khetria-kredit-app)

---

## 📱 Project Architecture

```
Khetria-kredit-app/
├── android/             # Native Jetpack Compose Android Application (Hilt + Room + Retrofit)
│   ├── app/
│   │   ├── build.gradle.kts
│   │   └── src/main/java/com/kshetrakredit/app/
│   │       ├── data/
│   │       │   ├── local/       # Room DB, DAOs & Keystore-encrypted SessionManager
│   │       │   ├── model/       # API DTOs, domain models & RepoResult
│   │       │   ├── remote/      # ApiClient, KshetraApiService, AuthInterceptor, NetworkErrorMapper
│   │       │   └── repository/  # Auth, Loan, Dashboard, Wallet, Notification, Chatbot repos
│   │       ├── di/              # Hilt NetworkModule & DatabaseModule
│   │       ├── ui/
│   │       │   ├── components/  # Badges, LoanCard, LoanDetailDialog, NotificationsSheet, TTS & UPI
│   │       │   ├── screens/     # Auth, Marketplace, Dashboards, Wallet, Chatbot
│   │       │   ├── theme/       # Yellow Brick Theme & Colors
│   │       │   └── viewmodel/   # @HiltViewModel MainViewModel & StateFlow
│   │       ├── KshetraApplication.kt
│   │       └── MainActivity.kt
│   ├── gradle/
│   ├── build.gradle.kts
│   └── settings.gradle.kts
├── backend/             # Node.js + Express + TypeScript REST API
│   ├── src/             # Routes, controllers, auth & rate-limit middlewares
│   ├── prisma/          # PostgreSQL schema and seed scripts
│   ├── tests/           # Jest + Supertest API & PostgreSQL integration tests
│   ├── package.json
│   └── .env.example
├── assets/              # Reusable logos, icons, and imagery
├── documentation/       # Architecture, Database Schema, Feature Mapping & API Docs
├── README.md
└── .gitignore
```

---

## ✨ Features

- **100% Native Jetpack Compose**: Material 3, Hilt DI, Room offline cache, and Kotlin Coroutines (zero WebViews).
- **Real Backend Authentication & Security**: Borrower & Lender registration/login, Android Keystore AES-256-GCM encrypted JWT storage, HTTP 401 session handling, and role switching.
- **Yellow Brick Design Identity**: Preserves the `#FFB800` gold accents, dark/light themes, and responsive layouts.
- **Independent PostgreSQL Database**: Completely isolated from the legacy MongoDB database (`kshetra_kredit_android`).
- **Loan Marketplace & Filters**: Real-time search, category chips, interest rate, loan amount, and repayment duration filters, plus full loan detail modal.
- **Transactional Loan Funding & Repayments**: Atomic Prisma `$transaction` operations for fractional/full funding, EMI schedule generation, and proportional lender repayments.
- **Kshetra Wallet & UPI**: Server-confirmed wallet balance, transaction ledger, and UPI modal (PhonePe, Google Pay, Paytm, Amazon Pay).
- **Notifications Center**: User-scoped notifications with unread count badge and mark-as-read support.
- **Bilingual English & Hindi + TTS**: Persisted language preference with native `TextToSpeech` readout and bilingual `/api/chatbot`.

---

## 🚀 Quick Start Guide

### 1. Backend Setup (PostgreSQL)

```bash
cd backend
npm install
npx prisma generate
npx prisma db push      # only if initializing a fresh database
npm run build
npm start               # or: npm run dev
```
The backend starts on `http://localhost:5001` (`GET /api/health`).

To run backend tests:
```bash
cd backend
npm test
```

### 2. Android Build & Tests

For Emulator (`http://10.0.2.2:5001/`):
```bash
cd android
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

For a physical device on the same Wi-Fi, pass your Mac's LAN IP:
```bash
./gradlew assembleDebug -PAPI_BASE_URL="http://YOUR_MAC_LAN_IP:5001/"
```

The installable APK is generated at:
`android/app/build/outputs/apk/debug/app-debug.apk`

---

## 🔒 Git & Safety Verification

This repository is maintained at:
`https://github.com/DivyanshDobhal/Khetria-kredit-app`

The original repository (`https://github.com/DivyanshDobhal/Khetria--Kredit`) remains completely read-only and unmodified.
