# Screen & Surface Rewrite Checklist

## Primary Screens & Navigation Destinations
- [ ] `AuthCheck` / Splash Screen (`MainActivity` + `Navigation.kt`)
- [ ] `LoginScreen` (`ui/screens/login/LoginScreen.kt`)
- [ ] `MagicLinkScreen` (`ui/screens/login/MagicLinkScreen.kt`)
- [ ] `MainScreen` Shell (`NavigationSuiteScaffold` + TopBar + Overflow Menu + FAB)
- [ ] `DashboardScreen` (Tab 0 + Calendar + UpcomingPanel)
- [ ] `PeopleScreen` (Tab 1)
- [ ] `SubscriptionsScreen` (Tab 2)
- [ ] `TasksScreen` (Tab 3)
- [ ] `HolidaysScreen` (Tab 4)
- [ ] `AddPersonScreen` / `EditPerson`
- [ ] `AddSubscriptionScreen` / `EditSubscription`
- [ ] `AddTaskScreen` / `EditTask`
- [ ] `EditReminderScreen`
- [ ] `PersonDetailScreen`
- [ ] `ReminderPreviewScreen`
- [ ] `SearchScreen`
- [ ] `TemplatesScreen`
- [ ] `NotificationsScreen` (Upcoming / In-App / Missed tabs)
- [ ] `NotificationHelpScreen`
- [ ] `SettingsScreen`
- [ ] `AppearanceSettingsScreen` (replacing `ThemeSelectorScreen`)

## Secondary Surfaces, Sheets, Dialogs & States
- [ ] `QuickAddSheet` (ModalBottomSheet)
- [ ] `SelectedDaySheet` (ModalBottomSheet)
- [ ] `CreateTemplateSheet` (ModalBottomSheet)
- [ ] Country Picker Sheet (ModalBottomSheet)
- [ ] Generic Option Picker Sheet (replacing `BottomSheetPicker` Popup)
- [ ] Date & Time Picker Dialogs (`DatePickerDialog`, `TimePicker` Dialog)
- [ ] Overflow & Contextual Menus (`DropdownMenu`)
- [ ] Auth Conflict & Set Password Dialogs
- [ ] Delete Confirmations & Clear Cache Confirmation Dialogs
- [ ] Calendar Manual Setup Guide Dialog
- [ ] Crash Recovery Dialog (`MainActivity`)
- [ ] Offline / Sync Pending Indicator Banner
- [ ] Unified Error / Retry Snackbar (`SnackbarHost`)
- [ ] Loading Skeletons & M3 Expressive `LoadingIndicator`
- [ ] Empty States (Unified accessible empty state across all tabs/lists)
- [ ] Pull-to-Refresh (`PullToRefreshBox`)
