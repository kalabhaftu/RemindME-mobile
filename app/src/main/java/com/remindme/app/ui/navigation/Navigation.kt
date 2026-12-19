package com.remindme.app.ui.navigation

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.remindme.app.R
import com.remindme.app.data.AuthCache
import com.remindme.app.data.remote.AuthDeepLinkHandler
import com.remindme.app.data.remote.AuthDeepLinkState
import com.remindme.app.data.remote.SupabaseManager
import com.remindme.app.data.repository.OfflineReminderRepository
import com.remindme.app.data.repository.ReminderRepository
import com.remindme.app.domain.models.CategoryType
import com.remindme.app.services.OfflineSyncScheduler
import com.remindme.app.services.PushTokenRegistrar
import com.remindme.app.ui.designsystem.components.RemindMeLoadingIndicator
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.preferences.hasValidatedInternet
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.screens.add.AddPersonScreen
import com.remindme.app.ui.screens.add.AddSubscriptionScreen
import com.remindme.app.ui.screens.add.AddTaskScreen
import com.remindme.app.ui.screens.edit.EditReminderScreen
import com.remindme.app.ui.screens.login.LoginScreen
import com.remindme.app.ui.screens.login.MagicLinkScreen
import com.remindme.app.ui.screens.login.RemindMeSetPasswordDialog
import com.remindme.app.ui.screens.main.MainScreen
import com.remindme.app.ui.screens.notifications.NotificationHelpScreen
import com.remindme.app.ui.screens.notifications.NotificationsScreen
import com.remindme.app.ui.screens.peopledetail.PersonDetailScreen
import com.remindme.app.ui.screens.preview.ReminderPreviewScreen
import com.remindme.app.ui.screens.search.SearchScreen
import com.remindme.app.ui.screens.settings.SettingsScreen
import com.remindme.app.ui.screens.settings.ThemeSelectorScreen
import com.remindme.app.ui.screens.templates.TemplatesScreen
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun MainNavigation(
    openReminderId: String? = null,
    openReminderCategory: String? = null,
    onReminderOpened: () -> Unit = {},
    onInitialAuthResolved: () -> Unit = {}
) {
    val context = LocalContext.current
    var sessionStatus by remember { mutableStateOf<SessionStatus?>(null) }
    var deferAuthenticatedNavigation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        SupabaseManager.client.auth.sessionStatus.collectLatest { status ->
            sessionStatus = status
        }
    }

    val backStack = rememberNavBackStack(AuthCheck)
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()
    val motion = RemindMeThemeTokens.motion
    val ioScope = rememberCoroutineScope()
    val deepLinkState by AuthDeepLinkHandler.state.collectAsStateWithLifecycle()
    // Callback errors are one-shot UI events. Saving this value can replay an expired-link
    // banner after Android restores the activity even though the callback was already consumed.
    var deepLinkError by remember { mutableStateOf<String?>(null) }
    var showPasswordRecoveryDialog by rememberSaveable { mutableStateOf(false) }
    var recoverySaving by remember { mutableStateOf(false) }
    var recoveryError by remember { mutableStateOf<String?>(null) }

    fun replaceRoot(destination: NavKey) {
        if (backStack.isEmpty()) {
            backStack.add(destination)
            return
        }
        if (backStack.lastOrNull() != destination) {
            backStack.add(destination)
        }
        while (backStack.size > 1) {
            backStack.removeAt(0)
        }
    }

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    LaunchedEffect(sessionStatus) {
        val status = sessionStatus ?: return@LaunchedEffect
        when (status) {
            is SessionStatus.Initializing -> {
                // Keep splash/loading visible until session state resolves.
            }
            is SessionStatus.Authenticated -> {
                val user = SupabaseManager.client.auth.currentUserOrNull()
                if (user != null) {
                    val prevUserId = AuthCache.getUserId(context)
                    if (prevUserId != null && prevUserId != user.id) {
                        withContext(Dispatchers.IO) {
                            val appCtx = context.applicationContext
                            val repo = OfflineReminderRepository(
                                ReminderRepository(SupabaseManager.client, appCtx),
                                appCtx
                            )
                            repo.clearUserData(prevUserId)
                        }
                    }
                    AuthCache.saveUser(context, user.id, user.email)
                }
                OfflineSyncScheduler.runNow(context)
                val top = backStack.lastOrNull()
                if (top == AuthCheck || top == MagicLink ||
                    (top == Login && !deferAuthenticatedNavigation)
                ) {
                    replaceRoot(Main)
                }
                onInitialAuthResolved()
                ioScope.launch(Dispatchers.IO) {
                    runCatching { PushTokenRegistrar.registerCurrentToken() }
                }
            }
            is SessionStatus.NotAuthenticated -> {
                val online = isDeviceOnline(context)
                if (status.isSignOut || online) {
                    AuthCache.clear(context)
                    if (backStack.lastOrNull() != Login) {
                        replaceRoot(Login)
                    }
                } else {
                    val cachedUserId = AuthCache.getUserId(context)
                    if (cachedUserId != null) {
                        if (backStack.lastOrNull() == AuthCheck) {
                            replaceRoot(Main)
                        }
                    } else if (backStack.lastOrNull() != Login) {
                        replaceRoot(Login)
                    }
                }
                onInitialAuthResolved()
            }
            else -> {
                // Supabase emits RefreshFailure for transient network/server
                // errors and retries without deleting its saved session. Keep
                // the local user cache and app shell until auth resolves.
                val cachedUserId = AuthCache.getUserId(context)
                if (cachedUserId != null) {
                    if (backStack.lastOrNull() == AuthCheck) {
                        replaceRoot(Main)
                    }
                } else if (backStack.lastOrNull() != Login) {
                    replaceRoot(Login)
                }
                onInitialAuthResolved()
            }
        }
    }

    LaunchedEffect(deepLinkState) {
        when (val current = deepLinkState) {
            is AuthDeepLinkState.Error -> {
                deepLinkError = current.message
                if (backStack.lastOrNull() == AuthCheck) {
                    replaceRoot(Login)
                }
                onInitialAuthResolved()
                AuthDeepLinkHandler.consumeEvent(current.eventId)
            }
            is AuthDeepLinkState.RecoveryReady -> {
                showPasswordRecoveryDialog = true
                recoveryError = null
                AuthDeepLinkHandler.consumeEvent(current.eventId)
            }
            else -> Unit
        }
    }

    LaunchedEffect(openReminderId, sessionStatus) {
        val isAuthenticated = sessionStatus is SessionStatus.Authenticated
        val hasCachedUser = AuthCache.getUserId(context) != null
        if (openReminderId != null && (isAuthenticated || hasCachedUser)) {
            val destination: NavKey = if (openReminderCategory?.lowercase() == "person") {
                PersonDetail(openReminderId)
            } else {
                ReminderPreview(openReminderId)
            }
            if (backStack.lastOrNull() != destination) {
                if (backStack.lastOrNull() == AuthCheck || backStack.lastOrNull() == Login) {
                    replaceRoot(Main)
                }
                backStack.add(destination)
            }
            onReminderOpened()
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { popBack() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberRemindMeViewModelStoreNavEntryDecorator()
        ),
        sceneStrategies = listOf(listDetailStrategy),
        transitionSpec = {
            motion.screenEnter(forward = true) togetherWith motion.screenExit(forward = true)
        },
        popTransitionSpec = {
            motion.screenEnter(forward = false) togetherWith motion.screenExit(forward = false)
        },
        predictivePopTransitionSpec = { _ ->
            motion.screenEnter(forward = false) togetherWith motion.screenExit(forward = false)
        },
        entryProvider = entryProvider {
            entry<AuthCheck> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            RemindMeLoadingIndicator(
                                size = SizeTokens.iconHero,
                                contained = true
                            )
                            Spacer(modifier = Modifier.height(SpacingTokens.lg))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
            entry<Login> {
                LoginScreen(
                    deepLinkError = deepLinkError,
                    onConsumeDeepLinkError = { deepLinkError = null },
                    onNavigateHome = { replaceRoot(Main) },
                    onNavigateToMagicLink = { backStack.add(MagicLink) },
                    onAuthenticatedNavigationDeferred = { deferAuthenticatedNavigation = it }
                )
            }
            entry<Main>(
                metadata = ListDetailSceneStrategy.listPane(sceneKey = "main")
            ) {
                MainScreen(onItemClick = { navKey -> backStack.add(navKey) })
            }
            entry<AddPerson> {
                AddPersonScreen(onBack = { popBack() })
            }
            entry<AddPersonFromTemplate> { key ->
                AddPersonScreen(
                    initialName = key.initialName,
                    initialNotes = key.initialNotes,
                    onBack = { popBack() }
                )
            }
            entry<AddSubscription> {
                AddSubscriptionScreen(onBack = { popBack() })
            }
            entry<AddSubscriptionFromTemplate> { key ->
                AddSubscriptionScreen(
                    initialName = key.initialName,
                    initialNotes = key.initialNotes,
                    onBack = { popBack() }
                )
            }
            entry<AddTask> {
                AddTaskScreen(onBack = { popBack() })
            }
            entry<AddTaskFromTemplate> { key ->
                AddTaskScreen(
                    initialName = key.initialName,
                    initialNotes = key.initialNotes,
                    onBack = { popBack() }
                )
            }
            entry<EditPerson>(
                metadata = ListDetailSceneStrategy.detailPane(sceneKey = "main")
            ) { key ->
                AddPersonScreen(
                    personId = key.personId,
                    onBack = { popBack() }
                )
            }
            entry<EditSubscription>(
                metadata = ListDetailSceneStrategy.detailPane(sceneKey = "main")
            ) { key ->
                AddSubscriptionScreen(
                    subscriptionId = key.subscriptionId,
                    onBack = { popBack() }
                )
            }
            entry<EditTask>(
                metadata = ListDetailSceneStrategy.detailPane(sceneKey = "main")
            ) { key ->
                AddTaskScreen(
                    taskId = key.taskId,
                    onBack = { popBack() }
                )
            }
            entry<EditReminder>(
                metadata = ListDetailSceneStrategy.detailPane(sceneKey = "main")
            ) { key ->
                EditReminderScreen(
                    reminderId = key.reminderId,
                    onBack = { popBack() }
                )
            }
            entry<ReminderPreview>(
                metadata = ListDetailSceneStrategy.detailPane(sceneKey = "main")
            ) { key ->
                ReminderPreviewScreen(
                    reminderId = key.reminderId,
                    onBack = { popBack() },
                    onEdit = { item -> backStack.add(editDestinationFor(item)) }
                )
            }
            entry<PersonDetail>(
                metadata = ListDetailSceneStrategy.detailPane(sceneKey = "main")
            ) { key ->
                PersonDetailScreen(
                    personId = key.personId,
                    onBack = { popBack() },
                    onEdit = { backStack.add(EditPerson(key.personId)) }
                )
            }
            entry<Search> {
                SearchScreen(
                    onItemClick = { id, category ->
                        if (category == CategoryType.PERSON) {
                            backStack.add(PersonDetail(id))
                        } else {
                            backStack.add(ReminderPreview(id))
                        }
                    },
                    onBack = { popBack() }
                )
            }
            entry<Settings>(
                metadata = ListDetailSceneStrategy.listPane(sceneKey = "settings")
            ) {
                SettingsScreen(
                    onNavigateHome = { replaceRoot(Main) },
                    onNavigateToLogin = { replaceRoot(Login) },
                    onNavigateToThemeSelector = { backStack.add(ThemeSelector) },
                    onNavigateToNotificationHelp = { backStack.add(NotificationHelp) }
                )
            }
            entry<ThemeSelector>(
                metadata = ListDetailSceneStrategy.detailPane(sceneKey = "settings")
            ) {
                ThemeSelectorScreen(onBack = { popBack() })
            }
            entry<MagicLink> {
                MagicLinkScreen(
                    deepLinkError = deepLinkError,
                    onConsumeDeepLinkError = { deepLinkError = null },
                    onNavigateHome = { replaceRoot(Main) },
                    onBack = { popBack() }
                )
            }
            entry<NotificationHelp>(
                metadata = ListDetailSceneStrategy.detailPane(sceneKey = "settings")
            ) {
                NotificationHelpScreen(onBack = { popBack() })
            }
            entry<Templates> {
                TemplatesScreen(
                    onApplyTemplate = { template ->
                        val name = template.name
                        val notes = template.notes_template.orEmpty()
                        when (template.category.lowercase()) {
                            "person" -> backStack.add(AddPersonFromTemplate(name, notes))
                            "subscription" -> backStack.add(AddSubscriptionFromTemplate(name, notes))
                            else -> backStack.add(AddTaskFromTemplate(name, notes))
                        }
                    },
                    onBack = { popBack() }
                )
            }
            entry<Notifications> {
                NotificationsScreen(
                    onOpenReminder = { id -> backStack.add(ReminderPreview(id)) },
                    onBack = { popBack() }
                )
            }
        }
    )

    if (showPasswordRecoveryDialog) {
        val resetSuccessText = stringResource(R.string.auth_reset_password_success)
        val resetFailText = stringResource(R.string.auth_forgot_password_error)
        RemindMeSetPasswordDialog(
            title = stringResource(R.string.auth_reset_password_title),
            body = stringResource(R.string.auth_reset_password_body),
            externalError = recoveryError,
            isSaving = recoverySaving,
            onSave = { newPassword ->
                recoverySaving = true
                recoveryError = null
                ioScope.launch {
                    try {
                        SupabaseManager.client.auth.updateUser {
                            this.password = newPassword
                        }
                        showPasswordRecoveryDialog = false
                        Toast.makeText(context, resetSuccessText, Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        recoveryError = resetFailText
                    } finally {
                        recoverySaving = false
                    }
                }
            },
            onDismiss = {
                showPasswordRecoveryDialog = false
                recoveryError = null
            }
        )
    }
}

private fun isDeviceOnline(context: Context): Boolean = runCatching {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return@runCatching false
    val network = cm.activeNetwork ?: return@runCatching false
    val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
    hasValidatedInternet(
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    )
}.getOrDefault(false)
