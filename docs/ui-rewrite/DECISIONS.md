# Architectural & Design Decisions Log

## 1. Branch Strategy
- Created `feat/material3-expressive-rewrite` from `main` (`42b61e8`) without altering `main`.

## 2. Dependency Selection (Phase 2 Verified)
- **Compose BOM & Material 3 Expressive:** Upgraded `compose-bom` to `2026.11.01`, providing **Material 3 `1.5.0` stable** (`androidx.compose.material3:material3`) and `material3-adaptive-navigation-suite:1.5.0`. Verified compatibility with `compileSdk = 36`, `targetSdk = 35`, `minSdk = 24`, AGP `9.0.1`, and Kotlin `2.3.20`. (Breaking signature change found in legacy code: `TimePickerDefaults.colors()` in M3 1.5.0 uses `periodSelectorContainerColor` / `timeSelectorContainerColor` instead of `Unselected*` variants—resolved cleanly via `MaterialTheme.colorScheme` defaults.) Any `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` usage is isolated inside `ui/designsystem/` wrappers.
- **Deprecation-Free Design System Components:** Updated new design-system wrappers to non-deprecated M3 `1.5.0` & Adaptive `1.3.0` APIs (`currentWindowAdaptiveInfoV2()`, `rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden))`, `SwipeToDismissBox` with `onDismiss` callback and `rememberSwipeToDismissBoxState()`, and `OutlinedSecureTextField` with `TextObfuscationMode` in `RemindMePasswordField`).
- **Material 3 Adaptive:** Added `androidx.compose.material3:material3-adaptive-navigation-suite`, `androidx.compose.material3.adaptive:adaptive:1.3.0`, `adaptive-layout:1.3.0`, `adaptive-navigation:1.3.0`, and `adaptive-navigation3:1.3.0` (`rememberListDetailSceneStrategy`) alongside `androidx.navigation3:*:1.1.1`.
- **Preferences Persistence:** Upgraded `androidx.datastore:datastore-preferences` to `1.3.0` to replace `SharedPreferences`-based `ThemePrefs`.
- **Splash Screen:** Added `androidx.core:core-splashscreen:1.2.0` for seamless Android 12+ native splash handoff into Compose `AuthCheck`.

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
