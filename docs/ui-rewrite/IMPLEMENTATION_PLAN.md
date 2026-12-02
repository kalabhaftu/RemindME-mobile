# Implementation Plan — Material 3 Expressive Rewrite

## Execution Phases

### Phase 1: Repository Inspection, Branch Creation, Audit & Baseline Testing [COMPLETED]
- Inspect `RemindME-mobile` source code, Gradle build, CI workflows, and resources.
- Create branch `feat/material3-expressive-rewrite` from clean `main`.
- Run baseline `./gradlew.bat test assembleDebug` and `./gradlew.bat compileDebugAndroidTestKotlin`.
- Initialize `docs/ui-rewrite/*` documentation suite.

### Phase 2: Dependency Verification & Design System Foundation
- Upgrade `compose-bom` to `2026.11.01` (Material 3 `1.5.0` stable with M3 Expressive APIs) and add:
  - `androidx.compose.material3:material3-adaptive-navigation-suite`
  - `androidx.compose.material3.adaptive:adaptive`, `adaptive-layout`, `adaptive-navigation`, `adaptive-navigation3` (`1.3.0`)
  - `androidx.navigation3:*` (`1.1.1`)
  - `androidx.datastore:datastore-preferences` (`1.2.1`/`1.3.0`)
  - `androidx.core:core-splashscreen` (`1.2.0`)
- Verify build compatibility with `compileSdk = 36`, `targetSdk = 35`, `minSdk = 24`, and document any `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` usage in `DECISIONS.md`.
- Build `ui/designsystem/tokens/`, `ui/designsystem/theme/`, `ui/designsystem/motion/`, `ui/preferences/` (DataStore).

### Phase 3: Centralized Theming, Customization, Components & Motion
- Implement `AppearancePreferences` + `AppearancePreferencesRepository` (DataStore) supporting theme mode (`System`, `Light`, `Dark`, `AMOLED`), dynamic colors, curated palettes, custom accent color, content density (`Standard`, `Compact`), and motion preferences (`Follow System`, `Expressive`, `Reduced`, `None`).
- Build M3 Expressive reusable components in `ui/designsystem/components/`:
  - Buttons, icon buttons, expressive segmented/button groups, loading indicators (`LoadingIndicator` / `ContainedLoadingIndicator`), cards, `AppTextField` (M3 `OutlinedTextField` / `TextField`), `DateTile`, `PickerBottomSheet`, `DateTimePickerDialog`, `ConfirmationDialog`, `EmptyState`, `ErrorState`, `OfflineStatusBanner`, `SkeletonShimmer`, `SwipeToDeleteContainer`, `PullToRefreshContainer`.
- Wire `RemindMeTheme` into `MainActivity` with dynamic `enableEdgeToEdge(statusBarStyle, navigationBarStyle)`.

### Phase 4: Adaptive Application Shell & Navigation
- Implement `ui/adaptive/` helpers (`currentWindowAdaptiveInfo`, `WindowWidthSizeClass` / `WindowSizeClass` breakpoints, foldable posture checks, max content widths, adaptive grid counts).
- Rebuild `Navigation.kt` with `NavDisplay` + `rememberListDetailSceneStrategy()` (`adaptive-navigation3`) so list screens (`People`, `Subscriptions`, `Tasks`) and detail/preview/edit destinations transform into genuine two-pane list-detail layouts on medium/expanded/foldable screens!
- Rebuild `MainScreen` using `NavigationSuiteScaffold` (bottom `NavigationBar` on compact phones, `NavigationRail` on medium/landscape/tablets, `NavigationDrawer` / rail on expanded screens) + adaptive `TopAppBar` + `FloatingActionButton` / `ExtendedFloatingActionButton` + predictive back + state preservation (`rememberSaveable`).
- Add `core-splashscreen` + themed `AuthCheck` loading experience.

### Phase 5: Complete Screen-by-Screen UI Rewrite
Rewrite every screen natively with M3 Expressive + adaptive layouts + lifecycle-aware collection (`collectAsStateWithLifecycle`) + localized string resources (`strings.xml`):
1. `AuthCheck` / `LoginScreen` / `MagicLinkScreen` (and fix `LoginUiState.error` display bug!).
2. `DashboardScreen` (adaptive 2-pane dashboard on expanded screens: Calendar left, Stats + Upcoming right; `CalendarGrid` without fixed nested scroll caps; `UpcomingPanel` with `FilterChip`s & 48dp accessible action buttons).
3. `PeopleScreen` & `PersonDetailScreen` (adaptive list-detail compatible, clean zodiac icons/labels without emojis, scalable stat tiles).
4. `SubscriptionsScreen`, `TasksScreen`, `HolidaysScreen` (accessible remove action + swipe-to-delete, responsive cards).
5. `AddPersonScreen`, `AddSubscriptionScreen`, `AddTaskScreen`, `EditReminderScreen`, `ReminderPreviewScreen` (adaptive centered form columns, accessible 48dp icon picker, clean M3 `DatePicker`/`TimePicker`, template pre-fill support).
6. `SearchScreen` (M3 `SearchBar` / docked input, filter & empty/offline/error states).
7. `TemplatesScreen` (apply template pre-fills name/notes, create sheet).
8. `NotificationsScreen` (`PrimaryTabRow`, unread indicators, empty/loading/error states) & `NotificationHelpScreen`.
9. `SettingsScreen` (grouped M3 Expressive settings cards, fixed Contrast bug on Copy button, Telegram setup, Notification defaults, Calendar link, Contact/JSON import-export, Account/Danger zone).

### Phase 6: Secondary Surfaces, Dialogs, Overlays & States
- Audit and polish every `ModalBottomSheet` (`QuickAddSheet`, `SelectedDaySheet`, `CreateTemplateSheet`, `PickerSheet`, `CountryPickerSheet`), `AlertDialog` (Conflict, SetPassword, Delete, ClearCache, CalendarGuide, CrashLog), `DropdownMenu`, `SnackbarHost`, offline/sync banner, loading/empty/error states.

### Phase 7: Appearance Settings & Personalization Screen
- Build dedicated `AppearanceSettingsScreen` (replacing `ThemeSelectorScreen`) with live interactive preview card, Theme Mode selector, Material You dynamic color toggle, Curated Color Theme swatches, Custom Accent palette picker, Content Density selector, Motion & Animation mode selector, and Restore Defaults button.

### Phase 8: Accessibility, Adaptive & Animation Refinement
- Audit TalkBack semantics, focus order, 48dp minimum touch targets across every clickable element, 200% font scale wrapping, RTL padding (`start`/`end`), contrast ratios across Light/Dark/AMOLED/Dynamic themes, reduced-motion behavior, and foldable posture adaptation.

### Phase 9: Performance Optimization & Testing
- Verify stable keys in all `LazyColumn`/`LazyVerticalGrid`, eliminate main-thread work and unnecessary allocations, fix `NotificationsViewModel` realtime channel cleanup, verify `BaselineProfile` feasibility.
- Write comprehensive unit tests (ViewModel / preferences / theme / occurrence logic) and Compose UI tests (`MainScreenTest` rewritten + theme/adaptive/accessibility/screen tests).
- Run `./gradlew.bat testDebugUnitTest lintDebug assembleDebug` and `compileDebugAndroidTestKotlin`.

### Phase 10: Cleanup of Obsolete Code & Resources
- Remove unused legacy components (`AppScaffold`, `AppCard`, `AppButton`, `NavTabs`, `PopupMenu`, `ThemeEffects`, `ThemePrefs`, `ThemeStyle`, `BlurModifier`, `DampedDragAnimation`, `LoremIpsum`, `UIImprovementNotes`, `DataRepository`, unused `libs.versions.toml` KMP/kyant entries, obsolete colors).
- Keep all unused resources check clean (`lintDebug` / manual scan).

### Phase 11: Final Validation, Documentation & Git Commits
- Run full test suite, debug & release-config verification (`assembleDebug`, `testDebugUnitTest`, `compileDebugAndroidTestKotlin`).
- Update all `docs/ui-rewrite/*.md` files to match final state.
- Ensure clean commit history on `feat/material3-expressive-rewrite` without modifying `main`.
