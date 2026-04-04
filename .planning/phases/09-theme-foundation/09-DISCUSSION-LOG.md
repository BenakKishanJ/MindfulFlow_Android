# Phase 9: Theme Foundation - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-04-04
**Phase:** 09-theme-foundation
**Areas discussed:** Color mapping strategy, Hardcoded color cleanup scope, Vico chart restyling depth, Light theme handling, Typography system, Component specifications

---

## Color Mapping Strategy

| Option | Description | Selected |
|--------|-------------|----------|
| Botanical Tech palette (user-provided) | 5-color palette with Canvas background, category-colored cards, Cerulean primary | ✓ |
| Chocolate Plum (original) | Dark theme with Chocolate Plum background | |
| Standard M3 mapping | Default M3 color roles with custom colors | |

**User's choice:** Provided a complete design system document with:
- 5-color palette: Black (#040403), Cerulean (#437F97), Frozen Water (#D0F4EA), Tea Green (#E8FCC2), Willow Green (#B1CC74), Canvas (#F5F7F2)
- Category-colored bento cards (Black, Willow Green, Frozen Water, Tea Green)
- No tonal elevation, flat cards only
- No M3 purple/violet, no system fonts

**Notes:** User replaced the original Chocolate Plum palette entirely with a "Digital Precision & Adaptive Wellness" theme — light theme with data-driven aesthetic.

## Typography System

| Option | Description | Selected |
|--------|-------------|----------|
| 3-font system (user-provided) | Bricolage Grotesque + DM Sans + JetBrains Mono | ✓ |
| Default Material typography | Roboto/System UI | |
| Single custom font | One font family for all text | |

**User's choice:** 3-font system:
- Bricolage Grotesque (variable 800) for headlines/hero scores
- DM Sans for body, labels, UI text
- JetBrains Mono for all changing numbers (prevents jitter)

**Notes:** Bricolage must be used at minimum 24sp for ink trap visibility. JetBrains Mono prevents number jitter on timers and screen time values.

## Hardcoded Color Cleanup

| Option | Description | Selected |
|--------|-------------|----------|
| Full audit — all 46 instances | Replace every Color(0xFF...) across all 6 files | ✓ |
| Theme files only | Update Color.kt and Theme.kt only | |
| Theme + critical components | Update theme + MindfulBubble + PostureStatusIndicator | |

**User's choice:** Full audit of all 46 hardcoded color instances.

## Vico Chart Restyling

| Option | Description | Selected |
|--------|-------------|----------|
| Full restyle | Bar/line colors, grid lines, axis labels, tooltips, legend | ✓ |
| Colors only | Just bar/line colors | |

**User's choice:** Full restyle including grid lines (#E0E5DA at 50%), axis labels, tooltips, legend. Chart containers use Black (#040403) background.

## Light Theme Handling

| Option | Description | Selected |
|--------|-------------|----------|
| Light theme only | Canvas background, remove dark theme code entirely | ✓ |
| Keep as dead code | Leave dark colorScheme but force darkTheme = false | |
| Both light and dark | Support both modes | |

**User's choice:** Light theme only. Dark theme code removed entirely.

## Component Specifications

| Component | Specification |
|-----------|--------------|
| Navigation Bar | Black BG, Cerulean indicator, Willow Green active label, White 35% inactive |
| Primary CTA | Cerulean BG, Frozen Water text, 14dp radius |
| Primary Alt | Black BG, Willow Green text, 14dp radius |
| Streak Badge | Black BG, Willow Green text, full pill |
| Bot Chat Bubble | Black BG, White text, sharp bottom-left |
| User Chat Bubble | Cerulean BG, Frozen Water text, sharp bottom-right |

---

## Deferred Ideas

None — discussion stayed within phase scope.
