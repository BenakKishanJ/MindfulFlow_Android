# Phase 03: AI Enhancement & Haptics - Context

**Gathered:** 2026-04-03
**Status:** Ready for planning

<domain>
## Phase Boundary

This phase delivers: AI-powered app categorization with Gemini primary + local fallback, personalized recommendation engine with exercise suggestions, haptic nudges through enhanced overlay, and recommendation feedback (thumbs up/down).

The existing ChatViewModel and Gemini integration serve as the AI foundation. The InterventionManager and OverlayService are enhanced for haptic nudges.

</domain>

<decisions>
## Implementation Decisions

### AI App Categorization
- **D-01:** Gemini API is the primary categorization engine — send app name + package name to Gemini, get back category (productive/distraction/utility)
- **D-02:** Local fallback heuristics when Gemini API is unavailable (package name pattern matching, hardcoded lists of common apps)
- **D-03:** No confidence scoring — all categorizations treated equally
- **D-04:** User overrides are local-only (DataStore), don't influence AI categorization or future requests
- **D-05:** Categorization happens on-demand when user opens onboarding categorization review or when new apps are detected

### AI Recommendation Engine
- **D-06:** Use Gemini 2.5 Flash for personalized recommendations
- **D-07:** Feed user data into prompts: daily screen time, blink rate trends, exercise history, current app category
- **D-08:** Rate-limited: max 1 recommendation per session (not every screen open)
- **D-09:** Graceful degradation: local heuristic suggestions when Gemini API is unavailable (generic tips based on screen time thresholds)
- **D-10:** Exercise suggestions pull from existing exercises page content (ExercisesScreen.kt has video exercises)

### Haptic Nudges
- **D-11:** Overlay already triggers haptic + visual nudge on threshold exceeded (from Phase 1)
- **D-12:** Enhance: different vibration patterns for different alert types (threshold exceeded vs eye break reminder vs daily summary)
- **D-13:** Use `VibrationEffect.createWaveform()` for pattern-based haptics (distinct from the existing one-shot)

### Recommendation Feedback
- **D-14:** Thumbs up/down UI on recommendation cards (composable with icon buttons)
- **D-15:** Feedback stored in DataStore locally (no Firestore sync for v1)
- **D-16:** Feedback used to adjust future recommendation prompts (positive feedback → similar suggestions, negative → different angle)

### Agent's Discretion
- **D-17:** Gemini prompt engineering — planner decides exact prompt structure for categorization and recommendations
- **D-18:** Local heuristic fallback algorithm — planner decides pattern matching approach
- **D-19:** Vibration waveform patterns — planner decides timing and amplitude values
- **D-20:** Recommendation card layout — planner decides visual design

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Project Context
- `.planning/PROJECT.md` — Full project vision, constraints, key decisions
- `.planning/ROADMAP.md` — Phase 3 goal, requirements, success criteria
- `.planning/REQUIREMENTS.md` — 10 v1 requirements for this phase (CATEGOR-01/03/04, OVERLAY-03/04, AI-01/02/03/04/05)
- `.planning/phases/02-analytics-charts/02-CONTEXT.md` — Prior phase decisions (analytics data, Vico)

### Existing Code
- `app/src/main/java/com/example/mindfulflow/ui/screens/ChatViewModel.kt` — Existing Gemini integration (GenerativeModel setup, chat history)
- `app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt` — Existing categorization persistence (DataStore + Firestore)
- `app/src/main/java/com/example/mindfulflow/InterventionManager.kt` — Global state singleton, already used by overlay
- `app/src/main/java/com/example/mindfulflow/services/OverlayService.kt` — Existing overlay with haptic nudge
- `app/src/main/java/com/example/mindfulflow/ui/components/MindfulBubble.kt` — Existing bubble overlay
- `app/src/main/java/com/example/mindfulflow/ui/screens/ExercisesScreen.kt` — Existing exercise videos (source for AI suggestions)
- `app/src/main/java/com/example/mindfulflow/ui/screens/ExerciseViewModel.kt` — Exercise data loading

### Build Configuration
- `app/build.gradle.kts` — Gemini SDK dependency, BuildConfig.GEMINI_API_KEY
- `gradle/libs.versions.toml` — google-generativeai version

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `ChatViewModel` — Gemini GenerativeModel setup pattern (model creation, sendMessage, chat history)
- `AppCategoryRepository` — DataStore persistence for categories, pattern for storing feedback
- `InterventionManager` — Singleton for global state (can be extended for haptic patterns)
- `OverlayService` — Existing haptic nudge implementation
- `ExercisesScreen` / `ExerciseViewModel` — Exercise data available for AI to reference

### Established Patterns
- GenerativeModel with systemInstruction for Gemini prompts
- DataStore for local persistence
- StateFlow + collectAsState() for reactive UI
- Manual DI (no Hilt/Koin)
- 12-16dp rounded corners, green/neutral palette

### Integration Points
- `ChatViewModel.kt` — Reference pattern for Gemini API usage
- `AppCategoryRepository.kt` — Add categorization methods
- `OverlayService.kt` — Enhance haptic patterns
- New file: `RecommendationEngine.kt` — AI recommendation logic
- New file: `RecommendationViewModel.kt` — Recommendation UI state

</code_context>

<specifics>
## Specific Ideas

- Gemini categorization prompt should include app name and package name for context
- Local fallback: check against known package name prefixes (com.facebook, com.instagram, com.google.docs, etc.)
- Recommendation prompt should include user's actual data (screen time, blink rate, exercise history) for personalization
- Rate limiting: use a DataStore timestamp to track last recommendation time, only show new recommendation if >30 minutes since last
- Thumbs up/down should be non-intrusive (small icon buttons, not full-width cards)
- Feedback should adjust the Gemini prompt for next recommendation (append "user liked X" or "user disliked Y")

</specifics>

<deferred>
## Deferred Ideas

- Adaptive thresholds that learn from user data — v2
- Focus mode sessions — v2
- Breathing exercises — v2
- Donut/pie chart for category breakdown — Phase 3 could include, but defer if time-constrained

</deferred>

---

*Phase: 03-ai-enhancement-haptics*
*Context gathered: 2026-04-03*
