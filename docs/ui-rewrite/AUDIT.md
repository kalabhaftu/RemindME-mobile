# Initial Project Audit — RemindME Mobile

**Repository:** `RemindME-mobile` (`com.remindme.app`)  
**Audit Date:** 2026-12-03  
**Baseline Branch:** `main` @ `42b61e8`  
**Rewrite Branch:** `feat/material3-expressive-rewrite`

---

## 1. Existing Technology & Dependency Inventory

| Category | Current Artifact / Config | Version | Notes / Audit Findings |
|---|---|---|---|
| AGP | `com.android.application` | `9.0.1` | Modern AGP 9.0 with Kotlin 2.3.20 |
| Kotlin | `org.jetbrains.kotlin.plugin.*` | `2.3.20` | JVM target 17 |
| SDK | `compileSdk` / `targetSdk` / `minSdk` | `36` / `35` / `24` | Local SDK has `android-36`, `build-tools 36.0.0` |
| Compose BOM | `androidx.compose:compose-bom` | `2026.03.01` | Maps to Material3 `1.4.0`; `2026.11.01` gives Material3 `1.5.0` stable |
| Material 3 | `androidx.compose.material3:material3` | `1.4.0` (via BOM) | Theme currently ignores M3 color roles & typography in screens |
| Adaptive | *Missing* | — | No `material3-adaptive-navigation-suite`, `adaptive`, `adaptive-layout`, or `adaptive-navigation3` |
| Navigation | `androidx.navigation3:navigation3-runtime`, `navigation3-ui` | `1.0.1` | Nav3 back stack (`rememberNavBackStack`, `NavDisplay`); `1.1.1` + `adaptive-navigation3:1.3.0` available |
| Lifecycle / VM | `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`, `lifecycle-viewmodel-navigation3` | `2.10.0` | `collectAsState()` used instead of `collectAsStateWithLifecycle()` everywhere |
| Persistence | `androidx.datastore:datastore-preferences` | `1.0.0` | Declared in `app/build.gradle.kts` but **completely unused**; theme uses `SharedPreferences` |
| Icons | `material-icons-extended`, `com.composables:icons-lucide-android` | `2.2.1` | Lucide drawables wrapped in `AppIcons` + `AppIcon` |
| Images | `io.coil-kt:coil-compose` | `2.7.0` | Used for person avatars and subscription logos (`ResilientBrandImage`) |
| Backend / Sync | Supabase (`auth`, `postgrest`, `realtime`, `storage`), Ktor, Firebase (`auth`, `messaging`), WorkManager | `3.0.0` / `33.1.2` / `2.9.1` | Working domain/data/service layers — **must be preserved untouched** |
| Unused / Leftover | `compose-resources`, `compose-foundation`, `kyant-shapes` in `libs.versions.toml` | — | Defined in version catalog (KMP/liquid-glass leftovers), unused in `app/build.gradle.kts` |

---

## 2. Screen & Navigation Destination Inventory

All routes are defined in `ui/navigation/NavigationKeys.kt` and wired in `ui/navigation/Navigation.kt`:

1. **`AuthCheck`** (`Navigation.kt`) — Session bootstrap / splash surface while Supabase `sessionStatus` initializes; handles offline fallback via `AuthCache` + `ConnectivityManager`, deep link routing (`openReminderId`, `openReminderCategory`).
2. **`Login`** (`LoginScreen.kt`, `LoginViewModel.kt`) — Email/password Sign In & Sign Up toggle, form validation, unverified email state + resend verification, Google Sign-In via `CredentialManager`, conflict & set-password dialogs, navigation to Magic Link.
3. **`MagicLink`** (`MagicLinkScreen.kt`, `MagicLinkViewModel.kt`) — Passwordless OTP email sign-in wizard (`INPUT`, `SENDING`, `SENT`, `NOT_FOUND`, `ERROR`) observing `SupabaseManager.client.auth.sessionStatus`.
4. **`Main`** (`MainScreen.kt`) — Primary tabbed shell with 5 tabs, top bar overflow menu (`Search`, `Templates`, `Notifications`, `Settings`), contextual FAB, and `QuickAddSheet`:
   - **Tab 0: `Dashboard`** (`DashboardScreen.kt`, `DashboardViewModel.kt`) — Summary counts (People, Subscriptions, Tasks), 2×2 Quick Add tiles (Person, Subscription, Task, Holiday), `CalendarGrid` (Month / Week / Agenda switcher, date selection, month/week navigation), `UpcomingPanel` (filter chips: Next 3 Days, Next 7 Days, This Month, All Upcoming; Preview, Snooze, Mark Done, Edit actions), `SelectedDaySheet`.
   - **Tab 1: `People`** (`PeopleScreen.kt`, `PeopleViewModel.kt`) — Search bar, sort chips (`Closest`, `A–Z`, `Age`, `Recent`), swipe-to-delete list with avatars/initials, relationship, days-until-birthday pill, birthdate/age/zodiac metadata pills.
   - **Tab 2: `Subscriptions`** (`SubscriptionsScreen.kt`, `SubscriptionsViewModel.kt`) — Renewal-sorted swipe-to-delete list with `ResilientBrandImage` logos, billing cycle/amount/currency/renewal subtitle, days-until-renewal pill.
   - **Tab 3: `Tasks`** (`TasksScreen.kt`, `TasksViewModel.kt`) — Due-date-sorted swipe-to-delete list with category `iconKey` icon, formatted due date/time, and quick mark-done action.
   - **Tab 4: `Holidays`** (`HolidaysScreen.kt`, `HolidaysViewModel.kt`) — Subscribed custom/public holidays (swipe-to-delete), country selector (`date.nager.at`), public holiday list with toggle subscribe/unsubscribe.
5. **`AddPerson` / `EditPerson(personId)`** (`AddPersonScreen.kt`, `AddPersonViewModel.kt`) — Avatar photo picker & Supabase Storage upload, full name, birthdate picker, gender picker, relationship picker + conditional custom relationship input, notes, `NotificationPrefsForm`.
6. **`AddSubscription` / `EditSubscription(subscriptionId)`** (`AddSubscriptionScreen.kt`, `AddSubscriptionViewModel.kt`) — Service name with debounced `LogoResolver` preview, renewal date picker, billing amount + currency picker (`USD`, `EUR`, `GBP`), cycle picker (`weekly`, `monthly`, `yearly`), notes, `NotificationPrefsForm`.
7. **`AddTask` / `EditTask(taskId)`** (`AddTaskScreen.kt`, `AddTaskViewModel.kt`) — Task name, icon selector (`trash`, `drop`, `barbell`, `book`, `money`, `pill`), due date & time picker, notes, `NotificationPrefsForm`, runtime `POST_NOTIFICATIONS` prompt.
8. **`EditReminder(reminderId)`** (`EditReminderScreen.kt`, `EditReminderViewModel.kt`) — Generic reminder editor (currently targeted for `CUSTOM_HOLIDAY`), name, multiline notes, save & delete confirmation.
9. **`PersonDetail(personId)`** (`PersonDetailScreen.kt`, `PersonDetailViewModel.kt`) — Avatar hero header, birthdate, stat grid (Age, Days to Birthday, Zodiac, Relationship), gender pill, notes, edit & delete top bar actions, `ON_RESUME` refresh.
10. **`ReminderPreview(reminderId)`** (`ReminderPreviewScreen.kt`, `EditReminderViewModel.kt`) — Detailed read-only preview for Subscriptions, Tasks, and Custom Holidays showing category metadata, active notification preferences, edit navigation, and delete action.
11. **`Search`** (`SearchScreen.kt`, `SearchViewModel.kt`) — Debounced online (`ilike`) + offline SQLite search across names & notes, pull-to-refresh, result cards routing to `PersonDetail` or `ReminderPreview`.
12. **`Templates`** (`TemplatesScreen.kt`, `TemplatesViewModel.kt`) — Template list from `reminder_templates`, apply template (create reminder by category), delete template, create template modal sheet.
13. **`Notifications`** (`NotificationsScreen.kt`, `NotificationsViewModel.kt`) — 3-tab screen (`Upcoming`, `In-app` with unread badge & Mark All Read, `Missed`), pull-to-refresh, item click to open `ReminderPreview` and mark read.
14. **`Settings`** (`SettingsScreen.kt`, `SettingsViewModel.kt`) — Telegram Bot token & Chat ID setup (detect/manual), Timezone picker, Global Notification Defaults (`email`, `push`, `telegram`, `in_app` switches, default timing picker, help link, escalation nudge delay selector `1h`..`24h`), Test Notifications (`Email`, `Push`, `Telegram`), Recent Delivery Logs, Calendar Subscription (`webcal` link, copy, open app, regenerate, manual setup guide), Appearance link, Account tools (Check for Updates, Export JSON, Import JSON, Import from Contacts with `READ_CONTACTS`, Clear Local Cache & Reset, Sign Out, Sign Out All Devices), About & Support (Share, Feedback, Terms/Privacy links), Danger Zone (Delete Account).
15. **`ThemeSelector`** (`ThemeSelectorScreen` in `SettingsScreen.kt`) — Legacy Glass vs Solid switcher. Rebuilt into complete **Appearance & Personalization** screen.
16. **`NotificationHelp`** (`NotificationHelpScreen.kt`) — Structured educational guide on event vs notification time, delivery times, advance notice offsets, and channels.
17. **Crash Recovery Dialog** (`MainActivity.kt`) — Displays saved crash stack trace from `crash_prefs` with Copy and Dismiss actions.

---

## 3. Dialogs, Bottom Sheets, Menus & Overlays Inventory

| Surface | Type | Current Implementation | Target M3 Expressive Replacement |
|---|---|---|---|
| Quick Add | Modal Bottom Sheet | `QuickAddSheet` (`ModalBottomSheet` w/ custom drag handle) | M3 Expressive `ModalBottomSheet` w/ semantic tonal cards & actions |
| Selected Day | Modal Bottom Sheet | `SelectedDaySheet` (`ModalBottomSheet`) | M3 Expressive `ModalBottomSheet` w/ preview tap + mark done |
| Country Picker | Modal Bottom Sheet | Inline `ModalBottomSheet` in `HolidaysScreen` | Reusable M3 `ModalBottomSheet` searchable/accessible picker |
| Create Template | Modal Bottom Sheet | `CreateTemplateSheet` in `ModalBottomSheet` | M3 `ModalBottomSheet` w/ IME padding & segmented/chip category selector |
| Picker Fields | Custom `Popup` | `BottomSheetPicker` (`Popup` + `AnimatedVisibility` + `AppCard`) | M3 `ModalBottomSheet` or `ExposedDropdownMenuBox` |
| Date & Time | Dialogs | `DateTimePickerDialog` (`DatePickerDialog` + `AlertDialog`/`TimePicker`) & inline `TimePicker` in `NotificationPrefsForm` | M3 `DatePickerDialog` & `TimePicker` dialog driven by `MaterialTheme.colorScheme` |
| Main Overflow Menu | Custom `Popup` | `PopupMenu` / `PopupMenuItem` | M3 `DropdownMenu` & `DropdownMenuItem` |
| Auth Conflict / Set Password | Dialogs | `AlertDialog` in `LoginScreen` w/ hardcoded `BgElevated` | M3 `AlertDialog` w/ semantic roles & validation feedback |
| Delete Confirmations | Dialogs | `AlertDialog` in `PersonDetail`, `EditReminder`, `ReminderPreview`, `Settings` | Shared reusable destructive confirmation M3 `AlertDialog` |
| Calendar Manual Guide | Dialog | `AlertDialog` in `SettingsScreen` | M3 `AlertDialog` |
| Clear Cache Confirm | Dialog | `AlertDialog` in `SettingsScreen` | M3 `AlertDialog` |
| Crash Log Dialog | Dialog | `AlertDialog` in `MainActivity` | M3 `AlertDialog` using string resources |
| Retry / Error Feedback | Floating Box / `SnackbarHost` | `AppRetrySnackbar` (`Box` + `zIndex(25f)`) + custom `Snackbar` | Standard M3 `SnackbarHost` / `Snackbar` with action & dismiss |
| Pull-to-Refresh | Pull-to-refresh overlay | `AppPullToRefresh` w/ hardcoded `topPadding = 96.dp` & `zIndex(50f)` | M3 `PullToRefreshBox` properly inset inside `Scaffold` content bounds |

---

## 4. Existing Reusable Components & Theme Audit

### Current UI Components (`ui/components/`)
- **To replace / retire:** `AppScaffold`, `AppCard`, `AppButton`, `AppTextField`, `TopBar`, `CircledBackButton`, `NavTab`, `NavTabs`, `PopupMenu`, `BottomSheetPicker`, `Dialog`, `FilterChip`, `SegmentedControl`, `Slider`, `Snackbar`, `Spinner`, `Switch`, `TabBar`, `Toast`, `ThemePrefs`, `ThemeStyle`, `ThemeEffects`, `AppRetrySnackbar`, `PullToRefresh`, `ContentSkeletons`, `EmptyState`, `SwipeDeleteBackground`.
- **To keep & modernize onto Design System:** `AppIcon`, `AppIcons`, `GoogleLogo`, `CalendarGrid`, `UpcomingPanel`, `DateTile`, `DateTimePickerDialog`, `NotificationPrefsForm`, `NotificationPrefsStore`, `ResilientBrandImage`.
- **Dead / template files to delete in Phase 10:** `ui/utils/BlurModifier.kt`, `ui/utils/DampedDragAnimation.kt`, `ui/utils/DragGestureInspector.kt`, `ui/utils/InteractiveHighlight.kt`, `ui/utils/LoremIpsum.kt`, `ui/utils/ProgressConverter.kt`, `ui/theme/UIImprovementNotes.kt`, `data/DataRepository.kt`.

### Current Theme & Styling Problems
1. **No Light Mode, AMOLED Mode, or Dynamic Color:** `RemindmeMobileTheme` only defines a static `DarkColorScheme` with `surfaceTint = Color.Transparent` and hardcoded hex colors (`BgCanvas = 0xFF06070A`, `BgElevated = 0xFF1E2029`, `Accent500 = 0xFF3B82F6`).
2. **Hardcoded Colors in Screens:** Nearly every screen bypasses `MaterialTheme.colorScheme` by directly importing `TextPrimary`, `TextSecondary`, `TextTertiary`, `Accent500`, `StateDanger`, `StateSuccess`, `Color.White`, `Color(0xFF1A1A2E)`.
3. **Fake "Glass" System:** `AppScaffold` renders a hardcoded dark-blue gradient (`#1A1A2E -> #16213E -> #0F3460`), and `ThemeStyle.Glass` overlays semi-transparent blue-tinted cards while `ThemeEffects.kt` applies `Modifier.blur()` (expensive and unused/glitchy).
4. **Hardcoded Strings & Layout Hacks:** Virtually all labels, errors, empty states, and titles are hardcoded in Kotlin files rather than `strings.xml`. `MainScreen` tabs hardcode `padding(top = 140.dp, bottom = 120.dp)` and ignore `AppScaffold`'s `PaddingValues`.
5. **Emoji in UI:** `AppConstants.ZODIAC_GLYPHS` injects Unicode symbol glyphs (`♈`..`♓`) into `PersonDetailScreen`.
6. **Hardcoded Typography & Corner Radii:** `fontSize = 14.sp`, `borderRadius = 16.dp`, etc. scattered throughout every file.

---

## 5. Loading, Error, Empty, Offline, and Success States Audit

- **Loading:**
  - `AuthCheck`: Hardcoded gradient screen with `"RemindME"` text only (no progress indicator or M3 splash transition).
  - `People`, `Subscriptions`, `Tasks`, `Notifications`: Skeletons (`ContentSkeletons.kt`) without shimmer/smooth transition; `Search` & `Templates` show `LinearProgressIndicator`; `PersonDetail`, `ReminderPreview`, `EditReminder`, `Holidays` show `Spinner()`.
- **Error:**
  - `Dashboard`, `People`, `Subscriptions`, `Tasks`, `Holidays` show floating `AppRetrySnackbar` (overlapping bottom bar/FAB unless manually padded).
  - `Add*`, `EditReminder`, `PersonDetail`, `Templates`, `Settings` show `SnackbarHostState` messages (some never clear error state after display).
  - `Login` / `MagicLink`: inline banner or error step. Notice `LoginUiState.error` is set on validation errors in `LoginViewModel` (`"Please enter email and password"`), while `LoginScreen` only displays `uiState.message` and ignores `uiState.error`!! (Critical existing bug discovered during audit!)
- **Empty:**
  - `People`, `Subscriptions`, `Tasks`, `Notifications`, `Templates`, `Search`, `UpcomingPanel`, `SelectedDaySheet`, `Settings` delivery logs each have inconsistent empty layouts (some use drawable illustrations, some plain text, some nested `Box` padding).
- **Offline:**
  - `OfflineReminderRepository` caches SQLite snapshots and queues pending ops, `Navigation.kt` detects offline cached session via `ConnectivityManager`. However, **there is no visible offline/sync status indicator** in the UI to tell users when they are viewing cached data or have pending offline changes!
- **Success:**
  - Form screens pop back immediately; Settings displays toast/snackbar or `"Saved (Xh)"` badge.

---

## 6. Accessibility, Performance & Deprecated API Audit

### Accessibility Issues
1. **Touch Targets < 48dp:**
   - `UpcomingPanel` Snooze / Mark Done / Edit icons (`~34dp`), `TasksScreen` Mark Done (`~40dp`), `CalendarGrid` Prev/Next buttons (`32dp`) and `ViewChip`, `AddTaskScreen` icon picker (`22dp` inner `Box` clickable instead of outer card!), `SettingsScreen` nudge chips (`~38dp`), `NavTab` missing labels.
2. **Missing Semantics & Content Descriptions:**
   - Bottom nav tabs (`NavTabs`) have no text labels and `contentDescription = null`.
   - Main FAB is an `AppCard` with `.clickable` and no `Role.Button` or `contentDescription`.
   - `DateTile` and `PickerField` lack button/selection semantics.
   - `HolidaysScreen` subscribed items show `AppIcons.ArrowBack` as a cryptic swipe hint with no accessible tap button to remove.
   - `AddTaskScreen` icon choices ignore `icon.third` descriptions for TalkBack.
3. **Font Scaling Clipping:**
   - `PersonDetailScreen` `StatCard` enforces `Modifier.aspectRatio(2.5f)` inside a `heightIn(max = 300.dp)` grid — clips text at 1.5x–2.0x font scales.
   - `CalendarGrid` `DayCell` uses `aspectRatio(1.0f)` / `0.65f` and `heightIn(max = 300.dp)`.
4. **No Reduced Motion Support:** Animations ignore `Settings.Global.ANIMATOR_DURATION_SCALE` and have no in-app reduced-motion toggle.
5. **Contrast Issues:** `Copy webcal link` in `SettingsScreen` renders an `Accent500` icon on an `Accent500` button background (zero contrast!).

### Performance Bottlenecks
1. `DashboardScreen` uses `Column.verticalScroll` with nested `LazyVerticalGrid`s (`heightIn(max = 300.dp)`) and `UpcomingPanel` renders a `Column` with `forEach` rather than lazy items.
2. `CalendarGrid` calls `LocalDate.now()` inside every `DayCell` recomposition and creates a mutable non-synchronized `colorCache`.
3. `collectAsState()` used instead of `collectAsStateWithLifecycle()`.
4. `Modifier.blur()` in `ThemeEffects.kt` / `BlurModifier.kt`.
5. `NotificationsViewModel.setupRealtime()` does not unsubscribe its Supabase channel in `onCleared()`.

### Deprecated / Broken APIs
1. **`androidTest/.../MainScreenTest.kt`:** Fails to compile (`Unresolved reference 'MainScreen'` expecting `List<String>`).
2. **`MainActivity.kt`:** `WindowCompat.setDecorFitsSystemWindows(window, false)` is redundant/deprecated alongside `enableEdgeToEdge()`; `themes.xml` sets deprecated `statusBarColor` / `navigationBarColor`.
3. **`NotificationsScreen.kt` / `TabBar.kt`:** Uses deprecated `TabRow` + `TabRowDefaults.tabIndicatorOffset` instead of `PrimaryTabRow` / `SecondaryTabRow`.
4. **`SettingsViewModel.kt`:** `PackageManager.getPackageInfo(String, Int)` deprecated on API 33+.
5. **`Navigation.kt`:** Unstructured `CoroutineScope(Dispatchers.IO).launch` inside `@Composable` `LaunchedEffect`.

---

## 7. Baseline Verification Results

- `./gradlew.bat test assembleDebug`: **PASSED** (46 tasks, `BUILD SUCCESSFUL`). Existing unit tests in `OccurrenceSchedulerTest` passed.
- `./gradlew.bat compileDebugAndroidTestKotlin`: **FAILED** due to stale template test `app/src/androidTest/java/com/remindme/app/ui/main/MainScreenTest.kt`.
