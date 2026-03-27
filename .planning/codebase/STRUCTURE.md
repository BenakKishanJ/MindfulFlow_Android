# Codebase Structure

**Analysis Date:** 2026-03-27

## Directory Layout

```
MindfulFlow/
├── app/                              # Single application module
│   ├── build.gradle.kts              # App-level build config, dependencies, API keys
│   └── src/
│       ├── main/                     # Production source
│       │   ├── AndroidManifest.xml   # Permissions, services, activity registration
│       │   ├── java/com/example/mindfulflow/   # Kotlin source root
│       │   └── res/                  # Android resources
│       ├── test/                     # JVM unit tests
│       └── androidTest/             # Instrumented tests
├── build.gradle.kts                  # Root build config (plugins only)
├── settings.gradle.kts               # Single-module project (:app only)
├── gradle/
│   └── libs.versions.toml           # Version catalog — all dependency versions
├── gradle.properties                 # Gradle settings
├── gradlew / gradlew.bat            # Gradle wrapper scripts
├── local.properties                  # Local config (contains GEMINI_API_KEY)
└── .planning/                        # GSD planning documents
```

## Package Structure

```
com.example.mindfulflow/
├── MainActivity.kt                   # Entry point, nav host, bottom bar, auth gate
├── InterventionManager.kt            # Global singleton state for tracking context
│                                      (AppCategory, OcularHealthStatus enums)
├── navigation/
│   └── Screen.kt                    # Sealed class defining 5 screen routes
├── repository/
│   └── AppCategoryRepository.kt     # DataStore + Firestore data access
├── services/
│   ├── ContextEngineService.kt      # Foreground service: app tracking + blink analysis
│   └── OverlayService.kt            # Foreground service: floating MindfulBubble
├── ui/
│   ├── screens/
│   │   ├── AuthScreen.kt            # Login/register UI
│   │   ├── AuthViewModel.kt         # Firebase Auth + UserProfile model
│   │   ├── HomeScreen.kt            # Dashboard: usage stats, categories, bar graph
│   │   ├── ScreenTimeViewModel.kt   # Android UsageStatsManager data loading
│   │   ├── ChatbotScreen.kt         # Gemini AI chat UI with Markdown rendering
│   │   ├── ChatViewModel.kt         # Gemini GenerativeModel integration
│   │   ├── InsightsScreen.kt        # Live blink detection with CameraX preview
│   │   ├── BlinkAnalyzer.kt         # ML Kit Face Mesh eye aspect ratio analysis
│   │   ├── ExercisesScreen.kt       # Exercise cards + ExoPlayer video dialog
│   │   ├── ExerciseViewModel.kt     # Static exercise list + completion state
│   │   ├── ProfileScreen.kt         # User profile editing, permissions, tracking toggle
│   │   └── ProfileViewModel.kt      # Firestore profile CRUD, tracking toggle persistence
│   ├── components/
│   │   └── MindfulBubble.kt         # Overlay bubble component (collapsed/expanded states)
│   └── theme/
│       ├── Color.kt                 # Material 3 color definitions
│       ├── Type.kt                  # Typography definitions
│       └── Theme.kt                 # Theme composable wrapper
```

## Key File Locations

**Entry Points:**
- `app/src/main/java/com/example/mindfulflow/MainActivity.kt` — App entry, nav host, auth conditional router
- `app/src/main/AndroidManifest.xml` — Service declarations, permissions, activity registration

**Configuration:**
- `app/build.gradle.kts` — Dependencies, API key injection (GEMINI_API_KEY from local.properties), SDK versions
- `gradle/libs.versions.toml` — Centralized version catalog for all dependencies

**Core Logic:**
- `app/src/main/java/com/example/mindfulflow/InterventionManager.kt` — Global intervention state (37 lines)
- `app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt` — DataStore + Firestore sync (129 lines)
- `app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt` — App usage tracking + blink sampling (248 lines)
- `app/src/main/java/com/example/mindfulflow/ui/screens/BlinkAnalyzer.kt` — ML Kit Face Mesh blink detection (98 lines)

**Navigation:**
- `app/src/main/java/com/example/mindfulflow/navigation/Screen.kt` — Route definitions (18 lines)
- `MainActivity.kt:107-121` — NavHost composable destinations

**Testing:**
- `app/src/test/java/com/example/mindfulflow/ExampleUnitTest.kt` — Placeholder unit test
- `app/src/androidTest/java/com/example/mindfulflow/ExampleInstrumentedTest.kt` — Placeholder instrumented test

## Resource Structure

```
app/src/main/res/
├── drawable/
│   ├── cat_dist_healthy.png          # Mascot: distraction + healthy eyes
│   ├── cat_dist_strained.png         # Mascot: distraction + strained eyes
│   ├── cat_prod_healthy.png          # Mascot: productivity + healthy eyes
│   ├── cat_prod_strained.png         # Mascot: productivity + strained eyes
│   ├── cat_util_healthy.png          # Mascot: utility + healthy eyes
│   ├── cat_util_strained.png         # Mascot: utility + strained eyes
│   ├── female_profile.jpg            # Profile avatar
│   ├── male_profile.jpg              # Profile avatar
│   ├── neutral_profile.jpg           # Profile avatar (default)
│   ├── ic_launcher_foreground.xml    # Adaptive icon foreground
│   └── ic_launcher_background.xml    # Adaptive icon background
├── mipmap-*/                         # Launcher icons (hdpi through xxxhdpi)
├── values/
│   ├── colors.xml                    # XML color resources
│   ├── strings.xml                   # String resources
│   └── themes.xml                    # XML theme definitions
└── xml/
    ├── backup_rules.xml              # Android backup configuration
    └── data_extraction_rules.xml     # Data extraction rules
```

## Multi-Module Status

**Single module only.** `settings.gradle.kts` includes only `:app` (line 26). No feature/library modules exist.

## Naming Conventions

**Files:**
- ViewModels: `{Feature}ViewModel.kt` (e.g., `AuthViewModel.kt`, `ScreenTimeViewModel.kt`)
- Screens: `{Feature}Screen.kt` (e.g., `HomeScreen.kt`, `ProfileScreen.kt`)
- Services: `{Purpose}Service.kt` (e.g., `ContextEngineService.kt`, `OverlayService.kt`)
- Repository: `{Domain}Repository.kt` (e.g., `AppCategoryRepository.kt`)
- Data classes and enums: Co-located with their ViewModel or in `InterventionManager.kt`

**Packages:**
- `ui/screens/` — All screens and their ViewModels (co-located, not separated)
- `ui/components/` — Reusable composables (`MindfulBubble.kt`)
- `ui/theme/` — Material theme definitions
- `services/` — Android Services
- `repository/` — Data access layer
- `navigation/` — Navigation route definitions

## Where to Add New Code

**New Screen:**
1. Create `{Feature}Screen.kt` in `app/src/main/java/com/example/mindfulflow/ui/screens/`
2. Create `{Feature}ViewModel.kt` in same directory (or co-locate in screen file)
3. Add sealed class entry to `navigation/Screen.kt`
4. Add `composable()` entry in `MainActivity.kt` NavHost (line 107-121)
5. Add `NavigationBarItem` to `bottomBarScreens` list if it should appear in bottom nav (line 94-100)

**New Service:**
1. Create in `app/src/main/java/com/example/mindfulflow/services/`
2. Register in `AndroidManifest.xml` with `<service>` tag
3. Add required foreground service type if applicable

**New Repository:**
1. Create in `app/src/main/java/com/example/mindfulflow/repository/`
2. Inject `Context` and `FirebaseFirestore` as constructor parameters (follow `AppCategoryRepository` pattern)

**New Composable Component:**
1. Add to `app/src/main/java/com/example/mindfulflow/ui/components/`

**New Dependency:**
1. Add version to `gradle/libs.versions.toml` under `[versions]`
2. Add library alias to `[libraries]`
3. Add implementation to `app/build.gradle.kts` dependencies block

## Test Directory Structure

```
app/src/
├── test/java/com/example/mindfulflow/
│   └── ExampleUnitTest.kt            # JVM unit test (placeholder only)
└── androidTest/java/com/example/mindfulflow/
    └── ExampleInstrumentedTest.kt    # Instrumented test (placeholder only)
```

**Status:** Both test directories contain only auto-generated placeholder tests. No real test coverage exists.

## Build Configuration Files

| File | Purpose |
|------|---------|
| `build.gradle.kts` (root) | Plugin declarations applied false |
| `app/build.gradle.kts` | App config: SDK 26-36, Compose enabled, API key injection, all dependencies |
| `settings.gradle.kts` | Single module `:app`, repository config |
| `gradle/libs.versions.toml` | Centralized version catalog (AGP 9.0.1, Kotlin 2.0.21, Compose BOM 2025.07.00) |
| `gradle.properties` | Gradle daemon and JVM settings |
| `local.properties` | Local-only: contains `GEMINI_API_KEY` (gitignored) |

---

*Structure analysis: 2026-03-27*
