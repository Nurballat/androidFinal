# Sheber CRM

A small CRM for a CCTV installation master. A master signs in, records incoming requests
(client, address, object type, number and type of cameras, recorder, a photo of the site),
moves each request through **New → In progress → Installed** and finds them again with
search and filters. Leads are stored per user in Cloud Firestore and also work offline.

Final project for *Android Development* (Kotlin, Jetpack Compose).

| Leads | Lead details | Form validation |
|---|---|---|
| ![Leads](screenshots/list-light.png) | ![Details](screenshots/detail-light.png) | ![Validation](screenshots/add-validation-light.png) |
| **Leads, dark theme** | **Settings, dark theme** | **API contacts (Room cache), dark** |
| ![Leads dark](screenshots/list-dark.png) | ![Settings dark](screenshots/settings-dark.png) | ![Contacts dark](screenshots/contacts-dark.png) |

**Demo video (2 min):** [watch on Google Drive](https://drive.google.com/file/d/1s2r-AIPIA4xai1hqfN0i7JI8bxDFaVJS/view?usp=sharing) ·
**Debug APK:** see [Releases](https://github.com/Nurballat/androidFinal/releases)

## Features

- **Account:** sign up, sign in and sign out (asks for confirmation) with Firebase Auth; the session is kept after restart.
- **Leads (full CRUD):** create with a validated form (leaving a filled form asks before discarding it), list, open details, change status, delete with confirmation.
- **Search and filters:** by name, address or phone; by status; favorites only.
- **Site photo:** taken with the system camera app, stored as a file in app storage.
- **API contacts:** demo users from the public DummyJSON REST API through Retrofit, cached in Room and shown offline with a notice.
- **Settings (DataStore):** theme (system / light / dark) and lead sort order (newest, name, status); both are kept after restart.
- **Notifications:** Firebase Cloud Messaging push messages. The runtime permission on Android 13+ explains itself when denied and links to system settings.
- **States everywhere:** loading, empty (with icon and hint) and error with Retry. A demo switch in Settings simulates a loading error.
- **Design:** own Material 3 theme (one blue accent, neutral greys), light and dark, portrait and landscape, animated state changes and screen transitions.

## Architecture

Clean Architecture with MVVM and unidirectional data flow. Dependencies point inwards:
`presentation → domain ← data`. `domain/` is plain Kotlin with no Android, Firebase, Room or
Retrofit imports, so its use cases are tested on the JVM.

```mermaid
flowchart TB
    subgraph presentation["presentation/ (Compose + ViewModels)"]
        UI["Screens\nLeadList · LeadDetail · AddLead\nLogin · Settings · Contacts"]
        VM["ViewModels\nStateFlow&lt;UiState&gt;"]
        UI -- "events (lambdas)" --> VM
        VM -- "state" --> UI
    end
    subgraph domain["domain/ (pure Kotlin)"]
        UC["Use cases\nFilterLeads · ValidateLead · CreateLead\nUpdateLeadStatus · DeleteLead · ObserveLead(s)\nAuthenticate"]
        RI["Repository interfaces\nLeadRepository · AuthRepository\nContactsRepository · SettingsRepository"]
        M["Models\nLead · NewLead · Contact · AppSettings · AppError"]
        UC --> RI
    end
    subgraph data["data/ (implementations)"]
        FS["FirestoreLeadRepository\n+ LeadDocument mapper"]
        AU["AuthRepositoryImpl\n(Firebase Auth)"]
        CR["ContactsRepositoryImpl\nRetrofit DTO → Room entity → domain"]
        DS["DataStoreSettingsRepository"]
    end
    VM --> UC
    FS -. implements .-> RI
    AU -. implements .-> RI
    CR -. implements .-> RI
    DS -. implements .-> RI
    DI["di/ Koin modules\nnetwork · firebase · storage · domain · presentation"] -.-> presentation
    DI -.-> data
```

**Data flow for one tap:** the user picks *In progress* on the details screen →
`LeadDetailScreen` calls `onStatusChange` → `LeadDetailViewModel.onStatusChange()` →
`UpdateLeadStatusUseCase` → `LeadRepository.updateStatus()` (Firestore) → Firestore's snapshot
listener emits → `ObserveLeadUseCase` → the ViewModel's `StateFlow` → the screen recomposes.

**Navigation:** a single activity (`MainActivity` only calls `setContent { SheberApp() }`).
`SheberNavHost` has a `login` route and a nested `main` graph (list, details by id, form,
settings). ViewModels shared inside the signed-in graph are scoped to it, so they are cleared on sign-out.

**Errors:** data sources translate Firebase, Retrofit and IO exceptions into domain
`AppError` / `AuthError`; ViewModels keep string resource ids; only composables resolve text.

### Package tree

```text
com.masterfixx.shebercrm
├── MainActivity.kt              single activity, hosts Compose only
├── SheberApplication.kt         starts Koin, creates the notification channel
├── PushService.kt               FirebaseMessagingService (FCM)
├── di/                          Koin: NetworkModule, FirebaseModule, AppModule (storage, domain, presentation)
├── domain/
│   ├── model/                   Lead, NewLead, LeadOptions, Contact, AppSettings, AppError/AuthError
│   ├── repository/              LeadRepository, AuthRepository, ContactsRepository, SettingsRepository
│   ├── analytics/               AnalyticsTracker
│   └── usecase/                 FilterLeads, ValidateLead, Create/UpdateStatus/Delete/ObserveLead(s), Authenticate
├── data/
│   ├── firestore/               FirestoreLeadRepository, LeadDocument (+ mappers)
│   ├── auth/                    AuthRepositoryImpl, FirebaseDeviceTokenStore
│   ├── remote/                  ContactsApi (Retrofit service + DTOs)
│   ├── local/                   Room: ContactEntity, ContactDao, SheberDatabase
│   ├── repository/              ContactsRepositoryImpl (API → Room → domain)
│   ├── settings/                DataStoreSettingsRepository
│   └── analytics/               FirebaseAnalyticsTracker
└── presentation/
    ├── navigation/              SheberApp, SheberNavHost, SystemBars
    ├── auth/                    LoginScreen, LoginViewModel
    ├── leads/                   LeadList/LeadDetail/AddLead screens and ViewModels
    ├── contacts/                ContactsScreen, RemoteContactsViewModel
    ├── settings/                SettingsScreen, SettingsViewModel
    ├── permissions/             NotificationPermissionRequest
    ├── components/              LeadRow, StatusBadge, Section/InfoRow, MessageState, formatting
    └── theme/                   Color, Type, Shape, Spacing, Theme (light/dark, status colors)
```

## Setup

Requirements: a recent Android Studio that supports AGP 9 (bundled JDK), Android SDK 36, an emulator or device on Android 8.0+ (API 26).

1. Clone and open the project in Android Studio, let Gradle sync.
2. **Firebase.** The app expects a Firebase project with Android app id `com.masterfixx.shebercrm`.
   `app/google-services.json` of the author's project is included, so the app runs as is.
   To use your own project:
   1. Create a Firebase project and add an Android app with that package name; replace `app/google-services.json` with yours.
   2. Enable **Authentication → Email/Password**.
   3. Create **Cloud Firestore** and publish the rules from [`firestore.rules`](firestore.rules) (each user can read and write only `users/{uid}/...`).
   4. Cloud Messaging and Analytics need no extra setup.
3. **REST API.** Contacts come from `https://dummyjson.com/users`, a public API: **no API key is needed**.
4. Run the `app` configuration, or build the APK:

```bash
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Tests and lint:

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug
```

## Libraries

| Area | Libraries |
|---|---|
| UI | Jetpack Compose (BOM 2024.09), Material 3, Material Icons Extended, Navigation Compose 2.8 |
| Architecture | AndroidX Lifecycle ViewModel + `collectAsStateWithLifecycle`, Kotlin Coroutines and Flow |
| DI | Koin 4.0 (`koin-android`, `koin-androidx-compose`) |
| Network | Retrofit 2.11, Gson converter, OkHttp logging interceptor |
| Local storage | Room 2.8 (KSP), DataStore Preferences 1.1 |
| Firebase | Auth, Cloud Firestore, Cloud Messaging, Analytics (BOM 35.2) |
| Tests | JUnit 4, kotlinx-coroutines-test |

## Requirements map

Where each required item is implemented. Paths are relative to `app/src/main/java/com/masterfixx/shebercrm/`.

| ID | Requirement | Where |
|---|---|---|
| AR-1 | presentation / domain / data / di packages | package tree above |
| AR-2 | Clean domain (no Android/Firebase/Room/Retrofit) | `domain/` |
| AR-3 | Repository interfaces in domain, implementations in data | `domain/repository/*`, `data/firestore/FirestoreLeadRepository.kt`, `data/repository/ContactsRepositoryImpl.kt`, `data/auth/AuthRepositoryImpl.kt`, `data/settings/DataStoreSettingsRepository.kt` |
| AR-4 | Use cases with business logic, called by ViewModels | `domain/usecase/*`, tests in `app/src/test/.../domain/usecase/` |
| AR-5 | One ViewModel per screen, private `MutableStateFlow`, public `StateFlow<UiState>` | `presentation/*/*ViewModel.kt` |
| AR-6 | Unidirectional data flow, composables never touch data sources | screens in `presentation/*/*Screen.kt` take state + lambdas |
| AR-7 | All dependencies from Koin | `di/NetworkModule.kt`, `di/FirebaseModule.kt`, `di/AppModule.kt`; `PushService.kt` uses `by inject()` |
| AR-8 | DTO / entity → domain mappers | `data/firestore/LeadDocument.kt`, `data/local/ContactEntity.kt`, `data/repository/ContactsRepositoryImpl.kt` |
| AR-9 | Single activity hosting only Compose navigation | `MainActivity.kt`, `presentation/navigation/SheberApp.kt`, `presentation/navigation/SheberNavHost.kt` |
| AR-10 | Service registered in the manifest | `PushService.kt`, `app/src/main/AndroidManifest.xml` |
| FN-1 | Installs from APK, main flow without crashes | GitHub Release APK |
| FN-2 | Create, read, update, delete leads | `domain/usecase/LeadUseCases.kt`, `data/firestore/FirestoreLeadRepository.kt` |
| FN-3 | 4+ screens, a route with an argument | `presentation/navigation/SheberNavHost.kt` (`detail/{leadId}` → `LeadDetailViewModel` via `SavedStateHandle`) |
| FN-4 | REST call with Retrofit + JSON parsing | `data/remote/ContactsApi.kt`, `di/NetworkModule.kt` |
| FN-5 | Loading / Empty / Error + Retry on data screens | `presentation/leads/LeadListScreen.kt`, `LeadDetailScreen.kt`, `presentation/contacts/ContactsScreen.kt`, `presentation/components/MessageState.kt` |
| FN-6 | Room entity, DAO returning `Flow`, database | `data/local/*` |
| FN-7 | DataStore user settings | `data/settings/DataStoreSettingsRepository.kt`, `presentation/settings/*` |
| FN-8 | API data cached in Room, shown offline | `data/repository/ContactsRepositoryImpl.kt`, `presentation/contacts/RemoteContactsViewModel.kt` |
| FN-9 | State survives rotation | ViewModels; `rememberSaveable` in `LoginScreen.kt`, `LeadDetailScreen.kt` |
| FN-10 | Coroutines in `viewModelScope`, I/O on `Dispatchers.IO` | ViewModels; `data/firestore/FirestoreLeadRepository.kt` (`flowOn`, `withContext`) |
| FN-11 | `stateIn` + `catch` on data flows | `presentation/leads/LeadListViewModel.kt`, `LeadDetailViewModel.kt`, `presentation/contacts/RemoteContactsViewModel.kt` |
| FN-12 | Device feature with runtime permission | push notifications: `POST_NOTIFICATIONS` request with explanation on deny in `presentation/permissions/NotificationPermission.kt`, shown by `PushService.kt` (the site photo uses the system camera app, which needs no permission) |
| FN-13 | Firebase Auth sign up / in / out, session kept | `data/auth/AuthRepositoryImpl.kt`, `presentation/auth/*` |
| FN-14 | Firestore under `users/{uid}`, owner-only rules | `data/firestore/FirestoreLeadRepository.kt`, [`firestore.rules`](firestore.rules) |
| UI-1 | Compose only | `presentation/` |
| UI-2 | Lazy lists with stable keys, Scaffold + TopAppBar | `LeadListScreen.kt`, `ContactsScreen.kt`, all screens |
| UI-3 | Own Material 3 theme and typography | `presentation/theme/*` |
| UI-5 | Dark theme | `presentation/theme/Theme.kt`, screenshots above |
| UI-10 | Correct Compose state, hoisting | screens are stateless; local UI state only via `remember`/`rememberSaveable` |
| CQ-1 | Idiomatic Kotlin (data/sealed classes, collection operators) | e.g. `domain/usecase/LeadFilter.kt`, sealed load states in ViewModels |
| CQ-2 | No `!!` on external data | whole project contains no `!!` |

Additional items: UI-4 design system (`presentation/theme/Spacing.kt`, `presentation/components/`, own icon and name),
UI-6 landscape (list header scrolls with the content), UI-7 accessibility (content descriptions, 48 dp targets),
UI-8 validation messages, phone keyboard, Snackbars, empty states with icons, UI-9 animations
(`AnimatedContent`, `animateItem`, NavHost transitions), CQ-4 lint without errors, user text in `res/values/strings.xml`.
