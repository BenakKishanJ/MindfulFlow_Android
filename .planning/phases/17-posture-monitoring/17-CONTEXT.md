# Phase 17: Posture - Context

## Decisions (LOCKED)

1. **Posture detection infrastructure is COMPLETE** — do NOT rebuild detection logic
2. **Use existing BentoLineChart** — Vico already in dependencies
3. **Store history in Firestore** — existing pattern via AppCategoryRepository
4. **Observe InterventionManager.state** — real-time data source

## the agent's Discretion (OPEN)

1. **Exact snapshot frequency:** Hourly is safe, consider 30min after testing
2. **Chart visualization:** Use BentoLineChart or explore alternatives
3. **Exercise deep links:** Use existing exercise IDs or create posture-specific ones
4. **Empty state content:** Message can be refined

## Deferred (OUT OF SCOPE)

1. **Real-time streaming to bubble:** Already shows status correctly
2. **Cross-device sync:** Future consideration
3. **Posture streak gamification:** Phase after stability established