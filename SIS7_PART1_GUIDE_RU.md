# SIS7 — Part 1 (Steps 1–3): Firebase + Koin + Authentication

## Firebase project connected
- Firebase project: `sheber-crm`
- Android applicationId: `com.masterfixx.shebercrm`
- `app/google-services.json` is included and package name matches the app.
- Firebase Android BoM and Google Services Gradle plugin are configured in the version catalog.
- Email/Password Authentication must be enabled in Firebase Console.

## Implemented in the Android project
1. Firebase SDK dependencies: Auth, Firestore, Analytics and coroutines Play Services.
2. Google Services plugin.
3. `FirebaseModule.kt`: FirebaseAuth, FirebaseFirestore, FirebaseAnalytics registered as Koin singletons.
4. `AuthRepository` interface and `AuthRepositoryImpl` implementation.
5. `LoginViewModel`: StateFlow UI state, loading, sign in/sign up, friendly error messages, sign out.
6. `LoginScreen`: email/password form, Sign in / Create account, disabled buttons while loading.
7. App root checks Firebase's current user. Firebase Auth persists session; after restart the user is routed to the main screen.
8. Sign out action in the main screen returns to login.

## Files added/changed
- `gradle/libs.versions.toml`
- root `build.gradle.kts`
- `app/build.gradle.kts`
- `app/google-services.json`
- `SheberApplication.kt`
- `di/FirebaseModule.kt`
- `data/auth/AuthRepository.kt`
- `data/auth/AuthRepositoryImpl.kt`
- `presentation/auth/LoginViewModel.kt`
- `ui/screens/auth/LoginScreen.kt`
- `MainActivity.kt`
- `ui/navigation/SheberNavHost.kt`
- `ui/screens/LeadListScreen.kt`

## Test checklist in Android Studio
1. Open project and wait for Gradle Sync.
2. Run app. Login screen should appear for a signed-out user.
3. Create account with a valid email and password (Firebase requires at least 6 characters).
4. App should open the existing CRM screen.
5. Close/kill and reopen the app: signed-in user should go directly to CRM.
6. Press `Выйти`: login screen should return.
7. Try wrong password, duplicate email, weak password, and airplane mode: readable error should appear, not raw exception text.

## Scope note
This is SIS7 Part 1 (Steps 1–3). Firestore lead CRUD/live Flow/security rules, FCM notifications, and Analytics custom events are intentionally not implemented in this part yet.

## Build verification
The project sources and ZIP were checked, but Gradle build could not be executed in this environment because the Gradle distribution download is blocked by network access (`UnknownHostException: services.gradle.org`). Please run Gradle Sync and `assembleDebug` locally in Android Studio.
