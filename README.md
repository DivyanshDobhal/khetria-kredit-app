# Kshetra Kredit - Native Android Application & Backend

> Peer-to-Peer Community Lending in Indian Rupees (INR)

Official Repository: [https://github.com/DivyanshDobhal/Khetria-kredit-app](https://github.com/DivyanshDobhal/Khetria-kredit-app)

---

## 📱 Project Architecture

```
Khetria-kredit-app/
├── android/             # Native Jetpack Compose Android Application
│   ├── app/
│   │   ├── build.gradle.kts
│   │   └── src/main/java/com/kshetrakredit/app/
│   │       ├── data/         # Models & Retrofit API service
│   │       ├── ui/
│   │       │   ├── components/  # Badges, LoanCard, TTS & UPI sheets
│   │       │   ├── screens/     # Marketplace, Dashboards, Wallet, AI
│   │       │   ├── theme/       # Yellow Brick Theme & Colors
│   │       │   └── viewmodel/   # MVVM MainViewModel & StateFlow
│   │       └── MainActivity.kt
│   ├── gradle/
│   ├── build.gradle.kts
│   └── settings.gradle.kts
├── backend/             # Node.js + Express + TypeScript REST API
│   ├── src/             # Express routes, controllers, and middlewares
│   ├── prisma/          # PostgreSQL schema and seed scripts
│   ├── tests/           # Jest API integration tests
│   ├── package.json
│   └── .env.example
├── assets/              # Reusable logos, icons, and imagery
│   ├── images/
│   └── icons/
├── documentation/       # Comprehensive Architecture & API Documentation
│   ├── architecture.md
│   ├── database-schema.md
│   ├── api-documentation.md
│   └── feature-mapping.md
├── README.md
└── .gitignore
```

---

## ✨ Features

- **100% Native Jetpack Compose**: Built purely with modern Android components, Material 3, and Kotlin Coroutines (zero WebViews).
- **Yellow Brick Design Identity**: Preserves the original fintech aesthetic with `#FFB800` gold accents, dark/light themes, and responsive layouts.
- **Independent PostgreSQL Database**: Completely isolated from the legacy MongoDB database (`kshetra_kredit_android`).
- **Loan Marketplace & Filters**: Real-time browsing, category filters (Agriculture, Small Business, Education, Healthcare, Personal), and interest rate sliders.
- **Credit & Trust Scoring**: Live visual badges for CIBIL scores (300 - 850) and community Trust Scores (0 - 100).
- **Kshetra Wallet & UPI**: Native UPI modal supporting PhonePe, Google Pay, Paytm, and Amazon Pay for deposits, repayments, and withdrawals.
- **Bilingual English & Hindi**: Instant switching between Hindi and English across all UI elements and responses.
- **Voice Text-to-Speech (TTS)**: Android native `TextToSpeech` engine reads loan purposes and AI answers aloud in English or Hindi.
- **WhatsApp Direct Connect**: Instant Android Intent to initiate borrower/lender WhatsApp discussions.
- **Kshetra AI Chatbot**: Interactive financial guidance assistant with quick suggestion chips.

---

## 🚀 Quick Start Guide

### 1. Backend Setup (PostgreSQL)

```bash
cd backend
npm install
npx prisma db push
npm run prisma:seed
npm run build
npm start
```
The backend starts on `http://localhost:5001`.

### 2. Android APK Build

```bash
cd android
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew assembleDebug
```
The installable APK will be generated at:
`android/app/build/outputs/apk/debug/app-debug.apk`

---

## 🔒 Git & Safety Verification

This repository is maintained at:
`https://github.com/DivyanshDobhal/Khetria-kredit-app`

The original repository (`https://github.com/DivyanshDobhal/Khetria--Kredit`) remains completely read-only and unmodified.
