# Phase 17: Posture - Discussion Log

## Research Decisions

### Decision 1: Live Data Priority
**Option:** Wire live posture data vs. implement historical charts first  
**Decision:** Wire live data FIRST (17-01)  
**Reason:** User sees immediate value; historical data builds over time

### Decision 2: Firestore vs. DataStore for History
**Option:** Store history in DataStore vs. Firestore  
**Decision:** Firestore for user-accessible history, DataStore for device-specific  
**Reason:** Firestore enables cross-device sync AND weekly report aggregation

### Decision 3: Chart Library
**Option:** Use existing BentoLineChart with Vico vs. custom Canvas  
**Decision:** Use existing BentoLineChart (Vico already in libs.versions.toml)  
**Reason:** Avoid new dependencies; already wired in component library

### Decision 4: Real-Time Updates
**Option:** Poll InterventionManager vs. direct StateFlow observation  
**Decision:** Collect InterventionManager.state as StateFlow  
**Reason:** Already reactive; no polling needed

---

## Tradeoffs Documented

### Tradeoff 1: Hourly Snapshots
- **Saved:** Storage space, battery
- **Cost:** 15-second sampling resolution lost
- **Resolution:** Hourly is fine for daily trends; real-time shown via InterventionManager

### Tradeoff 2: Empty State Handling
- **Approach:** Show placeholder data when no history
- **Cost:** Perceived as unpopulated
- **Benefit:** Avoids confusing empty states for new users

---

## File Audit Findings

| File | Status | Notes |
|------|--------|-------|
| PostureDetector.kt | ✅ Complete | Euler angle extraction |
| MergedCameraAnalyzer.kt | ✅ Complete | Combined detection |
| PostureFusionEngine.kt | ✅ Complete | Sensor fusion, IPD tracking |
| PostureScreen.kt | ⚠️ Incomplete | Hardcoded placeholders |
| PostureViewModel.kt | ✅ Complete | Settings/calibration |
| PostureSettingsScreen.kt | ✅ Complete | Full settings UI |
| ContextEngineService.kt | ✅ Complete | Alert logic |
| ImuTiltSensor.kt | ✅ Complete | IMU tilt |

---

## Open Questions

1. **Slouch count storage:** Should we save total vs. today's only?
   - Recommendation: Today's only in DataStore, historical in Firestore aggregates

2. **Calibration UX:** When to prompt calibration?
   - Recommendation: On first posture toggle (already in PostureSettingsScreen)

3. **Weekly report data:** How often to generate?
   - Recommendation: Weekly (existing WeeklyPostureReportWorker)

---

## Next Steps After Phase 17

1. Posture alerts: Already implemented in ContextEngineService
2. Weekly AI report: Already implemented in WeeklyPostureReportWorker
3. Future: Real-time chart animations, streak tracking