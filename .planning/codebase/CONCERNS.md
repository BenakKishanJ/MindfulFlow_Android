# Codebase Concerns

**Analysis Date:** 2026-03-27

## Overall Health Score: 5/10

The codebase is functional with a clear feature set, but has significant issues around test coverage, security hygiene, code duplication, and missing production hardening.

---

## Tech Debt

### 1. Zero Real Test Coverage
- **Issue:** Only boilerplate auto-generated tests exist. No meaningful unit or integration tests.
- **Files:** `app/src/test/java/com/example/mindfulflow/ExampleUnitTest.kt` (16 lines, tests `2+2=4`), `app/src/androidTest/java/com/example/mindfulflow/ExampleInstrumentedTest.kt` (24 lines, checks package name)
- **Impact:** Any code change risks undetected regressions. Firebase Auth, Firestore operations, ViewModel state logic, CameraX blink detection, and Gemini API integration have zero test coverage.
- **Fix approach:** Start by unit-testing ViewModels (`AuthViewModel.kt`, `ExerciseViewModel.kt`, `ChatViewModel.kt`) with mocked Firebase/Gemini dependencies. Add integration tests for `AppCategoryRepository.kt` DataStore operations.

### 2. Data Models Defined Inside ViewModels
- **Issue:** Data classes (`Exercise`, `ChatMessage`, `UserProfile`, `AppUsageData`, `AppCategory`, `OcularHealthStatus`, `InterventionState`) are defined inside ViewModel/Manager files rather than in a dedicated `model/` or `data/` package.
- **Files:** `app/src/main/java/com/example/mindfulflow/ui/screens/ExerciseViewModel.kt` (Exercise), `app/src/main/java/com/example/mindfulflow/ui/screens/ChatViewModel.kt` (ChatMessage), `app/src/main/java/com/example/mindfulflow/ui/screens/AuthViewModel.kt` (UserProfile, AuthState), `app/src/main/java/com/example/mindfulflow/ui/screens/ScreenTimeViewModel.kt` (AppUsageData), `app/src/main/java/com/example/mindfulflow/InterventionManager.kt` (enums, InterventionState)
- **Impact:** Tight coupling between data definitions and business logic. Reuse is difficult. Onboarding confusion.
- **Fix approach:** Extract all data classes into `com.example.mindfulflow.model` package.

### 3. Duplicate CameraPreviewFeed Composable
- **Issue:** `CameraPreviewFeed` composable is duplicated in two locations within the same file.
- **Files:** `app/src/main/java/com/example/mindfulflow/ui/screens/InsightsScreen.kt` lines 193-203 and lines 226-269. The first duplicate (lines 193-203) calls `CameraPreviewFeed` again inside an `if (isCameraActive)` block, creating a second camera instance that conflicts with the one at lines 132-136.
- **Impact:** Two simultaneous camera bindings — causes hardware conflicts, potential crashes, and battery drain.
- **Fix approach:** Remove the duplicate block at lines 193-203. Keep only the primary `CameraPreviewFeed` call within the card (lines 132-136).

### 4. Duplicate Permission Check Functions
- **Issue:** Permission-checking utility functions (`checkUsageStatsPermission`, `checkOverlayPermission`, `checkCameraPermission`) are defined as top-level functions in `ProfileScreen.kt` but are used from both `ProfileScreen.kt` and `HomeScreen.kt`.
- **Files:** `app/src/main/java/com/example/mindfulflow/ui/screens/ProfileScreen.kt` lines 336-356, `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt` line 61 (imports `checkUsageStatsPermission`)
- **Impact:** Fragile cross-file coupling. If `ProfileScreen.kt` is refactored, `HomeScreen.kt` breaks.
- **Fix approach:** Move permission utilities to a shared `util/Permissions.kt` file.

### 5. Hardcoded Sample Video URLs
- **Issue:** Exercise video URLs are hardcoded Google sample videos unrelated to the app's actual content.
- **Files:** `app/src/main/java/com/example/mindfulflow/ui/screens/ExerciseViewModel.kt` lines 24-33
- **Impact:** Placeholder content looks unprofessional. URLs may be removed by Google at any time.
- **Fix approach:** Migrate exercise data to Firebase Firestore or a bundled JSON asset file.

---

## Security Concerns

### 1. `google-services.json` NOT in `.gitignore`
- **Issue:** `app/google-services.json` contains Firebase project identifiers and API keys. It is NOT excluded from version control.
- **Files:** `app/google-services.json`, `.gitignore`
- **Risk:** Firebase API keys and project config committed to git history. While Firebase API keys are not secret in the same way as server-side keys, this still exposes the project to unauthorized access and quota abuse.
- **Current mitigation:** None.
- **Recommendation:** Add `app/google-services.json` to `.gitignore` immediately. If already committed, rotate Firebase project keys.

### 2. ProGuard/R8 Disabled for Release Builds
- **Issue:** `isMinifyEnabled = false` in the release build type.
- **Files:** `app/build.gradle.kts` line 37
- **Risk:** No code obfuscation in production. Attackers can easily decompile the APK and read all source code, including API integration logic.
- **Recommendation:** Enable `isMinifyEnabled = true` and configure proper ProGuard rules.

### 3. No Backup/Extraction Rules Configured
- **Issue:** `data_extraction_rules.xml` is a default template with TODO comment. No `<include>` or `<exclude>` rules defined.
- **Files:** `app/src/main/res/xml/data_extraction_rules.xml`
- **Risk:** Sensitive user data (Firebase auth tokens, DataStore preferences with tracking data) may be backed up to Google Drive or transferred to other devices.
- **Recommendation:** Configure extraction rules to exclude DataStore files and auth tokens from backups.

### 4. Unvalidated Gemini API Error Messages Shown to Users
- **Issue:** Raw exception messages from Gemini API and Firebase Auth are displayed directly to users without sanitization.
- **Files:** `app/src/main/java/com/example/mindfulflow/ui/screens/ChatViewModel.kt` line 47 (`"Error: ${e.message}"`), `app/src/main/java/com/example/mindfulflow/ui/screens/AuthViewModel.kt` lines 55, 90, 94
- **Risk:** Exception messages may contain internal implementation details, stack traces, or API keys.
- **Recommendation:** Map known errors to user-friendly messages. Log raw errors internally. Show generic fallback for unknown errors.

---

## Performance Bottlenecks

### 1. Blocking `.get()` on ProcessCameraProvider in Coroutine
- **Issue:** `ProcessCameraProvider.getInstance(...).get()` blocks the calling thread with a blocking future.
- **Files:** `app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt` line 169
- **Impact:** Blocks the IO dispatcher thread. If the camera provider is slow to initialize, it delays the entire tracking loop.
- **Fix approach:** Use `suspendCoroutine` or `withContext` to properly await the future without blocking a thread.

### 2. Polling Loop with 5-Second Interval
- **Issue:** `ContextEngineService` uses an infinite `while(true)` loop with `delay(5000)` to poll foreground app usage.
- **Files:** `app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt` lines 86-163
- **Impact:** Constant CPU wake-up even when the user hasn't switched apps. Battery drain on mobile devices.
- **Fix approach:** Use `UsageStatsManager` query events with a longer interval, or register for system broadcast callbacks.

### 3. HomeScreen.kt is 494 Lines with Multiple Responsibilities
- **Issue:** `HomeScreen.kt` contains 5 composables, utility functions, and permission logic all in one file.
- **Files:** `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt` (494 lines)
- **Impact:** Difficult to navigate, test, and maintain. `CategoryBarGraph`, `AppCategoryRow`, `TimeSpanSelector`, `PermissionRequestCard`, and `formatTime` should be extracted.
- **Fix approach:** Extract shared composables to `ui/components/` and utility functions to `util/`.

---

## Fragile Areas

### 1. InterventionManager is a Global Singleton
- **Issue:** `InterventionManager` is a Kotlin `object` (singleton) with mutable `StateFlow`. It cannot be injected, mocked, or tested.
- **Files:** `app/src/main/java/com/example/mindfulflow/InterventionManager.kt`
- **Impact:** Tight global coupling. `OverlayService`, `ContextEngineService`, and `MindfulBubble` all depend on this singleton directly.
- **Safe modification:** Refactor to an injectable class behind an interface. Use dependency injection (Hilt/Koin) or pass it as a parameter.

### 2. Service Lifecycle Race Conditions
- **Issue:** `ContextEngineService` and `OverlayService` are started/stopped from multiple places (`MainActivity`, `ProfileViewModel.toggleTracking`, `HomeScreen`) without synchronization.
- **Files:** `app/src/main/java/com/example/mindfulflow/MainActivity.kt` lines 46-53, 57-66; `app/src/main/java/com/example/mindfulflow/ui/screens/ProfileViewModel.kt` lines 94-107; `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt` lines 179-181
- **Impact:** Potential for duplicate services running, or services not starting when expected.
- **Safe modification:** Centralize service start/stop logic in one place (e.g., a ServiceManager class).

### 3. ChatViewModel Gemini Integration — No Rate Limiting or Retry
- **Issue:** `ChatViewModel.sendMessage()` has no rate limiting, retry logic, or request cancellation.
- **Files:** `app/src/main/java/com/example/mindfulflow/ui/screens/ChatViewModel.kt`
- **Impact:** Rapid-fire messages could hit Gemini API rate limits. No cancellation of in-flight requests when sending a new message.
- **Safe modification:** Add debouncing, cancel previous coroutine jobs on new send, implement exponential backoff.

---

## Missing Critical Features

### 1. No Firebase Auth State Persistence Check
- **Issue:** `AuthViewModel` checks `auth.currentUser` in `init` but does not listen for auth state changes (token refresh, sign-out from another device).
- **Files:** `app/src/main/java/com/example/mindfulflow/ui/screens/AuthViewModel.kt` lines 34-38
- **Impact:** If Firebase token expires or user signs out elsewhere, app shows stale authenticated state.

### 2. No Network Connectivity Checks
- **Issue:** No network state checking before making Firebase or Gemini API calls.
- **Files:** `ChatViewModel.kt`, `AuthViewModel.kt`, `ProfileViewModel.kt`
- **Impact:** API calls fail silently or show cryptic error messages when offline.

### 3. No Input Validation on Auth Forms
- **Issue:** Only basic blank-check validation. No email format validation, no password strength requirements, no birth year range validation.
- **Files:** `app/src/main/java/com/example/mindfulflow/ui/screens/AuthViewModel.kt` lines 42-45, 62-65

---

## Dependency Concerns

### 1. Hardcoded Version Outside Version Catalog
- **Issue:** `androidx.lifecycle:lifecycle-service:2.8.0` is hardcoded in `app/build.gradle.kts` line 86 instead of using the version catalog.
- **Files:** `app/build.gradle.kts` line 86
- **Impact:** Version drift — the rest of lifecycle uses `2.10.0` from the catalog. Inconsistent versions may cause runtime issues.
- **Fix approach:** Add `lifecycle-service` to `libs.versions.toml` and use `lifecycleRuntimeKtx` version reference.

### 2. Pre-release ML Kit Dependency
- **Issue:** `mlkitFaceMesh = "16.0.0-beta2"` — using a beta version of a critical dependency.
- **Files:** `gradle/libs.versions.toml` line 18
- **Impact:** Beta APIs may change in breaking ways. The face mesh detection points (indices 159, 145, 33, 133, 386, 374, 362, 263) in `BlinkAnalyzer.kt` are magic numbers that could shift with API updates.

### 3. Unused Dependencies in Version Catalog
- **Issue:** `vico` charting libraries and `remoteCreationCore` are defined in `libs.versions.toml` but never used in `app/build.gradle.kts`.
- **Files:** `gradle/libs.versions.toml` lines 21, 25, 69-71, 79
- **Impact:** Bloats the version catalog, causes confusion for new contributors.

---

## TODOs Found

| Location | Line | Description |
|----------|------|-------------|
| `app/src/main/java/com/example/mindfulflow/ui/screens/ExerciseViewModel.kt` | 50 | `TODO (Phase 5): Sync completion status to Firebase Firestore` |
| `app/src/main/res/xml/data_extraction_rules.xml` | 8 | `TODO: Use <include> and <exclude> to control what is backed up` |

---

## Stub/Empty Implementations Found

| File | Location | Issue |
|------|----------|-------|
| `app/src/main/java/com/example/mindfulflow/ui/components/MindfulBubble.kt` | Line 132 | `onClick = { /* Handle 20-20-20 */ }` — empty button handler |
| `app/src/main/java/com/example/mindfulflow/ui/components/MindfulBubble.kt` | Line 140 | `onClick = { /* Handle Chat */ }` — empty button handler |
| `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt` | Line 307 | `onClick = {}` — no-op click handler on app rows |

---

## Summary of Priorities

| Priority | Concern | Effort |
|----------|---------|--------|
| **Critical** | Add `google-services.json` to `.gitignore` | Trivial |
| **Critical** | Fix duplicate CameraPreviewFeed causing dual camera instances | Small |
| **Critical** | Remove hardcoded lifecycle-service version | Trivial |
| **High** | Enable ProGuard/R8 for release builds | Medium |
| **High** | Add backup extraction rules | Small |
| **High** | Write real unit tests for ViewModels | Medium |
| **High** | Extract data models to dedicated package | Medium |
| **Medium** | Sanitize error messages shown to users | Small |
| **Medium** | Extract shared composables/utilities from HomeScreen.kt | Medium |
| **Medium** | Replace blocking `.get()` with suspend await | Small |
| **Medium** | Refactor InterventionManager from singleton to injectable | Large |
| **Low** | Clean up unused dependencies in version catalog | Trivial |
| **Low** | Implement network connectivity checks | Medium |
