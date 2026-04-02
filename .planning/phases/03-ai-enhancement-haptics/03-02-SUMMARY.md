---
phase: 03-ai-enhancement-haptics
plan: 02
subsystem: ai-recommendation
tags:
  - ai
  - gemini
  - recommendations
  - personalization
  - fallback
dependency_graph:
  requires:
    - InterventionManager (user state: distraction time, blink rate, ocular status)
    - Exercise data model (Exercise data class)
    - Gemini SDK (GenerativeModel with BuildConfig.GEMINI_API_KEY)
    - AppCategoryRepository (DataStore persistence)
  provides:
    - RecommendationEngine (Gemini + local fallback)
    - RecommendationViewModel (state + rate limiting + feedback)
    - Recommendation data model
  affects:
    - AppCategoryRepository (new DataStore keys for rate limiting + feedback)
tech_stack:
  added:
    - Gemini 2.5 Flash (personalized recommendations)
    - DataStore Preferences (rate limit + feedback persistence)
  patterns:
    - Context-rich Gemini prompts with user state data
    - Graceful degradation: Gemini → local heuristics → generic tips
    - Rate limiting via DataStore timestamp (30-minute cooldown)
    - Feedback storage as JSON map in DataStore (last 10 entries)
key_files:
  created:
    - app/src/main/java/com/example/mindfulflow/RecommendationEngine.kt
    - app/src/main/java/com/example/mindfulflow/ui/screens/RecommendationViewModel.kt
  modified:
    - app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt
decisions:
  - "Gemini prompt includes hardcoded exercise list for consistent referencing"
  - "RecommendationViewModel maintains its own exercise list (duplicates from ExerciseViewModel) to avoid tight coupling"
  - "Rate limiting uses DataStore timestamp rather than in-memory to survive process death"
  - "Feedback stored as JSON map in single DataStore key (last 10 entries trimmed)"
  - "Local fallback prioritizes: eye health > high distraction > moderate distraction > generic tip"
metrics:
  tasks_completed: 2
  files_changed: 3
  duration_minutes: 12
  completed_date: "2026-04-03"
---

# Phase 03 Plan 02: AI Recommendation Engine Summary

**One-liner:** Gemini-powered personalized wellbeing recommendations with user data context, exercise suggestions, rate limiting, and graceful degradation to local heuristics.

## What Was Built

### RecommendationEngine.kt
- **Gemini-powered recommendations** — sends user state (screen time, blink rate, ocular status, current app category, exercise history, feedback history) to Gemini 2.5 Flash via context-rich prompts
- **Local heuristic fallback** — prioritized rule engine: strained eyes → eye care exercise, >45min distraction → breathing exercise, >30min distraction → posture exercise, else → generic wellbeing tip
- **Exercise mapping** — both Gemini and local fallback can suggest specific exercises by ID from the exercises page
- **Graceful degradation** — Gemini failure returns null, caller falls back to local; no crash path

### RecommendationViewModel.kt
- **State management** — exposes `currentRecommendation` and `isLoading` StateFlows
- **Rate limiting** — 30-minute cooldown via DataStore timestamp, survives process death
- **Feedback submission** — `submitFeedback(recommendationId, isPositive)` stores thumbs up/down in DataStore
- **Dismiss** — `dismissRecommendation()` clears the current recommendation
- **Multi-layer fallback** — Gemini → local heuristic → catch-all local heuristic on any exception

### AppCategoryRepository.kt (modified)
- Added `LAST_RECOMMENDATION_TIME_KEY` and `RECOMMENDATION_FEEDBACK_KEY` DataStore keys
- Added `saveLastRecommendationTime()`, `getLastRecommendationTime()`, `saveRecommendationFeedback()`, `getRecommendationFeedbackHistory()` methods

## Requirements Addressed

| Requirement | Status | Evidence |
|-------------|--------|----------|
| AI-01: Personalized recommendations based on user data | ✅ | `generateRecommendation()` sends distraction time, blink rate, ocular status, current category to Gemini |
| AI-02: Exercise suggestions from exercises page | ✅ | Both Gemini prompt and local fallback map recommendations to exercise IDs |
| AI-03: Graceful degradation to local heuristics | ✅ | Gemini failure → `generateLocalRecommendation()` with prioritized rule engine |
| AI-05: Rate limiting (30-minute intervals) | ✅ | DataStore timestamp check in `loadRecommendation()` |

## Deviations from Plan

None — plan executed exactly as written.

## Architecture Notes

- **No direct dependency on ExerciseViewModel** — RecommendationViewModel maintains its own exercise list to avoid tight coupling between ViewModels (consistent with manual DI pattern)
- **Gemini prompt includes hardcoded exercise list** — ensures consistent exercise references across runs without runtime data fetching
- **Feedback is local-only** — stored in DataStore as JSON map, no Firestore sync (matches D-15 decision from 03-CONTEXT.md)
- **Exercise video URLs omitted in RecommendationViewModel's exercise list** — only IDs, titles, and categories needed for recommendation suggestions

## Known Stubs

- `exerciseHistory` always passes `emptyList()` — TODO (Phase 5): populate from exercise completion data
- `feedbackHistory` is passed to Gemini prompt but no ML-based adjustment yet — future plan could weight recommendations by feedback patterns

## Self-Check: PASSED

- ✅ RecommendationEngine.kt exists
- ✅ RecommendationViewModel.kt exists
- ✅ AppCategoryRepository has recommendation DataStore keys
- ✅ Commit `d4581a3` — feat(03-02): create RecommendationEngine with Gemini prompts and local fallback
- ✅ Commit `6c6b814` — feat(03-02): create RecommendationViewModel with rate limiting and feedback storage
