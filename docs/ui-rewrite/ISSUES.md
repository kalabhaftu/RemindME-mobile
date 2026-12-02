# Known Issues & Audit Findings

## Baseline Issues Discovered During Phase 1 Audit

1. **`androidTest` compilation failure (Pre-existing):**
   - `app/src/androidTest/java/com/remindme/app/ui/main/MainScreenTest.kt` fails to compile (`Unresolved reference 'MainScreen'`) because it calls `MainScreen(FAKE_DATA)` from a scaffolded template.
   - **Plan:** Rewrite in Phase 9 with real Compose UI tests covering the new Material 3 Expressive UI, themes, adaptive layouts, and accessibility.

2. **`LoginScreen` ignores `uiState.error` (Pre-existing bug):**
   - `LoginViewModel` sets `_uiState.update { it.copy(error = "...") }` on blank email/password, short password (`< 8`), unexpected credential, and Google Sign-In failure, while `LoginScreen` only renders `uiState.message`.
   - **Plan:** Render both `uiState.message` and `uiState.error` clearly in rewritten `LoginScreen` (Phase 5).

3. **`SettingsScreen` Copy Webcal Button Contrast Bug (Pre-existing):**
   - `AppButton(tint = Accent500)` contains `AppIcon(..., color = Accent500)` making the copy icon invisible.
   - **Plan:** Fix via semantic `MaterialTheme.colorScheme.onPrimary` in Phase 5.

4. **`AddTaskScreen` Icon Selector Click Target Bug (Pre-existing):**
   - Only the inner `22.dp` icon `Box` has `.clickable`, leaving the outer `AppCard` padding unresponsive and violating 48dp touch target minimums.
   - **Plan:** Replace with accessible `48.dp+` M3 Expressive toggle/selectable chips with `contentDescription` (Phase 5).

5. **`NotificationsViewModel` Realtime Channel Leak (Pre-existing):**
   - `setupRealtime()` subscribes to `mobile_in_app_notifications` without unsubscribing in `onCleared()`.
   - **Plan:** Unsubscribe safely in `onCleared()` (Phase 5/9).

6. **`HolidaysScreen` Subscribed Item Delete Accessibility Issue (Pre-existing):**
   - Subscribed holidays only allow swipe-to-delete with an unlabeled `ArrowBack` icon hint; no clickable delete/remove control exists for TalkBack/keyboard users.
   - **Plan:** Add explicit accessible remove action alongside swipe-to-delete (Phase 5).

7. **Emoji Characters Used as UI Glyphs (Pre-existing):**
   - `AppConstants.ZODIAC_GLYPHS` renders emoji glyphs (`♈`..`♓`) in `PersonDetailScreen`.
   - **Plan:** Replace with clean vector icons / typography without emoji UI (Phase 5/10).

8. **No Visible Offline / Pending Sync Indicator (Pre-existing):**
   - Users offline see cached data silently without knowing network/sync state.
   - **Plan:** Add non-intrusive offline status chip/banner in `MainScreen` / `AppShell` (Phase 4/6).

9. **Device/Emulator Availability:**
   - `adb devices` reports no attached physical devices or emulators, and no local AVDs exist yet (`emulator -list-avds` empty).
   - **Plan:** Verify all builds, unit tests, lint, Compose previews, and Compose UI tests via Gradle (`testDebugUnitTest`, `lintDebug`, `compileDebugAndroidTestKotlin`, `assembleDebug`); check if Robolectric or emulator setup is needed/available in Phase 9, clearly distinguishing executed vs non-executable device tests in `TESTING.md`.
