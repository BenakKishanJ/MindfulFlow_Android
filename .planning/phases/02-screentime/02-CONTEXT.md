# Phase 2 Discussion: ScreenTime

## Context

### What Exists

**ScreenTimeViewModel** (`ui/screens/ScreenTimeViewModel.kt`):
- Already connects to `UsageStatsManager` for querying app usage
- Has `loadUsageData(TimeSpan)` — queries stats for TODAY/WEEK/MONTH
- Exposes StateFlows: `usageData`, `isLoading`, `selectedTimeSpan`
- Data model `AppUsageData(packageName, appName, timeInForegroundMs, category, icon)`
- Uses Android's category system (SOCIAL, GAME, VIDEO, PRODUCTIVITY, AUDIO)

**ScreenTimeScreen** (`ui/screens/ScreenTimeScreen.kt`):
- UI layout complete with cards for: total time, distraction/productivity %, 7-day chart, top distraction app, exercises, settings
- **Currently uses hardcoded placeholder values:**
  - `totalMinutes = 263` (line 140)
  - `value = "38%"` for distraction (line 151)
  - `value = "45%"` for productive (line 158)
  - Hardcoded bar chart data (lines 297-298)
  - `appName = "Instagram"`, `time = "1h 12m"` (line 173)

**AppCategoryRepository** (`repository/AppCategoryRepository.kt`):
- Provides three custom categories: DISTRACTION, PRODUCTIVITY, UTILITY
- Has `getCategoryFlow(packageName)` and `getCategory(packageName)`
- Works with DataStore for local caching and Firestore for cloud sync

### The Gap

The ScreenTimeScreen is **visually complete but functionally disconnected**:
- The ViewModel has all the data — but ScreenTimeScreen doesn't collect it
- ScreenTimeScreen doesn't observe `ScreenTimeViewModel.usageData`
- No category mapping from Android categories → DISTRACTION/PRODUCTIVITY/UTILITY
- No time span selection UI (TODAY/WEEK/MONTH buttons don't exist in UI)

## Requirements (from ROADMAP.md)

> Phase 2: ScreenTime
> - [ ] Connect `ScreenTimeViewModel` to `UsageStatsManager`. ✓ ALREADY DONE
> - [ ] Replace placeholder stats in `ScreenTimeScreen` with reactive data.

The second requirement is what needs planning.

## Key Questions to Resolve

1. **Category Integration**: ScreenTimeViewModel uses Android's internal categories (SOCIAL, GAME, etc.). Should ScreenTimeScreen remap these to DISTRACTION/PRODUCTIVITY/UTILITY, or use both?

2. **Data Architecture**: Should ScreenTimeScreen create its own ScreenTimeViewModel instance, or receive it as a parameter? Current signature is `ScreenTimeScreen(profileViewModel: ProfileViewModel = viewModel())` — no ScreenTimeViewModel.

3. **Real-time Updates**: Should the screen auto-refresh, or only refresh on pull-to-refresh? Currently no refresh mechanism exists in UI.

4. **7-Day History**: UsageStatsManager gives current period data. Should we store daily aggregates in DataStore for historical chart?

5. **Time Span Selection**: The ViewModel supports TimeSpan.TODAY/WEEK/MONTH. Should the UI have buttons to switch, or always show TODAY with history in chart?

## Considerations

- ScreenTimeScreen already shows 7-day bar chart — where does that data come from if not stored?
- The placeholder chart uses static `hours` list — needs real data or removal
- Top distraction app card uses hardcoded "Instagram" — needs to derive from actual usage data + category
- ProfileViewModel provides `isTrackingEnabled` — already wired correctly

## Dependencies

- Phase 1 (Auth) should be complete first — but ScreenTime works without auth (local-only)
- AppCategoryRepository already exists — just needs to be integrated

## Tech Stack Context

- Kotlin 2.0.21, Jetpack Compose BOM 2025.07.00
- StateFlow for reactive data
- No DI framework — manual instantiation
- DataStore Preferences for local persistence

---

*This context feeds `/gsd-discuss-phase 2`. User decisions will be captured in `02-DISCUSSION-LOG.md`.*