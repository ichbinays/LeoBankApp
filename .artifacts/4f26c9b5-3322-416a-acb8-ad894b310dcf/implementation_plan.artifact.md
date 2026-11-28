# LeoBank Comprehensive Enhancement Plan

This plan addresses all remaining requirements and architectural improvements for the LeoBank project:
1. Clean Architecture Violations (ViewModel repository decoupling & GoogleAuthProvider abstraction).
2. DataStore Migration & Secure PIN Storage.
3. Responsive & Adaptive UI Design (Material 3 Adaptive Navigation Suite).

## Proposed Changes

### 1. Clean Architecture Refactoring
- **[NEW] [GoogleAuthProvider.kt](file:///C:/Users/user/Desktop/FinalDroid/app/src/main/java/com/example/leobank/domain/repository/GoogleAuthProvider.kt)**: Domain interface for Google Sign-In operations.
- **[MODIFY] [GoogleAuthClient.kt](file:///C:/Users/user/Desktop/FinalDroid/app/src/main/java/com/example/leobank/data/auth/GoogleAuthClient.kt)**: Implement `GoogleAuthProvider`.
- **[NEW] Auth & Session UseCases**:
  - `SaveUserEmailUseCase`
  - `SetGoogleLinkedUseCase`
  - `IsGoogleLinkedUseCase`
  - `CanCreateTreasureUseCase`
- **[MODIFY] ViewModels**: Refactor `PhoneLoginViewModel`, `ProfileViewModel`, `SavingsViewModel`, and `CreateTreasureViewModel` to use UseCases exclusively and depend on `GoogleAuthProvider` instead of direct repository/client calls.

### 2. DataStore & Secure PIN
- **[MODIFY] SessionManager / DI / UseCases**: Migrate preference storage from `SharedPreferences` to `DataStore<Preferences>`.
- Enhance PIN hashing with salt / secure derivation.

### 3. Responsive / Adaptive UI
- **[MODIFY] [MainScreen.kt](file:///C:/Users/user/Desktop/FinalDroid/app/src/main/java/com/example/leobank/presentation/screens/main/MainScreen.kt)** & **[LeoBottomNavigationBar.kt](file:///C:/Users/user/Desktop/FinalDroid/app/src/main/java/com/example/leobank/presentation/navigation/LeoBottomNavigationBar.kt)**: Add `material3-adaptive-navigation-suite` dependency and use `currentWindowAdaptiveInfo()` to switch between Bottom Navigation and Navigation Rail on wider screens.

## Verification Plan
- Run unit tests (`:app:testDebugUnitTest`) to ensure all tests pass.
- Build the project (`:app:assembleDebug`) to verify compilation and dependency resolution.
