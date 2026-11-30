# Feature Mapping: Web to Native Android Jetpack Compose

This document details the exact translation of every feature from the original React / Tailwind / MongoDB web application into the native Android application.

| Feature Area | Original Web Implementation | Native Android Implementation |
| :--- | :--- | :--- |
| **User Roles & Auth** | React `AuthContext.tsx`, JWT in localStorage | Kotlin `MainViewModel`, Retrofit `AuthInterceptor`, Role switcher in TopAppBar |
| **UI Framework** | React 18, Radix UI primitives, Lucene/Vite | **100% Native Jetpack Compose & Material 3** (No WebView) |
| **Visual Identity** | Tailwind HSL Yellow Brick theme (`#FFB800`, `#D95F02`) | Jetpack Compose `Color.kt` & `Theme.kt` with Yellow Brick branding |
| **Marketplace** | `Marketplace.tsx`, `LoanCard.tsx` | `MarketplaceScreen.kt`, native `LoanCard.kt` with live funding progress bars |
| **Category Filters** | HTML select & buttons | Horizontal scrollable Compose `FilterChip`s (Agriculture, Small Business, Education, etc.) |
| **Interest Rate Filter** | Radix UI Slider | Native Material 3 `Slider` (6.0% - 12.0% p.a.) |
| **Collateral Info** | String display in cards | Dedicated Collateral badge and input field in `CreateLoanDialog.kt` |
| **Borrower Dashboard** | `BorrowerDashboard.tsx` | `BorrowerDashboardScreen.kt`: CIBIL badge, Trust badge, Stat boxes, EMI installment pay |
| **Lender Dashboard** | `Investments.tsx` | `LenderDashboardScreen.kt`: Total Invested, Est. Returns, active funded loan cards |
| **Credit Score** | `CreditScoreBadge.tsx` | Native Composable `CreditScoreBadge.kt` (300 - 850 CIBIL score) |
| **Trust Score** | `TrustScoreBadge.tsx` with HSL color thresholds | Native Composable `TrustScoreBadge.kt` (Green ≥75, Amber 50-74, Red <50) |
| **Kshetra Wallet** | `Wallet.tsx` | `WalletScreen.kt` with Yellow-Orange gradient card and transaction history |
| **UPI Integration** | `UPIModal.tsx` | Native `UPIBottomSheet.kt` with PhonePe, Google Pay, Paytm, Amazon Pay options |
| **Chatbot** | `Chatbot.tsx`, `chatbotApi.ts` | `ChatbotScreen.kt`: Kshetra AI chat, suggestion chips, voice readout |
| **Text-To-Speech (TTS)**| Web Speech API (`SpeechSynthesis`) | **Android `TextToSpeech`** (`AudioTtsHelper.kt`) in Hindi & English |
| **WhatsApp Integration**| WhatsApp direct links | Native Android `Intent(Intent.ACTION_VIEW)` via `WhatsAppHelper.kt` |
| **Bilingual Support** | `i18n.ts`, `en.json`, `hi.json` | Android `values/strings.xml` & `values-hi/strings.xml` with dynamic toggle |
| **Theme Toggle** | Tailwind `.dark` class | Jetpack Compose `isDarkTheme` state flow & `KshetraKreditTheme` |
| **Database** | MongoDB Atlas / MongoDB Mongoose | **PostgreSQL** (`kshetra_kredit_android`) via Prisma ORM |
