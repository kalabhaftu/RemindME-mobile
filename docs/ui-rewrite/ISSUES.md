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

10. **Navigation 3 `AndroidViewModel` `APPLICATION_KEY` & `SavedStateRegistryOwner` Lifecycle Crash — RESOLVED:**
   - `rememberViewModelStoreNavEntryDecorator()` (`lifecycle-viewmodel-navigation3:2.10.0`) omitted `APPLICATION_KEY` from `defaultViewModelCreationExtras` and asserted `INITIALIZED` on the incoming `SavedStateRegistryOwner` lifecycle, crashing `viewModel()` calls for `AndroidViewModel` destinations (e.g. `DashboardViewModel`, `SettingsViewModel`) and subsequent route transitions.
   - Replaced with `rememberRemindMeViewModelStoreNavEntryDecorator()` (`NavigationViewModelDecorator.kt`) providing per-entry `NavEntryOwner` with `APPLICATION_KEY`, `SavedStateViewModelFactory(application, owner)`, and an `INITIALIZED` `LifecycleRegistry` synced to host lifecycle; covered by `RemindMeUiRewriteTest`.

11. **Auth-to-Main Navigation Blocking on Push Token Registration & Password Field Clearing Bug — RESOLVED:**
   - Moved `PushTokenRegistrar.registerCurrentToken()` onto background `Dispatchers.IO` after transitioning to `Main`, and fixed `RemindMePasswordField` via `rememberUpdatedState` so deleting back to `""` reliably notifies callers (`RemindMeUiRewriteTest` regression test added).

12. **Design System Compliance, Localization & Lint Diagnostics — RESOLVED:**
   - Extracted remaining hardcoded labels into `LocalizedLabels.kt` + `AccentSeedOption.labelRes`, added live `ANIMATOR_DURATION_SCALE` observation + `InstantMotionScheme`, restored calendar custom accent dot / non-color overdue badges, added `200%` font-scale responsive stacking and foldable `hingeGapDp`, aligned `androidx.fragment:1.5.7` (`InvalidFragmentVersionForActivityResult`), fixed `NonObservableLocale` and `DefaultLocale`, removed unused `QuickAddSheet.kt` / `AppConstants.kt` / unused resources.

13. **Device/Emulator Availability (Environmental Constraint — OPEN):**
   - `adb devices` reports no attached physical devices or emulators locally.
   - **Status:** At the earlier full verification checkpoint, 14 JVM tests passed along with `lintDebug` (`0` Fatal, `0` Error), `compileDebugAndroidTestKotlin`, `assembleDebug`, `assembleRelease`, and Compose Previews. The current JVM suite passes 19 tests; on-device `connectedDebugAndroidTest` execution awaits an attached Android device or emulator.

14. **Calendar events missing earlier in a navigated week — SOURCE FIXED, DEVICE CHECK OPEN:**
   - Dashboard occurrence generation started at the selected navigation date even though the week strip displays the whole Sunday–Saturday span. This omitted events before that date in the visible week. It now covers the month grid's full visible range and retains the upcoming window; `dashboardWeekRangeIncludesEventsBeforeTheNavigatedDay` is the regression test.
   - **Status:** Targeted unit test and `compileDebugKotlin` pass. Confirm the calendar on a connected device when available.

15. **Edit birthdate picker intermittently not applying its selection — NOT REPRODUCED, DEVICE CHECK OPEN:**
   - Add and edit share the same `RemindMeDateTimePickerDialog` callback path, and existing Compose tests cover the edit draft and add form wiring. The current environment has no connected device; do not call this device bug fixed based only on source/compile checks.

16. **Screen data sometimes stays stale after returning to the app — SOURCE FIXED, DEVICE CHECK OPEN:**
   - `RefreshOnReturnEffect` previously watched only `ON_STOP` → `ON_START`, which does not cover Navigation 3 entries that pause at `STARTED` during in-app route changes. It now refreshes once when an already-resumed screen resumes after `ON_PAUSE`, covering in-app return and app foregrounding. Dashboard, People, Subscriptions, Tasks, Holidays, Search, and Notifications use this shared effect; Person Detail separately reloads on `ON_RESUME`.
   - **Status:** A lifecycle regression covers `STARTED` → `RESUMED` and `CREATED` → `RESUMED`; the NavDisplay parent → editor → back instrumented regression compiles. `adb devices -l` reports no attached device, so the user-reported live flow remains unconfirmed. Do not create or alter production test data.
