# Testing Log & Verification Matrix

## 1. Baseline Test Results (Phase 1 — Branch `main` / `feat/material3-expressive-rewrite`)

| Check | Command | Result | Notes |
|---|---|---|---|
| Unit Tests & Debug APK | `.\gradlew.bat test assembleDebug` | **PASSED** | `BUILD SUCCESSFUL`; `OccurrenceSchedulerTest` passed |
| Instrumented Test Compilation | `.\gradlew.bat compileDebugAndroidTestKotlin` | **FAILED** | Pre-existing template error in `MainScreenTest.kt` (`Unresolved reference 'MainScreen'`) |
| Physical Device / Emulator | `adb devices` / `emulator -list-avds` | **NONE ATTACHED** | Local environment currently has no running emulator or physical device |

---

## 2. Verification Matrix (To Be Completed Across Phases 2–11)

- [ ] Window Sizes: Compact (`< 600dp`), Medium (`600–839dp`), Expanded (`>= 840dp`)
- [ ] Orientations: Portrait & Landscape
- [ ] Themes: Light, Dark, AMOLED, Dynamic Color, Curated Themes, Custom Accent
- [ ] Density: Standard & Compact
- [ ] Font Scales: `1.0f` & `1.5f` / `2.0f`
- [ ] Motion: Expressive, Reduced, Off
- [ ] States: Loading, Success, Error, Empty, Offline
- [ ] Gradle Checks: `testDebugUnitTest`, `compileDebugAndroidTestKotlin`, `lintDebug`, `assembleDebug`, `assembleRelease` (unsigned/test check)
