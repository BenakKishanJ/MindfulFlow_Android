# Phase 20: Chatbot Enhancement - Context

**Status:** Ready for planning

## Phase Overview
Enhance the AI chatbot with fullscreen UI, new FAB icon, and context-aware personalized recommendations.

## Domain
Fullscreen AI chatbot accessible from FAB that provides personalized wellness coaching using user data.

<decisions>

## Implementation Decisions

### Fullscreen Navigation
- **D-01:** Fullscreen modal - chatbot opens as a dedicated screen with back navigation

### FAB Icon
- **D-02:** Use `Icons.Default.Psychology` (Brain) as primary, fallback to `Icons.Default.Lightbulb`, then chat bubbles
- Current icon `Icons.AutoMirrored.Filled.Send` will be replaced

### User Data Integration
- **D-03:** On-demand data model - AI requests whatever data it needs for context
- **D-04:** Available data: current screen time, blink rate, posture status, app usage patterns
- Data provider functions created in ChatViewModel to fetch this data

### Recommendations
- **D-05:** Both exercises + usage tips - comprehensive recommendations
- AI can suggest eye exercises, posture exercises, and screen time reduction tips

### the agent's Discretion
- Exact navigation implementation (NavHost route vs modal route)
- How many data provider functions to implement
- Prompt engineering details for personalization

### Folded Todos
None - todos stayed outside phase scope.

</decisions>

<canonical_refs>

## Canonical References

**Downstream agents MUST read these before planning or implementing.**

- `app/src/main/java/com/example/mindfulflow/MainActivity.kt` — ChatFab composable, ChatSheetContent
- `app/src/main/java/com/example/mindfulflow/ui/screens/ChatbotScreen.kt` — Existing chatbot UI
- `app/src/main/java/com/example/mindfulflow/ui/screens/ChatViewModel.kt` — Gemini integration
- `.planning/phases/20-chatbot-enhancement/20-01-PLAN.md` — Existing plan (to be updated)

</canonical_refs>

<code_context>

## Existing Code Insights

### Reusable Assets
- `ChatFab` composable in MainActivity.kt (lines 290-302) - current FAB implementation
- `ChatSheetContent` composable in MainActivity.kt (lines 304-361) - current bottom sheet chatbot
- `ChatBubble` composable in ChatbotScreen.kt - message bubble component
- `Icons.Default.Psychology` - available in Material Icons Extended

### Established Patterns
- `FloatingActionButton` with `containerColor` and `contentColor` parameters
- Fullscreen navigation via NavHost in MainActivity
- StateFlow-based state management in ViewModels

### Integration Points
- FAB defined in MainActivity bottom nav scaffold
- ChatViewModel already has access to Gemini
- Navigation already has routes for all screens

</code_context>

<specifics>

## Specific Ideas

- FAB takes entire screen when clicked - proper screen with back button
- Brain icon (Psychology) for AI association - clean and recognizable
- AI requests user data on-demand rather than always including in prompts
- Comprehensive recommendations: exercises + tips

</specifics>

<deferred>

## Deferred Ideas

- Historical data (7-day averages) - deferred for complexity
- Screen-aware prompts (which screen user is on) - user prefers data-focused approach

</deferred>

---

*Phase: 20-chatbot-enhancement*
*Context gathered: 2026-04-11*