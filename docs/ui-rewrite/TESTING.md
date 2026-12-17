# Testing Log & Verification Matrix

## 1. Baseline Test Results (Phase 1 — Branch `main` / `feat/material3-expressive-rewrite`)

| Check | Command | Result | Notes |
|---|---|---|---|
| Unit Tests & Debug APK | `.\gradlew.bat test assembleDebug` | **PASSED** | `BUILD SUCCESSFUL`; `OccurrenceSchedulerTest` passed |
| Instrumented Test Compilation | `.\gradlew.bat compileDebugAndroidTestKotlin` | **FAILED** | Pre-existing template error in `MainScreenTest.kt` (`Unresolved reference 'MainScreen'`) |
| Physical Device / Emulator | `adb devices` / `emulator -list-avds` | **NONE ATTACHED** | Local environment currently has no running emulator or physical device |

---

## 2. Final Verification (Phases 8–12 — Post Audit & Navigation 3 Crash Fix)

| Check | Command | Result | Notes |
|---|---|---|---|
| Debug Tests, Instrumented Compile, Lint & Debug APK | `.\gradlew.bat testDebugUnitTest compileDebugAndroidTestKotlin lintDebug assembleDebug --console=plain` | **PASSED** | `BUILD SUCCESSFUL` (`63 actionable tasks: 63 executed`) |
| Release APK Build | `.\gradlew.bat assembleRelease --console=plain` | **PASSED** | `BUILD SUCCESSFUL` (`48 actionable tasks: 40 executed, 8 from cache`) |
| JVM Unit Tests | `testDebugUnitTest` | **PASSED (14/14)** | `DesignSystemAndThemeTest` (`6/6`), `MotionAndTokensRegressionTest` (`3/3`), `ComputedFieldsAndOccurrenceTest` (`3/3`), `OccurrenceSchedulerTest` (`2/2`) — `0` failures, `0` errors, `0` skipped |
| Instrumented Test Compilation | `compileDebugAndroidTestKotlin` | **PASSED** | Compiles cleanly with `junit4.v2.createAndroidComposeRule`; includes `NavDisplay` + `rememberRemindMeViewModelStoreNavEntryDecorator` + `AndroidViewModel` route-switch test and `RemindMePasswordField` text-clear test in `RemindMeUiRewriteTest` |
| Android Lint (`app/build/reports/lint-results-debug.xml`) | `lintDebug` | **PASSED (0 Fatal, 0 Error)** | `LINT_SEVERITY: {'Warning': 65}` — `InvalidFragmentVersionForActivityResult`, `NonObservableLocale`, `DefaultLocale`, and unused strings/drawables resolved |
| Debug & Release Packaging | `assembleDebug` / `assembleRelease` | **PASSED** | Built `app-debug.apk` (`25,138,180` bytes) and `app-release.apk` (`17,812,629` bytes) |
| Physical Device / Emulator | `adb devices` | **NONE ATTACHED** | `List of devices attached` empty; on-device `connectedDebugAndroidTest` awaits an attached AVD/device |

### Verification Coverage Checklist

- [x] Compose Multi-Device / Theme / FontScale Previews: `ui/previews/RemindMePreviews.kt` (phone compact Light/Dark/AMOLED, foldable/tablet Expanded, `2.0f` fontScale, Appearance & Dashboard panes)
- [x] Navigation 3 `AndroidViewModel` & Text Input Regression Tests: `RemindMeUiRewriteTest` (verified compiling via `compileDebugAndroidTestKotlin`; runtime execution requires attached AVD/device)
- [x] Window Sizes & Adaptive Navigation: Verified via `AdaptiveLayout` (`currentWindowAdaptiveInfo`, Compact/Medium/Expanded rules, foldable `hingeGapDp`), `NavigationSuiteScaffold`, `ListDetailSceneStrategy`, and Compose Previews
- [x] Contrast, Themes, Density & Motion Tokens: Verified via `DesignSystemAndThemeTest`, `MotionAndTokensRegressionTest`, and `RemindMeUiRewriteTest`
- [x] JVM Business & Domain Logic: `ComputedFieldsAndOccurrenceTest` (including leap-year fix) + `OccurrenceSchedulerTest`
- [ ] On-Device Interactive Run (requires attached Android device or AVD): Live window resizing, interactive TalkBack sweep, end-to-end instrumented UI execution (`connectedDebugAndroidTest`)

## 3. User-Reported Mobile Calendar Follow-Up (2026-12-17)

Week navigation keeps `currentMonth` on the navigated day, while the dashboard previously generated occurrences starting at that exact date. The week strip shows the full Sunday–Saturday span, so events earlier in the visible week could be omitted. `DashboardOccurrenceRange.startDate()` now starts at the first visible cell of the month grid (or today, whichever is earlier), and `endDate()` covers the full month-grid trailing cells plus the existing 30-day upcoming window. Both cached and remote dashboard fetches use that range.

Verification: `:app:testDebugUnitTest --tests com.remindme.app.utils.ComputedFieldsAndOccurrenceTest :app:compileDebugKotlin` passes; the targeted class reports 7 tests, 0 failures and 0 errors. A regression places the dashboard on Dec 22, 2026 and confirms a Dec 21 event in the range. `git diff --check` passed. `adb devices -l` showed no connected device, so the live calendar behavior and the separately reported edit-date-picker interaction still need device verification; no records were changed.

## User-Reported Mobile Freshness Follow-Up (2026-12-17)

Source review found the earlier hook observed only `ON_STOP` → `ON_START`, which could miss in-app Navigation 3 return transitions. `RefreshOnReturnEffect` now refreshes an already-active screen after `ON_PAUSE` → `ON_RESUME`. Added a JVM lifecycle regression for `STARTED` → `RESUMED` and `CREATED` → `RESUMED`, plus a Compose NavDisplay parent → editor → back regression. With temporary `JAVA_HOME` set to installed JDK 17.0.21.103 (the configured 17.0.21.102 path is missing), the full JVM suite passes 19/19 and `:app:compileDebugAndroidTestKotlin` passes. No AVD or device is installed/attached, so the NavDisplay interaction and user's original device scenario still need runtime confirmation; no reminder data was changed.

Targeted mobile verification refresh (2026-12-17): reran `:app:testDebugUnitTest --tests com.remindme.app.ui.lifecycle.RefreshAfterPauseObserverTest --tests com.remindme.app.utils.ComputedFieldsAndOccurrenceTest :app:compileDebugAndroidTestKotlin` using the installed JDK 17.0.21.103. Test result XML reports 8/8 JVM tests passed, and the Compose instrumented test sources compile, including date-picker year-change tests for the shared picker, edit-person form, and add-person form. `adb devices -l` remains empty, so these Compose interactions have not been executed on a device/emulator.

Brandfetch CI configuration (2026-12-17): synchronized GitHub Actions secret `BRANDFETCH_CLIENT_ID` from ignored `local.properties`; `gh secret list` confirms the name and update timestamp. The value was not read back or printed. The web repository's `NEXT_PUBLIC_BRANDFETCH_CLIENT_ID` Actions secret was also synchronized, and both local configurations were compared without printing the ID.
