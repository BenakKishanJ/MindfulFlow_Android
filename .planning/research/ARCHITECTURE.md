# Architecture: v3.0 Neo-Minimalist UI Redesign

**Domain:** Android Jetpack Compose — Navigation restructure, theme overhaul, screen decomposition
**Researched:** 2026-04-04

## Executive Summary

The v3.0 redesign requires **structural surgery** on the existing single-activity Compose architecture, not a rewrite. The existing MVVM + StateFlow pattern, services, and repositories remain intact. The three axes of change are:

1. **Navigation**: Replace the current 5-tab bottom bar (Home, Chatbot, Insights, Exercises, Profile) with a new 5-tab bar (Home, Screen Time, Eye Health, Posture, Profile) plus a persistent floating chatbot FAB. Chatbot moves from tab destination to FAB-launched overlay.
2. **Theme**: Complete replacement of `Color.kt` and `Theme.kt` — from sage-green/warm-gray palette to Chocolate Plum (#554348) base with Muted Teal, Lavender Veil, Dodger Blue, and Lime Cream accents.
3. **Screen decomposition**: Split the monolithic `InsightsScreen.kt` (1064 lines) into three dedicated pages (ScreenTime, EyeHealth, Posture), each with its own ViewModel wiring, shared analytics components, and bento grid layout.

The **biggest risk** is the InsightsScreen split — it contains camera preview logic, posture debug cards, analytics charts, and permission handling all in one file. These must be extracted into reusable components before the three new screens can be built cleanly.

---

## Component Classification: Modify vs New

### Components to MODIFY (existing files, structural changes)

| File | What Changes | Why |
|------|-------------|-----|
| `navigation/Screen.kt` | Replace sealed class entries: remove `Chatbot`, `Insights`, `Exercises`; add `ScreenTime`, `EyeHealth`, `Posture` | New tab destinations |
| `MainActivity.kt` | Rewrite `MindfulFlowApp()`: new bottom bar screen list, new NavHost destinations, add Scaffold with FAB for chatbot, remove Chatbot/Insights/Exercises from bottom bar | Navigation restructure |
| `ui/theme/Color.kt` | **Full replacement** — remove old palette, add new Chocolate Plum system colors | Theme overhaul |
| `ui/theme/Theme.kt` | **Full replacement** — new `darkColorScheme`/`lightColorScheme` using new palette; disable `dynamicColor` (conflicts with fixed palette) | Theme overhaul |
| `ui/theme/Type.kt` | Minor — adjust typography scale if needed for new design system | Theme consistency |
| `ui/components/MindfulBubble.kt` | Update all color references from old palette (SageGreen, MutedGreen, DistractionTint) to new palette; restructure expanded layout into categorized sections with new bento-style cards | Bubble redesign |
| `ui/screens/HomeScreen.kt` | Replace LazyColumn list layout with bento grid; update all color references; add `verticalScroll`; remove category bar graph (moves to Screen Time page); simplify to greeting + illustration + quick links + key stats overview | Home redesign |
| `ui/screens/ProfileScreen.kt` | Update color references; simplify to user management + system-wide settings only; move feature-specific toggles (eye health, posture) to their dedicated pages | Profile scope reduction |
| `OverlayService.kt` | Update color references in ComposeView if any leak through; no structural change needed | Theme consistency |

### Components to CREATE (new files)

| File | Purpose | Depends On |
|------|---------|-----------|
| `ui/screens/ScreenTimeScreen.kt` | Dedicated screen time page: stats, charts, settings, exercise recommendations | `ScreenTimeViewModel`, `AnalyticsViewModel`, bento grid components |
| `ui/screens/EyeHealthScreen.kt` | Dedicated eye health page: blink rate stats, charts, settings, exercise recommendations | `AnalyticsViewModel`, camera preview components, bento grid components |
| `ui/screens/PostureScreen.kt` | Dedicated posture page: posture score, charts, settings, exercise recommendations | `PostureViewModel`, `AnalyticsViewModel`, bento grid components |
| `ui/components/BentoGrid.kt` | Reusable bento grid layout primitives (2-col, 3-col, spanning cells, 24dp rounded corners) | None |
| `ui/components/BentoCard.kt` | Themed card component with new color system (inactive = Muted Teal, active = Lavender Veil) | New theme |
| `ui/components/ChatFab.kt` | Floating action button for chatbot — solid Lime Cream, bottom-right, opens chatbot as bottom sheet or full-screen dialog | `ChatViewModel` |
| `ui/components/ChartComponents.kt` | Extracted Vico chart wrappers restyled to new palette (from InsightsScreen) | Vico 3.0.3, new theme |
| `ui/components/StatCard.kt` | Reusable stat display card for bento grid (replaces StatBox from InsightsScreen) | New theme |
| `ui/components/ConfidenceBadge.kt` | Extracted from InsightsScreen — eye health confidence badge | New theme |
| `ui/components/InsightCard.kt` | Extracted from InsightsScreen — comparison insight card | New theme |
| `ui/components/EmptyStateCard.kt` | Generic empty state for when no analytics data exists | New theme |
| `ui/components/QuickLinkCard.kt` | Navigation shortcut card for Home screen quick links | New theme |
| `ui/components/SectionHeader.kt` | Consistent section header with hand-drawn illustration placeholder | New theme |

### Components to DELETE or DEPRECATE

| File | Fate | Reason |
|------|------|--------|
| `ui/screens/InsightsScreen.kt` | **Delete after extraction** | Content split into ScreenTimeScreen, EyeHealthScreen, PostureScreen |
| `ui/screens/ExercisesScreen.kt` | **Keep but move** — not a tab destination anymore; accessed via quick links from feature pages | Exercises content moves into feature pages as recommendation sections |

---

## Navigation Architecture

### Current State (v2.x)

```
MainActivity
├── OnboardingScreen (first launch)
├── AuthScreen (not authenticated)
└── MindfulFlowApp (authenticated)
    └── Scaffold
        ├── BottomBar: [Home, Chatbot, Insights, Exercises, Profile]
        └── NavHost
            ├── home → HomeScreen
            ├── chatbot → ChatbotScreen
            ├── insights → InsightsScreen
            ├── exercises → ExercisesScreen
            └── profile → ProfileScreen
```

### Target State (v3.0)

```
MainActivity
├── OnboardingScreen (first launch)
├── AuthScreen (not authenticated)
└── MindfulFlowApp (authenticated)
    └── Scaffold
        ├── BottomBar: [Home, ScreenTime, EyeHealth, Posture, Profile]
        ├── FAB: ChatFab (Lime Cream, bottom-right) → opens ChatbotScreen as bottom sheet
        └── NavHost
            ├── home → HomeScreen
            ├── screen_time → ScreenTimeScreen
            ├── eye_health → EyeHealthScreen
            ├── posture → PostureScreen
            └── profile → ProfileScreen
```

### Implementation: Persistent FAB in Compose

The FAB must be accessible from ALL screens. In Compose, this is achieved by placing it in the `Scaffold`'s `floatingActionButton` slot, which persists across all NavHost destinations:

```kotlin
@Composable
fun MindfulFlowApp(highlightedExerciseId: String? = null) {
    // ... onboarding/auth checks ...

    val navController = rememberNavController()
    var showChatbot by remember { mutableStateOf(false) }

    val bottomBarScreens = listOf(
        Screen.Home,
        Screen.ScreenTime,
        Screen.EyeHealth,
        Screen.Posture,
        Screen.Profile
    )

    Scaffold(
        bottomBar = {
            MindfulBottomBar(navController = navController, screens = bottomBarScreens)
        },
        floatingActionButton = {
            ChatFab(onClick = { showChatbot = true })
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { HomeScreen(navController = navController) }
            composable(Screen.ScreenTime.route) { ScreenTimeScreen() }
            composable(Screen.EyeHealth.route) { EyeHealthScreen() }
            composable(Screen.Posture.route) { PostureScreen() }
            composable(Screen.Profile.route) { ProfileScreen(authViewModel = authViewModel) }
        }
    }

    // Chatbot as modal bottom sheet — preserves tab context on dismiss
    if (showChatbot) {
        ModalBottomSheet(
            onDismissRequest = { showChatbot = false }
        ) {
            ChatbotScreen()
        }
    }
}
```

**Why ModalBottomSheet over navigation destination:** The FAB opens chatbot as an overlay, not a tab. A `ModalBottomSheet` keeps the user's current tab context intact — they can ask the AI coach about their screen time while on the Screen Time tab, then dismiss and still be on that tab. This is superior to navigating to a chatbot tab and losing context.

### New Screen.kt Structure

```kotlin
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Filled.Home)
    data object ScreenTime : Screen("screen_time", "Screen Time", Icons.Filled.ScreenShare)
    data object EyeHealth : Screen("eye_health", "Eye Health", Icons.Filled.Visibility)
    data object Posture : Screen("posture", "Posture", Icons.Filled.Accessibility)
    data object Profile : Screen("profile", "Profile", Icons.Filled.AccountCircle)
}
```

### Exercises Screen — New Access Pattern

Exercises is no longer a tab destination. It becomes:
1. **Embedded recommendation sections** within ScreenTimeScreen, EyeHealthScreen, and PostureScreen (each shows relevant exercises)
2. **Accessible via quick links** from Home screen
3. **Accessible via bubble overlay** "Try a posture exercise" button

Two implementation options:
- **Option A (recommended):** Keep `ExercisesScreen.kt` as a composable, navigate to it as a sub-route: `navController.navigate("exercises")` from quick links. Not in bottom bar.
- **Option B:** Inline exercise sections into each feature page using `ExerciseViewModel` directly.

Option A is cleaner — preserves the existing video player dialog logic and avoids duplicating exercise listing code across three screens.

---

## InsightsScreen Decomposition Strategy

The current `InsightsScreen.kt` is 1064 lines containing:
- Analytics charts (screen time bar chart, blink rate line chart)
- Comparison insight cards
- Confidence badges
- Live camera preview for blink detection
- Live camera preview for posture debug
- Posture fusion engine debug state
- Permission handling
- Stat boxes
- Empty states

### Extraction Map

```
InsightsScreen.kt (DELETE after extraction)
├── AnalyticsTimeSpanSelector → ui/components/ChartComponents.kt (MODIFY styling)
├── ScreenTimeBarChart → ui/components/ChartComponents.kt (MODIFY styling)
├── BlinkRateLineChart → ui/components/ChartComponents.kt (MODIFY styling)
├── InsightCard → ui/components/InsightCard.kt (NEW, MODIFY styling)
├── ConfidenceBadge → ui/components/ConfidenceBadge.kt (NEW, MODIFY styling)
├── AnalyticsEmptyState → ui/components/EmptyStateCard.kt (NEW, MODIFY styling)
├── StatBox → ui/components/StatCard.kt (NEW, MODIFY styling)
├── CameraPreviewFeed → ui/components/CameraPreview.kt (NEW)
├── PostureCameraPreview → ui/components/CameraPreview.kt (NEW)
├── PostureOnlyAnalyzer → Keep in InsightsScreen until deletion, then move to appropriate analyzer
└── Screen content → Split into 3 new screens
```

### ScreenTimeScreen Content

```
ScreenTimeScreen
├── Header: "Screen Time"
├── Bento Grid:
│   ├── [2-col span] Today's total screen time (big number)
│   ├── [1-col] Distraction time
│   ├── [1-col] Productivity time
│   ├── [2-col span] Screen time bar chart (Vico)
│   ├── [1-col] vs 7-day avg comparison card
│   ├── [1-col] Top distraction app
│   ├── [2-col span] Recommended exercises (horizontal scroll)
│   └── [2-col span] Settings: threshold, quiet hours, tracking toggle
└── verticalScroll modifier
```

**ViewModels used:** `ScreenTimeViewModel` (existing), `AnalyticsViewModel` (existing), `RecommendationViewModel` (existing)

### EyeHealthScreen Content

```
EyeHealthScreen
├── Header: "Eye Health"
├── Bento Grid:
│   ├── [2-col span] Current blink rate (big number) + confidence badge
│   ├── [1-col] Total blinks today
│   ├── [1-col] Eye health status (Healthy/Strained/Tracking)
│   ├── [2-col span] Blink rate line chart (Vico)
│   ├── [1-col] vs 7-day avg comparison card
│   ├── [1-col] 20-20-20 break timer button
│   ├── [2-col span] Recommended exercises (horizontal scroll)
│   └── [2-col span] Settings: camera toggle, blink threshold
├── Optional: Live camera preview (collapsible, opt-in)
└── verticalScroll modifier
```

**ViewModels used:** `AnalyticsViewModel` (existing), `ScreenTimeViewModel` (for usage data context)

**Camera logic decision:** The live camera preview from InsightsScreen should become an **opt-in collapsible section** on EyeHealthScreen, not always visible. Most users don't need to see the raw camera feed — they need the blink rate number and trend.

### PostureScreen Content

```
PostureScreen
├── Header: "Posture"
├── Bento Grid:
│   ├── [2-col span] Current posture status (Good/Fair/Poor badge)
│   ├── [1-col] Posture score (0-100)
│   ├── [1-col] Today's slouch count
│   ├── [2-col span] Posture trend chart (Vico — needs posture aggregate data)
│   ├── [1-col] Calibration status
│   ├── [1-col] Quick calibration button
│   ├── [2-col span] Recommended exercises (horizontal scroll)
│   └── [2-col span] Navigate to PostureSettingsScreen
└── verticalScroll modifier
```

**ViewModels used:** `PostureViewModel` (existing), `InterventionManager` (for real-time status)

**Note:** Posture chart data may not exist yet in `AnalyticsRepository` — the `DailyAggregate` data class needs a `postureScoreAvg` field. If missing, show empty state with "Posture tracking data will appear here."

---

## Theme System Architecture

### New Color Palette

```kotlin
// Background
val ChocolatePlum = Color(0xFF554348)        // Primary background
val ChocolatePlumLight = Color(0xFF6B555C)   // Elevated surfaces

// Cards
val MutedTeal = Color(0xFFa5b452)            // Inactive cards
val MutedTealLight = Color(0xFFb8c768)       // Hover/pressed state

val LavenderVeil = Color(0xFFe5e1ee)         // Active cards
val LavenderVeilDark = Color(0xFFd0cae0)     // Active card borders

// Focus/Action
val DodgerBlue = Color(0xFF90bede)           // Focus elements, links, info
val DodgerBlueDark = Color(0xFF7aacc8)       // Pressed state

// Peak interaction
val LimeCream = Color(0xFFc8d96f)            // CTA, success, live indicator
val LimeCreamDark = Color(0xFFb5c858)        // Pressed CTA

// Semantic
val DistractionRed = Color(0xFFE85D5D)       // Distraction alerts
val SuccessGreen = LimeCream                 // Reuse LimeCream for success
val WarningOrange = Color(0xFFFFA726)        // Warnings (posture fair)
```

### Color Scheme Mapping

```kotlin
private val DarkColorScheme = darkColorScheme(
    primary = LimeCream,
    secondary = DodgerBlue,
    tertiary = MutedTeal,
    background = ChocolatePlum,
    surface = ChocolatePlumLight,
    surfaceVariant = MutedTeal.copy(alpha = 0.3f),
    onPrimary = ChocolatePlum,
    onSecondary = ChocolatePlum,
    onTertiary = ChocolatePlum,
    onBackground = Color(0xFFF0E8EC),
    onSurface = Color(0xFFF0E8EC),
    onSurfaceVariant = Color(0xFFC8B8C0),
    error = DistractionRed,
    errorContainer = DistractionRed.copy(alpha = 0.2f),
    onError = Color.White,
    onErrorContainer = Color(0xFFFFD4D4)
)
```

**Critical decision:** Disable `dynamicColor` in `MindfulFlowTheme`. The new palette is a deliberate design choice — Android 12+ dynamic colors would override it with the user's wallpaper palette, breaking the neo-minimalist aesthetic.

```kotlin
@Composable
fun MindfulFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,  // DISABLED — fixed palette
    content: @Composable () -> Unit
)
```

### Category Color Updates

The existing code uses `DistractionTint`, `ProductivityTint`, `DistractionLight`, `ProductivityLight`, `UtilityTint`, `UtilityLight` throughout:
- `HomeScreen.kt` — `AppCategoryRow` background colors
- `MindfulBubble.kt` — bubble background based on category
- `InsightsScreen.kt` — posture status colors

These must be updated to the new palette:
- `DistractionTint` → `DistractionRed` (#E85D5D)
- `DistractionLight` → `DistractionRed.copy(alpha = 0.15f)`
- `ProductivityTint` → `DodgerBlue` (#90bede)
- `ProductivityLight` → `DodgerBlue.copy(alpha = 0.15f)`
- `UtilityTint` → `MutedTeal` (#a5b452)
- `UtilityLight` → `MutedTeal.copy(alpha = 0.15f)`

---

## Data Flow Changes

### What Stays the Same

- `ScreenTimeViewModel` → `UsageStatsManager` → `AppUsageData` flow: **unchanged**
- `AnalyticsViewModel` → `AnalyticsRepository` → `DailyAggregate` flow: **unchanged**
- `PostureViewModel` → `AppCategoryRepository` → DataStore flow: **unchanged**
- `InterventionManager` singleton: **unchanged**
- `ContextEngineService` and `OverlayService`: **unchanged**
- Firebase Auth/Firestore integration: **unchanged**
- `ChatViewModel` → Gemini API: **unchanged**
- `ExerciseViewModel` → Firestore exercises: **unchanged**
- `RecommendationViewModel` → AI recommendations: **unchanged**
- `HomeViewModel` → Streak data: **unchanged**

### What Changes

| Data Flow | Change | Reason |
|-----------|--------|--------|
| `AnalyticsViewModel` screen time data | Now consumed by `ScreenTimeScreen` instead of `InsightsScreen` | Screen decomposition |
| `AnalyticsViewModel` blink rate data | Now consumed by `EyeHealthScreen` instead of `InsightsScreen` | Screen decomposition |
| `PostureViewModel` settings | Now consumed by `PostureScreen` instead of `InsightsScreen` | Screen decomposition |
| `RecommendationViewModel` | Shared across Home, ScreenTime, EyeHealth, Posture (was Home + Insights) | Feature pages show relevant exercises |
| `ExerciseViewModel` | Accessed from feature pages via quick links, not tab | Exercises no longer a tab |
| `AppCategoryRepository` | May need `postureScoreAvg` field in `DailyAggregate` for posture charts | Posture trend visualization |

### Potential Gap: Posture Analytics Data

The `AnalyticsRepository` and `DailyAggregate` data class currently track screen time and blink rate. Posture data (daily score, slouch count) may not be aggregated yet. **Check:** Does `DailyAggregate` include posture fields? If not, the PostureScreen chart will show empty state until posture aggregation is implemented.

---

## Build Order (Dependency-Aware)

The build order is constrained by dependencies between components:

### Phase 1: Theme Foundation (no screen dependencies)
1. **`ui/theme/Color.kt`** — New palette definitions
2. **`ui/theme/Theme.kt`** — New color scheme, disable dynamic colors
3. **`ui/theme/Type.kt`** — Typography adjustments (if needed)

*Verification: App compiles with new colors, existing screens render with new palette (will look broken but compilable).*

### Phase 2: Shared Components (reusable across screens)
4. **`ui/components/BentoGrid.kt`** — Grid layout primitives
5. **`ui/components/BentoCard.kt`** — Themed card component
6. **`ui/components/StatCard.kt`** — Stat display card
7. **`ui/components/ChartComponents.kt`** — Extract Vico charts from InsightsScreen, restyle
8. **`ui/components/InsightCard.kt`** — Comparison card
9. **`ui/components/ConfidenceBadge.kt`** — Confidence badge
10. **`ui/components/EmptyStateCard.kt`** — Empty state
11. **`ui/components/QuickLinkCard.kt`** — Navigation shortcut
12. **`ui/components/SectionHeader.kt`** — Section headers
13. **`ui/components/ChatFab.kt`** — Chatbot FAB

*Verification: Components compile independently, preview works in Android Studio.*

### Phase 3: Navigation Restructure
14. **`navigation/Screen.kt`** — New screen definitions
15. **`MainActivity.kt`** — New NavHost, bottom bar, FAB integration

*Verification: App navigates between new tabs, FAB opens chatbot, old tab content shows placeholder.*

### Phase 4: Screen Implementation (can be parallelized)
16. **`ui/screens/HomeScreen.kt`** — Redesign with bento grid, greeting, illustration, quick links
17. **`ui/screens/ScreenTimeScreen.kt`** — Screen time stats, charts, settings, exercises
18. **`ui/screens/EyeHealthScreen.kt`** — Blink rate stats, charts, camera preview, exercises
19. **`ui/screens/PostureScreen.kt`** — Posture score, charts, calibration link, exercises
20. **`ui/screens/ProfileScreen.kt`** — Simplified to user management + system settings

*Verification: Each screen renders correctly with new theme, vertical scroll works, data flows from existing ViewModels.*

### Phase 5: Bubble Overlay Redesign
21. **`ui/components/MindfulBubble.kt`** — New colors, categorized sections, expand/collapse

*Verification: Bubble renders with new palette, expand/collapse works, all status indicators correct.*

### Phase 6: Cleanup
22. **Delete `InsightsScreen.kt`** — After all content extracted
23. **Update remaining color references** — Search for old color names across codebase
24. **Update `ExercisesScreen.kt`** — Ensure it works as sub-route navigation

---

## Patterns to Follow

### Pattern 1: Bento Grid Layout

**What:** 2-column grid with cells that can span 1 or 2 columns, 24dp rounded corners, consistent spacing.

**When:** All screens use this as their primary layout structure.

**Implementation:**
```kotlin
@Composable
fun BentoGrid(
    modifier: Modifier = Modifier,
    content: @Composable BentoGridScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        content(BentoGridScope(this))
    }
}

@Composable
fun BentoGridScope.BentoCell(
    span: Int = 1, // 1 or 2
    content: @Composable () -> Unit
) {
    val weight = if (span == 2) 1f else 0.5f
    BentoCard(
        modifier = Modifier
            .fillMaxWidth()
            .weight(weight)
    ) {
        content()
    }
}

@Composable
fun BentoGridScope.BentoCellFull(
    content: @Composable () -> Unit
) {
    BentoCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        content()
    }
}
```

### Pattern 2: Shared ViewModel per Feature

**What:** Each dedicated screen uses its own ViewModel(s) — no shared state between tabs.

**When:** ScreenTimeScreen uses `ScreenTimeViewModel` + `AnalyticsViewModel`. EyeHealthScreen uses `AnalyticsViewModel`. PostureScreen uses `PostureViewModel`.

**Why:** Avoids cross-tab state coupling. Each tab is independently testable and navigable.

### Pattern 3: Exercise Recommendations via Shared Component

**What:** An `ExerciseRecommendationSection` composable that takes a filter parameter (screen-time, eye-health, posture) and shows relevant exercises.

**When:** Used in ScreenTimeScreen, EyeHealthScreen, PostureScreen.

```kotlin
@Composable
fun ExerciseRecommendationSection(
    category: String, // "Eye Care", "Posture", "Screen Break"
    viewModel: ExerciseViewModel = viewModel(),
    onExerciseClick: (String) -> Unit
) {
    val exercises by viewModel.exercises.collectAsState()
    val filtered = exercises.filter { it.category == category }

    if (filtered.isNotEmpty()) {
        BentoCellFull {
            Text("Recommended Exercises", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filtered) { exercise ->
                    ExerciseCard(exercise = exercise, onClick = { onExerciseClick(exercise.id) })
                }
            }
        }
    }
}
```

---

## Anti-Patterns to Avoid

### Anti-Pattern 1: Duplicating Analytics Logic

**What goes wrong:** Copying `AnalyticsViewModel` logic into each new screen.

**Why bad:** Three separate implementations of the same comparison calculation, chart data transformation, and confidence logic. Bug fixes must be applied three times.

**Instead:** `AnalyticsViewModel` is shared. ScreenTimeScreen, EyeHealthScreen, and PostureScreen each instantiate their own `AnalyticsViewModel` via `viewModel()` — Compose's ViewModel scoping ensures they share the same instance within the same NavBackStackEntry.

### Anti-Pattern 2: Keeping Chatbot as a Tab AND a FAB

**What goes wrong:** Chatbot appears in bottom bar AND as FAB.

**Why bad:** Duplicate access paths confuse users. The FAB pattern means "always available overlay," not "another destination."

**Instead:** Remove Chatbot from `Screen` sealed class entirely. Access only via FAB → ModalBottomSheet.

### Anti-Pattern 3: Dynamic Color Override

**What goes wrong:** Leaving `dynamicColor: Boolean = true` in `MindfulFlowTheme`.

**Why bad:** On Android 12+, the system overrides the color scheme with the user's wallpaper palette. The Chocolate Plum background becomes whatever color their wallpaper suggests, completely breaking the neo-minimalist design.

**Instead:** `dynamicColor: Boolean = false` — always use the fixed palette.

### Anti-Pattern 4: Not Making Screens Scrollable

**What goes wrong:** Forgetting `verticalScroll` or `LazyColumn` on new screens.

**Why bad:** Bento grids with multiple rows easily exceed viewport height on smaller devices. Content gets clipped.

**Instead:** Every screen's root layout includes `Modifier.verticalScroll(rememberScrollState())` or uses `LazyColumn`.

### Anti-Pattern 5: Hardcoded Colors in Components

**What goes wrong:** Using `Color(0xFF554348)` directly in composables instead of `MaterialTheme.colorScheme.background`.

**Why bad:** Makes future theme changes impossible and breaks consistency.

**Instead:** All colors flow through `MaterialTheme.colorScheme`. Define semantic names in `Color.kt`, map them in `Theme.kt`, use `MaterialTheme.colorScheme.*` in composables.

---

## Integration Points with Existing Architecture

### Services — No Changes Needed

| Service | Integration Point | Change Required |
|---------|------------------|-----------------|
| `ContextEngineService` | Started by `MainActivity.onCreate()` and `ProfileViewModel.toggleTracking()` | None — continues running regardless of UI changes |
| `OverlayService` | Started when MainActivity pauses, renders `MindfulBubble` via ComposeView | Only `MindfulBubble.kt` colors change; service lifecycle unchanged |

### ViewModels — Reused, Not Replaced

| ViewModel | Current Usage | v3.0 Usage |
|-----------|--------------|------------|
| `ScreenTimeViewModel` | HomeScreen | HomeScreen + ScreenTimeScreen |
| `AnalyticsViewModel` | InsightsScreen | ScreenTimeScreen + EyeHealthScreen + PostureScreen |
| `PostureViewModel` | InsightsScreen (debug) + PostureSettingsScreen | PostureScreen + PostureSettingsScreen |
| `ChatViewModel` | ChatbotScreen | ChatbotScreen (opened via FAB) |
| `ExerciseViewModel` | ExercisesScreen | ScreenTimeScreen + EyeHealthScreen + PostureScreen + ExercisesScreen (sub-route) |
| `RecommendationViewModel` | HomeScreen | HomeScreen + ScreenTimeScreen + EyeHealthScreen + PostureScreen |
| `HomeViewModel` | HomeScreen | HomeScreen |
| `ProfileViewModel` | ProfileScreen + HomeScreen | ProfileScreen |
| `AuthViewModel` | AuthScreen + ProfileScreen | AuthScreen + ProfileScreen |
| `OnboardingViewModel` | OnboardingScreen | OnboardingScreen |

### Repositories — No Changes Needed

| Repository | Purpose | Change |
|-----------|---------|--------|
| `AppCategoryRepository` | App categories, tracking state, bubble position, posture settings | None |
| `AnalyticsRepository` | Daily aggregates (screen time, blink rate) | May need posture fields added |
| `StreakRepository` | Streak data for HomeScreen | None |

### InterventionManager — No Changes Needed

The singleton `InterventionManager` provides real-time state to:
- `MindfulBubble` (overlay) — updated colors only
- `PostureScreen` — reads `postureStatus` for display
- `ContextEngineService` — reads/writes intervention state

No structural changes needed.

---

## Scalability Considerations

| Concern | Current (v2.x) | v3.0 | Future Consideration |
|---------|---------------|------|---------------------|
| Screen count | 5 tabs | 5 tabs + 1 FAB + sub-routes | If >7 destinations, consider nested navigation graphs |
| ViewModel instances | 5-6 active | 8-10 active (more screens sharing ViewModels) | Monitor memory; consider `viewModelStore.clear()` on tab switch |
| Composable depth | 3-4 levels | 5-6 levels (bento grid nesting) | Extract deeply nested composables to prevent recomposition overhead |
| Color references | ~30 files using old palette | All files updated | Use lint rule to prevent hardcoded colors |

---

## Sources

- **Context7**: Jetpack Compose Navigation documentation, Scaffold FAB patterns, ModalBottomSheet API
- **Official docs**: Android Developer — Compose Navigation, Material 3 Color Scheme, StateFlow in Compose
- **Codebase analysis**: Direct reading of all 28 source files in `ui/`, `navigation/`, `services/`, `repository/`
