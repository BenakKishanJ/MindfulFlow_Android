# Testing Patterns

**Analysis Date:** 2026-03-27

## Test Framework

**Runner:**
- JUnit 4 -- `testImplementation(libs.junit)` in `app/build.gradle.kts:87`
- AndroidJUnit4 for instrumented tests -- `androidTestImplementation(libs.androidx.junit)` at `app/build.gradle.kts:88`

**Assertion Library:**
- `org.junit.Assert.*` -- standard JUnit assertions (`assertEquals`)
- No Truth, AssertJ, or Hamcrest detected

**Run Commands:**
```bash
./gradlew test              # Run all unit tests
./gradlew connectedAndroidTest  # Run instrumented tests on device
```

## Test File Organization

**Location:**
- Unit tests: `app/src/test/java/com/example/mindfulflow/`
- Instrumented tests: `app/src/androidTest/java/com/example/mindfulflow/`

**Naming:**
- Unit test classes: `*Test.kt` (e.g., `ExampleUnitTest.kt`)
- Instrumented test classes: `*Test.kt` (e.g., `ExampleInstrumentedTest.kt`)

**Structure:**
```
app/src/
├── test/java/com/example/mindfulflow/
│   └── ExampleUnitTest.kt            # Only 1 file - boilerplate only
└── androidTest/java/com/example/mindfulflow/
    └── ExampleInstrumentedTest.kt    # Only 1 file - boilerplate only
```

## Test Structure

**Current State: Default Android Studio boilerplate only**

Both test files are the auto-generated template from project creation. No custom tests have been written.

**Unit test pattern (`app/src/test/java/com/example/mindfulflow/ExampleUnitTest.kt`):**
```kotlin
package com.example.mindfulflow

import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }
}
```

**Instrumented test pattern (`app/src/androidTest/java/com/example/mindfulflow/ExampleInstrumentedTest.kt`):**
```kotlin
package com.example.mindfulflow

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.mindfulflow", appContext.packageName)
    }
}
```

## Test Dependencies Available

From `app/build.gradle.kts:87-93`:

**Unit test:**
- `junit` -- JUnit 4 test framework

**Instrumented test:**
- `androidx.junit` -- AndroidJUnit4 runner
- `androidx.espresso.core` -- Espresso for UI testing
- `androidx.compose.ui.test.junit4` -- Compose Testing for UI
- `androidx.compose.ui.test.manifest` (debug) -- Test manifest support

**Not installed (would be useful):**
- Mockito / MockK -- for mocking
- Robolectric -- for Android framework unit tests
- Turbine -- for Flow testing
- Hilt testing -- for DI test support

## Compose Testing Support

**Available but not used:**
- `androidx.compose.ui.test.junit4` is a dependency (`app/build.gradle.kts:91`)
- `androidx.compose.ui.test.manifest` is a debug dependency (`app/build.gradle.kts:93`)
- No Compose test rules or `@get:Rule val composeTestRule = createComposeRule()` detected
- No `@Test fun` with `composeTestRule.onNodeWithText()` patterns found

## Mocking/Faking Patterns

**No mocking framework installed.** No Mockito, MockK, or any mocking library in dependencies.

**Observable fake patterns in codebase (not in tests):**
- Firebase `getInstance()` is called statically -- would need mocking for unit tests
- `InterventionManager` is a Kotlin `object` (singleton) -- hard to mock without MockK object mocking
- `AppCategoryRepository` takes `Context` and `FirebaseFirestore` as constructor parameters -- DI-friendly for testing
- ViewModels use `AndroidViewModel(application)` -- requires Android context, harder to unit test

## Test Utilities and Helpers

**None detected.** No test utility files, test fixtures, factory methods, or shared test infrastructure exists.

## CI Test Configuration

**Not detected.** No CI configuration files found:
- No `.github/workflows/` directory
- No `Jenkinsfile`
- No `bitrise.yml`
- No `.circleci/` directory
- No `fastlane/` directory

Tests would run via `./gradlew test connectedAndroidTest` if CI were configured.

## Coverage Tools

**Not configured.** No coverage plugins or configurations:
- No JaCoCo plugin in `build.gradle.kts`
- No kover configuration
- No coverage reporting setup

## Test Naming Conventions

**Observed from boilerplate:**
- Test functions use snake_case: `addition_isCorrect()`, `useAppContext()`
- This follows JUnit convention but is different from production code's camelCase
- `@Test` annotation used (JUnit 4 style)

## Areas with Good Test Coverage

**None.** There are zero custom tests in the project. The entire codebase lacks test coverage.

## Areas Lacking Test Coverage (Critical Gaps)

**ViewModels (High Priority -- should have unit tests):**
- `AuthViewModel` (`app/src/main/java/com/example/mindfulflow/ui/screens/AuthViewModel.kt`) -- login, register, logout logic with Firebase callbacks
- `ChatViewModel` (`app/src/main/java/com/example/mindfulflow/ui/screens/ChatViewModel.kt`) -- Gemini API integration, message state management
- `ScreenTimeViewModel` (`app/src/main/java/com/example/mindfulflow/ui/screens/ScreenTimeViewModel.kt`) -- UsageStats querying, data aggregation
- `ProfileViewModel` (`app/src/main/java/com/example/mindfulflow/ui/screens/ProfileViewModel.kt`) -- Firestore CRUD, tracking toggle
- `ExerciseViewModel` (`app/src/main/java/com/example/mindfulflow/ui/screens/ExerciseViewModel.kt`) -- exercise completion logic

**Repositories (High Priority):**
- `AppCategoryRepository` (`app/src/main/java/com/example/mindfulflow/repository/AppCategoryRepository.kt`) -- DataStore + Firestore sync, category CRUD

**Utilities (Medium Priority):**
- `formatTime()` in `HomeScreen.kt:489-493`
- `checkUsageStatsPermission()` in `ProfileScreen.kt:336-345`
- `checkOverlayPermission()` in `ProfileScreen.kt:347-349`
- `checkCameraPermission()` in `ProfileScreen.kt:351-356`

**State Management (Medium Priority):**
- `InterventionManager` (`app/src/main/java/com/example/mindfulflow/InterventionManager.kt`) -- singleton state updates

**ML/Camera (Lower Priority -- requires Robolectric or instrumented tests):**
- `BlinkAnalyzer` (`app/src/main/java/com/example/mindfulflow/ui/screens/BlinkAnalyzer.kt`) -- EAR calculation, blink detection logic
- `ContextEngineService` (`app/src/main/java/com/example/mindfulflow/services/ContextEngineService.kt`) -- tracking loop, distraction timer

**UI Tests (Not started):**
- No Compose UI tests for any screen
- `androidx.compose.ui.test.junit4` is available but unused
- Screens to test: AuthScreen, HomeScreen, ProfileScreen, ChatbotScreen, InsightsScreen, ExercisesScreen

## Why Tests Are Missing

Based on codebase analysis:
1. **Early development stage** -- 14 commits, features added incrementally
2. **No DI framework** -- Firebase and system services instantiated directly, making unit testing harder
3. **AndroidViewModel usage** -- ViewModels require `Application` context, not easily unit testable
4. **Firebase callbacks** -- Async Firebase API is hard to test without abstraction layers
5. **No test infrastructure** -- No mocking library, test runners, or shared utilities established

## Recommendations for Test Strategy

**Immediate (establish infrastructure):**
1. Add MockK as `testImplementation` for mocking Firebase and Android framework
2. Add Turbine for Flow testing
3. Extract `formatTime()`, permission checks to standalone utility functions for easy unit testing
4. Write unit tests for `ExerciseViewModel` (simplest, no external dependencies)

**Short-term (ViewModel tests):**
1. Create abstraction layer (interface) for Firebase Auth and Firestore to enable mocking
2. Refactor ViewModels to accept dependencies via constructor for testability
3. Write unit tests for `AuthViewModel`, `ChatViewModel`, `ScreenTimeViewModel`

**Medium-term (UI tests):**
1. Create Compose test rule in shared test infrastructure
2. Write Compose UI tests for critical flows: auth, navigation, profile editing
3. Add Robolectric for instrumented tests without emulator

---

*Testing analysis: 2026-03-27*
