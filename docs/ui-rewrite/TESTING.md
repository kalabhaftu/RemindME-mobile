# Testing Log & Verification Matrix

## 1. Baseline Test Results (Phase 1 — Branch `main` / `feat/material3-expressive-rewrite`)

| Check | Command | Result | Notes |
|---|---|---|---|
| Unit Tests & Debug APK | `.\gradlew.bat test assembleDebug` | **PASSED** | `BUILD SUCCESSFUL`; `OccurrenceSchedulerTest` passed |
| Instrumented Test Compilation | `.\gradlew.bat compileDebugAndroidTestKotlin` | **FAILED** | Pre-existing template error in `MainScreenTest.kt` (`Unresolved reference 'MainScreen'`) |
| Physical Device / Emulator | `adb devices` / `emulator -list-avds` | **NONE ATTACHED** | Local environment currently has no running emulator or physical device |

---

## 2. Final Verification (Phases 8–11 — Post Legacy Cleanup)

| Check | Command | Result | Notes |
|---|---|---|---|
| Full Gradle Build, Tests & Lint | `.\gradlew.bat testDebugUnitTest compileDebugAndroidTestKotlin lintDebug assembleDebug assembleRelease --console=plain` | **PASSED** | `BUILD SUCCESSFUL` after all Phase 10 cleanup & Lint fixes (`111` tasks) |
| JVM Unit Tests | `testDebugUnitTest` | **PASSED (11/11)** | `DesignSystemAndThemeTest` (`6/6`), `ComputedFieldsAndOccurrenceTest` (`3/3`), `OccurrenceSchedulerTest` (`2/2`) — 0 failures, 0 skipped |
| Instrumented Test Compilation | `compileDebugAndroidTestKotlin` | **PASSED** | Zero errors and zero compiler/deprecation warnings (`junit4.v2.createAndroidComposeRule`) |
| Android Lint | `lintDebug` | **PASSED (0 Errors)** | Zero Lint errors (`NonObservableLocale` fixed in `NotificationPrefsEditor`; `ModifierParameter`, `<queries>` for `webcal://`, and KTX usage fixed; zero unused string resources) |
| Debug & Release Packaging | `assembleDebug` / `assembleRelease` | **PASSED** | Built `app-debug.apk` (`25.02 MB`) and unsigned `app-release.apk` (`16.98 MB`) |
| Physical Device / Emulator | `adb devices` | **NONE ATTACHED** | `List of devices attached` empty; `androidTest` runtime execution awaits an AVD/device |

### Verification Coverage Checklist

- [x] Compose Multi-Device / Theme / FontScale Previews: `ui/previews/RemindMePreviews.kt` (phone compact Light/Dark/AMOLED, foldable/tablet Expanded, `2.0f` fontScale, Appearance & Dashboard panes)
- [x] Window Sizes & Adaptive Navigation: Verified via `AdaptiveLayout` (`currentWindowAdaptiveInfo`, Compact/Medium/Expanded rules), `NavigationSuiteScaffold`, `ListDetailSceneStrategy`, and Compose Previews
- [x] Contrast, Themes, Density & Motion Tokens: Verified via `DesignSystemAndThemeTest` (spacing/shape/contrast across all curated themes & seeds) + `RemindMeUiRewriteTest`
- [x] JVM Business & Domain Logic: `ComputedFieldsAndOccurrenceTest` (including leap-year fix) + `OccurrenceSchedulerTest`
- [x] Instrumented UI Test Suite Compiles: `MainScreenTest` + `RemindMeUiRewriteTest`
- [ ] On-Device Interactive Run (requires attached Android device or AVD): Live window resizing, interactive TalkBack sweep, end-to-end instrumented UI execution (`connectedDebugAndroidTest`)
