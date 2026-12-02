# Architectural & Design Decisions Log

## 1. Branch Strategy
- Created `feat/material3-expressive-rewrite` from `main` (`42b61e8`) without altering `main`.

## 2. Dependency Selection (Phase 1 Analysis -> Phase 2 Execution)
- **Material 3 Expressive:** Upgrade Compose BOM to `2026.11.01` (`androidx.compose.material3:material3:1.5.0`) if compatible with local `compileSdk = 36` and `agp = 9.0.1` (otherwise evaluate `1.4.0` / `1.5.0` exact compile check in Phase 2). Isolating any `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` usage inside `ui/designsystem/` wrappers so screens stay insulated from experimental API churn.
- **Material 3 Adaptive:** Adopt `androidx.compose.material3:material3-adaptive-navigation-suite`, `androidx.compose.material3.adaptive:adaptive:1.3.0`, `adaptive-layout:1.3.0`, `adaptive-navigation:1.3.0`, and `adaptive-navigation3:1.3.0` (`rememberListDetailSceneStrategy`) to integrate natively with existing `androidx.navigation3`.
- **Preferences Persistence:** Replace `SharedPreferences`-based `ThemePrefs` with `androidx.datastore:datastore-preferences` (already declared in `app/build.gradle.kts`, upgrade to latest compatible stable `1.2.x`/`1.3.0`).
- **Splash Screen:** Add `androidx.core:core-splashscreen:1.2.0` for seamless Android 12+ native splash handoff into Compose `AuthCheck`.

## 3. Removal of Custom Liquid-Glass Layer
- The legacy `ThemeStyle.Glass` / `ThemeStyle.Solid` system relies on hardcoded dark-blue gradients, low-contrast translucent overlays, `Modifier.blur()`, and duplicate `SharedPreferences` listeners inside screens.
- Replaced cleanly with genuine **Material 3 Expressive** tonal surfaces, light/dark/AMOLED color schemes, Material You dynamic colors, curated color themes, and custom accent support.

## 4. Functional Preservation & Bug Fixes Identified in Audit
- Preserve 100% of Supabase, Firebase, WorkManager, AlarmManager, SQLite offline cache, Contacts import, JSON import/export, Webcal calendar feed, Telegram bot config, and deep-link functionality.
- Fix existing `LoginScreen` bug where `LoginUiState.error` is emitted by `LoginViewModel` on empty/short credentials or failures without being rendered in the UI.
- Fix `SettingsScreen` `Copy webcal link` invisible icon (`Accent500` tint on `Accent500` button).
- Fix `AddTaskScreen` icon picker small clickable target (only inner 22dp box was clickable).
- Fix `NotificationsViewModel` realtime channel cleanup on `onCleared()`.
- Enhance `TemplatesScreen` apply action to pass optional initial `name` and `notes` to `AddPerson` / `AddSubscription` / `AddTask` (matching `RemindME-web` parity while preserving navigation flow).
