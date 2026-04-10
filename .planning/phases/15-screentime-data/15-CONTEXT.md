# Phase 15: ScreenTime Data Integration - Context

## Decisions

### Locked Requirements
1. **Wire ScreenTimeScreen to real data from ScreenTimeViewModel** — ScreenTimeViewModel already provides `usageData: StateFlow<List<AppUsageData>>` and `selectedTimeSpan: StateFlow<TimeSpan>`. Must use these, not build alternative data sources.

2. **Remove hardcoded placeholders** — All hardcoded values in ScreenTimeScreen must be replaced:
   - `263 min` → Real total from usageData aggregation
   - `38%` → Real percentage computed from usageData
   - `45%` → Real percentage computed from usageData
   - `"Instagram"` → Real top distraction app from usageData
   - Hardcoded 7-day chart → Real aggregated data

3. **Time span selection UI** — Implement Today/Week/Month selector that calls `screenTimeViewModel.setTimeSpan()`. Must use existing `TimeSpan` enum from ScreenTimeViewModel.

4. **AppCategoryRepository integration** — Use repository for category mapping display. The ViewModel uses Android categories ("Social", "Games"), Repository uses custom categories ("DISTRACTION", "PRODUCTIVITY", "UTILITY"). Need to decide whether to:
   - Display Android categories as-is (simpler, matches ViewModel data)
   - Map to Repository categories for consistency (more complex)

### Discretion (Agent Can Decide)

1. **Chart visualization approach** — The existing `ScreenTimeBarChartCard()` uses hardcoded data. Decide:
   - Keep as is but populate with real 7-day data
   - Replace with horizontal bar chart for individual apps
   - Add both (7-day trend + top apps breakdown)

2. **Percentage calculation** — How to handle categories:
   - Option A: Filter by Android category strings ("Social", "Games")
   - Option B: Cross-reference with AppCategoryRepository
   - Option C: Combine both (Android category + user overrides from Repository)

3. **Empty state handling** — What to show when usageData is empty (first launch, no permissions):
   - Current empty state from `hasData` check is based on tracking enabled
   - Should add loading state while `isLoading` is true
   - Should handle zero-usage gracefully

4. **Icon display** — AppUsageData includes `icon: Drawable?`. Decide:
   - Display app icons in top apps list
   - Keep current icon-based approach (keep placeholder icons for now)

### Deferred Ideas (Out of Scope)

1. **Historical data comparison** — "+12% vs 7-day avg" is currently hardcoded. This requires computing historical averages which is more complex. Defer to future phase.

2. **Daily limit UI** — Settings section shows "4 hours" placeholder. Defer setting implementation to future phase.

3. **Quiet hours UI** — Settings section shows "10 PM - 7 AM" placeholder. Defer setting implementation to future phase.

4. **Exercise recommendations** — Currently shows static list. Could eventually be personalized based on usage patterns. Defer to future phase.

## Phase Requirements

| ID | Description |
|----|-------------|
| ST-01 | Wire ScreenTimeScreen to ScreenTimeViewModel.usageData |
| ST-02 | Replace hardcoded totalMinutes (263) with computed value |
| ST-03 | Replace hardcoded percentages (38%, 45%) with computed values |
| ST-04 | Replace hardcoded top app ("Instagram") with real data |
| ST-05 | Add time span selector (Today/Week/Month) UI |
| ST-06 | Wire time span selector to ViewModel.setTimeSpan() |
| ST-07 | Add loading state while isLoading is true |
| ST-08 | Wire bar chart to real aggregated data |