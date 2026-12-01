# System Architecture: Kshetra Kredit Native Android Platform

## 1. Overview

Kshetra Kredit is an independent, community-driven Peer-to-Peer (P2P) lending platform designed for rural and semi-urban Indian communities. The ecosystem consists of:
1. **Native Android Application (`/android`)**: Built using Kotlin, Jetpack Compose, Material Design 3, MVVM + Repository Architecture, Hilt DI, Room local cache, Android Keystore encrypted JWT storage, Retrofit/OkHttp, Coroutines/StateFlow, Android Text-to-Speech (TTS), and UPI/WhatsApp intents.
2. **Backend Service (`/backend`)**: Built using Node.js, Express.js, TypeScript, and Prisma ORM with JWT authentication, role-based access control, and atomic PostgreSQL transactions.
3. **Database (`kshetra_kredit_android`)**: Dedicated PostgreSQL database completely isolated from the original website's MongoDB database.

```mermaid
graph TD
    subgraph Android Client [Native Android App - Jetpack Compose]
        UI[Jetpack Compose UI & Material 3]
        VM[MainViewModel & StateFlow]
        REPO[Repositories]
        ROOM[Room Local Cache]
        KEYSTORE[AndroidKeystoreSessionManager]
        API_CLIENT[Retrofit + AuthInterceptor]
        UI --> VM
        VM --> REPO
        REPO --> ROOM
        REPO --> API_CLIENT
        API_CLIENT --> KEYSTORE
    end

    subgraph Backend [Node.js / Express / TypeScript]
        ROUTER[Express REST API Routing]
        AUTH[JWT & BCrypt & Rate Limiter]
        CONTROLLER[Transactional Controllers]
        PRISMA[Prisma ORM Client]
        ROUTER --> AUTH
        AUTH --> CONTROLLER
        CONTROLLER --> PRISMA
    end

    subgraph Database [PostgreSQL Engine]
        PG[(kshetra_kredit_android)]
        PRISMA --> PG
    end

    API_CLIENT -- "REST / JSON API" --> ROUTER
```

---

## 2. Android Architectural Layers

### Presentation Layer (Jetpack Compose & Material 3)
- **Declarative UI**: 100% native Compose composables without WebViews.
- **Yellow Brick Design Identity**: Vibrant fintech color palette (`#FFB800` primary yellow, `#D95F02` secondary orange, with dark and light theme support).
- **Screens & Components**:
  - `AuthScreen`: Native login and Borrower/Lender registration with JWT session persistence.
  - `MarketplaceScreen`: Loan browsing, category chips, search, interest/amount/duration sliders, loan detail modal, funding modal, and voice readout.
  - `BorrowerDashboardScreen`: Borrower portfolio, outstanding balance, active loans, full EMI repayment schedule, platform analytics, and loan creation.
  - `LenderDashboardScreen`: Investor portfolio, investment history, repayment progress, estimated returns, and platform analytics.
  - `WalletScreen`: Kshetra Wallet balance, UPI deposit / withdrawal sheets, online transaction guard, and transaction history.
  - `ChatbotScreen`: Kshetra AI assistant connected to `/api/chatbot` with suggestion chips and bilingual TTS playback.
  - `NotificationsSheet`: User-scoped notification center with unread badges and mark-as-read actions.

### State, Repository & Local Cache Layer
- **`MainViewModel` (`@HiltViewModel`)**: Unidirectional data flow via Kotlin `StateFlow`, 401 session expiration handling, and connectivity/offline banner state.
- **Repositories (`data/repository/`)**: `AuthRepository`, `LoanRepository`, `DashboardRepository`, `WalletRepository`, `NotificationRepository`, `ChatbotRepository`.
- **Room (`KshetraDatabase`)**: Caches read-only marketplace loans, loan details, dashboard snapshots, and notifications for offline viewing while never allowing unconfirmed offline financial mutations.
- **Security (`AndroidKeystoreSessionManager`)**: Encrypts JWT tokens using Android Keystore `AES/GCM/NoPadding` keys; persists language (`isHindi`) and theme (`isDarkTheme`) preferences.

### Network Layer (Retrofit & OkHttp)
- **`ApiClient`**: Configured via `BuildConfig.BASE_URL` (debug defaults to `http://10.0.2.2:5001/`; release uses HTTPS with cleartext HTTP disabled).
- **`AuthInterceptor`**: Injects `Authorization: Bearer <token>` and emits unauthorized events on HTTP `401`.
- **`NetworkErrorMapper`**: Maps HTTP 400/401/403/404/409/422/429/500 and network/timeout exceptions to user-friendly messages without exposing internal errors.

---

## 3. Backend Architecture

- **Runtime**: Node.js v26 with TypeScript 5.
- **Web Framework**: Express.js with CORS, `express-validator`, and auth rate limiting.
- **Security**: JWT authentication, `bcryptjs` password hashing, role-based guards (`BORROWER` / `LENDER`), and user-scoped notifications.
- **Transactional Integrity**: Prisma `$transaction` with atomic balance & status guards for loan funding, installment repayments, and UPI wallet operations.
- **Database Engine**: PostgreSQL (`kshetra_kredit_android`).
