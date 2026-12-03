# Testing Log & Verification Matrix

## 1. Baseline Test Results (Phase 1 — Branch `main` / `feat/material3-expressive-rewrite`)

| Check | Command | Result | Notes |
|---|---|---|---|
| Unit Tests & Debug APK | `.\gradlew.bat test assembleDebug` | **PASSED** | `BUILD SUCCESSFUL`; `OccurrenceSchedulerTest` passed |
| Instrumented Test Compilation | `.\gradlew.bat compileDebugAndroidTestKotlin` | **FAILED** | Pre-existing template error in `MainScreenTest.kt` (`Unresolved reference 'MainScreen'`) |
| Physical Device / Emulator | `adb devices` / `emulator -list-avds` | **NONE ATTACHED** | Local environment currently has no running emulator or physical device |

---

## 2. Phase 8–9 Rewrite Verification (Previews, Unit Tests, Instrumented Compilation)

| Check | Command | Result | Notes |
|---|---|---|---|
| AAR Metadata & Compile | `.\gradlew.bat checkDebugAarMetadata testDebugUnitTest compileDebugAndroidTestKotlin --console=plain` | **PASSED** | `BUILD SUCCESSFUL`; `checkDebugAarMetadata`, `compileDebugKotlin`, `testDebugUnitTest`, and `compileDebugAndroidTestKotlin` (zero warnings on rewritten files and tests) all succeeded |
| Physical Device / Emulator | `adb devices` | **NONE ATTACHED** | `RemindMeUiRewriteTest` & `MainScreenTest` compiled cleanly, awaiting device/emulator execution |

- [x] Compose Multi-Device / Theme / FontScale Previews: `ui/previews/RemindMePreviews.kt` (phone compact Light/Dark/AMOLED, foldable/tablet Expanded, 2.0f fontScale, Appearance & Dashboard panes)
- [x] JVM Unit Tests: `DesignSystemAndThemeTest` + `ComputedFieldsAndOccurrenceTest` + `OccurrenceSchedulerTest`
- [x] Instrumented Test Suite Compiles: `MainScreenTest` + `RemindMeUiRewriteTest` (zero deprecation warnings using `junit4.v2.createAndroidComposeRule`)
- [ ] Physical/Emulator Verification (requires attached Android device or AVD): Window sizes live resize, interactive TalkBack sweep, live dark/AMOLED toggle, live navigation
- [ ] Final Phase 10–11 Gradle Checks (`lintDebug`, `assembleDebug`, `testDebugUnitTest`, `compileDebugAndroidTestKotlin`) after legacy cleanup
