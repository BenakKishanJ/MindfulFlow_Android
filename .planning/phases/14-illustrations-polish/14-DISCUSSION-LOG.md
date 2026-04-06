# Phase 14: Illustrations & Polish - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-04-06
**Phase:** 14-illustrations-polish
**Areas discussed:** Illustration style & asset pipeline, Onboarding redesign, Auth screens redesign, Empty state illustrations

---

## Illustration Style & Asset Pipeline

| Option | Description | Selected |
|--------|-------------|----------|
| PNG drawable assets | Pre-made PNG images placed in res/drawable. Simple, reliable, no runtime overhead. Already used for grain_texture.png and profile images. | ✓ |
| Compose vector drawables (XML) | Vector drawable XML files that scale perfectly. More work to create but resolution-independent. | |
| Lottie JSON animations | Animated illustrations via Lottie. Requires adding Lottie dependency but adds motion. | |
| Compose code-drawn illustrations | Draw illustrations programmatically using Compose Canvas. Most flexible but most complex to maintain. | |

**User's choice:** PNG drawable assets
**Notes:** Static illustrations only — no animations in this phase. AI-generated base illustrations with manual refinement for consistency. 8-10 unique illustrations total.

---

## Onboarding Redesign

| Option | Description | Selected |
|--------|-------------|----------|
| Keep HorizontalPager | Keep the existing 4-page HorizontalPager but redesign each page with bento-style cards and illustrations. | |
| Switch to LazyColumn | Single scrollable page with all onboarding content. Simpler but loses the step-by-step feel. | |
| Full redesign with new navigation | Completely new structure. Most work but cleanest result. | ✓ |

**User's choice:** Full redesign with new navigation
**Notes:** Illustration on top, content below. 5 pages total (adding Posture as 5th page). Page-specific illustration themes.

---

## Auth Screens Redesign

| Option | Description | Selected |
|--------|-------------|----------|
| Illustration above form | Illustration at the top, then login/register form below. Clean and scannable on Chocolate Plum background. | ✓ |
| Split screen: illustration left, form right | Side-by-side layout. Good for tablets but needs responsive handling for phones. | |
| Illustration as subtle background watermark | Large faded illustration behind the form. Subtle but may affect readability. | |

**User's choice:** Illustration above form
**Notes:** Different illustrations for login and register. Keep Crossfade animation between login and register forms.

---

## Empty State Illustrations

| Option | Description | Selected |
|--------|-------------|----------|
| Action-oriented illustrations | Each shows what the feature measures: Screen Time (phone with clock), Eye Health (eye with question mark), Posture (person with posture icon). | ✓ |
| Encouraging/inviting illustrations | Friendly characters inviting the user to start tracking. More emotional, less literal. | |
| Abstract data-placeholder illustrations | Abstract chart/graph placeholders. More technical, less personality. | |

**User's choice:** Action-oriented illustrations
**Notes:** Title + description + CTA button for each empty state. Full-screen centered layout.

---

## the agent's Discretion

- Exact illustration dimensions and aspect ratios
- Specific charcoal-grain texture implementation in illustrations
- Exact copy/text for empty states and onboarding pages
- Illustration file naming convention

## Deferred Ideas

None — discussion stayed within phase scope
