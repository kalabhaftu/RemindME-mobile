# Rewrite Progress Tracker

**Active Branch:** `feat/material3-expressive-rewrite`  
**Current Phase:** Complete — Phases 1–11 Verified & Ready for Review

## Phase Checklist

- [x] **Phase 1:** Repository inspection, branch creation (`feat/material3-expressive-rewrite`), full codebase audit, baseline build (`test assembleDebug` passed; `compileDebugAndroidTestKotlin` failed on stale `MainScreenTest.kt`), documentation initialized.
- [x] **Phase 2:** Dependency verification & AAR metadata alignment for `compileSdk = 36` + AGP `9.0.1` (`compose-bom:2026.06.01`, `material3:1.5.0-alpha18`, `adaptive:1.3.0-alpha09`, `navigation3:1.1.1`, `datastore:1.2.1`, `core-splashscreen:1.2.0`) and design system tokens/theme setup (`compileDebugKotlin` green).
- [x] **Phase 3:** Centralized theming, DataStore appearance preferences, M3 Expressive components (`RemindMeButtons`, `RemindMeCards`, `RemindMeInputs` + `RemindMePasswordField`, `RemindMeDialogsAndSheets`, `RemindMeListControls`, `RemindMeTopBar`, `NotificationPrefsEditor`, `GoogleLogoMark`), motion system, adaptive helper, and `ConnectivityObserver` verified warning-free under `compileDebugKotlin`.
- [x] **Phase 4:** Adaptive application shell (`NavigationSuiteScaffold`, `FloatingActionButtonMenu`, contextual FABs), Navigation 3 `ListDetailSceneStrategy` + state decorators + motion transitions, dynamic edge-to-edge system bar handling, and Android 12+ `installSplashScreen()` (`compileDebugKotlin` green).
- [x] **Phase 5:** Complete screen-by-screen UI rewrite across all 17 destinations/tabs (`compileDebugKotlin` green).
- [x] **Phase 6:** All secondary surfaces, dialogs, bottom sheets, menus, snackbars, and loading/error/empty/offline/success states rewritten and verified.
- [x] **Phase 7:** Comprehensive `AppearanceSettingsScreen` (System/Light/Dark/AMOLED, Dynamic Color with API fallback, 5 curated themes, curated + custom hue accent, Standard/Compact density, Motion modes + disable nonessential toggle, Live Preview, Restore Defaults) verified (`compileDebugKotlin` green).
- [x] **Phase 8:** Accessibility (`48dp` targets, TalkBack labels/roles, contrast verified in tests, `200%` font scale previews & layout support, RTL start/end spacing, reduced/disabled motion) and adaptive layout previews (`ui/previews/RemindMePreviews.kt`).
- [x] **Phase 9:** Performance & leak fixes (`NotificationsViewModel.onCleared()`, `ComputedFields` leap-year fix), JVM unit tests (`DesignSystemAndThemeTest`, `ComputedFieldsAndOccurrenceTest`, `OccurrenceSchedulerTest` — 11/11 passing), and Compose instrumented test suite (`MainScreenTest`, `RemindMeUiRewriteTest` compiling with 0 warnings via `junit4.v2.createAndroidComposeRule`).
- [x] **Phase 10:** Complete removal of legacy `ui/components`, `ui/theme`, `ui/utils`, `DataRepository.kt`, `ZODIAC_GLYPHS`, unused `strings.xml` entries, and unused Gradle dependencies/plugins (`jetbrains.compose`, `kyant-shapes`, `material-icons-extended`), plus resolution of Lint `NonObservableLocale`, `ModifierParameter`, `QueryPermissionsNeeded`, and KTX findings.
- [x] **Phase 11:** Final validation (`testDebugUnitTest`, `compileDebugAndroidTestKotlin`, `lintDebug`, `assembleDebug`, `assembleRelease` all succeeded), synchronized documentation, and clean Git commits on `feat/material3-expressive-rewrite`.
