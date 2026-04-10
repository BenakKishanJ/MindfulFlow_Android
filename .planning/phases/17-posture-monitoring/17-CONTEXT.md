# Phase 17: Posture - Context

**Status:** Context updated based on code review

## Decisions (LOCKED)

1. **Posture detection infrastructure is COMPLETE** — do NOT rebuild detection logic
2. **Use existing BentoLineChart** — Vico already in dependencies
3. **Store history in Firestore** — existing pattern via AppCategoryRepository
4. **Observe InterventionManager.state** — real-time data source

## Critical Fixes Required

### Calibration - Must Work Properly
- **PostureScreen line 260:** Currently shows toast but doesn't trigger calibration
- **Fix:** Wire to PostureViewModel.calibrationState OR navigate to CalibrationScreen
- **PostureFusionEngine** has proper 5-second baseline capture — wire it up

### Data Wiring - Replace Hardcoded Values
- **PostureScreen lines 70-74:** Replace hardcoded placeholders with live data:
  - `postureStatus` → observe `InterventionManager.state.postureStatus`
  - `postureScore` → calculate from status (GOOD=100, FAIR=60, POOR=30, UNKNOWN=0)
  - `slouchCount` → fetch from `AppCategoryRepository.getSlouchCountToday()`
  - `isCalibrated` → fetch from `AppCategoryRepository.isCalibrationCompleted()`
  - `postureTrend` → fetch from PostureHistoryRepository (after plan 17-02/17-03)

### Original Stats to Display
- Current Euler angle (degrees from baseline)
- Calibration baseline value
- Time since last posture check
- Confidence score (from PostureFusionEngine)

## the agent's Discretion (OPEN)

1. **Exact snapshot frequency:** Hourly is safe, consider 30min after testing
2. **Chart visualization:** Use BentoLineChart or explore alternatives
3. **Exercise deep links:** Use existing exercise IDs or create posture-specific ones
4. **Empty state content:** Message can be refined

## Deferred (OUT OF SCOPE)

1. **Real-time streaming to bubble:** Already shows status correctly
2. **Cross-device sync:** Future consideration
3. **Posture streak gamification:** Phase after stability established