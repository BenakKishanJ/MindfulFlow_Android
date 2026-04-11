# Phase 21: Smart Interventions - Context

## Phase Overview
Smart haptics + overlay popup interventions when user enters distraction app after exceeding threshold, with option to chat with Magnus for guidance.

## Domain
Real-time intervention system that triggers when user tries to open distraction apps after exceeding screen time thresholds.

<decisions>

## Implementation Decisions

### D-01: Intervention Trigger
- **D-01:** When user opens distraction app AND threshold exceeded → trigger Matrix overlay

### D-02: Intervention Metaphor ⭐ (NEW)
- **D-02:** Matrix-style "blue pill vs red pill" choice
- Blue pill: "Continue" - stay in illusion, remain distracted
- Red pill: "Chat with Magnus" - take the truth, seek wisdom
- Visual: Magnus offering both pills (illustrated)

### D-02: Intervention UI
- **D-02:** Fullscreen overlay with:
  - Matrix-style illustration of Magnus offering pills
  - Core question: "What will you choose?"
  - Two buttons: Blue pill (continue) / Red pill (chat)
  - Optional: Brief Stoic wisdom context

### D-03: Button Text
- **D-03:** 
  - Blue button: "Continue (Blue Pill)" - dismiss and open app
  - Red button: "Seek Wisdom (Red Pill)" - open chatbot with Magnus

### D-04: Haptics
- **D-04:** Distinct vibration pattern
- Pattern: 3 short pulses (Matrix "reality shock")

### D-05: Settings Sync
- **D-05:** Settings page threshold → Bubble overlay threshold sync
- Use InterventionManager.state as single source of truth
- Current bug: Settings changes don't reflect in bubble

### D-06: Magnus Quotes (for overlay)
- **D-06:** Pre-defined wisdom for each situation:
  - "You take the blue pill — the story ends. You wake in your bed and believe whatever you want to believe."
  - "You take the red pill — you stay in Wonderland, and I show you how deep the rabbit hole goes."
  - Stoic twist: "The unexamined life is not worth living." (Socrates)
  - "We suffer more often in imagination than in reality." (Seneca)

</decisions>

<canonical_refs>

## Canonical References

- `app/src/main/java/com/example/mindfulflow/InterventionManager.kt` - Current intervention logic
- `app/src/main/java/com/example/mindfulflow/ui/components/MindfulBubble.kt` - Bubble overlay
- `app/src/main/java/com/example/mindfulflow/services/OverlayService.kt` - Overlay service
- `app/src/main/java/com/example/mindfulflow/ui/screens/ScreenTimeScreen.kt` - Settings
- `app/src/main/java/com/example/mindfulflow/ui/screens/ScreenTimeViewModel.kt` - Settings ViewModel

</canonical_refs>

## Issues to Fix

### Issue 1: Settings Sync Bug
**Problem:** User changes threshold in Screen Time settings, but bubble overlay still shows old threshold.
**Root Cause:** Settings and bubble read from different sources, or no reactive sync.
**Fix:** Both must read from same source (InterventionManager or DataStore).

### Issue 2: No Intervention on App Open
**Problem:** Interventions trigger on time threshold, but not when user opens specific distraction app.
**Fix:** Monitor app launch events and check if app is distraction category.

</code_context>

<specifics>

## Specific Ideas - Matrix Overlay

### Visual Design
- Illustration: Magnus (stoic philosopher silhouette) holding blue pill in one hand, red pill in other
- Dark Matrix-style background (green code rain or deep black)
- Classic pose: "You take the blue pill, the story ends. You take the red pill..."
- Colors: Blue pill (#437F97), Red pill (#c8d96f), Background (#0a0a0a)

### Text Content
- **Title:** "The path of least resistance..." or "A moment of choice..."
- **Subtitle:** "You are about to enter a zone of distraction. Choose wisely."
- **Blue Pill Label:** "Continue - Stay in the illusion"
- **Red Pill Label:** "Seek Wisdom - Examine your habit"

### Interaction Flow
1. User taps distraction app (after threshold exceeded)
2. Fullscreen Matrix overlay appears with haptic (3 pulses)
3. User sees Magnus offering pills
4. User chooses: Continue (opens app) OR Seek Wisdom (opens chatbot)
5. If Wisdom: Chatbot opens, Magnus asks reflective question

### Settings Fix
- InterventionManager.state.thresholdMinutes = single source of truth
- Both Settings screen and Bubble read from InterventionManager
- Change is reactive (no restart needed)

</specifics>

<deferred>

## Deferred Ideas

- Sound alerts (keep it haptic-only for now)
- Custom intervention messages per app category

</deferred>

---

*Phase: 21-smart-interventions*
*Context gathered: 2026-04-11*