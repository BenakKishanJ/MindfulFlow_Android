---
phase: 04-polish-rewards
plan: 02
subsystem: ui
tags: [jetpack-compose, material3, viewmodel, streak, stateflow]

# Dependency graph
requires:
  - phase: 04-polish-rewards
    provides: "StreakRepository with calculateStreak() and StreakData model"
provides:
  - "HomeViewModel bridging StreakRepository to UI via StateFlow"
  - "StreakIndicator composable with flame icon and streak count"
  - "Streak indicator wired into HomeScreen header with loading state"
affects: ["04-polish-rewards-03", "rewards-animations", "home-dashboard"]

# Tech tracking
tech-stack:
  added: ["StreakIndicator composable", "HomeViewModel"]
  patterns: ["ViewModel with StateFlow for UI state", "Reusable composable with Modifier parameter"]

key-files:
  created:
    - app/src/main/java/com/example/mindfulflow/ui/screens/HomeViewModel.kt
    - app/src/main/java/com/example/mindfulflow/ui/components/StreakIndicator.kt
  modified:
    - app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt
    - app/src/main/java/com/example/mindfulflow/ui/theme/Color.kt

key-decisions:
  - "Used PrimaryGreen.copy(alpha=0.1f) for background tint instead of hardcoded color"
  - "StreakIndicator placed between Dashboard title and Show All toggle in header Row"
  - "Loading state uses small 16dp CircularProgressIndicator instead of skeleton"

patterns-established:
  - "ViewModel pattern: private backing flow with underscore, public exposed flow without"
  - "Composable pattern: streak parameter with default longestStreak=0, Modifier parameter"

requirements-completed: [REWARD-02]

# Metrics
duration: 8min
completed: 2026-04-03
---

# Phase 04 Plan 02: Streak Indicator UI + HomeScreen Wiring

**HomeViewModel with streak StateFlow and StreakIndicator composable wired into HomeScreen header**

## Performance

- **Duration:** 8 min
- **Started:** 2026-04-03T00:00:00Z
- **Completed:** 2026-04-03T00:08:00Z
- **Tasks:** 2
- **Files modified:** 5

## Accomplishments

- HomeViewModel created with StreakRepository integration, exposing streakData and isLoadingStreak StateFlows
- StreakIndicator composable renders flame icon + streak count with green/gray styling
- HomeScreen header displays streak indicator between "Dashboard" title and "Show All" toggle
- Loading state handled with small CircularProgressIndicator placeholder

## Task Commits

Each task was committed atomically:

1. **Task 1: Create HomeViewModel with streak state** - `2c9dfbf` (feat)
2. **Task 2: Create StreakIndicator composable and wire into HomeScreen** - `8027ea4` (feat)

## Files Created/Modified

- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeViewModel.kt` - ViewModel bridging StreakRepository to UI
- `app/src/main/java/com/example/mindfulflow/ui/components/StreakIndicator.kt` - Reusable streak indicator composable
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt` - Added HomeViewModel param, streak state collection, StreakIndicator in header
- `app/src/main/java/com/example/mindfulflow/ui/theme/Color.kt` - Added missing SageGreen, MutedGreen, WarmGray definitions

## Decisions Made

- Used `PrimaryGreen.copy(alpha=0.1f)` for streak pill background — consistent with project's Material3 tonal elevation pattern
- StreakIndicator placed in header Row between title and toggle — visible but not dominant
- "N days!" for streak >= 7 with slightly larger semi-bold text — subtle emphasis without gamification
- Loading state uses 16dp circular progress — minimal footprint during brief fetch

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Added missing color definitions (SageGreen, MutedGreen, WarmGray)**
- **Found during:** Task 1 (pre-existing, blocked compilation)
- **Issue:** Color.kt was missing SageGreen, MutedGreen, and WarmGray definitions referenced by OnboardingScreen.kt, InsightsScreen.kt, RecommendationCard.kt, ProfileScreen.kt, MindfulBubble.kt, ExercisesScreen.kt
- **Fix:** Added all three color definitions to Color.kt and missing imports to RecommendationCard.kt and ProfileScreen.kt
- **Files modified:** Color.kt, RecommendationCard.kt, ProfileScreen.kt
- **Verification:** Project compiles cleanly (BUILD SUCCESSFUL)
- **Committed in:** `2e5570b` (separate fix commit)

---

**Total deviations:** 1 auto-fixed (1 blocking)
**Impact on plan:** Fix was necessary for compilation. Pre-existing issue, not caused by plan work. No scope creep.

## Issues Encountered

- Pre-existing compilation errors from missing color definitions blocked build verification. Fixed before proceeding with task commits.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- StreakIndicator UI complete, ready for animations in Plan 03
- StreakRepository calculates from 90-day window of DailyAggregate data
- HomeScreen now has HomeViewModel available for future streak-related features

---
*Phase: 04-polish-rewards*
*Completed: 2026-04-03*
