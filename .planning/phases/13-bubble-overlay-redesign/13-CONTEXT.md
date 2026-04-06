# Phase 13: Bubble Overlay Redesign - Context

**Gathered:** 2026-04-05
**Status:** Ready for planning

<domain>
## Phase Boundary

The persistent bubble overlay is redesigned with the new Neo-Minimalist color palette, categorized indicators for screen time/eye health/posture, smooth expand/collapse sections with haptic feedback, and all existing functionality preserved (snooze, auto-minimize, drag-to-reposition, real-time state).

</domain>

<decisions>
## Implementation Decisions

### Collapsed State Design
- **D-01:** Replace cat mascot with Greek philosopher mascot images
- **D-02:** 12 mascot images: 3 categories (utility, productive, distraction) × 4 states (healthy, eye, posture, doublestrained)
- **D-03:** Naming convention: `{category}_{state}.png` — e.g., `utility_healthy.png`, `distraction_eye.png`, `productive_posture.png`, `utility_doublestrained.png`
- **D-04:** Collapsed bubble remains 60dp circle with mascot image
- **D-05:** Status indicator dots REMOVED — mascot image conveys state (healthy/eye/posture/doublestrained)
- **D-06:** Screen time counter remains at bottom-center of bubble
- **D-07:** Close button remains at top-left

### Expanded State Layout
- **D-08:** Three categorized sections: Screen Time, Eye Health, Posture
- **D-09:** Each section has its own colored header/background using the new palette
- **D-10:** Screen Time section: current category, distraction time, category label
- **D-11:** Eye Health section: blink rate, status (Healthy/Tracking/Strained)
- **D-12:** Posture section: status (Good/Fair/Poor), exercise button when POOR
- **D-13:** Action buttons at bottom: Snooze (30 min), 20-20-20 Break, Close
- **D-14:** Expanded card uses 260dp width, rounded corners, no elevation (flat design)

### Haptic Feedback
- **D-15:** Light haptic tap (VibrationEffect.createOneShot(50ms)) on expand
- **D-16:** Light haptic tap (VibrationEffect.createOneShot(50ms)) on collapse

### Color Mapping
- **D-17:** Collapsed bubble: Cerulean (#437F97) background with mascot image
- **D-18:** Expanded card: Black (#040403) background for main container
- **D-19:** Section headers: WillowGreen (#B1CC74) for posture, FrozenWater (#D0F4EA) for eye health, TeaGreen (#E8FCC2) for screen time
- **D-20:** Buttons: Cerulean for snooze, WillowGreen for 20-20-20 break
- **D-21:** ~~Status indicator dots removed~~ — No dots needed; mascot image conveys all state information

### the agent's Discretion
- Exact section spacing and padding within expanded card
- Mascot image selection logic (mapping InterventionManager state to image resource)
- Animation timing for expand/collapse transitions
- Exact haptic intensity (50ms is minimum, may need adjustment)

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Overlay & Theme
- `.planning/ROADMAP.md` §Phase 13 — Phase goal, requirements (OVERLAY-V3-01 through OVERLAY-V3-05), success criteria
- `.planning/REQUIREMENTS.md` — OVERLAY-V3-01 through OVERLAY-V3-05 requirements with acceptance criteria
- `.planning/phases/09-theme-foundation/09-CONTEXT.md` — Color palette, typography, theme decisions

### No External Specs
No external design specs or ADRs referenced — all design decisions captured in this CONTEXT.md.

</canonical_refs>

<code_context>
## Existing Code Insights

### Files to Modify
- `ui/components/MindfulBubble.kt` — 326 lines, main overlay UI — full rewrite of expanded state layout
- `services/OverlayService.kt` — 315 lines, add haptic feedback on expand/collapse

### Files to Reuse
- `ui/components/PostureStatusIndicator.kt` — Posture status badge component
- `InterventionManager.kt` — Singleton for intervention state (alertType, ocularStatus, postureStatus)

### Existing Patterns
- `InterventionManager.state.collectAsState()` for real-time state observation
- `animateColorAsState` and `animateFloatAsState` for visual animations
- `detectDragGestures` for drag-to-reposition
- `WindowManager.LayoutParams` for overlay window management
- `VibrationEffect.createOneShot()` for haptic feedback
- `isSnoozed` flag for snooze functionality
- Fullscreen app detection via `UsageStatsManager.queryEvents()`

### Integration Points
- `OverlayService.kt` — Creates `MindfulBubble` via ComposeView, manages lifecycle
- `InterventionManager` — Provides real-time state (category, ocularStatus, postureStatus, alertType)
- `AppCategoryRepository` — Saves/restores bubble position and snooze end time

</code_context>

<specifics>
## Specific Ideas

### Mascot Image Mapping
- `utility_healthy.png` — Utility app, healthy eyes, good posture
- `utility_eye.png` — Utility app, poor eye health
- `utility_posture.png` — Utility app, poor posture
- `utility_doublestrained.png` — Utility app, poor eye + poor posture
- `productive_healthy.png` — Productive app, healthy eyes, good posture
- `productive_eye.png` — Productive app, poor eye health
- `productive_posture.png` — Productive app, poor posture
- `productive_doublestrained.png` — Productive app, poor eye + poor posture
- `distraction_healthy.png` — Distraction app, healthy eyes, good posture
- `distraction_eye.png` — Distraction app, poor eye health
- `distraction_posture.png` — Distraction app, poor posture
- `distraction_doublestrained.png` — Distraction app, poor eye + poor posture

### Expanded Card Structure
```
┌─────────────────────────┐
│    Mindful Context      │
├─────────────────────────┤
│ 📱 Screen Time          │
│   45m | Distraction     │
├─────────────────────────┤
│ 👁 Eye Health            │
│   14 BPM | Healthy      │
├─────────────────────────┤
│ 🧍 Posture              │
│   Good                  │
├─────────────────────────┤
│ [Snooze 30 min]         │
│ [20-20-20 Break]        │
│ [✕ Close]               │
└─────────────────────────┘
```

</specifics>

<deferred>
## Deferred Ideas

- Mascot animation (philosopher reacting to state changes) → Phase 14 or later
- Overlay widget resizing (user can resize expanded card) → Future
- Overlay position presets → Future
- Overlay themes per category → Future

</deferred>

---

*Phase: 13-bubble-overlay-redesign*
*Context gathered: 2026-04-05*
