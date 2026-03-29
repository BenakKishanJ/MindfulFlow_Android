# Architecture Research

**Domain:** Android digital wellbeing app
**Researched:** 2026-03-29
**Confidence:** HIGH

## Standard Architecture

### System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                     PRESENTATION LAYER                       │
├─────────────────────────────────────────────────────────────┤
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐    │
│  │Onboarding│  │  Home    │  │Analytics │  │ Settings │    │
│  │  Screen  │  │  Screen  │  │  Screen  │  │  Screen  │    │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘    │
├───────┴──────────────┴─────────────┴──────────────┴─────────┤
│                      VIEWMODEL LAYER                        │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────┐  ┌──────────────┐  ┌─────────────────┐    │
│  │OnboardingVM │  │AnalyticsVM   │  │RecommendationVM │    │
│  └─────┬───────┘  └──────┬───────┘  └────────┬────────┘    │
├────────┴────────────────┴────────────────────┴─────────────┤
│                     SERVICE LAYER                            │
├─────────────────────────────────────────────────────────────┤
│  ┌──────────────────┐  ┌──────────────────┐                 │
│  │ContextEngineSvc  │  │  OverlayService  │                 │
│  │(tracking+blinks) │  │(bubble+haptics)  │                 │
│  └────────┬─────────┘  └────────┬─────────┘                 │
├───────────┴────────────────────┴────────────────────────────┤
│                     REPOSITORY LAYER                         │
├─────────────────────────────────────────────────────────────┤
│  ┌──────────────────┐  ┌──────────────────┐                 │
│  │AppCategoryRepo   │  │AnalyticsRepo     │                 │
│  │(DataStore+FS)    │  │(DataStore+FS)    │                 │
│  └──────────────────┘  └──────────────────┘                 │
├─────────────────────────────────────────────────────────────┤
│                     DATA LAYER                               │
├─────────────────────────────────────────────────────────────┤
│  ┌────────────┐  ┌──────────────┐  ┌─────────────────┐     │
│  │ DataStore  │  │  Firestore   │  │  UsageStatsMgr  │     │
│  │(local KV)  │  │  (cloud)     │  │  (system API)   │     │
│  └────────────┘  └──────────────┘  └─────────────────┘     │
└─────────────────────────────────────────────────────────────┘
```

### Component Responsibilities

| Component | Responsibility | Typical Implementation |
|-----------|----------------|------------------------|
| Onboarding Screen | First-run setup, permission requests, threshold config | HorizontalPager + DataStore flag |
| AnalyticsViewModel | Aggregates tracking data, computes trends | WorkManager for daily aggregation |
| RecommendationEngine | AI-powered suggestions based on user data | Gemini API + local heuristics fallback |
| AnalyticsRepository | Reads/writes historical tracking data | DataStore for fast reads, Firestore for sync |
| HapticManager | Coordinates vibration patterns for nudges | VibrationEffect API + LocalHapticFeedback |

## Recommended Project Structure

```
app/src/main/java/com/example/mindfulflow/
├── onboarding/              # NEW — Onboarding flow
│   ├── OnboardingScreen.kt
│   ├── OnboardingViewModel.kt
│   └── OnboardingPage.kt    # Sealed class for pages
├── analytics/               # NEW — Historical analytics
│   ├── AnalyticsRepository.kt
│   ├── AnalyticsViewModel.kt
│   ├── models/
│   │   ├── DailyStats.kt
│   │   ├── TrendData.kt
│   │   └── BlinkTrend.kt
│   └── components/
│       └── TrendChart.kt    # Vico chart wrapper
├── recommendations/         # NEW — AI recommendation engine
│   ├── RecommendationEngine.kt
│   ├── RecommendationViewModel.kt
│   └── models/
│       └── Recommendation.kt
├── haptics/                 # NEW — Haptic feedback manager
│   └── HapticManager.kt
├── ui/theme/                # ENHANCE — Visual redesign
│   ├── Color.kt
│   ├── Type.kt
│   └── Theme.kt
├── navigation/              # EXISTING
│   └── Screen.kt
├── services/                # EXISTING — enhance overlay
│   ├── ContextEngineService.kt
│   └── OverlayService.kt
├── repository/              # EXISTING — enhance
│   └── AppCategoryRepository.kt
├── ui/screens/              # EXISTING — redesign
│   └── ...
└── InterventionManager.kt   # EXISTING — extend
```

### Structure Rationale

- **`onboarding/`**: Isolated first-run flow; doesn't pollute existing screen code
- **`analytics/`**: Separate repository + ViewModel pattern; analytics queries are complex and should be decoupled from tracking
- **`recommendations/`**: AI engine needs its own layer to combine Gemini output with local heuristics
- **`haptics/`**: Reusable across overlay, onboarding, and future screens

## Architectural Patterns

### Pattern 1: Onboarding with HorizontalPager

**What:** Jetpack Compose HorizontalPager for swipeable onboarding pages with a DataStore flag to skip on subsequent launches.

**When to use:** First-run experiences that require permission setup and initial configuration.

**Trade-offs:**
- Pro: Zero new dependencies (Compose Foundation includes HorizontalPager)
- Pro: Smooth native feel
- Con: Need to handle permission requests mid-flow (can't be fully linear)

**Example:**
```kotlin
val pagerState = rememberPagerState { pages.size }
HorizontalPager(state = pagerState) { page ->
    OnboardingPageContent(pages[page])
}
// Skip button + dots indicator
```

### Pattern 2: Analytics Data Aggregation with WorkManager

**What:** WorkManager runs daily to aggregate raw tracking data (per-app usage, blink counts) into trend data stored in DataStore. ViewModels read pre-aggregated data instead of computing on-the-fly.

**When to use:** Analytics that span days/weeks/months — don't recompute every time the screen opens.

**Trade-offs:**
- Pro: Fast screen loads (reads pre-computed data)
- Pro: Doze-compatible, battery-efficient
- Pro: Survives app process death
- Con: Data has a lag (up to 24h for daily aggregation)
- Con: Need migration logic if aggregation schema changes

**Example:**
```kotlin
class DailyAggregationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val todayStats = computeTodayStats()
        analyticsRepository.saveDailyStats(todayStats)
        return Result.success()
    }
}
```

### Pattern 3: AI Recommendation Engine with Fallback

**What:** Layered recommendation system — Gemini API for personalized suggestions, with local heuristic fallback when API is unavailable or for offline use.

**When to use:** Any feature that uses AI to generate user-facing content.

**Trade-offs:**
- Pro: Graceful degradation (works offline with heuristics)
- Pro: Personalized when API is available
- Con: Two code paths to maintain
- Con: Heuristic fallback is less personalized

### Pattern 4: Enhanced Overlay with Haptic Feedback

**What:** OverlayService extends to trigger haptic patterns via VibrationEffect when nudging users. Uses Android's native APIs — no third-party dependency needed.

**When to use:** Any intervention that needs to get user's attention without being intrusive.

**Trade-offs:**
- Pro: Zero dependency (native API at minSdk 26)
- Pro: Precise control over vibration pattern
- Con: Some devices have weaker haptics
- Con: User may have system haptics disabled

## Data Flow

### Analytics Data Flow

```
[UsageStatsManager] ──poll──> [ContextEngineService]
                                      │
                                      ▼
                              [AppCategoryRepository]
                                      │
                                      ▼
                              [DataStore (raw data)]
                                      │
                              [DailyAggregationWorker]
                                      │
                                      ▼
                              [AnalyticsRepository]
                                      │
                                      ▼
                              [DataStore (trends)]
                                      │
                                      ▼
                              [AnalyticsViewModel] ──> [AnalyticsScreen]
```

### AI Recommendation Flow

```
[User Data (screen time, blink, exercises)]
              │
              ▼
      [RecommendationEngine]
              │
         ┌────┴────┐
         │         │
    [Gemini API]  [Local Heuristics]
         │         │
         └────┬────┘
              │
              ▼
      [Recommendation]
              │
              ▼
      [HomeScreen / ChatbotScreen]
```

### Onboarding Flow

```
[App First Launch]
        │
        ▼
[Check DataStore flag]
        │
    ┌───┴───┐
    │       │
 [first]  [returning]
    │       │
    ▼       ▼
[OnboardingPager]  [Main App]
    │
    ▼
[Permission Requests]
    │
    ▼
[Threshold Config]
    │
    ▼
[Save to DataStore]
    │
    ▼
[Main App]
```

## Scaling Considerations

| Scale | Architecture Adjustments |
|-------|--------------------------|
| 0-1k users | Current architecture is fine — Firestore free tier covers this |
| 1k-100k users | Move analytics aggregation to Cloud Functions, add caching layer |
| 100k+ users | Consider local-first with periodic cloud sync, batch Gemini API calls |

### Scaling Priorities

1. **First bottleneck:** Firestore read costs — pre-aggregate in DataStore, sync summaries only
2. **Second bottleneck:** Gemini API rate limits — batch recommendations, cache responses

## Anti-Patterns

### Anti-Pattern 1: Computing Analytics On-Demand

**What people do:** Query all historical data and compute trends every time the analytics screen opens.

**Why it's wrong:** Slow screen loads, battery drain, terrible UX for users with weeks of data.

**Do this instead:** Pre-aggregate with WorkManager, read computed trends from DataStore.

### Anti-Pattern 2: Tight Coupling Between Services and UI

**What people do:** Directly reference ViewModels or Compose state from Services.

**Why it's wrong:** Creates lifecycle issues, memory leaks, and impossible-to-test code.

**Do this instead:** Use InterventionManager singleton (existing pattern) or broadcast events through StateFlow.

### Anti-Pattern 3: Onboarding as a Separate Activity

**What people do:** Create a separate OnboardingActivity with its own navigation.

**Why it's wrong:** Two navigation graphs to maintain, state management complexity on transition.

**Do this instead:** Conditional routing in MainActivity (existing pattern — expand to include onboarding).

## Integration Points

### External Services

| Service | Integration Pattern | Notes |
|---------|---------------------|-------|
| Gemini API | Retrofit or existing GenerativeAI SDK | Rate limit handling, offline fallback |
| Firestore | Existing Firebase Firestore KTX | Batch writes for analytics data |
| UsageStatsManager | System API via ContextEngineService | Requires PACKAGE_USAGE_STATS permission |

### Internal Boundaries

| Boundary | Communication | Notes |
|----------|---------------|-------|
| ContextEngineService → AnalyticsRepository | Direct (existing pattern) | Write raw data during tracking |
| AnalyticsRepository → AnalyticsViewModel | StateFlow | Read pre-aggregated trends |
| RecommendationEngine → Gemini API | Async coroutine | Timeout + fallback to heuristics |
| OnboardingScreen → MainActivity | DataStore flag | Skip onboarding on subsequent launches |

## Sources

- Android Developer Docs — HorizontalPager, WorkManager, VibrationEffect
- Jetpack Compose official documentation
- MVVM architecture guide (Android Developers)
- Firebase best practices documentation

---
*Architecture research for: Android digital wellbeing app*
*Researched: 2026-03-29*
