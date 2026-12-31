# AISCRAFTY AI architecture

## Product scope
A portrait, immersive Android virtual companion with Arabic/English UI, a full-body female avatar, appearance controls, and voice interaction. The app does not execute operating-system commands and has no terminal or Termux integration.

## Android modules
- app: Activity, Compose UI, persistent preferences, localization and accessibility
- avatar: Filament rendering lifecycle, GLB asset loading, animation state controller and quality profiles
- audio (planned integration): microphone permission, speech recognition, text-to-speech, interruption handling and captions

## Avatar rendering
Filament with glTF 2.0 GLB, PBR materials, image-based lighting and directional/rim lighting. The current repository contains a renderer lifecycle scaffold; the production GLB, lighting rig and verified animation playback remain delivery requirements.

## Interaction
Touch rotation and pinch zoom; configurable accent color, quality preference, captions, battery-saver preference and speech-rate preference. Preferences are stored locally.

## Audio and privacy
Microphone access must be requested at runtime and listening must be visible to the user. Wake-word detection must not be represented as active until a tested on-device implementation and foreground-service/privacy design are included.

## Accessibility
Arabic and English, adjustable text size, captions, reduced motion and screen-reader semantics are planned acceptance criteria.

## Delivery gates
Compile and unit checks; verify on physical Android devices; validate GLB license, skeleton, facial blend shapes and visemes; measure FPS, memory, battery and thermals; test audio permission, recognition and TTS lifecycle.
