<!-- GSD:project-start source:PROJECT.md -->
## Project

**MindfulFlow**

MindfulFlow is a digital wellbeing Android app that helps users reduce phone usage and build healthier habits. It tracks screen time with smart alerts, monitors eye health through blink rate analysis, categorizes apps automatically, and provides AI-powered coaching through a persistent bubble overlay. The app uses Jetpack Compose, Firebase, and Google Generative AI (Gemini).

**Core Value:** Help users build healthier phone habits through awareness, timely interventions, and personalized AI guidance.

### Constraints

- **Tech stack**: Kotlin + Jetpack Compose + Firebase — established, no framework changes
- **Scope**: Focused v1 — all existing features stay, refine and add analytics
- **Priority**: UX redesign and onboarding first, then analytics and AI enhancements
- **Visual**: Clean & minimal — Headspace/Apple Health inspired, not playful/gamified
<!-- GSD:project-end -->

<!-- GSD:stack-start source:codebase/STACK.md -->
## Technology Stack

## Languages
- Kotlin 2.0.21 - All application code (`app/src/main/java/com/example/mindfulflow/`)
- Groovy (Gradle DSL) - Build scripts use Kotlin DSL (`.gradle.kts`)
## Runtime
- Android SDK
- `compileSdk`: 36 (release 36, minorApiLevel 1)
- `minSdk`: 26 (Android 8.0 Oreo)
- `targetSdk`: 36
- Java compatibility: Java 11
- Gradle (via Gradle Wrapper)
- Version Catalog: `gradle/libs.versions.toml`
- Android Gradle Plugin (AGP) 9.0.1
- Kotlin Compose Compiler Plugin 2.0.21
## Frameworks & UI
- Jetpack Compose (BOM 2025.07.00) - Primary UI toolkit
- Material 3 (`androidx.compose.material3`) - Design system
- Material Icons Extended - Icon set
- Compose Foundation 1.10.5 - Core UI primitives
- Material3 Adaptive Navigation Suite - Bottom navigation
- Jetpack Navigation Compose 2.8.0 - Screen routing via `NavHost`
- Kotlin StateFlow / MutableStateFlow - ViewModel state holders
- `collectAsState()` - Compose state collection
- Lifecycle ViewModel Compose 2.10.0
- AndroidX Lifecycle Runtime KTX 2.10.0
- Lifecycle Service 2.8.0 - Foreground service base class
## Key Dependencies
- Google Generative AI SDK 0.9.0 (`com.google.ai.client.generativeai`) - Gemini 2.5 Flash integration
- Google ML Kit Face Mesh Detection 16.0.0-beta2 - Real-time blink/eye tracking via front camera
- Firebase BOM 33.8.0 - Version-aligned Firebase platform
- Firebase Auth KTX - Email/password authentication
- Firebase Firestore KTX - Cloud NoSQL database (user profiles, app categories)
- AndroidX Media3 ExoPlayer 1.3.0 - Exercise video playback
- CameraX 1.4.0 (`core`, `camera2`, `lifecycle`, `view`) - Camera access for blink detection
- DataStore Preferences 1.1.1 - Local key-value storage (tracking state, app category cache)
- Multiplatform Markdown Renderer M3 0.24.0 (`com.mikepenz`)
- Vico Compose 1.15.0 - Chart library (defined in `libs.versions.toml` but not wired into `app/build.gradle.kts`)
## Configuration
- `GEMINI_API_KEY` - Read from `local.properties` at build time, injected as `BuildConfig.GEMINI_API_KEY`
- See: `app/build.gradle.kts` lines 31-32
- `google-services.json` present at `app/google-services.json`
- Google Services plugin 4.4.4 applied
- `compose = true` - Compose compiler enabled
- `buildConfig = true` - BuildConfig class generation enabled
- `isMinifyEnabled = false` for release builds
- `proguard-rules.pro` present but likely default
## Platform Requirements
- Android Studio (recent, compatible with AGP 9.0.1)
- JDK 11+
- Android SDK 36
- Front camera required for blink detection features
- `INTERNET` - Network access (Firebase, Gemini API)
- `CAMERA` - Blink detection via front camera
- `PACKAGE_USAGE_STATS` - App usage monitoring
- `QUERY_ALL_PACKAGES` - Listing installed apps
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_CAMERA` / `FOREGROUND_SERVICE_DATA_SYNC` - Background tracking
- `SYSTEM_ALERT_WINDOW` - Overlay bubble
- `POST_NOTIFICATIONS` - Notification channels
- `VIBRATE`, `WAKE_LOCK` - Device control
<!-- GSD:stack-end -->

<!-- GSD:conventions-start source:CONVENTIONS.md -->
## Conventions

## Naming Patterns
- PascalCase for all Kotlin files: `AuthViewModel.kt`, `HomeScreen.kt`, `MindfulBubble.kt`
- File name matches primary class/Composable inside
- Data classes and enums defined alongside their ViewModel when closely related (e.g., `UserProfile` in `AuthViewModel.kt`, `AppUsageData` in `ScreenTimeViewModel.kt`)
- One primary Composable per screen file, with helper Composables at the bottom
- camelCase: `checkUsageStatsPermission()`, `formatTime()`, `loadUsageData()`
- Composable functions use PascalCase: `HomeScreen()`, `ChatBubble()`, `MindfulBottomBar()`
- ViewModel public functions use camelCase action verbs: `login()`, `register()`, `sendMessage()`, `toggleTracking()`
- Private functions prefixed with clear intent: `fetchUserData()`, `startTracking()`, `createNotification()`
- Private backing flows use underscore prefix: `_authState`, `_usageData`, `_isLoading`
- Public exposed flows drop underscore: `authState`, `usageData`, `isLoading`
- Local Compose state uses `remember { mutableStateOf(...) }`: `var isRefreshing by remember { mutableStateOf(false) }`
- Constants use UPPER_SNAKE_CASE: `EAR_THRESHOLD`, `CATEGORY_DISTRACTION`, `COLLECTION_PATH`
- Private keys use camelCase with descriptive names: `TRACKING_ENABLED_KEY`, `DISTRACTION_TIME_KEY`
- Sealed classes for state hierarchies: `AuthState`, `Screen`
- Data classes for models: `UserProfile`, `AppUsageData`, `Exercise`, `ChatMessage`, `InterventionState`
- Enums for discrete values: `TimeSpan`, `AppCategory`, `OcularHealthStatus`
## Code Style
- `kotlin.code.style=official` set in `gradle.properties` (line 19)
- No `.editorconfig` file detected
- No ktlint or detekt configuration detected
- Uses Android Studio default formatting (official Kotlin style)
- 4-space indentation consistently applied
- Trailing commas NOT used
- Line breaks: opening brace on same line as declaration
- Inline comments are common for explaining complex logic (`// 1. The Firestore Data Model`, `// 2. Updated Register Function`)
- Section separators used: `// --- HEADER ---`, `// --- UTILITY FUNCTIONS ---`
- Numbered comments for sequential steps: `// 1. Grab our AuthViewModel`, `// 2. The Conditional Router!`
## Import Organization
- No import aliases used
- No barrel export files detected
- Full qualified imports used throughout
- Wildcard imports used for Compose Foundation/Layout and Material3: `import androidx.compose.foundation.layout.*`, `import androidx.compose.runtime.*`, `import androidx.compose.material3.*`
- Individual imports for specific icons and components
## Null Safety Patterns
- Elvis operator with defaults: `val category = categories[appData.packageName] ?: AppCategoryRepository.CATEGORY_UTILITY`
- Safe cast with action: `(authState as? AuthState.Authenticated)?.userId`
- Safe call chains: `response.text?.let { botResponse -> ... }`
- `toIntOrNull()` with fallback: `val year = editBirthYear.toIntOrNull() ?: 2000`
- Used sparingly and only after prior null check: `currentUser.email!!` (in `AuthViewModel.kt:37` after `currentUser.email != null` check)
- `updateMessage!!` used in UI context after `updateMessage != null` check
- Used for Android system services and views: `private lateinit var usageStatsManager: UsageStatsManager`, `private lateinit var bubbleView: ComposeView`
- Checked before use: `if (::bubbleView.isInitialized) windowManager.removeView(bubbleView)` (in `OverlayService.kt:107`)
- Data class fields have defaults: `val birthYear: Int = 2000`, `val category: String = ""`
- Flow initialization: `MutableStateFlow<List<AppUsageData>>(emptyList())`, `MutableStateFlow<UserProfile?>(null)`
## Error Handling
- `AuthState.Error(val message: String)` for propagating errors to UI
- UI checks `authState is AuthState.Error` to display error messages
## Logging
- `Log.e(TAG, "Error message", e)` for errors with exception stack trace
- `Log.d(TAG, "Debug message")` for informational debug output
- TAG values are short descriptive strings: `"ContextEngine"`, `"ProfileVM"`, `"AppCategoryRepo"`, `"BlinkAnalyzer"`, `"CameraPreview"`
- Services: `"ContextEngine"`, `"OverlayService"` (no explicit tag, implicit)
- ViewModels: `"ProfileVM"` (abbreviated)
- Repositories: `"AppCategoryRepo"` (abbreviated)
- Analyzers: `"BlinkAnalyzer"`, `"CameraPreview"`
## Comment Documentation
- Numbered step explanations: `// 1. The Firestore Data Model`, `// 2. The Conditional Router!`
- Section dividers: `// --- UI COMPONENTS (Kept from previous version) ---`, `// --- UTILITY FUNCTIONS ---`
- Inline explanatory: `// We use AndroidViewModel so we can access system services without memory leaks`
- Action annotations: `// CRITICAL: We MUST close the imageProxy, or the camera will freeze!`
- Future work markers: `// TODO (Phase 5): Here is where we will eventually sync this status to Firebase Firestore!`
- Behavior explanations: `// The Fix: Shrink it to 1 pixel and make it 100% transparent.`
## Compose Conventions
- `collectAsState()` for ViewModel StateFlow observation: `val authState by authViewModel.authState.collectAsState()`
- `remember { mutableStateOf(...) }` for local UI state
- `LaunchedEffect(Unit)` for one-time side effects (permissions, initialization)
- `LaunchedEffect(key)` for key-driven side effects (auto-clear messages)
- `DisposableEffect` for cleanup (ExoPlayer in `ExercisesScreen.kt:186-203`)
- `rememberCoroutineScope()` for launching coroutines from Composable callbacks
- Screen-level composables accept ViewModels with defaults: `fun HomeScreen(viewModel: ScreenTimeViewModel = viewModel(), profileViewModel: ProfileViewModel = viewModel())`
- Helper composables extracted as separate functions at bottom of file
- Single `@Composable` function per logical UI component
- `@OptIn(ExperimentalMaterial3Api::class)` used where required
- Modifiers chained fluently: `modifier = Modifier.fillMaxSize().background(...).padding(16.dp)`
- Passed as parameters to reusable composables: `fun CameraPreviewFeed(modifier: Modifier = Modifier, ...)`
- Colors from `MaterialTheme.colorScheme.*` throughout
- No hardcoded colors except for category-specific overrides (red for distraction, blue for productivity)
- Dynamic color support on Android 12+ in `Theme.kt`
- Sealed class `Screen` defines routes: `data object Home : Screen("home", "Home", Icons.Filled.Home)`
- `NavHost` with `composable()` destinations
- Bottom navigation via `NavigationBar` + `NavigationBarItem`
## Git Conventions
- `main` — primary branch
- Feature branches named by feature area: `auth`, `bubble`, `screentime`, `posture`
- Descriptive lowercase, no prefixes like `feature/` or `fix/`
- Imperative mood: "Add...", "Update...", "Display...", "Implement..."
- Sentence case: "Add working app and blink analysis with bubble"
- No conventional commit prefixes (no `feat:`, `fix:`, etc.)
- No issue/ticket references
- No body text — single-line commit messages only
- Examples:
## Linting / Formatting Tools
- `kotlin.code.style=official` in `gradle.properties` — official Kotlin code style
- No `.editorconfig` file
- No ktlint configuration
- No detekt configuration
- No spotless configuration
- No custom lint rules defined
- Android lint default rules only (via AGP)
- `tools:ignore="ProtectedPermissions"` for `PACKAGE_USAGE_STATS`
- `tools:ignore="QueryAllPackagesPermission"` for `QUERY_ALL_PACKAGES`
## Code Review Practices
- No PR templates or code owners files detected
- No pre-commit hooks detected
- Structured commit history suggests incremental feature development
- Each commit is a self-contained feature unit
## Dependency Injection
- `FirebaseAuth.getInstance()` and `FirebaseFirestore.getInstance()` called directly in ViewModels
- `AppCategoryRepository` instantiated with `Context` parameter where needed
- `InterventionManager` is a Kotlin `object` (singleton) accessed directly
- No DI framework (Hilt, Koin, Dagger) used
- No constructor injection in ViewModels — dependencies obtained inside class body
<!-- GSD:conventions-end -->

<!-- GSD:architecture-start source:ARCHITECTURE.md -->
## Architecture

## Pattern Overview
- Single-activity architecture with `MainActivity` as the sole Activity (`app/src/main/java/com/example/mindfulflow/MainActivity.kt`)
- Jetpack Compose for all UI rendering — no XML layouts
- StateFlow-based reactive state management between ViewModels and Composables
- Two Android Services for background processing (`ContextEngineService`, `OverlayService`)
- Manual dependency injection (no DI framework like Hilt or Koin)
## Layers
- Purpose: Renders UI and observes ViewModel state
- Location: `app/src/main/java/com/example/mindfulflow/ui/screens/`
- Contains: Screen composables (`HomeScreen.kt`, `ChatbotScreen.kt`, `InsightsScreen.kt`, `ExercisesScreen.kt`, `ProfileScreen.kt`, `AuthScreen.kt`) and reusable composables in `ui/components/`
- Depends on: ViewModels, Repository (directly instantiated in some screens)
- Used by: `MainActivity` via Jetpack Navigation
- Purpose: Holds UI state, business logic, and exposes reactive StateFlows
- Location: `app/src/main/java/com/example/mindfulflow/ui/screens/`
- Contains: `AuthViewModel.kt`, `ScreenTimeViewModel.kt`, `ProfileViewModel.kt`, `ChatViewModel.kt`, `ExerciseViewModel.kt`
- Depends on: Firebase Auth/Firestore, AppCategoryRepository, Google Generative AI
- Used by: Composable screens via `viewModel()` factory
- Purpose: Long-running background tasks (app tracking, overlay)
- Location: `app/src/main/java/com/example/mindfulflow/services/`
- Contains: `ContextEngineService.kt` (LifecycleService), `OverlayService.kt` (Service with ComposeView)
- Depends on: AppCategoryRepository, InterventionManager, BlinkAnalyzer, CameraX
- Used by: `MainActivity` lifecycle callbacks, `ProfileViewModel.toggleTracking()`
- Purpose: Data access abstraction over DataStore and Firestore
- Location: `app/src/main/java/com/example/mindfulflow/repository/`
- Contains: `AppCategoryRepository.kt`
- Depends on: DataStore Preferences, Firebase Firestore
- Used by: ViewModels, Services, `MainActivity` directly
- Purpose: Global intervention state management (singleton)
- Location: `app/src/main/java/com/example/mindfulflow/InterventionManager.kt`
- Contains: `InterventionManager` object, `InterventionState` data class, enums (`AppCategory`, `OcularHealthStatus`)
- Depends on: Kotlin StateFlow only
- Used by: `ContextEngineService`, `OverlayService`, `MindfulBubble` component
## Data Flow
## State Management
- DataStore Preferences: App categories, tracking toggle, distraction time (via `AppCategoryRepository`)
- Firebase Firestore: User profiles, app categories cloud sync
- Firebase Auth: Session persistence handled automatically
## Navigation
```kotlin
```
## Dependency Injection
- `AuthViewModel`: Direct `FirebaseAuth.getInstance()` and `FirebaseFirestore.getInstance()` at `AuthViewModel.kt:28-29`
- `ScreenTimeViewModel`: Extends `AndroidViewModel`, accesses system services via `getApplication()` at `ScreenTimeViewModel.kt:33`
- `ProfileViewModel`: Extends `AndroidViewModel`, creates `AppCategoryRepository` at `ProfileViewModel.kt:22`
- `ContextEngineService`: Creates `AppCategoryRepository` in `onCreate()` at `ContextEngineService.kt:58`
- `HomeScreen`: Creates `AppCategoryRepository` inline at `HomeScreen.kt:58`
- `ChatViewModel`: Creates `GenerativeModel` inline at `ChatViewModel.kt:22-25`
## Entry Points
- `MainActivity` (`app/src/main/java/com/example/mindfulflow/MainActivity.kt`) — sole Activity, registered as LAUNCHER in `AndroidManifest.xml:27-36`
- `onCreate()`: Starts `ContextEngineService` if tracking enabled, registers activity lifecycle callbacks for overlay, sets Compose content
- `ContextEngineService` (`app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt`) — foreground service, `START_STICKY`, foreground type `camera|dataSync`
- `OverlayService` (`app/src/main/java/com/example/mindfulflow/services/OverlayService.kt`) — foreground service, foreground type `dataSync`, renders `MindfulBubble` via `ComposeView`
## Error Handling
## Key Architectural Decisions
<!-- GSD:architecture-end -->

<!-- GSD:workflow-start source:GSD defaults -->
## GSD Workflow Enforcement

Before using Edit, Write, or other file-changing tools, start work through a GSD command so planning artifacts and execution context stay in sync.

Use these entry points:
- `/gsd:quick` for small fixes, doc updates, and ad-hoc tasks
- `/gsd:debug` for investigation and bug fixing
- `/gsd:execute-phase` for planned phase work

Do not make direct repo edits outside a GSD workflow unless the user explicitly asks to bypass it.
<!-- GSD:workflow-end -->



<!-- GSD:profile-start -->
## Developer Profile

> Profile not yet configured. Run `/gsd:profile-user` to generate your developer profile.
> This section is managed by `generate-claude-profile` -- do not edit manually.
<!-- GSD:profile-end -->
