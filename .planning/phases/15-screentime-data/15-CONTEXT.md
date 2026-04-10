# Phase 15: ScreenTime Data Integration - Context

**Gathered:** 2026-04-10
**Status:** Ready for planning

<domain>
## Phase Boundary

Wire `ScreenTimeScreen` to real usage data from `ScreenTimeViewModel`, replacing all hardcoded placeholders with reactive data from Android's `UsageStatsManager`.

This phase delivers:
- Real screen time totals (not 263 min)
- Real category percentages (not 38%/45%)
- Real top distraction app (not "Instagram")
- Time span selector (Today/Week/Month)
- Loading and empty states

</domain>

<decisions>
## Implementation Decisions

### Locked Requirements
- **D-01:** Wire ScreenTimeScreen to ScreenTimeViewModel.usageData — Must use existing StateFlows
- **D-02:** Remove hardcoded placeholders — Real totals, percentages, top apps
- **D-03:** Time span selection UI — Today/Week/Month selector
- **D-04:** App categorization UI — Organized by category with AI + manual edit
- **D-05:** Threshold display & modify — Show and allow editing daily limit
- **D-06:** AI insights card — Gemini-powered suggestions with refresh
- **D-07:** Charts & analytics — Vico-powered trends

### Agent's Discretion (Decided Details)
- **Chart:** **DECIDED: Both** — 7-day trend + category breakdown
- **Percentages:** **DECIDED: Android category strings** — Simple string matching
- **Empty state:** **DECIDED: Show zero** — "0m" when no usage
- **Icons:** **DECIDED: Yes** — Use AppUsageData.icon

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning:**

### Codebase
- `app/src/main/java/com/example/mindfulflow/ui/screens/ScreenTimeViewModel.kt` — ViewModel providing StateFlows
- `app/src/main/java/com/example/mindfulflow/ui/screens/ScreenTimeScreen.kt` — UI to wire
- `.planning/codebase/CONVENTIONS.md` — Code style and patterns

### Project
- `.planning/PROJECT.md` — Core value and constraints
- `.planning/codebase/STACK.md` — Technology stack

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `ScreenTimeViewModel` — Already provides `usageData`, `selectedTimeSpan`, `isLoading` StateFlows
- `TimeSpan` enum — Already defined (TODAY, WEEK, MONTH)
- `AppUsageData` — Already includes `icon: Drawable?`

### Established Patterns
- StateFlow + collectAsState() — Standard Compose pattern
- ViewModel with viewModel() factory — Used elsewhere in codebase

### Integration Points
- ScreenTimeScreen parameter: Add `screenTimeViewModel: ScreenTimeViewModel = viewModel()`
- Call `screenTimeViewModel.setTimeSpan(TimeSpan.TODAY)` on chip click

</code_context>

<specifics>
## Specific Ideas

1. **App Categorization UI**
   - Show all apps organized by category (Distraction, Productivity, Utility)
   - "Categorize with AI" button — re-runs AI categorization
   - Manual edit — tap app to change category from dropdown
   - Search/filter to find apps easily

2. **Screen Time Display**
   - Hero card: Total daily screen time in "Xh Ym" format
   - Distraction/Productivity breakdown with percentages
   - Top distraction app with time
   - Top productive app with time
   - Time span selector (Today/Week/Month) for all stats

3. **Threshold Display & Modify**
   - Show current daily limit (e.g., "4 hours")
   - "Modify" button opens picker (1-8 hours)
   - Threshold stored in DataStore via AppCategoryRepository

4. **Charts & Analytics**
   - 7-day bar chart for daily totals
   - Category pie/donut chart (optional)
   - Vico library available but not wired

5. **AI Insights Card**
   - Display AI-generated insights/suggestions
   - Include markdown rendering (Multiplatform Markdown Renderer M3 available)
   - "Refresh" button to get new insights with current data
   - Call Gemini API with usage summary

</specifics>

<deferred>
## Deferred Ideas

1. **Historical comparison** — +12% vs 7-day avg (future analytics phase)
2. **Personalized exercises** — Based on usage patterns (future phase)
3. **Quiet hours UI** — Separate settings phase
4. **Forward head posture** — V2.0 posture phase (out of scope)
5. **Bubble screen time integration** — Show threshold proximity, distraction time in bubble overlay (future phase)
6. **AI Journaling** — AI-assisted journaling with替代activity suggestions (future phase)

</deferred>

---

*Phase: 15-screentime-data*
*Context gathered: 2026-04-10*