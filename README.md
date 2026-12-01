# Kshetra Kredit - Native Android Application & Backend

> Peer-to-Peer Community Lending in Indian Rupees (INR)

Official Repository: [https://github.com/DivyanshDobhal/khetria-kredit-app](https://github.com/DivyanshDobhal/khetria-kredit-app)

Direct Emulator APK Download: [apk/kshetra-kredit-debug.apk](https://github.com/DivyanshDobhal/khetria-kredit-app/raw/main/apk/kshetra-kredit-debug.apk)

---

## 📱 Project Architecture

```
khetria-kredit-app/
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
├── apk/                 # Prebuilt debug APK (Emulator default: http://10.0.2.2:5001/)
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
- **PostgreSQL / Neon Database**: Powered by Prisma ORM with pooled (`DATABASE_URL`) and direct (`DATABASE_URL_UNPOOLED`) connection support.
- **Loan Marketplace & Filters**: Real-time search, category chips, interest rate, loan amount, and repayment duration filters, plus full loan detail modal.
- **Transactional Loan Funding & Repayments**: Atomic Prisma `$transaction` operations for fractional/full funding, EMI schedule generation, and proportional lender repayments.
- **Kshetra Wallet & UPI**: Server-confirmed wallet balance, transaction ledger, and UPI modal (PhonePe, Google Pay, Paytm, Amazon Pay).
- **Notifications Center**: User-scoped notifications with unread count badge and mark-as-read support.
- **Bilingual English & Hindi + TTS**: Persisted language preference with native `TextToSpeech` readout and bilingual `/api/chatbot`.

---

## 🚀 Full Steps to Run on Android Device

### 1. Clone the Repository & Start the Backend (PostgreSQL / Neon)

```bash
git clone https://github.com/DivyanshDobhal/khetria-kredit-app.git
cd khetria-kredit-app/backend
cp .env.example .env
```

Update `backend/.env` with your PostgreSQL / Neon credentials (`DATABASE_URL` with `-pooler` for queries and `DATABASE_URL_UNPOOLED` for Prisma schema commands) and `JWT_SECRET`, then run:

```bash
npm install
npx prisma generate
npx prisma db push      # Push schema to a fresh database
npm run prisma:seed     # Seed sample borrowers, lenders, and loans
npm run dev             # Starts REST API on port 5001
```

Verify the server is live:
```bash
curl http://localhost:5001/api/health
```

---

### 2. Run on a Physical Android Phone

#### Option A: Over Same Wi-Fi Network
1. Connect your Android phone and computer to the **same Wi-Fi network**.
2. Find your computer's local Wi-Fi IP:
   - **macOS:** `ipconfig getifaddr en0`
   - **Linux:** `hostname -I | awk '{print $1}'`
   - **Windows:** `ipconfig` (IPv4 Address)
3. Verify reachability from your phone's browser by opening `http://<YOUR_LAN_IP>:5001/api/health` (if it times out, allow Node incoming connections in your OS firewall).
4. Enable **Developer options → USB debugging** on your phone (**Settings → About phone → tap Build number 7 times**) and connect via USB, or build the APK and transfer it manually:
   ```bash
   cd ../android
   # Direct USB install:
   ./gradlew installDebug -PAPI_BASE_URL="http://<YOUR_LAN_IP>:5001/"

   # Or build APK to transfer manually:
   ./gradlew assembleDebug -PAPI_BASE_URL="http://<YOUR_LAN_IP>:5001/"
   ```
   If transferring manually, copy `android/app/build/outputs/apk/debug/app-debug.apk` to your phone, open it, and allow **Install unknown apps**.

#### Option B: Over USB Cable Only (`adb reverse`, no Wi-Fi IP needed)
1. Enable **USB debugging** on your phone and connect it via USB.
2. Forward port `5001` from the phone to your computer and install the app:
   ```bash
   adb reverse tcp:5001 tcp:5001
   cd android
   ./gradlew installDebug -PAPI_BASE_URL="http://127.0.0.1:5001/"
   ```

---

### 3. Run on an Android Emulator

The prebuilt APK at `apk/kshetra-kredit-debug.apk` already targets `http://10.0.2.2:5001/` (the Android Emulator host loopback).

1. Start the backend (`npm run dev` inside `backend/`).
2. Boot an emulator from Android Studio **Device Manager**.
3. Install the prebuilt APK (or open `android/` in Android Studio and click **Run**):
   ```bash
   adb install -r apk/kshetra-kredit-debug.apk
   ```

---

### 4. Demo Accounts

Once the app launches, register a new user or sign in with the seeded demo credentials:
- **Borrower:** `ramesh@example.com` / `password123`
- **Lender:** `priya@example.com` / `password123`

---

## 🧪 Running Tests

Backend API & PostgreSQL integration tests:
```bash
cd backend
npm run build && npm test
```

Android unit & MockWebServer integration tests:
```bash
cd android
./gradlew testDebugUnitTest
```

---

## 🔒 Git & Safety Verification

This repository is maintained at:
`https://github.com/DivyanshDobhal/khetria-kredit-app`

The original repository (`https://github.com/DivyanshDobhal/Khetria--Kredit`) remains completely read-only and unmodified.
