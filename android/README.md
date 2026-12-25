# TAP MASTER — Native Android (Kotlin + Jetpack Compose)

This folder contains a complete native Android port of **TAP MASTER** built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **SharedPreferences**, matching the original web game's visual design, 30-second countdown timer, progressive target scaling, streak bonuses, gold bonus targets, procedural sound effects, and haptics.

## Project Structure

- `app/src/main/java/com/tapmaster/game/MainActivity.kt` — Edge-to-edge dark activity entry point
- `app/src/main/java/com/tapmaster/game/game/GameConstants.kt` — 30s duration, difficulties, and color palettes
- `app/src/main/java/com/tapmaster/game/game/GameModels.kt` — Immutable UI state and entity models
- `app/src/main/java/com/tapmaster/game/game/GameEngine.kt` — Pure Kotlin simulation engine (JVM unit-testable)
- `app/src/main/java/com/tapmaster/game/game/ArcadeAudioEngine.kt` — Procedural `AudioTrack` PCM synthesizer
- `app/src/main/java/com/tapmaster/game/game/GamePreferences.kt` — `SharedPreferences` best scores & mute persistence
- `app/src/main/java/com/tapmaster/game/game/GameViewModel.kt` — StateFlow holder, sound triggers, and haptics
- `app/src/main/java/com/tapmaster/game/ui/` — Jetpack Compose screens (`TitleScreen`, `GameArena`, `GameOverScreen`, `TopHudBar`, theme & vector icons)
- `app/src/test/java/com/tapmaster/game/GameEngineTest.kt` — Unit tests for gameplay rules and scoring

## How to Run & Test in Android Studio

1. Open **Android Studio** (Ladybug or newer recommended) and select **Open**, then choose the **`android/`** directory.
2. Wait for **Gradle Sync** to download dependencies (JDK 17, `compileSdk = 35`, `minSdk = 24`).
3. Select an Android Emulator or USB-connected Android device and click **Run ▶**.
4. To run the JVM unit tests:
   - Right-click `app/src/test/java/com/tapmaster/game/GameEngineTest.kt` → **Run 'GameEngineTest'**, or
   - From a terminal inside `android/` (after generating/having a Gradle wrapper): `./gradlew testDebugUnitTest`
5. To build a debug APK for sideloading:
   - In Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
   - Output: `app/build/outputs/apk/debug/app-debug.apk`
