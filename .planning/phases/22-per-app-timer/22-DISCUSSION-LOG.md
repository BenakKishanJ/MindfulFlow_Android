# Phase 22: Per-App Timer - Discussion Log

> **Audit trail only.** Decisions captured in CONTEXT.md.

**Date:** 2026-04-11
**Phase:** 22-per-app-timer
**Areas discussed:** App classification fix, per-app timer, Matrix trigger logic

---

## Issues Identified

| Issue | Root Cause | Status |
|-------|-----------|--------|
| getCategory() returns UTILITY | Doesn't use fallback map | **BUG to fix** |
| Combined time tracked | No per-app tracking | **BUG to fix** |
| Matrix triggers on combined | Wrong variable checked | **BUG to fix** |

**User's choice:** Create new Phase 22 for these fixes

---

## Solutions Discussed (CORRECTED)

### Real-Time Tracking (CORRECTED)
- **Problem:** UsageStats only updates on app switch
- **Solution:** Poll UsageStatsManager every 5-10 seconds
- Aggregate ALL distraction app time from UsageStats
- This gives REAL-TIME total distraction time

### App Classification Fix
- Use KNOWN_APP_CATEGORIES map as fallback
- Ensure all apps categorize to DIST/PROD/UTILITY

### Matrix Trigger
- Check aggregated distraction time (from UsageStats) >= threshold
- NOT combined cumulative time

---

## Next

**Phase 22** ready for planning. Run `/gsd-plan-phase 22`

---
*Phase: 22-per-app-timer*
*Discussion: 2026-04-11*