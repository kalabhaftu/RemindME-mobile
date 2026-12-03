# Known Issues & Audit Findings

## Baseline Issues Discovered During Phase 1 Audit — Final Status

1. **`androidTest` compilation failure (Pre-existing) — RESOLVED:**
   - Rewrote `app/src/androidTest/java/com/remindme/app/ui/main/MainScreenTest.kt` and added `RemindMeUiRewriteTest.kt` using `androidx.compose.ui.test.junit4.v2.createAndroidComposeRule`; `compileDebugAndroidTestKotlin` compiles cleanly with 0 warnings.

2. **`LoginScreen` ignores `uiState.error` (Pre-existing bug) — RESOLVED:**
   - Rewritten `LoginScreen` renders both `uiState.message` and `uiState.error` with clear M3 error/info feedback banners and `RemindMePasswordField`.

3. **`SettingsScreen` Copy Webcal Button Contrast Bug (Pre-existing) — RESOLVED:**
   - Replaced invisible `Accent500`-on-`Accent500` styling with accessible semantic M3 `onPrimary` / `primary` button tokens.

4. **`AddTaskScreen` Icon Selector Click Target Bug (Pre-existing) — RESOLVED:**
   - Replaced inner `22.dp` icon click box with full `48.dp+` selectable option tiles carrying localized `contentDescription` and `selected` semantics.

5. **`NotificationsViewModel` Realtime Channel Leak (Pre-existing) — RESOLVED:**
   - Added proper realtime channel cleanup inside `NotificationsViewModel.onCleared()`.

6. **`HolidaysScreen` Subscribed Item Delete Accessibility Issue (Pre-existing) — RESOLVED:**
   - Added explicit `48.dp+` clickable remove action button with accessible content descriptions alongside `SwipeToDismissBox`.

7. **Emoji Characters Used as UI Glyphs (Pre-existing) — RESOLVED:**
   - Replaced emoji glyphs in `PersonDetailScreen` with Lucide vector icons (`AppIcons`) and removed `ZODIAC_GLYPHS` from `AppConstants`.

8. **No Visible Offline / Pending Sync Indicator (Pre-existing) — RESOLVED:**
   - Added `ConnectivityObserver` (`ACCESS_NETWORK_STATE`) + non-intrusive `RemindMeOfflineBanner` wired across `MainScreen` via `LocalIsOffline`.

9. **Leap-Year Crash in `ComputedFields.calculateDaysToBirthday` (Found in Phase 9 Testing) — RESOLVED:**
   - Clamped Feb 29 birthdates for non-leap target years before `LocalDate.of(...)` (verified by `ComputedFieldsAndOccurrenceTest`).

10. **Device/Emulator Availability (Environmental Constraint — OPEN):**
   - `adb devices` reports no attached physical devices or emulators locally.
   - **Status:** Verified via JVM unit tests (`11/11` passed), `lintDebug` (`0` errors), `compileDebugAndroidTestKotlin` (`0` warnings), `assembleDebug`, `assembleRelease`, and Compose Previews; on-device `connectedDebugAndroidTest` execution awaits an attached Android device or emulator.
