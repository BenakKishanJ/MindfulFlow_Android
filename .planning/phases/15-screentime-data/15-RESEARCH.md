# Phase 15: ScreenTime Data Integration - Research

**Researched:** 2026-04-10
**Domain:** Android UsageStats API, Jetpack Compose StateFlow integration
**Confidence:** HIGH

## Summary

The ScreenTimeScreen currently displays hardcoded placeholder data (263 min, 38%, "Instagram"). The ScreenTimeViewModel already fetches real usage data from Android's UsageStatsManager API and exposes it via StateFlows. This phase involves wiring the screen to use this real data.

**Primary recommendation:** Connect ScreenTimeScreen to ScreenTimeViewModel usageData StateFlow, add time span selector UI, and compute aggregated statistics from real data instead of hardcoded values.

## Current State Analysis

### ScreenTimeScreen (Hardcoded Placeholders)
| Location | Hardcoded Value | Should Display |
|----------|-----------------|-----------------|
| Line 140 | `totalMinutes = 263` | Real total from ViewModel |
| Line 151 | `"38%"` | Computed from usageData |
| Line 158 | `"45%"` | Computed from usageData |
| Line 173 | `"Instagram", "1h 12m"` | Top distraction app from usageData |
| Lines 296-298 | Hardcoded bar chart | Real 7-day data from ViewModel |

### ScreenTimeViewModel (Already Implemented)
- `usageData: StateFlow<List<AppUsageData>>` - Real app usage list
- `selectedTimeSpan: StateFlow<TimeSpan>` - Current selection (TODAY/WEEK/MONTH)
- `setTimeSpan(TimeSpan)` - Public function to change time span
- Categories already mapped via Android's `ApplicationInfo.category`

### AppCategoryRepository (Available for Enhancement)
- `CATEGORY_DISTRACTION`, `CATEGORY_PRODUCTIVITY`, `CATEGORY_UTILITY` constants
- `getCategoryFlow(packageName)` - Per-app category lookup
- `getAllCategories()` - All categories as map

## Standard Stack

### Core (Already in Project)
| Library | Version | Purpose |
|---------|---------|---------|
| Android UsageStatsManager | System API | Query app usage data |
| Jetpack Compose StateFlow | BOM 2025.07.00 | Reactive data binding |
| Kotlin Coroutines | 1.9.0 | Background data loading |

### What's Already Wired
- ScreenTimeViewModel fetches real data from UsageStatsManager
- TimeSpan enum defined with TODAY, WEEK, MONTH
- setTimeSpan() function updates state and reloads data

## Architecture Patterns

### Data Flow (What Needs to be Wired)
```
ScreenTimeViewModel.usageData → ScreenTimeScreen.collectAsState()
                                        ↓
                              Calculate totalMinutes, percentages, top apps
                                        ↓
                              Display in UI components
```

### Pattern: ViewModel State Consumption
```kotlin
// ScreenTimeScreen.kt needs:
val screenTimeViewModel: ScreenTimeViewModel = viewModel()
val usageData by screenTimeViewModel.usageData.collectAsState()
val selectedTimeSpan by screenTimeViewModel.selectedTimeSpan.collectAsState()

// Time span selector calls:
screenTimeViewModel.setTimeSpan(TimeSpan.TODAY)
```

### Pattern: Aggregation from Raw Data
```kotlin
// Calculate totals from usageData
val totalMinutes = usageData.sumOf { it.timeInForegroundMs } / 60_000
val distractionApps = usageData.filter { it.category in distractionCategories }
val distractionPercent = (distractionApps.sumOf { it.timeInForegroundMs } * 100 / totalMs).toInt()
val topDistraction = distractionApps.maxByOrNull { it.timeInForegroundMs }
```

## Don't Hand-Roll

| Problem | Don't Build | Use Instead |
|---------|-------------|-------------|
| Usage data fetching | Custom UsageStats implementation | ScreenTimeViewModel.loadUsageData() |
| Time span calculation | Manual date math | Calendar-based logic already in ViewModel |
| App icon loading | Custom async loading | packageManager.getApplicationIcon() already in ViewModel |

## Common Pitfalls

### Pitfall 1: ViewModel Not Passed to Screen
**What goes wrong:** Screen shows placeholder data because ViewModel isn't instantiated
**Why it happens:** `ScreenTimeScreen()` called without `viewModel()` parameter in MainActivity
**How to avoid:** Pass `ScreenTimeViewModel()` in MainActivity composable call
**Warning signs:** Hardcoded values still display after changes

### Pitfall 2: Missing Permission Check
**What goes wrong:** UsageStats returns empty data
**Why it happens:** PACKAGE_USAGE_STATS permission not granted
**How to avoid:** Check `usageStatsManager.hasPermission()` before querying, show permission request UI
**Warning signs:** Empty usageData list despite tracking being enabled

### Pitfall 3: Time Span Not Persisted
**What goes wrong:** Selected time span resets on screen re-entry
**Why it happens:** ViewModel recreated on navigation, state not saved
**How to avoid:** Default TimeSpan.TODAY in init block handles this correctly (already implemented)

### Pitfall 4: Category Mismatch Between ViewModel and Repository
**What goes wrong:** "Social" from ViewModel doesn't match "DISTRACTION" from Repository
**Why it happens:** ViewModel uses Android categories, Repository uses custom categories
**How to avoid:** Map Android categories to Repository categories OR use Repository for display

## Code Examples

### ViewModel Already Provides (No Changes Needed)
```kotlin
// ScreenTimeViewModel.kt lines 41-53
private val _selectedTimeSpan = MutableStateFlow(TimeSpan.TODAY)
val selectedTimeSpan: StateFlow<TimeSpan> = _selectedTimeSpan.asStateFlow()

fun setTimeSpan(timeSpan: TimeSpan) {
    _selectedTimeSpan.value = timeSpan
    loadUsageData(timeSpan)
}
```

### Screen Needs to Consume ViewModel
```kotlin
// Required change in ScreenTimeScreen.kt
fun ScreenTimeScreen(
    screenTimeViewModel: ScreenTimeViewModel = viewModel(),  // ADD THIS
    profileViewModel: ProfileViewModel = viewModel()
) {
    val usageData by screenTimeViewModel.usageData.collectAsState()
    val selectedTimeSpan by screenTimeViewModel.selectedTimeSpan.collectAsState()
    
    // Calculate aggregates from usageData
    val totalMinutes = usageData.sumOf { it.timeInForegroundMs } / 60_000
    
    // Pass to existing components
    ScreenTimeTotalCard(totalMinutes = totalMinutes)
}
```

### Time Span Selector UI
```kotlin
// New component to add
@Composable
private fun TimeSpanSelector(
    selected: TimeSpan,
    onSelect: (TimeSpan) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        TimeSpan.entries.forEach { span ->
            FilterChip(
                selected = span == selected,
                onClick = { onSelect(span) },
                label = { Text(span.name.lowercase().replaceFirstChar { it.uppercase() }) }
            )
        }
    }
}
```

## Environment Availability

| Dependency | Required By | Available | Version |
|------------|------------|-----------|---------|
| Android SDK | Compilation | ✓ | 36 |
| Kotlin 2.0.21 | Runtime | ✓ | 2.0.21 |
| Jetpack Compose BOM | UI | ✓ | 2025.07.00 |
| UsageStatsManager | Data fetching | ✓ | System API |

## Validation Architecture

### Test Framework
| Property | Value |
|----------|-------|
| Framework | Manual UI testing (no unit test framework detected) |
| Config file | None |
| Quick run command | `./gradlew assembleDebug` |

### Phase Requirements → Test Map
| Req ID | Behavior | Test Type | Manual Verification |
|--------|----------|-----------|---------------------|
| ST-01 | Display real total screen time | Manual | Check ScreenTimeTotalCard shows real data, not 263 |
| ST-02 | Display real percentages | Manual | Check stats show computed %, not 38%/45% |
| ST-03 | Time span selection works | Manual | Tap Week/Month, verify data changes |
| ST-04 | Top distraction app shows | Manual | Check TopDistractionAppCard shows real top app |

## Sources

### Primary (HIGH confidence)
- ScreenTimeViewModel.kt - Verified existing implementation
- AppCategoryRepository.kt - Verified category constants and methods
- Android Developer Documentation - UsageStatsManager API

### Secondary (MEDIUM confidence)
- Existing patterns from HomeScreen.kt which already uses ScreenTimeViewModel

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH - All dependencies already in project
- Architecture: HIGH - ViewModel already provides data, just needs wiring
- Pitfalls: MEDIUM - Need to verify permission handling works

**Research date:** 2026-04-10
**Valid until:** 90 days (Android APIs stable)