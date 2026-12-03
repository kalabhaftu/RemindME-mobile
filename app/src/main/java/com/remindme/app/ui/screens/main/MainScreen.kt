package com.remindme.app.ui.screens.main

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import com.remindme.app.R
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeOfflineBanner
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.navigation.AddPerson
import com.remindme.app.ui.navigation.AddSubscription
import com.remindme.app.ui.navigation.AddTask
import com.remindme.app.ui.navigation.Notifications
import com.remindme.app.ui.navigation.PersonDetail
import com.remindme.app.ui.navigation.ReminderPreview
import com.remindme.app.ui.navigation.Search
import com.remindme.app.ui.navigation.Settings
import com.remindme.app.ui.navigation.Templates
import com.remindme.app.ui.navigation.ThemeSelector
import com.remindme.app.ui.navigation.editDestinationFor
import com.remindme.app.ui.preferences.LocalIsOffline
import com.remindme.app.ui.screens.dashboard.DashboardScreen
import com.remindme.app.ui.screens.holidays.HolidaysScreen
import com.remindme.app.ui.screens.people.PeopleScreen
import com.remindme.app.ui.screens.subscriptions.SubscriptionsScreen
import com.remindme.app.ui.screens.tasks.TasksScreen

private enum class MainTab(
    @param:StringRes val titleRes: Int,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    DASHBOARD(R.string.app_name, R.string.nav_dashboard, AppIcons.Home),
    PEOPLE(R.string.nav_people, R.string.nav_people, AppIcons.People),
    SUBSCRIPTIONS(R.string.nav_subscriptions, R.string.nav_subscriptions, AppIcons.CreditCard),
    TASKS(R.string.nav_tasks, R.string.nav_tasks, AppIcons.CheckCircle),
    HOLIDAYS(R.string.nav_holidays, R.string.nav_holidays, AppIcons.CalendarToday)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var quickAddExpanded by rememberSaveable { mutableStateOf(false) }
    var overflowExpanded by rememberSaveable { mutableStateOf(false) }

    val selectedTab = MainTab.entries.getOrElse(selectedTabIndex) { MainTab.DASHBOARD }
    val adaptiveInfo = currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true)
    val layoutType = NavigationSuiteScaffoldDefaults.navigationSuiteType(adaptiveInfo)
    val adaptive = RemindMeThemeTokens.motion
    val isOffline = LocalIsOffline.current
    val haptic = LocalHapticFeedback.current
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    BackHandler(enabled = quickAddExpanded) {
        quickAddExpanded = false
    }

    NavigationSuiteScaffold(
        modifier = modifier.fillMaxSize(),
        layoutType = layoutType,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        navigationSuiteItems = {
            MainTab.entries.forEachIndexed { index, tab ->
                val selected = selectedTabIndex == index
                item(
                    selected = selected,
                    onClick = {
                        if (selectedTabIndex != index) {
                            adaptive.performSelectionHaptic(haptic)
                            selectedTabIndex = index
                            quickAddExpanded = false
                        }
                    },
                    icon = {
                        RemindMeIcon(
                            iconRes = tab.iconRes,
                            contentDescription = stringResource(tab.labelRes),
                            size = SizeTokens.iconLg
                        )
                    },
                    label = { Text(text = stringResource(tab.labelRes)) },
                    alwaysShowLabel = true
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0),
            topBar = {
                RemindMeTopAppBar(
                    title = stringResource(selectedTab.titleRes),
                    scrollBehavior = scrollBehavior,
                    actions = {
                        RemindMeIconButton(
                            onClick = { onItemClick(Search) },
                            iconRes = AppIcons.Search,
                            contentDescription = stringResource(R.string.nav_search)
                        )
                        RemindMeIconButton(
                            onClick = { onItemClick(Notifications) },
                            iconRes = AppIcons.Notifications,
                            contentDescription = stringResource(R.string.nav_notifications)
                        )
                        Box {
                            RemindMeIconButton(
                                onClick = { overflowExpanded = true },
                                iconRes = AppIcons.MoreVert,
                                contentDescription = stringResource(R.string.action_more_options)
                            )
                            DropdownMenu(
                                expanded = overflowExpanded,
                                onDismissRequest = { overflowExpanded = false },
                                shape = ShapeTokens.small,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(R.string.nav_templates)) },
                                    leadingIcon = {
                                        RemindMeIcon(
                                            iconRes = AppIcons.Book,
                                            contentDescription = null,
                                            size = SizeTokens.iconMd
                                        )
                                    },
                                    onClick = {
                                        overflowExpanded = false
                                        onItemClick(Templates)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(R.string.nav_appearance)) },
                                    leadingIcon = {
                                        RemindMeIcon(
                                            iconRes = AppIcons.WbSunny,
                                            contentDescription = null,
                                            size = SizeTokens.iconMd
                                        )
                                    },
                                    onClick = {
                                        overflowExpanded = false
                                        onItemClick(ThemeSelector)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(R.string.nav_settings)) },
                                    leadingIcon = {
                                        RemindMeIcon(
                                            iconRes = AppIcons.Settings,
                                            contentDescription = null,
                                            size = SizeTokens.iconMd
                                        )
                                    },
                                    onClick = {
                                        overflowExpanded = false
                                        onItemClick(Settings)
                                    }
                                )
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                when (selectedTab) {
                    MainTab.DASHBOARD -> {
                        val isOpen = quickAddExpanded
                        FloatingActionButtonMenu(
                            expanded = isOpen,
                            button = {
                                ToggleFloatingActionButton(
                                    checked = isOpen,
                                    onCheckedChange = {
                                        adaptive.performSelectionHaptic(haptic)
                                        quickAddExpanded = it
                                    },
                                    containerColor = ToggleFloatingActionButtonDefaults.containerColor(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    val motion = RemindMeThemeTokens.motion
                                    val expandedFraction = checkedProgress > 0.5f
                                    val iconModifier = if (motion.isOff) {
                                        Modifier
                                    } else {
                                        Modifier.animateIcon(checkedProgress = { checkedProgress })
                                    }
                                    RemindMeIcon(
                                        iconRes = if (expandedFraction) AppIcons.Close else AppIcons.Add,
                                        contentDescription = if (isOpen) {
                                            stringResource(R.string.action_close_quick_add)
                                        } else {
                                            stringResource(R.string.action_open_quick_add)
                                        },
                                        modifier = iconModifier,
                                        tint = if (expandedFraction) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        }
                                    )
                                }
                            }
                        ) {
                            FloatingActionButtonMenuItem(
                                onClick = {
                                    quickAddExpanded = false
                                    onItemClick(AddPerson)
                                },
                                text = { Text(text = stringResource(R.string.quick_add_person)) },
                                icon = {
                                    RemindMeIcon(
                                        iconRes = AppIcons.UserRoundPlus,
                                        contentDescription = null,
                                        size = SizeTokens.iconMd
                                    )
                                }
                            )
                            FloatingActionButtonMenuItem(
                                onClick = {
                                    quickAddExpanded = false
                                    onItemClick(AddSubscription)
                                },
                                text = { Text(text = stringResource(R.string.quick_add_subscription)) },
                                icon = {
                                    RemindMeIcon(
                                        iconRes = AppIcons.CreditCard,
                                        contentDescription = null,
                                        size = SizeTokens.iconMd
                                    )
                                }
                            )
                            FloatingActionButtonMenuItem(
                                onClick = {
                                    quickAddExpanded = false
                                    onItemClick(AddTask)
                                },
                                text = { Text(text = stringResource(R.string.quick_add_task)) },
                                icon = {
                                    RemindMeIcon(
                                        iconRes = AppIcons.NoteAdd,
                                        contentDescription = null,
                                        size = SizeTokens.iconMd
                                    )
                                }
                            )
                            FloatingActionButtonMenuItem(
                                onClick = {
                                    quickAddExpanded = false
                                    selectedTabIndex = MainTab.HOLIDAYS.ordinal
                                },
                                text = { Text(text = stringResource(R.string.quick_add_holiday)) },
                                icon = {
                                    RemindMeIcon(
                                        iconRes = AppIcons.CalendarToday,
                                        contentDescription = null,
                                        size = SizeTokens.iconMd
                                    )
                                }
                            )
                        }
                    }
                    MainTab.PEOPLE -> {
                        TabContextualFab(
                            iconRes = AppIcons.UserRoundPlus,
                            label = stringResource(R.string.add_person_title),
                            extended = com.remindme.app.ui.adaptive.rememberRemindMeAdaptiveLayout().isMediumOrExpanded,
                            onClick = { onItemClick(AddPerson) }
                        )
                    }
                    MainTab.SUBSCRIPTIONS -> {
                        TabContextualFab(
                            iconRes = AppIcons.AddCard,
                            label = stringResource(R.string.add_subscription_title),
                            extended = com.remindme.app.ui.adaptive.rememberRemindMeAdaptiveLayout().isMediumOrExpanded,
                            onClick = { onItemClick(AddSubscription) }
                        )
                    }
                    MainTab.TASKS -> {
                        TabContextualFab(
                            iconRes = AppIcons.NoteAdd,
                            label = stringResource(R.string.add_task_title),
                            extended = com.remindme.app.ui.adaptive.rememberRemindMeAdaptiveLayout().isMediumOrExpanded,
                            onClick = { onItemClick(AddTask) }
                        )
                    }
                    MainTab.HOLIDAYS -> {
                        // Holidays tab uses inline country + holiday toggles.
                    }
                }
            }
        ) { innerPadding: PaddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                RemindMeOfflineBanner(visible = isOffline)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (selectedTab) {
                        MainTab.DASHBOARD -> DashboardScreen(
                            onNavigateToAddPerson = { onItemClick(AddPerson) },
                            onNavigateToAddSubscription = { onItemClick(AddSubscription) },
                            onNavigateToAddTask = { onItemClick(AddTask) },
                            onNavigateToHolidays = { selectedTabIndex = MainTab.HOLIDAYS.ordinal },
                            onNavigateToPreview = { onItemClick(ReminderPreview(it)) },
                            onNavigateToEdit = { onItemClick(editDestinationFor(it)) }
                        )
                        MainTab.PEOPLE -> PeopleScreen(
                            onNavigateToDetail = { onItemClick(PersonDetail(it)) }
                        )
                        MainTab.SUBSCRIPTIONS -> SubscriptionsScreen(
                            onNavigateToPreview = { onItemClick(ReminderPreview(it)) }
                        )
                        MainTab.TASKS -> TasksScreen(
                            onNavigateToPreview = { onItemClick(ReminderPreview(it)) }
                        )
                        MainTab.HOLIDAYS -> HolidaysScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun TabContextualFab(
    @DrawableRes iconRes: Int,
    label: String,
    extended: Boolean,
    onClick: () -> Unit
) {
    if (extended) {
        ExtendedFloatingActionButton(
            onClick = onClick,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            icon = {
                RemindMeIcon(
                    iconRes = iconRes,
                    contentDescription = null,
                    size = SizeTokens.iconLg
                )
            },
            text = { Text(text = label) }
        )
    } else {
        FloatingActionButton(
            onClick = onClick,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            RemindMeIcon(
                iconRes = iconRes,
                contentDescription = label,
                size = SizeTokens.iconLg
            )
        }
    }
}
