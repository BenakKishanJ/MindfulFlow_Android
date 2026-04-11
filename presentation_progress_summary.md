# Summary of Progress: Design, Experiments, Results

## Design Approach

We adopted a clean, minimalist design philosophy inspired by Headspace and Apple Health, leveraging **Material 3** components and **Jetpack Compose** in a single-activity architecture. This approach enabled us to build a modern, responsive UI while maintaining codebase simplicity and consistency across all screens.

---

## Key Experiments & Approaches

### 1. EAR-Based Blink Detection
Implemented Eye Aspect Ratio (EAR) calculation using Google ML Kit Face Mesh to detect blinks in real-time through the front camera. This became our primary metric for monitoring eye health and detecting potential digital eye strain.

### 2. IPD-Based Forward Head Posture Detection
Explored using Inter-Pupillary Distance (IPD) variations combined with facial landmark positioning to detect forward head posture—a common indicator of tech neck and neck strain.

### 3. Sensor Fusion for Posture Tracking
Combined accelerometer and gyroscope data (IMU) with camera-based facial analysis to create a hybrid posture detection system. This approach improved accuracy by cross-referencing sensor data with visual cues.

### 4. Matrix Intervention Overlay Design
Designed a floating "MindfulBubble" overlay using `SYSTEM_ALERT_WINDOW` permission, allowing non-intrusive, contextual wellness interventions that appear as a dismissible mini-app floating over other applications.

### 5. AI Personality "Magnus" Prompt Engineering
Crafted a dedicated prompt system for the Gemini-powered chatbot that embodies a calming, supportive wellness coach personality—designed to provide contextual guidance during intervention moments.

---

## Results Achieved

### Implemented Features
- ✅ **Real-time screen time monitoring** — Tracking app usage categories with persistent foreground service
- ✅ **Blink rate detection** — Functional EAR-based eye tracking via camera
- ✅ **Posture tracking with sensor fusion** — Combined IMU + camera for posture analysis
- ✅ **AI chatbot operational** — Gemini-powered conversational assistant with wellness focus
- ✅ **Overlay bubble with interventions** — Matrix-style floating UI for mindful breaks

### Complete Screen Implementation
All 8 screens built and functional:
- **Home** — Dashboard overview
- **ScreenTime** — Usage analytics
- **EyeHealth** — Blink rate monitoring
- **Posture** — Posture tracking dashboard
- **Chatbot** — AI wellness assistant
- **Exercises** — Guided wellness activities
- **Profile** — User settings & preferences
- **Insights** — Analytics & trends

---

## Summary

The MindfulFlow app demonstrates a complete digital wellbeing ecosystem integrating real-time biometric monitoring, AI-powered coaching, and contextual interventions—all wrapped in a polished Material 3 interface. Core tracking features (screen time, eye health, posture) are operational, with the AI chatbot and overlay system providing the intervention layer that distinguishes this from standard wellness apps.