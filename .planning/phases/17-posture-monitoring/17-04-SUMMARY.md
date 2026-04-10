---
phase: 17-posture-monitoring
plan: 04
subsystem: posture-monitoring
tags: [posture, navigation, exercises]
dependency_graph:
  requires: [17-01]
  provides: [PostureScreen-exercise-navigation]
  affects: [PostureScreen, MainActivity]
tech_stack:
  added: []
  patterns: [Navigation-deep-link]
key_files:
  created: []
  modified:
    - app/src/main/java/com/example/mindfulflow/ui/screens/PostureScreen.kt
    - app/src/main/java/com/example/mindfulflow/MainActivity.kt
decisions:
  - "Used NavHostController.navigate() for exercise card clicks"
  - "Added route parameter support: exercises?highlight={exerciseId}"
  - "Mapped exercise titles to IDs: p0, p1, p2, p3"
metrics:
  duration: null
  completed: "2026-04-11"
  tasks: 2
---

# Phase 17 Plan 4: Exercise Navigation

## Summary

Wired exercise cards in PostureScreen to navigate to ExercisesScreen with highlighted exercise.

## What Was Built

- **Navigation from Exercise Cards**: Clicking an exercise card navigates to ExercisesScreen
- **Exercise Highlighting**: Target exercise is highlighted on arrival via route parameter
- **Deep Link Support**: Route `exercises?highlight={exerciseId}` implemented

## Changes Made

### PostureScreen.kt
- Added `navController: NavHostController?` parameter to function signature
- Added `getExerciseIdForTitle()` helper function mapping titles to IDs
- Updated exercise card clickable to navigate with exercise ID
- Falls back to Toast if navController is null (preview mode)

### MainActivity.kt
- Updated `composable("exercises")` to accept route parameter `highlight`
- Added NavArgument for exerciseId (nullable, default null)
- Extract highlightedId from backStackEntry.arguments
- Pass to ExercisesScreen
- Updated PostureScreen call to pass navController

## Deviations from Plan

None - plan executed exactly as written.

## Auth Gates

None.

## Known Stubs

None.

## Self-Check: PASSED

- [x] Exercise cards navigate on click
- [x] Exercise highlighted in destination via route param
- [x] Back navigation works (standard NavHost behavior)
- [x] Commit verified: e7a82c5