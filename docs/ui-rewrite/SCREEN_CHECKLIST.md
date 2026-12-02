# Screen & Surface Rewrite Checklist

## Primary Screens & Navigation Destinations
- [x] `AuthCheck` / Splash Screen (`MainActivity` + `Navigation.kt`)
- [x] `LoginScreen` (`ui/screens/login/LoginScreen.kt`)
- [x] `MagicLinkScreen` (`ui/screens/login/MagicLinkScreen.kt`)
- [x] `MainScreen` Shell (`NavigationSuiteScaffold` + TopBar + Overflow Menu + FAB)
- [x] `DashboardScreen` (Tab 0 + Calendar + UpcomingPanel)
- [x] `PeopleScreen` (Tab 1)
- [x] `SubscriptionsScreen` (Tab 2)
- [x] `TasksScreen` (Tab 3)
- [x] `HolidaysScreen` (Tab 4)
- [x] `AddPersonScreen` / `EditPerson`
- [x] `AddSubscriptionScreen` / `EditSubscription`
- [x] `AddTaskScreen` / `EditTask`
- [x] `EditReminderScreen`
- [x] `PersonDetailScreen`
- [x] `ReminderPreviewScreen`
- [x] `SearchScreen`
- [x] `TemplatesScreen`
- [x] `NotificationsScreen` (Upcoming / In-App / Missed tabs)
- [x] `NotificationHelpScreen`
- [ ] `SettingsScreen`
- [ ] `AppearanceSettingsScreen` (replacing `ThemeSelectorScreen`)

## Secondary Surfaces, Sheets, Dialogs & States
- [x] `QuickAddSheet` (ModalBottomSheet) + M3 `FloatingActionButtonMenu` on Dashboard
- [x] `SelectedDaySheet` (ModalBottomSheet)
- [x] `CreateTemplateSheet` (ModalBottomSheet)
- [x] Country Picker Sheet (ModalBottomSheet)
- [x] Generic Option Picker Sheet (replacing `BottomSheetPicker` Popup)
- [x] Date & Time Picker Dialogs (`DatePickerDialog`, `TimePicker` Dialog)
- [x] Overflow & Contextual Menus (`DropdownMenu`)
- [x] Auth Conflict & Set Password Dialogs
- [/] Delete Confirmations & Clear Cache Confirmation Dialogs (`PersonDetail`, `EditReminder`, `ReminderPreview` done; `Settings` pending)
- [ ] Calendar Manual Setup Guide Dialog
- [x] Crash Recovery Dialog (`MainActivity`)
- [x] Offline / Sync Pending Indicator Banner
- [x] Unified Error / Retry Snackbar (`SnackbarHost`)
- [x] Loading Skeletons & M3 Expressive `LoadingIndicator`
- [x] Empty States (Unified accessible empty state across all tabs/lists)
- [x] Pull-to-Refresh (`PullToRefreshBox`)
