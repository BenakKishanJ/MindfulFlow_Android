# Phase 03: AI Enhancement & Haptics - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-04-03
**Phase:** 03-ai-enhancement-haptics
**Areas discussed:** AI App Categorization

---

## AI App Categorization

| Option | Description | Selected |
|--------|-------------|----------|
| Gemini primary + local fallback | Use Gemini API to categorize apps, fall back to local heuristics when API unavailable | ✓ |
| Local heuristics only | Only use package name patterns, no API calls | |
| Something else | Different approach | |

**User's choice:** Gemini primary + local fallback

| Option | Description | Selected |
|--------|-------------|----------|
| Score-based confidence | Gemini returns 0-1 score, apps below 0.7 flagged for review | |
| No confidence | All categorizations treated equally | ✓ |
| Something else | Different approach | |

**User's choice:** No confidence scoring

| Option | Description | Selected |
|--------|-------------|----------|
| Overrides persist and influence future | User overrides saved locally and used to improve future categorization | |
| Local-only overrides | Overrides don't influence AI categorization | ✓ |

**User's choice:** Local-only overrides — don't influence AI

---

## Agent's Discretion

- Gemini prompt engineering (exact prompt structure)
- Local heuristic fallback algorithm
- Vibration waveform patterns for different alert types
- Recommendation card layout and visual design
- Rate limiting implementation details
- Recommendation feedback storage schema

## Deferred Ideas

- Adaptive thresholds that learn from user data (v2)
- Focus mode sessions (v2)
- Breathing exercises (v2)
- Donut/pie chart for category breakdown
