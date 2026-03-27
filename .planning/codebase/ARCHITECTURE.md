# Architecture

**Analysis Date:** 2026-03-27

## Pattern Overview

**Overall:** MVVM (Model-View-ViewModel) with Jetpack Compose

**Key Characteristics:**
- Single-activity architecture with `MainActivity` as the sole Activity (`app/src/main/java/com/example/mindfulflow/MainActivity.kt`)
- Jetpack Compose for all UI rendering — no XML layouts
- StateFlow-based reactive state management between ViewModels and Composables
- Two Android Services for background processing (`ContextEngineService`, `OverlayService`)
- Manual dependency injection (no DI framework like Hilt or Koin)

## Layers

**UI Layer (Compose Screens):**
- Purpose: Renders UI and observes ViewModel state
- Location: `app/src/main/java/com/example/mindfulflow/ui/screens/`
- Contains: Screen composables (`HomeScreen.kt`, `ChatbotScreen.kt`, `InsightsScreen.kt`, `ExercisesScreen.kt`, `ProfileScreen.kt`, `AuthScreen.kt`) and reusable composables in `ui/components/`
- Depends on: ViewModels, Repository (directly instantiated in some screens)
- Used by: `MainActivity` via Jetpack Navigation

**ViewModel Layer:**
- Purpose: Holds UI state, business logic, and exposes reactive StateFlows
- Location: `app/src/main/java/com/example/mindfulflow/ui/screens/`
- Contains: `AuthViewModel.kt`, `ScreenTimeViewModel.kt`, `ProfileViewModel.kt`, `ChatViewModel.kt`, `ExerciseViewModel.kt`
- Depends on: Firebase Auth/Firestore, AppCategoryRepository, Google Generative AI
- Used by: Composable screens via `viewModel()` factory

**Service Layer:**
- Purpose: Long-running background tasks (app tracking, overlay)
- Location: `app/src/main/java/com/example/mindfulflow/services/`
- Contains: `ContextEngineService.kt` (LifecycleService), `OverlayService.kt` (Service with ComposeView)
- Depends on: AppCategoryRepository, InterventionManager, BlinkAnalyzer, CameraX
- Used by: `MainActivity` lifecycle callbacks, `ProfileViewModel.toggleTracking()`

**Repository Layer:**
- Purpose: Data access abstraction over DataStore and Firestore
- Location: `app/src/main/java/com/example/mindfulflow/repository/`
- Contains: `AppCategoryRepository.kt`
- Depends on: DataStore Preferences, Firebase Firestore
- Used by: ViewModels, Services, `MainActivity` directly

**Domain/State Layer:**
- Purpose: Global intervention state management (singleton)
- Location: `app/src/main/java/com/example/mindfulflow/InterventionManager.kt`
- Contains: `InterventionManager` object, `InterventionState` data class, enums (`AppCategory`, `OcularHealthStatus`)
- Depends on: Kotlin StateFlow only
- Used by: `ContextEngineService`, `OverlayService`, `MindfulBubble` component

## Data Flow

**App Tracking Flow:**

1. `ContextEngineService.startTracking()` polls `UsageStatsManager` every 5 seconds
2. Foreground app package is resolved, then `AppCategoryRepository.getCategory()` returns the category
3. `InterventionManager.updateAppState(category)` updates global state
4. Distraction time is accumulated and saved to DataStore via `AppCategoryRepository.saveDistractionTime()`
5. `MindfulBubble` composable observes `InterventionManager.state` to reflect context

**Blink Detection Flow:**

1. `ContextEngineService.analyzeBlinks()` binds CameraX `ImageAnalysis` use case
2. `BlinkAnalyzer` processes each `ImageProxy` via ML Kit Face Mesh detection
3. Eye Aspect Ratio (EAR) is calculated; blink detected when crossing threshold
4. Blink count converted to BPM; ocular status updated via `InterventionManager.updateOcularStatus()`
5. `MindfulBubble` reflects ocular status via mascot image selection

**Auth Flow:**

1. `AuthViewModel` wraps `FirebaseAuth` with `StateFlow<AuthState>`
2. `AuthScreen` composable observes auth state; shows login/register forms when unauthenticated
3. `MindfulFlowApp()` in `MainActivity.kt` conditionally routes: AuthScreen if unauthenticated, main NavHost if authenticated
4. Registration creates `UserProfile` document in Firestore `users/{uid}`

**Chat Flow:**

1. `ChatViewModel` initializes `GenerativeModel` with Gemini 2.5 Flash
2. User input triggers `sendMessage()`, which appends to `_messages` StateFlow
3. Gemini response appended to messages; `ChatbotScreen` renders with Markdown support

## State Management

**Approach:** Kotlin `StateFlow` + Compose `collectAsState()`

**Per-Screen State:** Each ViewModel owns its `MutableStateFlow` properties exposed as `StateFlow`

**Global State:** `InterventionManager` singleton (`object`) holds `InterventionState` as a shared `StateFlow`

**Persistence:**
- DataStore Preferences: App categories, tracking toggle, distraction time (via `AppCategoryRepository`)
- Firebase Firestore: User profiles, app categories cloud sync
- Firebase Auth: Session persistence handled automatically

## Navigation

**Framework:** Jetpack Navigation Compose (`androidx.navigation:navigation-compose:2.8.0`)

**Screen Definition:** Sealed class at `app/src/main/java/com/example/mindfulflow/navigation/Screen.kt`
```kotlin
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Filled.Home)
    data object Chatbot : Screen("chatbot", "Coach", Icons.AutoMirrored.Filled.Send)
    data object Insights : Screen("insights", "Insights", Icons.Filled.ThumbUp)
    data object Exercises : Screen("exercises", "Exercises", Icons.Filled.CheckCircle)
    data object Profile : Screen("profile", "Profile", Icons.Filled.AccountCircle)
}
```

**Navigation Host:** Defined in `MindfulFlowApp()` at `MainActivity.kt:107-121`

**Bottom Navigation:** `MindfulBottomBar` composable at `MainActivity.kt:136-155`, uses `NavigationBar` with `NavigationBarItem`

**Auth Gate:** Conditional routing at `MainActivity.kt:89-132` — no nav transition, state-driven recomposition switches between AuthScreen and main NavHost

## Dependency Injection

**Approach:** Manual instantiation — no DI framework

**Pattern:** ViewModels use `viewModel()` composable factory; services instantiate dependencies directly in `onCreate()`

**Key instantiations:**
- `AuthViewModel`: Direct `FirebaseAuth.getInstance()` and `FirebaseFirestore.getInstance()` at `AuthViewModel.kt:28-29`
- `ScreenTimeViewModel`: Extends `AndroidViewModel`, accesses system services via `getApplication()` at `ScreenTimeViewModel.kt:33`
- `ProfileViewModel`: Extends `AndroidViewModel`, creates `AppCategoryRepository` at `ProfileViewModel.kt:22`
- `ContextEngineService`: Creates `AppCategoryRepository` in `onCreate()` at `ContextEngineService.kt:58`
- `HomeScreen`: Creates `AppCategoryRepository` inline at `HomeScreen.kt:58`
- `ChatViewModel`: Creates `GenerativeModel` inline at `ChatViewModel.kt:22-25`

## Entry Points

**Activity:**
- `MainActivity` (`app/src/main/java/com/example/mindfulflow/MainActivity.kt`) — sole Activity, registered as LAUNCHER in `AndroidManifest.xml:27-36`
- `onCreate()`: Starts `ContextEngineService` if tracking enabled, registers activity lifecycle callbacks for overlay, sets Compose content

**Services:**
- `ContextEngineService` (`app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt`) — foreground service, `START_STICKY`, foreground type `camera|dataSync`
- `OverlayService` (`app/src/main/java/com/example/mindfulflow/services/OverlayService.kt`) — foreground service, foreground type `dataSync`, renders `MindfulBubble` via `ComposeView`

## Error Handling

**Strategy:** Try-catch blocks with logging; error states exposed via sealed classes

**ViewModels:** Auth errors flow through `AuthState.Error(message)` sealed class at `AuthViewModel.kt:24`

**Services:** `ContextEngineService` wraps tracking and blink analysis in try-catch with `Log.e()` at `ContextEngineService.kt:157-159, 214-217`

**Chat:** `ChatViewModel.sendMessage()` catches exceptions and appends error message to chat at `ChatViewModel.kt:46-47`

## Key Architectural Decisions

1. **No DI Framework:** All dependencies manually instantiated — simpler for small project but creates tight coupling
2. **Singleton InterventionManager:** `object InterventionManager` provides global state without dependency injection; decouples service logic from UI
3. **DataStore + Firestore dual persistence:** Local DataStore for fast reads, Firestore for cloud sync via `AppCategoryRepository`
4. **Service-driven tracking:** `ContextEngineService` runs independently of UI, uses `START_STICKY` for resilience
5. **ComposeView in OverlayService:** `OverlayService` manually manages `LifecycleRegistry` and `ViewModelStore` to render Compose outside of Activity at `OverlayService.kt:29-40`
6. **CameraX for background blink detection:** `ContextEngineService` binds/unbinds camera use case periodically for sampling rather than continuous analysis

---

*Architecture analysis: 2026-03-27*
