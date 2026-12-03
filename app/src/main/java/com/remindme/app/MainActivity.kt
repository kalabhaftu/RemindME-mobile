package com.remindme.app

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindme.app.data.remote.SupabaseManager
import com.remindme.app.services.LaunchUpdateNotifier
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeTextButton
import com.remindme.app.ui.designsystem.theme.LocalIsDarkTheme
import com.remindme.app.ui.designsystem.theme.RemindMeTheme
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.navigation.MainNavigation
import com.remindme.app.ui.preferences.AppearancePreferences
import com.remindme.app.ui.preferences.AppearancePreferencesRepository
import com.remindme.app.ui.preferences.LocalAppearancePreferencesRepository
import com.remindme.app.ui.preferences.LocalIsOffline
import com.remindme.app.ui.preferences.rememberIsOffline
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private var pendingReminderId by mutableStateOf<String?>(null)
    private var pendingReminderCategory by mutableStateOf<String?>(null)
    private var isInitialAuthResolved by mutableStateOf(false)

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Handled cleanly via notification state in settings/task reminder flows.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { !isInitialAuthResolved }

        super.onCreate(savedInstanceState)

        pendingReminderId = intent.getStringExtra("open_reminder_id")
        pendingReminderCategory = intent.getStringExtra("open_reminder_category")

        val prefs = getSharedPreferences("crash_prefs", MODE_PRIVATE)
        val lastCrash = prefs.getString("last_crash", null)

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val sw = java.io.StringWriter()
            throwable.printStackTrace(java.io.PrintWriter(sw))
            prefs.edit(commit = true) { putString("last_crash", sw.toString()) }
            defaultHandler?.uncaughtException(thread, throwable)
        }

        askNotificationPermission()
        LaunchUpdateNotifier.checkOnLaunch(this)
        enableEdgeToEdge()

        setContent {
            val appearanceRepo = remember { AppearancePreferencesRepository(applicationContext) }
            val appearancePreferences by appearanceRepo.preferences.collectAsStateWithLifecycle(
                initialValue = AppearancePreferences()
            )
            val isOffline by rememberIsOffline()

            LaunchedEffect(Unit) {
                // Guarantee splash never lingers indefinitely on degraded offline devices.
                delay(1800L)
                isInitialAuthResolved = true
            }

            RemindMeTheme(preferences = appearancePreferences) {
                val isDarkTheme = LocalIsDarkTheme.current
                LaunchedEffect(isDarkTheme) {
                    val barStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(
                        statusBarStyle = barStyle,
                        navigationBarStyle = barStyle
                    )
                }

                CompositionLocalProvider(
                    LocalAppearancePreferencesRepository provides appearanceRepo,
                    LocalIsOffline provides isOffline
                ) {
                    var showCrash by remember { mutableStateOf(lastCrash != null) }
                    if (showCrash && lastCrash != null) {
                        val copiedToast = stringResource(R.string.crash_copied_toast)
                        AlertDialog(
                            onDismissRequest = {
                                showCrash = false
                                prefs.edit { remove("last_crash") }
                            },
                            shape = ShapeTokens.extraLarge,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            icon = {
                                RemindMeIcon(
                                    iconRes = AppIcons.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    size = SizeTokens.iconLg
                                )
                            },
                            title = { Text(text = stringResource(R.string.crash_dialog_title)) },
                            text = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = SizeTokens.maxCrashDialogHeight)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    Text(
                                        text = lastCrash,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            confirmButton = {
                                RemindMeTextButton(onClick = {
                                    val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("CrashLog", lastCrash))
                                    Toast.makeText(this@MainActivity, copiedToast, Toast.LENGTH_SHORT).show()
                                }) {
                                    Text(text = stringResource(R.string.action_copy))
                                }
                            },
                            dismissButton = {
                                RemindMeTextButton(onClick = {
                                    showCrash = false
                                    prefs.edit { remove("last_crash") }
                                }) {
                                    Text(text = stringResource(R.string.action_dismiss))
                                }
                            }
                        )
                    }

                    MainNavigation(
                        openReminderId = pendingReminderId,
                        openReminderCategory = pendingReminderCategory,
                        onReminderOpened = {
                            pendingReminderId = null
                            pendingReminderCategory = null
                        },
                        onInitialAuthResolved = {
                            isInitialAuthResolved = true
                        }
                    )
                }
            }
        }

        SupabaseManager.client.handleDeeplinks(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingReminderId = intent.getStringExtra("open_reminder_id")
        pendingReminderCategory = intent.getStringExtra("open_reminder_category")
        SupabaseManager.client.handleDeeplinks(intent)
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
