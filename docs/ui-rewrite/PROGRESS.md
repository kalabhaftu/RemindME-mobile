# Rewrite Progress Tracker

**Active Branch:** `feat/material3-expressive-rewrite`  
**Current Phase:** Phase 5 In Progress (Auth & Dashboard Complete -> Rewriting Lists, Forms & Settings)

## Phase Checklist

- [x] **Phase 1:** Repository inspection, branch creation (`feat/material3-expressive-rewrite`), full codebase audit, baseline build (`test assembleDebug` passed; `compileDebugAndroidTestKotlin` failed on stale `MainScreenTest.kt`), documentation initialized.
- [x] **Phase 2:** Dependency verification (`compose-bom:2026.11.01`, M3 `1.5.0`, Adaptive `1.3.0`, Nav3 `1.1.1`, DataStore `1.3.0`, SplashScreen `1.2.0`) and design system tokens/theme setup (`compileDebugKotlin` green).
- [x] **Phase 3:** Centralized theming, DataStore appearance preferences, M3 Expressive components (`RemindMeButtons`, `RemindMeCards`, `RemindMeInputs` + `RemindMePasswordField`, `RemindMeDialogsAndSheets`, `RemindMeListControls`, `RemindMeTopBar`, `NotificationPrefsEditor`, `GoogleLogoMark`), motion system, adaptive helper, and `ConnectivityObserver` verified warning-free under `compileDebugKotlin`.
- [x] **Phase 4:** Adaptive application shell (`NavigationSuiteScaffold`, `FloatingActionButtonMenu`, contextual FABs), Navigation 3 `ListDetailSceneStrategy` + state decorators + motion transitions, dynamic edge-to-edge system bar handling, and Android 12+ `installSplashScreen()` (`compileDebugKotlin` green).
- [/] **Phase 5:** Complete screen-by-screen UI rewrite (Auth & Dashboard rewritten and verified via `compileDebugKotlin`; proceeding to People, Subscriptions, Tasks, Holidays, Forms, Detail, Preview, Search, Templates, Notifications, Settings).
- [ ] **Phase 6:** All secondary surfaces, dialogs, bottom sheets, menus, snackbars, and loading/error/empty/offline/success states.
- [ ] **Phase 7:** Comprehensive Appearance & Personalization settings screen & immediate global application.
- [ ] **Phase 8:** Accessibility (48dp targets, TalkBack, contrast, 200% font scale, RTL, reduced motion) and adaptive layout verification.
- [ ] **Phase 9:** Performance optimization, unit tests, Compose UI/adaptive/accessibility tests, and release/lint verification.
- [ ] **Phase 10:** Removal of obsolete UI code, unused components, hardcoded values, and unused dependencies.
- [ ] **Phase 11:** Final validation, synchronized documentation, and clean Git commits on `feat/material3-expressive-rewrite`.
