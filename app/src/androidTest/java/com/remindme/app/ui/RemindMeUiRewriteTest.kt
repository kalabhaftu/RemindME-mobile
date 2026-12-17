package com.remindme.app.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.remindme.app.R
import com.remindme.app.data.remote.AuthDeepLinkHandler
import com.remindme.app.data.remote.AuthDeepLinkState
import com.remindme.app.ui.designsystem.components.NotificationPrefsEditor
import com.remindme.app.ui.designsystem.components.RemindMeOfflineBanner
import com.remindme.app.ui.designsystem.components.RemindMePasswordField
import com.remindme.app.ui.designsystem.components.RemindMePickerTile
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMeDateTimePickerDialog
import com.remindme.app.ui.designsystem.theme.RemindMeTheme
import com.remindme.app.ui.designsystem.theme.buildCustomColorScheme
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.lifecycle.RefreshOnReturnEffect
import com.remindme.app.ui.navigation.rememberRemindMeViewModelStoreNavEntryDecorator
import com.remindme.app.ui.preferences.AppearancePreferences
import com.remindme.app.ui.preferences.ChannelPref
import com.remindme.app.ui.preferences.ContentDensity
import com.remindme.app.ui.preferences.CuratedAccentSeeds
import com.remindme.app.ui.preferences.MotionPreference
import com.remindme.app.ui.preferences.ThemeMode
import com.remindme.app.ui.screens.login.LoginScreen
import com.remindme.app.ui.screens.add.AddPersonFormModel
import com.remindme.app.ui.screens.add.AddPersonScreen
import com.remindme.app.ui.screens.add.AddPersonUiState
import com.remindme.app.ui.screens.settings.AppearanceSettingsScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Instrumented UI, theming, accessibility, font-scale, and RTL tests. */
class RemindMeUiRewriteTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun customAccentSeedsPassContrastInLightAndDarkAndAmoled() {
        CuratedAccentSeeds.forEach { seed ->
            listOf(false, true).forEach { isDark ->
                val scheme = buildCustomColorScheme(Color(seed.argb.toInt()), darkTheme = isDark)
                val bgContrast = ColorUtils.calculateContrast(
                    scheme.onBackground.toArgb(),
                    scheme.background.toArgb()
                )
                val primaryContrast = ColorUtils.calculateContrast(
                    scheme.onPrimary.toArgb(),
                    scheme.primary.toArgb()
                )
                assertTrue("Seed ${seed.name} background contrast $bgContrast", bgContrast >= 4.5)
                assertTrue("Seed ${seed.name} primary contrast $primaryContrast", primaryContrast >= 4.5)
            }
        }
    }

    @Test
    fun controlsMaintainTouchTargetsAtCompactDensityAnd200PercentFontScaleInRtl() {
        val prefs = AppearancePreferences(
            themeMode = ThemeMode.AMOLED,
            useDynamicColor = false,
            contentDensity = ContentDensity.COMPACT,
            motionPreference = MotionPreference.OFF
        )

        composeTestRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = 2.0f),
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                RemindMeTheme(preferences = prefs) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        RemindMeOfflineBanner(visible = true)
                        RemindMePrimaryButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                            Text(text = "Confirm Action")
                        }
                        RemindMePickerTile(
                            label = "Country",
                            value = "United States",
                            onClick = {},
                            leadingIcon = AppIcons.Public
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("Confirm Action")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Country")
            .assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.status_offline_banner))
            .assertIsDisplayed()
    }

    @Test
    fun appearanceSettingsAndNotificationPrefsEditorRenderAndInteract() {
        var matrix by mutableStateOf(
            mapOf("email" to ChannelPref(enabled = true, leadTime = "morning_of", offsetDays = 1))
        )

        composeTestRule.setContent {
            RemindMeTheme(
                preferences = AppearancePreferences(useDynamicColor = false, motionPreference = MotionPreference.REDUCED)
            ) {
                Column {
                    NotificationPrefsEditor(
                        matrix = matrix,
                        onChanged = { matrix = it }
                    )
                    Button(onClick = {}) { Text(text = "DoneCheck") }
                }
            }
        }

        val whenText = composeTestRule.activity.getString(R.string.notif_lead_morning_short)
        composeTestRule.onAllNodesWithText(whenText).onFirst().performClick()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.notif_when_dialog_title))
            .assertIsDisplayed()
    }

    @Test
    fun personDatePickerCommitsSelectedDayAfterChangingBirthYear() {
        var selectedDate by mutableStateOf<LocalDateTime?>(null)
        var dismissed by mutableStateOf(false)

        composeTestRule.setContent {
            RemindMeTheme(preferences = AppearancePreferences(useDynamicColor = false)) {
                RemindMeDateTimePickerDialog(
                    initialDate = LocalDateTime.of(2008, 12, 18, 12, 0),
                    onDismissRequest = { dismissed = true },
                    onDateTimeSelected = { selectedDate = it },
                    dateOnly = true
                )
            }
        }

        composeTestRule.onNodeWithText("2008").performClick()
        composeTestRule.onNodeWithText("2009").performClick()
        composeTestRule.onNodeWithText("19").performClick()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.action_confirm)).performClick()

        composeTestRule.runOnIdle {
            assertEquals(LocalDateTime.of(2009, 12, 19, 12, 0), selectedDate)
            assertTrue(!dismissed)
        }
    }

    @Test
    fun editPersonWaitsForLoadThenDatePickerUpdatesBirthdateDraft() {
        val model = FakeAddPersonFormModel()

        composeTestRule.setContent {
            RemindMeTheme(preferences = AppearancePreferences(useDynamicColor = false)) {
                AddPersonScreen(personId = "person-1", viewModel = model)
            }
        }

        composeTestRule.onNodeWithText("Please wait…").assertIsDisplayed()
        composeTestRule.runOnIdle { model.finishLoading() }
        composeTestRule.onNodeWithText("May 10, 1990").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("1990").performClick()
        composeTestRule.onNodeWithText("1991").performClick()
        composeTestRule.onNodeWithText("11").performClick()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.action_confirm)).performClick()
        composeTestRule.onNodeWithText("May 11, 1991").assertIsDisplayed()
        composeTestRule.runOnIdle {
            assertEquals(LocalDateTime.of(1991, 5, 11, 12, 0), model.uiState.value.birthdate)
        }
    }

    @Test
    fun addPersonDatePickerCommitsTheSelectedBirthdateToTheForm() {
        val model = FakeAddPersonFormModel(initialState = AddPersonUiState())

        composeTestRule.setContent {
            RemindMeTheme(preferences = AppearancePreferences(useDynamicColor = false)) {
                AddPersonScreen(viewModel = model)
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.field_birthdate_placeholder))
            .assertIsDisplayed()
            .performClick()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.action_confirm)).performClick()
        composeTestRule.waitForIdle()

        val selectedBirthdate = checkNotNull(model.uiState.value.birthdate)
        assertEquals(12, selectedBirthdate.hour)
        composeTestRule.onNodeWithText(selectedBirthdate.format(DateTimeFormatter.ofPattern("MMM d, yyyy")))
            .assertIsDisplayed()
    }

    @Test
    fun appearanceSettingsScreenShowsAllSections() {
        composeTestRule.setContent {
            RemindMeTheme(preferences = AppearancePreferences(useDynamicColor = false)) {
                AppearanceSettingsScreen(onBack = {})
            }
        }

        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.appearance_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.appearance_theme_mode_section))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.appearance_mode_amoled))
            .assertIsDisplayed()
    }

    @Test
    fun navDisplayWithRemindMeDecorator_instantiatesAndroidViewModelsAcrossRouteSwitches() {
        var resolvedRouteAApp: Application? = null
        var resolvedRouteBApp: Application? = null

        composeTestRule.setContent {
            val backStack = remember { mutableStateListOf<TestRoute>(TestRoute.First) }
            RemindMeTheme(preferences = AppearancePreferences(useDynamicColor = false)) {
                NavDisplay(
                    backStack = backStack,
                    onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberRemindMeViewModelStoreNavEntryDecorator()
                    ),
                    entryProvider = entryProvider {
                        entry<TestRoute.First> {
                            val vm: NavTestAndroidViewModel = viewModel()
                            resolvedRouteAApp = vm.getApplication()
                            Button(onClick = { backStack.add(TestRoute.Second) }) {
                                Text(text = "GoToSecond")
                            }
                        }
                        entry<TestRoute.Second> {
                            val vm: NavTestSecondAndroidViewModel = viewModel()
                            resolvedRouteBApp = vm.getApplication()
                            Text(text = "SecondScreenLoaded")
                        }
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("GoToSecond").assertIsDisplayed()
        assertSame(composeTestRule.activity.application, resolvedRouteAApp)

        composeTestRule.onNodeWithText("GoToSecond").performClick()
        composeTestRule.onNodeWithText("SecondScreenLoaded").assertIsDisplayed()
        assertSame(composeTestRule.activity.application, resolvedRouteBApp)
    }

    @Test
    fun refreshOnReturnEffect_refreshesParentAfterNavigationBack() {
        var refreshCount by mutableStateOf(0)

        composeTestRule.setContent {
            val backStack = remember { mutableStateListOf<TestRoute>(TestRoute.First) }
            RemindMeTheme(preferences = AppearancePreferences(useDynamicColor = false)) {
                NavDisplay(
                    backStack = backStack,
                    onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberRemindMeViewModelStoreNavEntryDecorator()
                    ),
                    entryProvider = entryProvider {
                        entry<TestRoute.First> {
                            RefreshOnReturnEffect { refreshCount++ }
                            Text(text = "RefreshCount:$refreshCount")
                            Button(onClick = { backStack.add(TestRoute.Second) }) {
                                Text(text = "OpenEditor")
                            }
                        }
                        entry<TestRoute.Second> {
                            Button(onClick = { backStack.removeAt(backStack.lastIndex) }) {
                                Text(text = "ReturnToList")
                            }
                        }
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("RefreshCount:0").assertIsDisplayed()
        composeTestRule.onNodeWithText("OpenEditor").performClick()
        composeTestRule.onNodeWithText("ReturnToList").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("RefreshCount:1").assertIsDisplayed()
    }

    @Test
    fun remindMePasswordField_allowsClearingTextBackToEmpty() {
        var observedPassword by mutableStateOf("")

        composeTestRule.setContent {
            RemindMeTheme(preferences = AppearancePreferences(useDynamicColor = false)) {
                RemindMePasswordField(
                    value = observedPassword,
                    onValueChange = { observedPassword = it },
                    label = "PasswordField"
                )
            }
        }

        val fieldNode = composeTestRule.onNodeWithText("PasswordField")
        fieldNode.performTextInput("secret123")
        composeTestRule.runOnIdle {
            assertEquals("secret123", observedPassword)
        }

        fieldNode.performTextReplacement("")
        composeTestRule.runOnIdle {
            assertEquals("", observedPassword)
        }
    }

    @Test
    fun authDeepLinkHandler_parsesExpiredFragmentAndEmitsExpiredError() {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("remindme://login-callback#error=access_denied&error_code=otp_expired&error_description=Email+link+is+invalid+or+has+expired")
        )

        val handled = AuthDeepLinkHandler.handleIntent(composeTestRule.activity, intent)
        assertTrue(handled)

        val state = AuthDeepLinkHandler.state.value
        assertTrue("Expected Error state, got $state", state is AuthDeepLinkState.Error)
        val err = state as AuthDeepLinkState.Error
        assertTrue(err.isExpired)
        assertEquals(composeTestRule.activity.getString(R.string.auth_link_expired_error), err.message)

        AuthDeepLinkHandler.consumeEvent(err.eventId)
        assertTrue(AuthDeepLinkHandler.state.value is AuthDeepLinkState.Idle)
    }

    @Test
    fun authDeepLinkHandler_parsesFragmentAndQueryParametersCleanly() {
        val uri = Uri.parse("remindme://login-callback?type=recovery&token_hash=th_123#access_token=at+1&refresh_token=rt_2")
        val params = AuthDeepLinkHandler.parseUriParameters(uri)

        assertEquals("recovery", params["type"])
        assertEquals("th_123", params["token_hash"])
        assertEquals("at 1", params["access_token"])
        assertEquals("rt_2", params["refresh_token"])
    }

    @Test
    fun authDeepLinkHandler_doesNotTreatExplicitNonRecoveryCallbackAsPasswordReset() {
        assertTrue(AuthDeepLinkHandler.isPasswordRecoveryCallback("recovery", false))
        assertTrue(AuthDeepLinkHandler.isPasswordRecoveryCallback(null, true))
        assertTrue(!AuthDeepLinkHandler.isPasswordRecoveryCallback("signup", true))
        assertTrue(!AuthDeepLinkHandler.isPasswordRecoveryCallback("magiclink", true))
    }

    @Test
    fun loginScreen_showsForgotPasswordButtonAndDialog() {
        composeTestRule.setContent {
            RemindMeTheme(preferences = AppearancePreferences(useDynamicColor = false)) {
                LoginScreen(onNavigateHome = {})
            }
        }

        val forgotLabel = composeTestRule.activity.getString(R.string.auth_forgot_password)
        composeTestRule.onNodeWithText(forgotLabel).assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.auth_forgot_password_title))
            .assertIsDisplayed()
    }

    private sealed interface TestRoute {
        data object First : TestRoute
        data object Second : TestRoute
    }

    class NavTestAndroidViewModel(app: Application) : AndroidViewModel(app)

    class NavTestSecondAndroidViewModel(app: Application) : AndroidViewModel(app)

    private class FakeAddPersonFormModel(
        initialState: AddPersonUiState = AddPersonUiState(isLoading = true, existingPersonId = "person-1")
    ) : AddPersonFormModel {
        private val state = MutableStateFlow(initialState)
        override val uiState: StateFlow<AddPersonUiState> = state

        fun finishLoading() {
            state.value = state.value.copy(
                name = "Alex",
                birthdate = LocalDateTime.of(1990, 5, 10, 0, 0),
                isLoading = false
            )
        }

        override fun updateName(name: String) { state.value = state.value.copy(name = name) }
        override fun updateNotes(notes: String) { state.value = state.value.copy(notes = notes) }
        override fun updateBirthdate(date: LocalDateTime?) { state.value = state.value.copy(birthdate = date) }
        override fun updateGender(gender: String) { state.value = state.value.copy(gender = gender) }
        override fun updateRelationship(rel: String) { state.value = state.value.copy(relationship = rel) }
        override fun updateCustomRelationship(rel: String) { state.value = state.value.copy(customRelationship = rel) }
        override fun updateAvatarUrl(url: String?) { state.value = state.value.copy(avatarUrl = url) }
        override fun updateNotificationPrefs(prefs: Map<String, ChannelPref>) {
            state.value = state.value.copy(notificationPrefs = prefs)
        }
        override fun resetForNewPerson(initialName: String?, initialNotes: String?) {
            state.value = AddPersonUiState(name = initialName.orEmpty(), notes = initialNotes.orEmpty())
        }
        override fun loadPerson(personId: String) {
            state.value = state.value.copy(isLoading = true, existingPersonId = personId)
        }
        override fun savePerson() = Unit
        override fun uploadAvatar(bytes: ByteArray, extension: String) = Unit
        override fun clearError() { state.value = state.value.copy(error = null) }
        override fun clearSuccess() { state.value = state.value.copy(isSuccess = false) }
    }
}
