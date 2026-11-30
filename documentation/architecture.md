# System Architecture: Kshetra Kredit Native Android Platform

## 1. Overview

Kshetra Kredit is an independent, community-driven Peer-to-Peer (P2P) lending platform designed for rural and semi-urban Indian communities. The ecosystem consists of:
1. **Native Android Application (`/android`)**: Built using Kotlin, Jetpack Compose, Material Design 3, MVVM Architecture, Retrofit, Coroutines, StateFlow, Android Text-to-Speech (TTS), and UPI integration.
2. **Backend Service (`/backend`)**: Built using Node.js, Express.js, TypeScript, and Prisma ORM with JWT authentication.
3. **Database (`kshetra_kredit_android`)**: Dedicated PostgreSQL database completely isolated from the original website's MongoDB database.

```mermaid
graph TD
    subgraph Android Client [Native Android App - Jetpack Compose]
        UI[Jetpack Compose UI & Material 3]
        VM[MainViewModel & StateFlow]
        TTS[Android TextToSpeech Engine - HI / EN]
        UPI[UPI Intent & Modal System]
        WA[WhatsApp Intent Integration]
        API_CLIENT[Retrofit HTTP Client & Interceptor]
        UI --> VM
        VM --> TTS
        VM --> UPI
        VM --> WA
        VM --> API_CLIENT
    end

    subgraph Backend [Node.js / Express / TypeScript]
        ROUTER[Express REST API Routing]
        AUTH[JWT & BCrypt Authentication]
        CONTROLLER[Business Logic Controllers]
        PRISMA[Prisma ORM Client]
        ROUTER --> AUTH
        AUTH --> CONTROLLER
        CONTROLLER --> PRISMA
    end

    subgraph Database [PostgreSQL Engine]
        PG[(kshetra_kredit_android)]
        PRISMA --> PG
    end

    API_CLIENT -- "HTTPS / JSON API" --> ROUTER
```

---

## 2. Android Architectural Layers

### Presentation Layer (Jetpack Compose & Material 3)
- **Declarative UI**: Modern declarative Compose composables without any WebViews.
- **Yellow Brick Design Identity**: Vibrant fintech color palette (`#FFB800` primary yellow, `#D95F02` secondary orange, with dark and light theme support).
- **Screens**:
  - `MarketplaceScreen`: Loan browsing, category filtering, search, interest rate slider, funding modal, and voice readout.
  - `BorrowerDashboardScreen`: Borrower portfolio, active loans, EMI repayment schedule, and instant loan creation.
  - `LenderDashboardScreen`: Investor portfolio, active funding track records, and estimated returns.
  - `WalletScreen`: Kshetra Wallet balance, UPI deposit / withdrawal sheets, and transaction history.
  - `ChatbotScreen`: Kshetra AI assistant with interactive suggestion chips and bilingual TTS playback.

### State & Domain Layer (MVVM & Coroutines)
- **`MainViewModel`**: Exposes unidirectional data flow using Kotlin `StateFlow`.
- **Coroutines (`viewModelScope`)**: Asynchronous network communication without blocking the UI thread.
- **Language Management**: Runtime toggle between English and Hindi (`values/strings.xml` and `values-hi/strings.xml`).

### Network & Data Layer (Retrofit & OkHttp)
- **`ApiClient`**: Configures base URLs, timeouts, and logging.
- **`AuthInterceptor`**: Injects bearer tokens into authenticated API calls.
- **`KshetraApiService`**: Clean strongly-typed Retrofit interface mapping all backend REST endpoints.

---

## 3. Backend Architecture

- **Runtime**: Node.js v26 LTS with TypeScript 5.
- **Web Framework**: Express.js with JSON parser and CORS handling.
- **Security**: JWT token generation and validation, password hashing with BCrypt.
- **Database Access**: Prisma ORM with type-safe schemas and connection pooling.
- **Database Engine**: PostgreSQL 15+ (`kshetra_kredit_android`).
