package com.example.mindfulflow.ui.theme

import androidx.compose.ui.graphics.Color

// "Digital Precision & Adaptive Wellness" palette
// 5 core colors + semantic category colors
// Light theme only — no dark theme colors

// Core palette (6 colors)
val Canvas = Color(0xFFF5F7F2)           // Screen background
val Black = Color(0xFF040403)            // onBackground, hero cards, chart containers, navbar
val Cerulean = Color(0xFF437F97)         // Primary CTA, progress bars, active nav, user chat bubbles
val FrozenWater = Color(0xFFD0F4EA)      // Eye health card BG, bot chat bubbles, icon tints
val TeaGreen = Color(0xFFE8FCC2)         // Screen time card BG, highlights, dividers
val WillowGreen = Color(0xFFB1CC74)      // Posture card BG, streak badges, chart bars

// Semantic/category colors
val DistractionRed = Color(0xFFE85D5D)   // Distraction category tint
val ProductivityTint = Cerulean          // Productivity category
val UtilityTint = WillowGreen            // Utility category
val Border = Color(0xFFE0E5DA)           // 1dp borders, card outlines

// Card label colors (text on colored card backgrounds)
val PostureGoodLabel = Color(0xFF2E4A10)     // Text on WillowGreen BG
val EyeHealthLabel = Color(0xFF1E5545)       // Text on FrozenWater BG
val ScreenTimeLabel = Color(0xFF4A6020)      // Text on TeaGreen BG
val PostureFairWarning = Color(0xFFFFA726)   // FAIR status color (traffic-light metaphor)
