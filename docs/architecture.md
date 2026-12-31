# Architecture

Android: Kotlin, Jetpack Compose, Android Gradle Plugin, JDK 17. Portrait immersive activity with edge-to-edge insets and Arabic RTL / English LTR.

## Modules
- app: Activity, Compose UI, localization and settings
- avatar: Filament surface lifecycle, camera, animation controller and quality profiles
- core: assistant state machine and audio interfaces
- terminal: future isolated execution bridge with explicit user approval

## Rendering
Filament Android with glTF 2.0 GLB, IBL and directional key light, cyan rim lighting. Balanced target 30 FPS, high target 60 where supported. Adaptive render scale and animation throttling.

## Accessibility
Dynamic type, reduced motion, captions, screen reader semantics, adjustable speech speed and contrast.
