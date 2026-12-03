# Architectural & Design Decisions Log

## 1. Branch Strategy
- Created `feat/material3-expressive-rewrite` from `main` (`42b61e8`) without altering `main`.

## 2. Dependency Selection (Phase 2 Verified & Phase 9 AAR Metadata Aligned)
- **Compose BOM & Material 3 Expressive:** Pinned `compose-bom` to `2026.06.01` (`ui`, `foundation`, `animation` `1.11.4`, `minCompileSdk = 35`) and explicitly pinned `androidx.compose.material3:material3:1.5.0-alpha18` and `material3-adaptive-navigation-suite:1.5.0-alpha18`. Why: `:app:checkDebugAarMetadata` established that `compose-bom:2026.11.01` (`material3:1.5.0`), `adaptive:1.3.0`, and `datastore:1.3.0` require `minCompileSdk = 37` and `minAndroidGradlePluginVersion = 9.1.0`, whereas this project builds on `compileSdk = 36` and AGP `9.0.1`. `1.5.0-alpha18` is the highest Material 3 Expressive release whose AAR metadata declares `minCompileSdk = 35` / `minAGP = 8.6.0`, providing `MaterialExpressiveTheme`, `MotionScheme`, `FloatingActionButtonMenu`, `ToggleFloatingActionButton`, `ButtonGroup`, `ContainedLoadingIndicator`, `LoadingIndicator`, and `LargeFlexibleTopAppBar` cleanly. All `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` usage is isolated behind `ui/designsystem/` wrappers (plus `MainScreen`'s FAB menu).
- **Deprecation-Free Design System Components:** Updated new design-system wrappers to non-deprecated M3 `1.5.0-alpha18` & Adaptive `1.3.0-alpha09` APIs (`currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true)`, `rememberModalBottomSheetState(skipPartiallyExpanded = true)`, `SwipeToDismissBox` with `onDismiss` callback and `rememberSwipeToDismissBoxState()`, `OutlinedSecureTextField` with `TextObfuscationMode` in `RemindMePasswordField`, and stateless `Slider` in `AppearanceSettingsScreen`). Also upgraded instrumented tests to `androidx.compose.ui.test.junit4.v2.createAndroidComposeRule`.
- **Material 3 Adaptive:** Pinned `androidx.compose.material3.adaptive:adaptive`, `adaptive-layout`, `adaptive-navigation`, and `adaptive-navigation3` to `1.3.0-alpha09` (`minCompileSdk = 35` / `36`, `minAGP <= 8.9.1`) alongside `androidx.navigation3:*:1.1.1`.
- **Preferences Persistence:** Pinned `androidx.datastore:datastore-preferences` to `1.2.1` (`minCompileSdk = 34`).
- **Splash Screen:** Added `androidx.core:core-splashscreen:1.2.0` (`minCompileSdk = 35`) for seamless Android 12+ native splash handoff into Compose `AuthCheck`.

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
- Fix `ComputedFields.calculateDaysToBirthday` crash on February 29 birthdates during non-leap years (detected by `ComputedFieldsAndOccurrenceTest`; moved leap-year clamping ahead of `LocalDate.of(...)`).

## 5. Post-Rewrite Navigation 3, Auth & Compliance Audit Fixes
- **Navigation 3 `AndroidViewModel` Decorator (`NavigationViewModelDecorator.kt`):** Bytecode inspection of `lifecycle-viewmodel-navigation3:2.10.0` (`rememberViewModelStoreNavEntryDecorator()`) revealed that its child `ViewModelStoreOwner` omits `ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY` and asserts `LocalSavedStateRegistryOwner.current.lifecycle.currentState == INITIALIZED`. Replaced with custom `rememberRemindMeViewModelStoreNavEntryDecorator()`, backed by `NavEntryViewModelStoreHolder` and `NavEntryOwner`, supplying `APPLICATION_KEY`, `SavedStateViewModelFactory(application, owner)`, and per-entry `SavedStateRegistryController` attached in `INITIALIZED` state before `enableSavedStateHandles()`.
- **Non-Blocking Auth-to-Main Push Registration (`Navigation.kt`):** Moved `PushTokenRegistrar.registerCurrentToken()` onto `Dispatchers.IO` inside a remembered coroutine scope after `replaceRoot(Main)` and `onInitialAuthResolved()`, preventing network/FCM delays from blocking splash dismissal or post-login navigation.
- **Compile Classpath `Fragment` Alignment (`gradle/libs.versions.toml`, `app/build.gradle.kts`):** Pinned an explicit `androidx.fragment:fragment:1.5.7` constraint to align compile classpath with runtime classpath (overriding transitive `1.1.0` from Firebase/Play Services) and satisfy Lint's `InvalidFragmentVersionForActivityResult` check cleanly.
- **Locale-Safe Persistence & Composable Localization (`LocalizedLabels.kt`, `DashboardViewModel.kt`, `TasksViewModel.kt`):** Replaced hardcoded `.replace('_', ' ')` strings and hardcoded `AccentSeedOption` names with `@StringRes` resources via `LocalizedLabels.kt`, read Compose locale observables via `LocalConfiguration.current` (resolving `NonObservableLocale`), and passed explicit `Locale.US` when formatting ISO `YYYY-MM-DD` API date strings.
