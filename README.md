# 🦁 LeoBank

A mobile banking app for Android built with Jetpack Compose and **MVVM + Clean Architecture**. Developed as part of the Matrix Android project requirements.

## ✨ Features

| Section | Description |
|---|---|
| **Onboarding & Sign-in** | Intro screens, phone number login, Google account linking |
| **PIN & Biometrics** | PIN setup (stored with salt + hash), fingerprint / face unlock, app lock screen |
| **Home** | Flippable card, animated balance, card blocking, transaction history, currency rates |
| **Top-up** | From a card, from another bank, or via account requisites |
| **Transfers** | By card number or to contacts, with a success receipt |
| **Savings** | Open deposits, "Treasure" savings goals and rules |
| **Invest** | Stocks / ETFs / crypto lists with live prices (Twelve Data API) |
| **VAT Refund** | VAT refund information screen |
| **Cashback / Rewards** | Rewards screen |
| **Profile & Menu** | Profile photo, settings, theme (System / Light / Dark), language (AZ / EN / RU) |
| **24/7 Support** | Support bottom sheet and overlay screen |

---

## 🧱 Tech Stack

| Area | Used |
|---|---|
| Language | Kotlin 2.2 |
| UI | Jetpack Compose, Material Design 3, Material3 Adaptive Navigation Suite |
| Navigation | Navigation Compose (type-safe routes, `kotlinx.serialization`) |
| Architecture | MVVM + Clean Architecture (Presentation / Domain / Data) |
| DI | Dagger Hilt |
| Backend | Firebase Authentication + Cloud Firestore |
| Networking | Retrofit, OkHttp (logging + API key interceptor), Gson |
| Async | Kotlin Coroutines + Flow / StateFlow |
| Local storage | DataStore (Preferences) |
| Images | Coil (Compose) |
| Animation | Lottie, Shimmer / skeleton loading, Haze (blur) |
| Security | AndroidX Biometric, Credential Manager (Google Sign-In) |
| Testing | JUnit4, MockK, Turbine, kotlinx-coroutines-test |
| Build | AGP, KSP, R8 / ProGuard (release) |

---

## 🏗️ Architecture

```
app/src/main/java/com/example/leobank/
├── presentation/      # Screens (Compose) + ViewModels + UiState, navigation, components
│   ├── screens/       # auth, home, savings, invest, edv, menu, onboarding, main
│   ├── components/    # reusable UI components
│   └── navigation/    # Screens (routes), AppNavigation, BottomNavigationBar
├── domain/            # Pure Kotlin: models, repository interfaces, use cases
│   ├── model/
│   ├── repository/
│   └── usecase/       # auth, bank, session, invest
├── data/              # Repository implementations, Firebase, Retrofit, mappers
│   ├── repository/
│   ├── remote/        # TwelveDataApi, DTOs, ApiKeyInterceptor
│   ├── mapper/
│   └── auth/
├── di/                # Hilt modules (AppModule, NetworkModule)
├── ui/theme/          # Color, Type, Theme (Light / Dark)
└── util/              # Helpers (Biometric, Validator, Formatter, etc.)
```

Data flow:

```
Screen ──► ViewModel ──► UseCase ──► Repository (interface) ◄── RepositoryImpl ──► Firebase / Retrofit / DataStore
   ▲           │
   └─ UiState (StateFlow)
```

The `domain` layer has no Android or Firebase dependencies.

---

## 🌍 Supported Languages & Themes

- Languages: Azerbaijani 🇦🇿, English 🇬🇧, Russian 🇷🇺
- Theme: System / Light / Dark

## 📄 License

This project was created for educational purposes.

## 👤 Author

**ichbinays** — [GitHub](https://github.com/ichbinays)
