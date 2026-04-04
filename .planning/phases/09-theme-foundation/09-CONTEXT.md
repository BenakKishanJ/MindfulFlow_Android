# Phase 9: Theme Foundation - Context

**Gathered:** 2026-04-04
**Status:** Ready for planning

<domain>
## Phase Boundary

The entire app renders with the new "Digital Precision & Adaptive Wellness" design system — a light theme with Canvas (#F5F7F2) background, category-colored bento cards (Black, Willow Green, Frozen Water, Tea Green), Cerulean (#437F97) as primary CTA color, and a 3-font typography system (Bricolage Grotesque, DM Sans, JetBrains Mono). No dark theme, no tonal elevation, no M3 purple/violet, no system fonts. All 46 hardcoded color instances replaced with colorScheme references. Vico charts fully restyled.

</domain>

<decisions>
## Implementation Decisions

### Color Palette & M3 Mapping
- **D-01:** Light theme only — dark theme code removed entirely
- **D-02:** 5-color palette (plus Canvas background), strictly enforced — no colors outside this set:
  - **Black** (#040403) → `onBackground` — navbar, hero cards, chart containers, CTA secondary
  - **Cerulean** (#437F97) → `primary` — CTA buttons, progress bars, active nav pills, links
  - **Frozen Water** (#D0F4EA) → `secondaryContainer` — eye health card BG, bot chat bubbles, icon tints
  - **Tea Green** (#E8FCC2) → `tertiaryContainer` — screen time card BG, highlights, dividers
  - **Willow Green** (#B1CC74) → `secondary` — posture card BG, streak badges, chart bars
  - **Canvas** (#F5F7F2) → `background` — screen background
- **D-03:** No tonal elevation — cards are flat (0dp) or use 1dp borders only
- **D-04:** No M3 purple/violet anywhere in the app
- **D-05:** No alpha variants for card backgrounds — use solid colors only (alpha allowed for chart grid lines at 50%)
- **D-06:** Category-colored cards — never use solid white cards:
  - Hero/Summary → Black BG, Willow Green labels, White values
  - Posture → Willow Green BG, labels #2E4A10, progress: Cerulean
  - Eye Health → Frozen Water BG, labels #1E5545, bars: Cerulean
  - Screen Time → Tea Green BG, labels #4A6020, accent: ErrorRed
  - Activity/Charts → Black BG, bars: Willow Green / Cerulean

### Typography System
- **D-07:** 3-font system replacing default Material typography:
  - **Bricolage Grotesque** (variable weight 800) — Display Large (57sp), Headline Medium (28sp) — headlines, hero scores
  - **DM Sans** (Regular) — Body Large (16sp) — tips, instructions
  - **DM Sans** (Bold + 1.5 letter-spacing + ALL CAPS) — Label Small (11sp) — card category headers
  - **JetBrains Mono** — Mono Medium (14sp), Mono Small — all changing numbers (timers, screen time, percentages)
- **D-08:** Bricolage Grotesque used at minimum 24sp to make ink trap details visible
- **D-09:** JetBrains Mono used for all numbers that change frequently — prevents UI jitter from monospaced digits
- **D-10:** No Inter, Roboto, or System UI fonts anywhere

### Color Audit
- **D-11:** All 46 hardcoded `Color(0xFF...)` instances across 6 files replaced with `MaterialTheme.colorScheme.*` references
- **D-12:** Files requiring cleanup: `Color.kt`, `Theme.kt`, `MindfulBubble.kt`, `InsightsScreen.kt`, `PostureStatusIndicator.kt`, `PostureSettingsScreen.kt`

### Vico Charts
- **D-13:** Full chart restyle — bar/line colors, grid lines, axis labels, tooltips, legend
- **D-14:** Mini bars → Willow Green at 35% alpha (dormant) and 100% (active)
- **D-15:** Line chart → Cerulean line (2dp) with 30% to 0% alpha gradient fill
- **D-16:** Grid lines → Border color (#E0E5DA) at 50% opacity
- **D-17:** Chart container background → Black (#040403)

### Navigation Bar
- **D-18:** Background → Black (#040403) on all screens
- **D-19:** Indicator pill → Cerulean (#437F97)
- **D-20:** Active label → Willow Green (#B1CC74) with 4dp dot below
- **D-21:** Inactive state → White at 35% alpha

### Buttons
- **D-22:** Primary CTA → Cerulean BG, Frozen Water text, 14dp radius
- **D-23:** Primary Alt → Black BG, Willow Green text, 14dp radius
- **D-24:** Streak Badge → Black BG, Willow Green text, full pill (50% radius)

### Chat Bubbles
- **D-25:** Bot → Black BG, White text, sharp bottom-left corner
- **D-26:** User → Cerulean BG, Frozen Water text, sharp bottom-right corner

### the agent's Discretion
- Exact font loading strategy (Google Fonts vs bundled TTF)
- Font fallback configuration
- Exact M3 colorScheme role assignments for remaining roles (error, outline, scrim, etc.)

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Theme & Colors
- `.planning/ROADMAP.md` §Phase 9 — Phase goal, requirements (THEME-01 through THEME-05), success criteria
- `.planning/REQUIREMENTS.md` — THEME-01 through THEME-05 requirements with acceptance criteria

### No External Specs
No external design specs or ADRs referenced — all design decisions captured in this CONTEXT.md.

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `ui/theme/Color.kt` — Currently defines 30+ colors (SageGreen, MutedGreen, WarmGray, DistractionTint, etc.) — full replacement needed
- `ui/theme/Theme.kt` — Currently defines both light and dark colorScheme with hardcoded colors — replace with light-only Botanical theme
- `ui/theme/Type.kt` — Currently uses default Material typography — replace with 3-font system
- `PostureStatusIndicator.kt` — Reusable component showing posture status with colored icons — needs color updates
- `MindfulBubble.kt` — Overlay bubble component with category-colored backgrounds — needs full color update

### Established Patterns
- `MaterialTheme.colorScheme.*` already used throughout composables — colorScheme references will propagate automatically
- `collectAsState()` for ViewModel state observation — standard pattern
- Manual DI (no Hilt/Koin) — theme accessed via `MaterialTheme` composable, no injection needed
- Vico 3.0.3 already wired using `compose.cartesian` API — restyle via `ProvideVicoTheme`

### Integration Points
- `MainActivity.kt` — Wraps all content in `MindfulFlowTheme` composable — theme entry point
- All screen composables reference `MaterialTheme.colorScheme.*` — will automatically pick up new colors
- Vico charts in `InsightsScreen.kt` — currently use default theming, need `ProvideVicoTheme` wrapper
- `OverlayService.kt` — Uses `MindfulBubble` composable via ComposeView — inherits theme from app

### Navigation & Page Context (Downstream Phases 11-12)
The theme built in this phase will be consumed by the restructured navigation:
- **5-tab bottom bar**: Home, Screen Time, Eye Health, Posture, Profile
- **Home**: User greeting, illustration, quick links, key stats overview
- **Screen Time page**: Dedicated page with stats, charts, settings, exercise recommendations
- **Eye Health page**: Dedicated page with blink rate stats, charts, settings, exercise recommendations
- **Posture page**: Dedicated page with posture score, charts, settings, exercise recommendations
- **Profile page**: User management + system-wide settings only
- **Chatbot**: Floating action button (bottom-right, Cerulean) — ModalBottomSheet, not a tab
- **Exercises**: Sub-route via quick links, not a tab destination
All screens use bento grid layouts with category-colored cards and are vertically scrollable.

### Hardcoded Color Locations (46 instances)
- `Color.kt` — 30+ old palette definitions (SageGreen, MutedGreen, WarmGray, etc.)
- `Theme.kt` — 12 hardcoded colors in light/dark colorScheme definitions
- `MindfulBubble.kt` — 2 instances (posture FAIR color #FFA726, button color)
- `InsightsScreen.kt` — 3 instances (arrow color, posture status, chart colors)
- `PostureStatusIndicator.kt` — 2 instances (FAIR status color)
- `PostureSettingsScreen.kt` — 1 instance (warning orange #FFA726)

### New Page Files (Phases 11-12) — Theme Dependencies
The following new files will be created in later phases and must use the new theme:
- `HomeScreen.kt` (redesigned) — Bento grid with greeting, illustration, quick links, stats
- `ScreenTimeScreen.kt` (new) — Dedicated screen time page
- `EyeHealthScreen.kt` (new) — Dedicated eye health page
- `PostureScreen.kt` (new) — Dedicated posture page
- `ProfileScreen.kt` (redesigned) — Simplified to user management + system settings
- `ChatFab.kt` (new) — Floating action button for chatbot
- `MindfulBottomBar.kt` (redesigned) — 5-tab bottom navigation

</code_context>

<specifics>
## Specific Ideas

- Design philosophy: "Data-Driven Empathy" — using technical accuracy to solve human physical strain
- Cards categorized by data type, not generic white cards
- `labelSmall` ALL CAPS for every category header
- Ink trap visibility on Bricolage Grotesque requires minimum 24sp
- Numeric stability: JetBrains Mono prevents jitter on changing numbers
- High-contrast, flat colors for users with eye strain — no tonal palettes

</specifics>

<deferred>
## Deferred Ideas

- None — discussion stayed within phase scope

</deferred>

---

*Phase: 09-theme-foundation*
*Context gathered: 2026-04-04*
