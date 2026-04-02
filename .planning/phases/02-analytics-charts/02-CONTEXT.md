# Phase 02: Analytics & Charts - Context

**Gathered:** 2026-04-02
**Status:** Ready for planning

<domain>
## Phase Boundary

This phase delivers: historical trend charts for screen time and blink rate with daily/weekly/monthly timeframes, pre-aggregated daily data via WorkManager for instant loading, simple comparison insights cards, and blink rate confidence level display.

The existing InsightsScreen (camera preview + blink counter) will be enhanced to become a full analytics dashboard. The camera preview becomes a secondary feature on the same screen, not removed.

</domain>

<decisions>
## Implementation Decisions

### Chart Library
- **D-01:** Vico 3.0.3 (upgrade from v1.15.0 in version catalog) — Compose-native, actively maintained, already declared in `libs.versions.toml` but not wired into `app/build.gradle.kts`
- **D-02:** Vico is a Compose chart library with native Compose APIs, no XML layouts needed

### Chart Types
- **D-03:** Bar chart for screen time trends (daily/weekly/monthly) — shows total hours per day/week/month
- **D-04:** Line chart for blink rate trends (daily/weekly/monthly) — shows average blink rate over time
- **D-05:** No donut/pie chart for now — keep focus on the two primary metrics

### Screen Layout
- **D-06:** Enhance existing `InsightsScreen.kt` — replace the current layout with analytics dashboard at top, camera preview becomes a secondary section below the charts
- **D-07:** The existing camera preview + blink counter should not be removed, just reorganized below the charts

### Timeframe Selector
- **D-08:** Day/Week/Month toggle (three buttons) at the top of the analytics section — same pattern as existing `TimeSpanSelector` in HomeScreen
- **D-09:** Default to "Day" view showing today's data

### Aggregation Layer
- **D-10:** WorkManager runs daily at midnight to aggregate raw tracking data into daily summary stored in DataStore
- **D-11:** Aggregated data includes: total screen time, per-app screen time, blink count, blink rate average
- **D-12:** For weekly/monthly views, compute from daily aggregates (no separate aggregation needed)
- **D-13:** DataStore keys for daily aggregates: `daily_stats_{date}` with JSON-serialized summary
- **D-14:** Fallback: if no pre-aggregated data exists (first day of tracking), compute on-demand

### Comparative Insights
- **D-15:** Simple comparison cards below charts: "You used 2hrs more today vs your 7-day average"
- **D-16:** Comparison logic: today's value vs 7-day rolling average, show percentage change and direction arrow
- **D-17:** Support both screen time and blink rate comparisons

### Eye Health Confidence (EYE-03)
- **D-18:** Confidence badge on blink data: "High confidence" (green) / "Low confidence" (yellow) / "Tracking" (gray)
- **D-19:** Hide the blink rate value when confidence is below 50% — show "Collecting data..." instead
- **D-20:** Confidence based on: number of samples collected, face detection consistency, lighting conditions

### Empty State
- **D-21:** When no analytics data exists (first day), show "Tracking data will appear here after a day of use" with a helpful illustration

### the agent's Discretion
- **D-22:** Chart animation duration and easing — planner decides standard Vico patterns
- **D-23:** Exact layout ordering (charts above camera, or vice versa) — planner can decide based on UX flow
- **D-24:** WorkManager scheduling time (midnight vs configurable) — planner decides

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Project Context
- `.planning/PROJECT.md` — Full project vision, constraints, key decisions
- `.planning/ROADMAP.md` — Phase 2 goal, requirements, success criteria
- `.planning/REQUIREMENTS.md` — 5 v1 requirements for this phase (ANALYTICS-01..04, EYE-03)
- `.planning/phases/01-foundation-onboarding/01-CONTEXT.md` — Prior phase decisions (palette, thresholds, onboarding)

### Existing Code
- `app/src/main/java/com/example/mindfulflow/ui/screens/InsightsScreen.kt` — Current insights screen with camera preview and blink counter (to be enhanced)
- `app/src/main/java/com/example/mindfulflow/ui/screens/ScreenTimeViewModel.kt` — Existing screen time data flow (usage data per app)
- `app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt` — DataStore persistence, existing pattern for storing data locally
- `app/src/main/java/com/example/mindfulflow/ui/screens/HomeScreen.kt` — Existing `TimeSpanSelector` pattern to reuse for timeframe toggle
- `gradle/libs.versions.toml` — Vico version declared as `vico = "1.15.0"` (needs upgrade to 3.0.3)
- `app/build.gradle.kts` — Where Vico dependency needs to be wired

### Build Configuration
- `gradle/libs.versions.toml` — Check Vico version and catalog entry names
- `app/build.gradle.kts` — Dependencies section where Vico needs to be added

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `TimeSpan` enum — Existing in HomeScreen.kt, defines Day/Week/Month time spans
- `TimeSpanSelector` — Existing composable in HomeScreen.kt for timeframe toggling
- `formatTime()` — Utility function for formatting milliseconds
- `AppCategoryRepository` — DataStore persistence pattern for storing aggregated data
- `UsageStatsManager` — System API for screen time data (already used in ScreenTimeViewModel)

### Established Patterns
- StateFlow + collectAsState() for ViewModel state observation
- DataStore for local persistence
- `viewModel()` factory for ViewModel instantiation
- 12-16dp rounded corners for cards
- Green/neutral color palette (SageGreen, MutedGreen, Cream, WarmGray)
- Empty states with helpful guidance text

### Integration Points
- `InsightsScreen.kt` — Main file to modify; replace layout with analytics dashboard + camera section
- `app/build.gradle.kts` — Add Vico dependency from version catalog
- `gradle/libs.versions.toml` — Upgrade Vico version from 1.15.0 to 3.0.3
- New file: `AnalyticsRepository.kt` — DataStore aggregation logic
- New file: `AnalyticsViewModel.kt` — Analytics data flow
- New file: `DailyAggregationWorker.kt` — WorkManager daily aggregation

</code_context>

<specifics>
## Specific Ideas

- Vico 3.0.3 has breaking changes from v1.x — planner must check API differences
- WorkManager `PeriodicWorkRequest` for daily aggregation — runs once per day, Doze-compatible
- Daily aggregate data should be compact (JSON with date, totalMs, blinkRateAvg, category breakdowns)
- Comparison cards show percentage change with directional arrow (up/down) and color coding (red for more screen time, green for less)
- Confidence badge uses the same green/neutral palette — not jarring red/yellow warning colors
- Camera preview should still be accessible but de-emphasized — user can tap to expand it

</specifics>

<deferred>
## Deferred Ideas

- Donut/pie chart for category breakdown — defer to Phase 3 (needs AI categorization first)
- Export/share reports — v2 requirement
- Drill-down from chart to app-level detail — Phase 3 or v2
- Real-time analytics (not daily aggregation) — not needed for v1

</deferred>

---

*Phase: 02-analytics-charts*
*Context gathered: 2026-04-02*
