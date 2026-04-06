# Technology Stack: v3.0 Neo-Minimalist UI Redesign

**Project:** MindfulFlow
**Researched:** 2026-04-04

## Recommended Stack

### Core UI & Theming
| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| Material 3 (`darkColorScheme`) | BOM 2025.07.00 | Custom Neo-Minimalist palette | Built-in M3 theming supports full custom palettes. Map Chocolate Plum to `surface`/`background`, Dodger Blue to `primary`, Lime Cream to `tertiary`, etc. |
| Compose Typography | BOM 2025.07.00 | High-contrast type scale | Override `MaterialTheme.typography` with custom `TextStyle` weights, letter-spacing, and color mappings. |
| Compose Shapes | BOM 2025.07.00 | 24dp rounded corners | `CornerSize(24.dp)` applied globally via `Shapes` object. |

### Layout & Navigation
| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| `LazyVerticalGrid` + `GridItemSpan` | Foundation 1.10.5 | Bento Grid layouts | Native Compose primitive. Supports fixed/adaptive columns, spanning headers, and nested cards without external deps. |
| Custom `Scaffold` wrapper | BOM 2025.07.00 | Persistent FAB across tabs | `NavigationSuiteScaffold` lacks native FAB support (Google Issue #353144478). A root `Scaffold` with `floatingActionButton` parameter wrapping the `NavHost` solves this cleanly. |
| `Modifier.verticalScroll` | Foundation 1.10.5 | Scrollable screens | Built-in Compose modifier. Apply to `Column` roots on all content screens. |

### Illustrations & Textures
| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| Lottie Compose | 6.6.4 | Hand-drawn vector illustrations | Already in `libs.versions.toml`. Industry standard for lightweight, scalable, designer-exportable vector animations. Perfect for onboarding, empty states, encouragement moments. |
| Compose `Canvas` + `ImageShader` | BOM 2025.07.00 | Charcoal-grain texture overlay | Use a small repeating noise PNG with `ImageShader` and `BlendMode.Overlay` applied via `Modifier.drawWithContent`. Zero dependency, GPU-accelerated. |

### Charts (Restyling)
| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| Vico `ProvideVicoTheme` | 3.0.3 | Chart color theming | Already wired. Wrap charts in `ProvideVicoTheme` with custom `VicoTheme` instance mapping to the new palette. No new chart library needed. |

## Alternatives Considered

| Category | Recommended | Alternative | Why Not |
|----------|-------------|-------------|---------|
| Illustrations | Lottie (vector JSON) | PNG/SVG assets | PNGs don't scale cleanly across densities; SVGs require manual parsing. Lottie is designer-friendly, supports subtle motion, and is already in the stack. |
| Grid Layouts | `LazyVerticalGrid` | `LazyVerticalStaggeredGrid` | StaggeredGrid is for Pinterest-style variable-height feeds. Bento grids require controlled spanning (`GridItemSpan`), which `LazyVerticalGrid` provides natively. |
| Persistent FAB | Custom `Scaffold` wrapper | `NavigationSuiteScaffold` | `NavigationSuiteScaffold` explicitly lacks FAB parameters (open Google Issue #353144478). Custom wrapper is the only production-ready pattern. |
| Grain Texture | `ImageShader` + PNG | Compose `NoiseShader` (experimental) | `NoiseShader` is still experimental/unstable across Compose versions. A tiny 64x64 noise PNG is more reliable and performs identically. |

## Integration Points

### 1. Theme.kt — Neo-Minimalist Color Scheme
```kotlin
val ChocolatePlum = Color(0xFF554348)
val LavenderVeil = Color(0xFFE5E1EE)
val DodgerBlue = Color(0xFF90BEDE)
val MutedTeal = Color(0xFFA5B452)
val LimeCream = Color(0xFFC8D96F)

private val DarkColorScheme = darkColorScheme(
    primary = DodgerBlue,
    onPrimary = ChocolatePlum,
    secondary = LavenderVeil,
    onSecondary = ChocolatePlum,
    tertiary = LimeCream,
    onTertiary = ChocolatePlum,
    background = ChocolatePlum,
    surface = ChocolatePlum,
    onSurface = LavenderVeil,
    surfaceVariant = MutedTeal,
    onSurfaceVariant = ChocolatePlum,
)
```

### 2. MainActivity.kt — Persistent FAB Pattern
```kotlin
Scaffold(
    bottomBar = { MindfulBottomBar(...) },
    floatingActionButton = {
        FloatingActionButton(
            onClick = { navController.navigate(Screen.Chatbot.route) },
            containerColor = LimeCream,
            contentColor = ChocolatePlum
        ) {
            Icon(Icons.Default.SmartToy, contentDescription = "AI Coach")
        }
    }
) { padding ->
    NavHost(
        modifier = Modifier.padding(padding),
        navController = navController,
        startDestination = Screen.Home.route
    ) { ... }
}
```

### 3. Bento Grid Component
```kotlin
@Composable
fun BentoGrid(modifier: Modifier = Modifier, content: LazyGridScope.() -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier,
        content = content
    )
}

// Usage:
BentoGrid {
    item(span = { GridItemSpan(maxLineSpan) }) { GreetingCard() }
    item { ScreenTimeCard() }
    item { EyeHealthCard() }
    item { PostureCard() }
    item { QuickActionCard() }
}
```

### 4. Grain Texture Overlay
```kotlin
@Composable
fun GrainOverlay(modifier: Modifier = Modifier) {
    val noisePainter = painterResource(R.drawable.noise_texture_64x64)
    Box(modifier = modifier
        .matchParentSize()
        .drawWithContent {
            drawContent()
            drawRect(
                brush = ImageBrush(noisePainter.imageShader, tileMode = TileMode.Repeated),
                alpha = 0.08f,
                blendMode = BlendMode.Overlay
            )
        }
    )
}
```

### 5. Vico Chart Restyling
```kotlin
ProvideVicoTheme(
    VicoTheme(
        columnCartesianLayerColors = listOf(DodgerBlue, LimeCream),
        lineCartesianLayerColors = listOf(DodgerBlue, LimeCream),
        textColor = LavenderVeil,
        backgroundColor = ChocolatePlum
    )
) {
    CartesianChartHost(chart = rememberBarChart(...), ...)
}
```

## Dependencies to Add

**None.** All required libraries are already present in `libs.versions.toml`:
- `lottie-compose` v6.6.4 (already defined, ensure wired in `app/build.gradle.kts`)
- `vico-compose` / `vico-compose-m3` v3.0.3 (already defined)
- `compose-foundation` 1.10.5 (already defined)
- `material3-adaptive-navigation-suite` (already defined)

## Dependencies to NOT Add

| Library | Reason |
|---------|--------|
| Hilt / Koin | Project conventions use manual DI. Adding a framework for a UI redesign is scope creep. |
| Coil / Landscapist | Illustrations are Lottie (vector), not network images. No image loading needed. |
| Accompanist libraries | All features (system UI, permissions, pager) are now in official Compose. |
| Third-party grid libs | Compose `LazyVerticalGrid` + `GridItemSpan` handles bento layouts natively. |
| New chart library | Vico 3.0.3 is already wired and supports full theming via `ProvideVicoTheme`. |

## Sources

- [Material 3 ColorScheme API](https://developer.android.com/reference/kotlin/androidx/compose/material3/ColorScheme) — HIGH
- [NavigationSuiteScaffold FAB limitation (Google Issue #353144478)](https://issuetracker.google.com/issues/353144478) — HIGH
- [StackOverflow: NavigationSuiteScaffold + FAB workaround](https://stackoverflow.com/questions/79160002) — MEDIUM
- [Vico Theming Guide](https://guide.vico.patrykandpatrick.com/compose/common/vicotheme) — HIGH
- [Lottie Compose GitHub](https://github.com/airbnb/lottie-android) — HIGH
- [Compose Canvas & Drawing API](https://developer.android.com/develop/ui/compose/graphics/draw/brush) — HIGH
