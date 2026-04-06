# Phase 14: Illustrations & Polish - Context

**Gathered:** 2026-04-06
**Status:** Ready for planning

<domain>
## Phase Boundary

Hand-drawn charcoal-grain style illustrations appear throughout the app — onboarding screens (5 pages), auth screens (login + register), and empty states for Screen Time, Eye Health, and Posture pages. All illustrations render with sufficient contrast on the Chocolate Plum (#554348) background. Onboarding flow and auth screens are visually redesigned with the new palette and bento-style cards. Static illustrations only — no animations in this phase.

</domain>

<decisions>
## Implementation Decisions

### Illustration Asset Pipeline
- **D-01:** PNG drawable assets placed in `res/drawable/` — simple, reliable, no runtime overhead. Follows existing pattern used for `grain_texture.png` and profile images.
- **D-02:** 8-10 unique illustrations total: 5 onboarding + 2 auth + 3 empty states = 10 illustrations.
- **D-03:** Static illustrations only — no Lottie, no Compose Canvas animations. Animations can be added in a future phase.
- **D-04:** AI-generated base illustrations with manual refinement for consistency — fastest path to the charcoal-grain hand-drawn style.

### Onboarding Redesign
- **D-05:** Full navigation redesign — not keeping the existing HorizontalPager structure. New clean structure with bento-style cards.
- **D-06:** Illustration on top, content below — large illustration at the top of each page, followed by bento-style cards with text.
- **D-07:** 5 onboarding pages — Welcome, Permissions, Thresholds, Categorization Review, Posture (new 5th page).
- **D-08:** Page-specific illustration themes:
  - Welcome: phone/healthy habits
  - Permissions: shield/privacy
  - Thresholds: clock/timer
  - Categorization: apps/organization
  - Posture: person sitting upright

### Auth Screens Redesign
- **D-09:** Illustration above form — illustration at the top, then login/register form below on Chocolate Plum background.
- **D-10:** Different illustrations for login and register — login: welcoming/returning user theme, register: new beginnings/growth theme.
- **D-11:** Keep Crossfade animation between login and register forms — existing pattern, works well.

### Empty State Illustrations
- **D-12:** Action-oriented illustrations — each shows what the feature measures:
  - Screen Time: phone with clock
  - Eye Health: eye with question mark
  - Posture: person with posture icon
- **D-13:** Title + description + CTA button — each empty state has a title (e.g., "No data yet"), description explaining why, and a button to enable tracking.
- **D-14:** Full-screen centered layout — illustration + text centered in the full screen area, clear and unmissable.

### Contrast & Rendering
- **D-15:** All illustrations must render with sufficient contrast on Chocolate Plum (#554348) background — line art uses light tones that are clearly readable.
- **D-16:** Illustrations should use the new palette colors where applicable — Dodger Blue (#90bede), Lime Cream (#c8d96f), Lavender Veil (#e5e1ee) for accent elements.

### the agent's Discretion
- Exact illustration dimensions and aspect ratios
- Specific charcoal-grain texture implementation in illustrations
- Exact copy/text for empty states and onboarding pages
- Illustration file naming convention

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Phase Goals
- `.planning/ROADMAP.md` §Phase 14 — Phase goal, requirements (ILLUS-01 through ILLUS-06), success criteria
- `.planning/REQUIREMENTS.md` — ILLUS-01 through ILLUS-06 requirements with acceptance criteria

### Theme Foundation
- `.planning/phases/09-theme-foundation/09-CONTEXT.md` — Color palette, typography system, design decisions that illustrations must conform to
- `.planning/PROJECT.md` §Current Milestone: v3.0 — Design system colors, layout rules, visual constraints

### Existing Code Dependencies
- `app/src/main/java/com/example/mindfulflow/ui/screens/OnboardingScreen.kt` — Current onboarding implementation to be redesigned
- `app/src/main/java/com/example/mindfulflow/ui/screens/AuthScreen.kt` — Current auth implementation to be redesigned
- `app/src/main/java/com/example/mindfulflow/ui/screens/ScreenTimeScreen.kt` — Needs empty state
- `app/src/main/java/com/example/mindfulflow/ui/screens/EyeHealthScreen.kt` — Needs empty state
- `app/src/main/java/com/example/mindfulflow/ui/screens/PostureScreen.kt` — Needs empty state
- `app/src/main/java/com/example/mindfulflow/ui/theme/Theme.kt` — Color scheme definitions
- `app/src/main/res/drawable/grain_texture.png` — Existing charcoal-grain texture reference

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `grain_texture.png` — Existing charcoal-grain texture that can be composited into illustrations
- `BentoCard` component — Can wrap onboarding page content sections
- `EmptyStateCard` component — May need to be created or adapted for full-screen empty states
- `BenefitCard` in OnboardingScreen — Existing card pattern that can be redesigned with new palette

### Established Patterns
- `MaterialTheme.colorScheme.*` for all colors — illustrations should complement the theme
- HorizontalPager for multi-page flows — onboarding may use a different pattern
- Crossfade for auth mode switching — keep this animation
- LazyColumn for scrollable screens — empty states should work within this context

### Integration Points
- `OnboardingScreen.kt` — Full redesign needed, 4 pages → 5 pages
- `AuthScreen.kt` — Add illustrations above login/register forms
- `ScreenTimeScreen.kt` — Add conditional empty state when no tracking data
- `EyeHealthScreen.kt` — Add conditional empty state when no tracking data
- `PostureScreen.kt` — Add conditional empty state when no tracking data
- `res/drawable/` — New PNG illustration assets go here

</code_context>

<specifics>
## Specific Ideas

- Design philosophy: "Data-Driven Empathy" — using technical accuracy to solve human physical strain
- Illustrations should feel hand-drawn with charcoal-grain texture — not corporate or playful
- High-contrast, flat colors for users with eye strain — no gradients or translucency
- Professional, energetic, empathetic feeling
- All illustrations must be readable on Chocolate Plum (#554348) dark background

</specifics>

<deferred>
## Deferred Ideas

- None — discussion stayed within phase scope

</deferred>

---

*Phase: 14-illustrations-polish*
*Context gathered: 2026-04-06*
