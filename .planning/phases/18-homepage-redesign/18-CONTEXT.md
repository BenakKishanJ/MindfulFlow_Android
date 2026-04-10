# Phase 18: Homepage Redesign

## Phase Description

Redesign the HomeScreen with the V3.0 "Digital Precision & Adaptive Wellness" color palette to create a more engaging, visually cohesive experience. The redesign includes a bento-style layout with key metrics, daily summary (screen time, blink rate, posture), and quick actions for starting tracking and accessing AI chat.

## Goals

1. **V3.0 Palette Integration** — Apply the new color scheme (Canvas, Black, Cerulean, FrozenWater, TeaGreen, WillowGreen) throughout the homepage
2. **Daily Summary Display** — Show screen time, blink rate, and posture metrics prominently
3. **Quick Actions** — Add buttons for starting tracking and opening AI chat
4. **Bento-Style Layout** — Implement a grid-based card layout for key metrics

## Requirements

- Apply V3.0 color palette (defined in Color.kt) to all cards and components
- Display daily summary metrics: screen time, blink rate, posture status
- Add quick action buttons: "Start Tracking" and "Chat with AI"
- Use BentoCard/BentoGrid components for metric display
- Maintain navigation to other screens (Screen Time, Eye Health, Posture, Exercises)
- Keep existing permission and tracking status checks

## Constraints

- Keep existing HomeViewModel, ScreenTimeViewModel, ProfileViewModel data sources
- Do not change navigation routes
- Maintain permission checking logic
- Use existing UI components (StatCard, QuickLinkCard, BentoCard) where applicable

## Out of Scope

- Adding new data sources or backends
- Creating new ViewModels
- Modifying other screens
- Adding animations (handled in other phases)