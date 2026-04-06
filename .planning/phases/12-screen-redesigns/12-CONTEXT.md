# Phase 12: Screen Redesigns - Context

**Gathered:** 2026-04-05
**Status:** Ready for planning

<domain>
## Phase Boundary

All five main screens (Home, Screen Time, Eye Health, Posture, Profile) are rebuilt as bento grid layouts with the new theme. Each screen displays relevant stats, charts, settings, and exercise recommendations. All screens use LazyColumn for vertical scrolling. Settings are inline expandable sections. Exercise recommendations are hardcoded per page. Illustrations are placeholder boxes (Phase 14 will add real illustrations). Home screen aggregates data from multiple ViewModels.

</domain>

<decisions>
## Implementation Decisions

### Screen Architecture
- **D-01:** Each screen is a BentoGrid with section composables (e.g., ScreenTimeStatsSection, ScreenTimeChartSection, ScreenTimeSettingsSection)
- **D-02:** Section composables are defined at the bottom of each screen file (not separate files)
- **D-03:** Each screen file follows the pattern: main composable → section composables → preview composables

### Settings Placement
- **D-04:** Settings are inline expandable sections within the bento grid — tap to expand, tap to collapse
- **D-05:** No separate settings screens for feature-specific settings in this phase
- **D-06:** Existing settings screens (PostureSettingsScreen, etc.) remain but are not navigated to from feature pages

### Exercise Recommendations
- **D-07:** Exercise recommendations are hardcoded per page — not fetched from ExerciseViewModel
- **D-08:** Each feature page shows a relevant subset of exercises (eye exercises on Eye Health page, posture exercises on Posture page, etc.)
- **D-09:** Exercise cards show title, description, duration, and a "Start" button that navigates to the full exercise

### Illustrations
- **D-10:** Placeholder boxes with icon + text for illustration areas — Phase 14 will replace with actual illustrations
- **D-11:** Placeholder boxes use category-colored backgrounds (WillowGreen, FrozenWater, TeaGreen) with centered icons

### Data Combining
- **D-12:** HomeScreen accepts ScreenTimeViewModel, ProfileViewModel, ExerciseViewModel as parameters
- **D-13:** HomeScreen collects state from each ViewModel using collectAsState()
- **D-14:** No new HomeViewModel created — data aggregation happens in the composable

### Scroll Implementation
- **D-15:** All screens use LazyColumn for vertical scrolling — not verticalScroll
- **D-16:** LazyColumn items are keyed for efficient recomposition
- **D-17:** Charts and heavy content are wrapped in LazyColumn items with proper sizing

### the agent's Discretion
- Exact section layout per screen (which stats go where, chart ordering)
- Expandable settings animation specifics
- Exact hardcoded exercise lists per page
- Placeholder box dimensions and styling

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Screens & Theme
- `.planning/ROADMAP.md` §Phase 12 — Phase goal, requirements (SCRN-01 through SCRN-06), success criteria
- `.planning/REQUIREMENTS.md` — SCRN-01 through SCRN-06 requirements with acceptance criteria
- `.planning/phases/09-theme-foundation/09-CONTEXT.md` — Color palette, typography, theme decisions
- `.planning/phases/10-shared-components/` — BentoGrid, BentoCard, StatCard, ChartComponents, EmptyStateCard, QuickLinkCard
- `.planning/phases/11-navigation-restructure/` — Screen sealed class, navigation structure

### No External Specs
No external design specs or ADRs referenced — all design decisions captured in this CONTEXT.md.

</canonical_refs>

<code_context>
## Existing Code Insights

### Files to Replace
- `ui/screens/HomeScreen.kt` — 609 lines, existing screen time data — full replacement
- `ui/screens/ScreenTimeScreen.kt` — Phase 11 placeholder — full replacement
- `ui/screens/EyeHealthScreen.kt` — Phase 11 placeholder — full replacement
- `ui/screens/PostureScreen.kt` — Phase 11 placeholder — full replacement
- `ui/screens/ProfileScreen.kt` — 487 lines, tracking toggles — significant rewrite

### Files to Reuse
- `ui/screens/InsightsScreen.kt` — 1066 lines, charts, posture, blink rate — reference for chart patterns
- `ui/screens/ExercisesScreen.kt` — Exercise data model and video player
- `ui/screens/CalibrationScreen.kt` — Posture calibration UI
- `ui/screens/ChatbotScreen.kt` — Chat UI (unused in navigation, kept for reference)

### ViewModels to Use
- `ScreenTimeViewModel` — Screen time data, app usage, categories
- `ProfileViewModel` — User profile, tracking state, posture settings
- `ExerciseViewModel` — Exercise list, video playback
- `AuthViewModel` — Auth state (for Profile screen sign out)

### Reusable Components (from Phase 10)
- `BentoGrid`, `BentoGridRow`, `BentoGridFullRow` — Layout primitives
- `BentoCard` — Card container with 24dp corners
- `StatCard` — Metric display with value, label, trend
- `EmptyStateCard` — Empty state guidance
- `QuickLinkCard` — Navigation shortcuts
- `ChartComponents` — BentoBarChart, BentoLineChart

### Integration Points
- `MainActivity.kt` — NavHost destinations for all 5 screens
- `Screen.kt` — Screen objects: Home, ScreenTime, EyeHealth, Posture, Profile
- `MindfulBottomBar` — Bottom navigation (Phase 11 restyled)
- `ChatFab` — Floating action button (Phase 11)

### Existing Patterns
- `collectAsState()` for ViewModel state observation
- `LaunchedEffect(Unit)` for one-time initialization
- `rememberCoroutineScope()` for launching coroutines from callbacks
- `viewModel()` factory for ViewModel instantiation
- Screen-level composables accept ViewModels with defaults

</code_context>

<specifics>
## Specific Ideas

### Home Screen Layout (SCRN-01)
- BentoGridFullRow: Greeting card with user name + placeholder illustration
- BentoGridRow: Screen time StatCard + Blink rate StatCard
- BentoGridRow: Posture status StatCard + Streak StatCard
- BentoGridFullRow: Quick links row (Screen Time, Eye Health, Posture, Exercises)
- BentoGridFullRow: Today's top distraction app card

### Screen Time Page Layout (SCRN-02)
- BentoGridFullRow: Today's total screen time StatCard
- BentoGridRow: Distraction % + Productivity % StatCards
- BentoGridFullRow: Screen time bar chart (7 days)
- BentoGridFullRow: Top distraction app card
- BentoGridFullRow: Recommended exercises (hardcoded list)
- BentoGridFullRow: Expandable settings section (threshold, quiet hours, tracking toggle)

### Eye Health Page Layout (SCRN-03)
- BentoGridFullRow: Current blink rate + confidence badge
- BentoGridRow: Total blinks + Eye health status StatCards
- BentoGridFullRow: Blink rate line chart (7 days)
- BentoGridFullRow: 20-20-20 break timer card
- BentoGridFullRow: Recommended eye exercises (hardcoded list)
- BentoGridFullRow: Expandable settings section (camera toggle, blink threshold)

### Posture Page Layout (SCRN-04)
- BentoGridFullRow: Current posture status (Good/Fair/Poor) + posture score (0-100)
- BentoGridRow: Today's slouch count + Calibration status StatCards
- BentoGridFullRow: Posture trend chart (7 days)
- BentoGridFullRow: Quick calibration button
- BentoGridFullRow: Recommended posture exercises (hardcoded list)
- BentoGridFullRow: Link to posture settings

### Profile Page Layout (SCRN-05)
- BentoGridFullRow: User info card (display name, email)
- BentoGridFullRow: Sign out button
- BentoGridFullRow: System-wide settings (theme, notifications, data export)
- Feature-specific toggles REMOVED from this page (moved to dedicated pages)

</specifics>

<deferred>
## Deferred Ideas

- Actual illustration assets → Phase 14
- Onboarding screen redesign → Phase 14
- Auth screen redesign → Phase 14
- Bubble overlay redesign → Phase 13
- AI-powered exercise recommendations → v4 requirements
- Adaptive thresholds → v4 requirements

</deferred>

---

*Phase: 12-screen-redesigns*
*Context gathered: 2026-04-05*
