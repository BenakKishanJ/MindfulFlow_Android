# Phase 16: Eye Health - Context

## Decisions (Locked)

- **BlinkAnalyzer location:** Already at `ui/screens/BlinkAnalyzer.kt` — don't move
- **OcularHealthStatus enum:** Already in `InterventionManager.kt` — don't duplicate
- **BPM calculation:** Done in ContextEngineService, exposed via InterventionManager — use existing flow
- **Blink confidence metric:** Detection consistency — less fluctuation over time = higher confidence
- **20-20-20 timer:** Simple countdown using LaunchedEffect — no notification integration for v1
- **Chart implementation:** Use Vico chart library — already in stack

## User Requirements (from discussion)

- **Real-time data:** All charts and graphs show live data from InterventionManager, not placeholders
- **Tracking button:** Button to manually start tracking if not enabled
- **Next session:** Show when next automatic tracking session starts
- **Remove 20-20 rule:** Remove TwentyTwentyTwentyCard from UI
- **Remove settings section:** Remove settings UI section from EyeHealthScreen

## Agent's Discretion

- **UI state source:** EyeHealthViewModel reads from InterventionManager.state
- **Total blinks format:** With thousand separator (e.g., "8,432")
- **Status colors:** WillowGreen (healthy), DistractionRed (strained), Cerulean (tracking)

## Deferred Ideas

- Historical data storage (Firestore) — skip for v1, use in-memory only
- Custom blink threshold UI — keep hardcoded for now
- Notification for eye break — defer to alerts phase

## Out of Scope

- Moving BlinkAnalyzer to services package
- Creating separate OcularHealthRepository
- Multi-user sync of eye data