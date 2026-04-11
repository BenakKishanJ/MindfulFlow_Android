# Phase 20: Chatbot Enhancement - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-04-11
**Phase:** 20-chatbot-enhancement
**Areas discussed:** Fullscreen navigation, FAB icon, User data integration, Recommendations

---

## Fullscreen Navigation

| Option | Description | Selected |
|--------|-------------|----------|
| Fullscreen modal | Takes entire screen with back navigation, simplest implementation | ✓ |
| Bottom sheet | Slides up from bottom, partially covers screen | |
| Modal bottom sheet | Draggable bottom sheet that expands to near-fullscreen | |

**User's choice:** Fullscreen modal (Recommended)
**Notes:** Simplest implementation - proper screen with back navigation

---

## FAB Icon

| Option | Description | Selected |
|--------|-------------|----------|
| Lightbulb | Clean metaphor for AI/wisdom, recognizable at small sizes | |
| Brain | Direct AI association, but looks like robot face | |
| Chat bubbles | Chat-focused, but current send icon is already used inside | |

**User's choice:** use the brain icon and if not use light bulb and at the least use chat bubble
**Notes:** Will use `Icons.Default.Psychology` (Brain) as primary, fallback to Lightbulb, then chat bubbles

---

## User Data Integration

| Option | Description | Selected |
|--------|-------------|----------|
| Current session data | Pass current day's stats in every system prompt - simpler but repetitive | |
| Historical data (7-day avg) | Fetch from Firebase/Firestore - allows historical context but more complex | |
| On-demand | Let AI decide what data to request - most flexible | ✓ |

**User's choice:** On-demand
**Notes:** AI requests whatever data it needs. Available: screen time, blink rate, posture status, app usage patterns

---

## Recommendations

| Option | Description | Selected |
|--------|-------------|----------|
| Both exercises + tips | Comprehensive (Recommended) | ✓ |
| Exercises only | Only eye and posture exercises when relevant | |
| Tips only | Only screen time and app usage tips | |

**User's choice:** Both exercises + tips
**Notes:** AI can suggest eye exercises, posture exercises, and screen time reduction tips

---

## Discussion Summary

**Key decisions made:**
1. Fullscreen modal navigation for chatbot
2. Brain icon (Psychology) for FAB - clean AI metaphor
3. On-demand user data model - AI requests what it needs
4. Comprehensive recommendations - exercises + tips

**Deferred:**
- Historical data (complexity deferrred)
- Screen-aware prompts (user prefers data-focused over screen-focused)

---

*Phase: 20-chatbot-enhancement*
*Discussion completed: 2026-04-11*