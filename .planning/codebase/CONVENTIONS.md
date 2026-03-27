# Coding Conventions

**Analysis Date:** 2026-03-27

## Naming Patterns

**Files:**
- PascalCase for all Kotlin files: `AuthViewModel.kt`, `HomeScreen.kt`, `MindfulBubble.kt`
- File name matches primary class/Composable inside
- Data classes and enums defined alongside their ViewModel when closely related (e.g., `UserProfile` in `AuthViewModel.kt`, `AppUsageData` in `ScreenTimeViewModel.kt`)
- One primary Composable per screen file, with helper Composables at the bottom

**Functions:**
- camelCase: `checkUsageStatsPermission()`, `formatTime()`, `loadUsageData()`
- Composable functions use PascalCase: `HomeScreen()`, `ChatBubble()`, `MindfulBottomBar()`
- ViewModel public functions use camelCase action verbs: `login()`, `register()`, `sendMessage()`, `toggleTracking()`
- Private functions prefixed with clear intent: `fetchUserData()`, `startTracking()`, `createNotification()`

**Variables:**
- Private backing flows use underscore prefix: `_authState`, `_usageData`, `_isLoading`
- Public exposed flows drop underscore: `authState`, `usageData`, `isLoading`
- Local Compose state uses `remember { mutableStateOf(...) }`: `var isRefreshing by remember { mutableStateOf(false) }`
- Constants use UPPER_SNAKE_CASE: `EAR_THRESHOLD`, `CATEGORY_DISTRACTION`, `COLLECTION_PATH`
- Private keys use camelCase with descriptive names: `TRACKING_ENABLED_KEY`, `DISTRACTION_TIME_KEY`

**Types:**
- Sealed classes for state hierarchies: `AuthState`, `Screen`
- Data classes for models: `UserProfile`, `AppUsageData`, `Exercise`, `ChatMessage`, `InterventionState`
- Enums for discrete values: `TimeSpan`, `AppCategory`, `OcularHealthStatus`

**Packages:**
```
com.example.mindfulflow              # Root: MainActivity, InterventionManager
com.example.mindfulflow.navigation   # Screen sealed class
com.example.mindfulflow.repository   # Data repositories
com.example.mindfulflow.services     # Android Service classes
com.example.mindfulflow.ui.screens   # Screens + ViewModels
com.example.mindfulflow.ui.components # Reusable Composables
com.example.mindfulflow.ui.theme     # Color, Type, Theme
```

## Code Style

**Formatting:**
- `kotlin.code.style=official` set in `gradle.properties` (line 19)
- No `.editorconfig` file detected
- No ktlint or detekt configuration detected
- Uses Android Studio default formatting (official Kotlin style)
- 4-space indentation consistently applied
- Trailing commas NOT used
- Line breaks: opening brace on same line as declaration

**Style Observations:**
- Inline comments are common for explaining complex logic (`// 1. The Firestore Data Model`, `// 2. Updated Register Function`)
- Section separators used: `// --- HEADER ---`, `// --- UTILITY FUNCTIONS ---`
- Numbered comments for sequential steps: `// 1. Grab our AuthViewModel`, `// 2. The Conditional Router!`

## Import Organization

**Order observed:**
1. `android.*` imports (framework)
2. `androidx.*` imports (Jetpack libraries, grouped by domain)
3. `com.example.mindfulflow.*` imports (project internal)
4. `com.google.*` imports (Firebase, ML Kit)
5. `kotlinx.*` imports (coroutines)
6. `java.*` imports (standard library)

**Path Aliases:**
- No import aliases used
- No barrel export files detected
- Full qualified imports used throughout

**Wildcard Imports:**
- Wildcard imports used for Compose Foundation/Layout and Material3: `import androidx.compose.foundation.layout.*`, `import androidx.compose.runtime.*`, `import androidx.compose.material3.*`
- Individual imports for specific icons and components

## Null Safety Patterns

**Safe Calls:**
- Elvis operator with defaults: `val category = categories[appData.packageName] ?: AppCategoryRepository.CATEGORY_UTILITY`
- Safe cast with action: `(authState as? AuthState.Authenticated)?.userId`
- Safe call chains: `response.text?.let { botResponse -> ... }`
- `toIntOrNull()` with fallback: `val year = editBirthYear.toIntOrNull() ?: 2000`

**Non-null Assertions:**
- Used sparingly and only after prior null check: `currentUser.email!!` (in `AuthViewModel.kt:37` after `currentUser.email != null` check)
- `updateMessage!!` used in UI context after `updateMessage != null` check

**Lateinit:**
- Used for Android system services and views: `private lateinit var usageStatsManager: UsageStatsManager`, `private lateinit var bubbleView: ComposeView`
- Checked before use: `if (::bubbleView.isInitialized) windowManager.removeView(bubbleView)` (in `OverlayService.kt:107`)

**Default Values:**
- Data class fields have defaults: `val birthYear: Int = 2000`, `val category: String = ""`
- Flow initialization: `MutableStateFlow<List<AppUsageData>>(emptyList())`, `MutableStateFlow<UserProfile?>(null)`

## Error Handling

**Pattern: try-catch with Log.e**
```kotlin
try {
    // risky operation
} catch (e: Exception) {
    Log.e("TAG", "Error message", e)
}
```
Used in: `ContextEngineService.kt:87-158`, `AppCategoryRepository.kt:66-83`, `ScreenTimeViewModel.kt:94-125`

**Pattern: Callback-based error handling (Firebase)**
```kotlin
auth.signInWithEmailAndPassword(email, pass)
    .addOnCompleteListener { task ->
        if (task.isSuccessful) { /* success */ }
        else { _authState.value = AuthState.Error(task.exception?.message ?: "Default error") }
    }
    .addOnFailureListener { e -> /* handle */ }
```
Used in: `AuthViewModel.kt:49-57`, `ProfileViewModel.kt:52-63`

**Pattern: Silent catch for non-critical failures**
```kotlin
} catch (e: Exception) {
    // Ignore apps that were uninstalled during the time span
}
```
Used in: `ScreenTimeViewModel.kt:123-125`

**Pattern: Error state in sealed class**
- `AuthState.Error(val message: String)` for propagating errors to UI
- UI checks `authState is AuthState.Error` to display error messages

**No custom exception classes defined.** All exceptions are caught as generic `Exception`.

## Logging

**Framework:** Android `android.util.Log`

**Patterns:**
- `Log.e(TAG, "Error message", e)` for errors with exception stack trace
- `Log.d(TAG, "Debug message")` for informational debug output
- TAG values are short descriptive strings: `"ContextEngine"`, `"ProfileVM"`, `"AppCategoryRepo"`, `"BlinkAnalyzer"`, `"CameraPreview"`

**Tag conventions observed:**
- Services: `"ContextEngine"`, `"OverlayService"` (no explicit tag, implicit)
- ViewModels: `"ProfileVM"` (abbreviated)
- Repositories: `"AppCategoryRepo"` (abbreviated)
- Analyzers: `"BlinkAnalyzer"`, `"CameraPreview"`

**No Timber or structured logging.** Raw `Log.*` calls throughout.

## Comment Documentation

**JSDoc/TSDoc:** Not used. No KDoc comments on any classes or functions.

**Comment style observed:**
- Numbered step explanations: `// 1. The Firestore Data Model`, `// 2. The Conditional Router!`
- Section dividers: `// --- UI COMPONENTS (Kept from previous version) ---`, `// --- UTILITY FUNCTIONS ---`
- Inline explanatory: `// We use AndroidViewModel so we can access system services without memory leaks`
- Action annotations: `// CRITICAL: We MUST close the imageProxy, or the camera will freeze!`
- Future work markers: `// TODO (Phase 5): Here is where we will eventually sync this status to Firebase Firestore!`
- Behavior explanations: `// The Fix: Shrink it to 1 pixel and make it 100% transparent.`

## Compose Conventions

**State Management:**
- `collectAsState()` for ViewModel StateFlow observation: `val authState by authViewModel.authState.collectAsState()`
- `remember { mutableStateOf(...) }` for local UI state
- `LaunchedEffect(Unit)` for one-time side effects (permissions, initialization)
- `LaunchedEffect(key)` for key-driven side effects (auto-clear messages)
- `DisposableEffect` for cleanup (ExoPlayer in `ExercisesScreen.kt:186-203`)
- `rememberCoroutineScope()` for launching coroutines from Composable callbacks

**Composable Structure:**
- Screen-level composables accept ViewModels with defaults: `fun HomeScreen(viewModel: ScreenTimeViewModel = viewModel(), profileViewModel: ProfileViewModel = viewModel())`
- Helper composables extracted as separate functions at bottom of file
- Single `@Composable` function per logical UI component
- `@OptIn(ExperimentalMaterial3Api::class)` used where required

**Modifier Pattern:**
- Modifiers chained fluently: `modifier = Modifier.fillMaxSize().background(...).padding(16.dp)`
- Passed as parameters to reusable composables: `fun CameraPreviewFeed(modifier: Modifier = Modifier, ...)`

**Theme Usage:**
- Colors from `MaterialTheme.colorScheme.*` throughout
- No hardcoded colors except for category-specific overrides (red for distraction, blue for productivity)
- Dynamic color support on Android 12+ in `Theme.kt`

**Navigation:**
- Sealed class `Screen` defines routes: `data object Home : Screen("home", "Home", Icons.Filled.Home)`
- `NavHost` with `composable()` destinations
- Bottom navigation via `NavigationBar` + `NavigationBarItem`

## Git Conventions

**Branch naming (from `git branch -a`):**
- `main` — primary branch
- Feature branches named by feature area: `auth`, `bubble`, `screentime`, `posture`
- Descriptive lowercase, no prefixes like `feature/` or `fix/`

**Commit message style (from `git log`):**
- Imperative mood: "Add...", "Update...", "Display...", "Implement..."
- Sentence case: "Add working app and blink analysis with bubble"
- No conventional commit prefixes (no `feat:`, `fix:`, etc.)
- No issue/ticket references
- No body text — single-line commit messages only
- Examples:
  - `Add working app and blink analysis with bubble`
  - `Add categorization and firestore sync`
  - `Update user profile screen and linked to firestore`
  - `Implement Basic email auth`

## Linting / Formatting Tools

**Configured:**
- `kotlin.code.style=official` in `gradle.properties` — official Kotlin code style
- No `.editorconfig` file
- No ktlint configuration
- No detekt configuration
- No spotless configuration
- No custom lint rules defined
- Android lint default rules only (via AGP)

**Build warnings suppressed:**
- `tools:ignore="ProtectedPermissions"` for `PACKAGE_USAGE_STATS`
- `tools:ignore="QueryAllPackagesPermission"` for `QUERY_ALL_PACKAGES`

## Code Review Practices

**Observable patterns (not explicit tooling):**
- No PR templates or code owners files detected
- No pre-commit hooks detected
- Structured commit history suggests incremental feature development
- Each commit is a self-contained feature unit

## Dependency Injection

**Pattern: Manual instantiation / singleton access**
- `FirebaseAuth.getInstance()` and `FirebaseFirestore.getInstance()` called directly in ViewModels
- `AppCategoryRepository` instantiated with `Context` parameter where needed
- `InterventionManager` is a Kotlin `object` (singleton) accessed directly
- No DI framework (Hilt, Koin, Dagger) used
- No constructor injection in ViewModels — dependencies obtained inside class body

---

*Convention analysis: 2026-03-27*
