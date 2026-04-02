# Phase 03 Research: AI Enhancement & Haptics

**Researched:** 2026-04-03
**Phase:** 03-ai-enhancement-haptics
**Status:** Complete

---

## RESEARCH COMPLETE

---

## 1. Gemini API Integration Patterns

### Existing Pattern (ChatViewModel.kt)
The app already has a working Gemini integration via `ChatViewModel`:
- Uses `com.google.ai.client.generativeai.GenerativeModel` (SDK v0.9.0)
- Model: `gemini-2.5-flash`
- API key from `BuildConfig.GEMINI_API_KEY`
- Pattern: `GenerativeModel(modelName, apiKey)` → `generateContent(prompt)` → `response.text`

### For App Categorization (CATEGOR-01)
- **Approach:** Send batch of app names + package names to Gemini with system instruction defining categories (productive/distraction/utility)
- **Structured Output:** Gemini 2.5 supports JSON Schema enforcement — use `generationConfig` with `responseMimeType = "application/json"` and `responseSchema` for type-safe parsing
- **Prompt Design:** Include app name + package name for context. System instruction defines the 3 categories with examples
- **Batching:** Send multiple apps in one request to reduce API calls (e.g., 10-20 apps per request)

### For Recommendations (AI-01, AI-02)
- **Context-Rich Prompts:** Feed actual user data: daily screen time, blink rate trends, exercise history
- **System Instruction:** Define the AI as a "digital wellbeing coach" with specific behavioral guidelines
- **Exercise Suggestions:** Include the exercise list from `ExerciseViewModel` in the prompt so Gemini can reference specific exercises by ID

### Key SDK Details
- `GenerativeModel` constructor: `modelName`, `apiKey`, optional `systemInstruction`, `generationConfig`
- `systemInstruction` uses `content { text("...") }` builder
- `generationConfig` for JSON mode: `responseMimeType = "application/json"` with optional `responseSchema`

## 2. Local Fallback Heuristics (D-02, D-09)

### App Categorization Fallback
- **Package name pattern matching:** Map known prefixes to categories
  - `com.facebook`, `com.instagram`, `com.twitter`, `com.tiktok` → DISTRACTION
  - `com.google.docs`, `com.microsoft.office`, `com.slack` → PRODUCTIVITY
  - Everything else → UTILITY (default)
- **Storage:** Hardcoded map in a companion object or top-level constant
- **When to fallback:** Catch `GenerativeException` or network timeout, use local heuristics

### Recommendation Fallback
- **Generic tips:** Based on screen time thresholds (e.g., "You've been on distraction apps for 45min — try the Box Breathing exercise")
- **No AI needed:** Simple if/else logic based on InterventionManager state
- **Exercise selection:** Pick from ExerciseViewModel list based on context (eye strain → eye care exercise, long session → breathing exercise)

## 3. Rate Limiting (D-08, AI-05)

### Approach
- **DataStore timestamp:** Store `LAST_RECOMMENDATION_TIME_KEY` (long) in AppCategoryRepository
- **Threshold:** 30 minutes between recommendations (D-08 says "max 1 per session")
- **Check:** Before generating recommendation, compare current time vs stored timestamp
- **Update:** After showing recommendation, update timestamp

## 4. Haptic Feedback Patterns (D-12, D-13, OVERLAY-03)

### Current Implementation (OverlayService.kt + MindfulBubble.kt)
- Uses `VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)` for threshold alerts
- Single pattern for all alert types

### Enhanced Approach
- **`VibrationEffect.createWaveform()`** for pattern-based haptics:
  - Threshold exceeded: `[0, 200, 100, 200]` (two sharp buzzes)
  - Eye break reminder: `[0, 100, 50, 100, 50, 100]` (gentle triple tap)
  - Daily summary: `[0, 300]` (single long buzz)
- **API level:** `createWaveform()` available since API 26 (matches minSdk)
- **Amplitude:** Use `VibrationEffect.DEFAULT_AMPLITUDE` or custom amplitude arrays

### Implementation Location
- Add haptic pattern logic to `OverlayService.kt` or extract to a helper
- Trigger from `InterventionManager` state changes (extend `InterventionState` with alert type)

## 5. Drag-to-Reposition (OVERLAY-04)

### Current Implementation
- Already partially implemented in `OverlayService.kt` lines 113-121
- `onDrag` callback updates `params.x` and `params.y`
- Edge snapping already present (snaps to left/right edges within 20px)

### Enhancement Needed
- The current implementation works — this requirement is already partially satisfied
- May need to persist bubble position across service restarts (DataStore)
- Save position on drag end, restore on service start

## 6. Recommendation Feedback (AI-04, D-14, D-15, D-16)

### UI Approach
- Small thumbs up/down icon buttons on recommendation cards
- Non-intrusive: 24dp icons, positioned at card edges
- Visual feedback on tap (filled icon, brief color change)

### Storage
- DataStore: Store feedback as JSON map `{recommendationId: "up"|"down"}`
- Key: `RECOMMENDATION_FEEDBACK_KEY` (string, JSON serialized)

### Prompt Adjustment
- On next recommendation generation, append feedback history to prompt
- "User previously liked recommendations about X, disliked recommendations about Y"
- Keep it concise — last 5-10 feedback entries max

## 7. Architecture Decisions

### New Files Needed
1. `RecommendationEngine.kt` — Gemini prompt construction, API calls, fallback logic
2. `RecommendationViewModel.kt` — UI state for recommendations, feedback handling

### Files to Modify
1. `AppCategoryRepository.kt` — Add AI categorization methods, rate limit timestamp, feedback storage
2. `OverlayService.kt` — Enhanced haptic patterns, persist bubble position
3. `MindfulBubble.kt` — Updated haptic trigger based on alert type
4. `InterventionManager.kt` — Extend `InterventionState` with alert type enum
5. `HomeScreen.kt` or new `RecommendationCard.kt` — Recommendation UI with feedback

### Dependencies
- No new dependencies needed — Gemini SDK already in project
- `VibrationEffect.createWaveform()` is in `android.os` (already imported)

## 8. Risk Assessment

| Risk | Mitigation |
|------|------------|
| Gemini API cost | Rate-limit to 1 categorization batch per onboarding + 1 recommendation per 30min |
| API downtime | Local fallback heuristics for both categorization and recommendations |
| Poor categorization accuracy | User overrides stored locally, system prompt includes clear category definitions |
| Haptic fatigue | Different patterns per alert type, respect system haptic settings |
| Prompt injection | System instruction constrains output format, validate responses before storing |

---

## Validation Architecture

### Categorization Validation
- Verify: App categorized by Gemini returns one of 3 valid categories
- Verify: Fallback heuristics cover top 50 most common apps
- Verify: User override persists across app restarts

### Recommendation Validation
- Verify: Rate limiting prevents recommendations more frequent than 30min
- Verify: Fallback returns valid suggestion when API fails
- Verify: Feedback persists and influences next recommendation prompt

### Haptic Validation
- Verify: Different vibration patterns for different alert types
- Verify: Bubble position persists across service restarts

---

*Research complete: 2026-04-03*
