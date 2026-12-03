package com.remindme.app.ui.screens.login

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.data.remote.AuthDeepLinkHandler
import com.remindme.app.data.remote.AuthDeepLinkState
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.components.GoogleLogoMark
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeOfflineBanner
import com.remindme.app.ui.designsystem.components.RemindMeOutlinedButton
import com.remindme.app.ui.designsystem.components.RemindMePasswordField
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMeTextButton
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTonalButton
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.preferences.LocalIsOffline

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = viewModel(),
    deepLinkError: String? = null,
    onConsumeDeepLinkError: () -> Unit = {},
    onNavigateHome: () -> Unit,
    onNavigateToMagicLink: () -> Unit = {},
    onAuthenticatedNavigationDeferred: (Boolean) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deepLinkState by AuthDeepLinkHandler.state.collectAsStateWithLifecycle()
    val isVerifyingLink = deepLinkState is AuthDeepLinkState.Processing
    val context = LocalContext.current
    val spacing = RemindMeThemeTokens.spacing
    val motion = RemindMeThemeTokens.motion
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.resetDialogs()
    }

    LaunchedEffect(deepLinkError) {
        if (!deepLinkError.isNullOrBlank()) {
            viewModel.showExternalError(deepLinkError)
            onConsumeDeepLinkError()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navigateHome.collect { onNavigateHome() }
    }

    val isOffline = LocalIsOffline.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            RemindMeOfflineBanner(visible = isOffline)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.screenHorizontal, vertical = SpacingTokens.xxl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
            AdaptiveCenteredContainer(maxWidth = SizeTokens.maxFormWidth) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = ShapeTokens.large,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(SizeTokens.iconHero)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            RemindMeIcon(
                                iconRes = AppIcons.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                size = SizeTokens.iconXl
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(SpacingTokens.lg))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(SpacingTokens.xs))

                    AnimatedContent(
                        targetState = uiState.isSignUpMode,
                        transitionSpec = {
                            motion.tabEnter() togetherWith motion.tabExit()
                        },
                        label = "login_mode_subtitle"
                    ) { isSignUp ->
                        Text(
                            text = if (isSignUp) {
                                stringResource(R.string.auth_create_account_subtitle)
                            } else {
                                stringResource(R.string.auth_welcome_back)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(SpacingTokens.xxl))

                    RemindMeCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(SpacingTokens.xl),
                            verticalArrangement = Arrangement.spacedBy(SpacingTokens.lg)
                        ) {
                            RemindMeTextField(
                                value = uiState.email,
                                onValueChange = viewModel::updateEmail,
                                label = stringResource(R.string.auth_email),
                                enabled = !uiState.isLoading,
                                leadingIcon = {
                                    RemindMeIcon(
                                        iconRes = AppIcons.Email,
                                        contentDescription = null,
                                        size = SizeTokens.iconMd
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                )
                            )

                            RemindMePasswordField(
                                value = uiState.password,
                                onValueChange = viewModel::updatePassword,
                                label = stringResource(R.string.auth_password),
                                enabled = !uiState.isLoading,
                                obscureText = !passwordVisible,
                                leadingIcon = {
                                    RemindMeIcon(
                                        iconRes = AppIcons.Security,
                                        contentDescription = null,
                                        size = SizeTokens.iconMd
                                    )
                                },
                                trailingIcon = {
                                    RemindMeIconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        iconRes = if (passwordVisible) AppIcons.Visibility else AppIcons.VisibilityOff,
                                        contentDescription = if (passwordVisible) {
                                            stringResource(R.string.auth_hide_password)
                                        } else {
                                            stringResource(R.string.auth_show_password)
                                        }
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                onKeyboardAction = KeyboardActionHandler {
                                    if (!uiState.isLoading) viewModel.submit()
                                }
                            )

                            if (!uiState.isSignUpMode) {
                                RemindMeTextButton(
                                    onClick = viewModel::openForgotPasswordDialog,
                                    enabled = !uiState.isLoading && !isVerifyingLink,
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(text = stringResource(R.string.auth_forgot_password))
                                }
                            }

                            AnimatedVisibility(
                                visible = isVerifyingLink,
                                enter = motion.expandContent(),
                                exit = motion.collapseContent()
                            ) {
                                AuthFeedbackBanner(
                                    text = stringResource(R.string.auth_link_verifying),
                                    isError = false,
                                    onResendVerification = null
                                )
                            }

                            AnimatedVisibility(
                                visible = uiState.error != null,
                                enter = motion.expandContent(),
                                exit = motion.collapseContent()
                            ) {
                                uiState.error?.let { err ->
                                    AuthFeedbackBanner(
                                        text = err,
                                        isError = true,
                                        onResendVerification = null
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = uiState.message != null,
                                enter = motion.expandContent(),
                                exit = motion.collapseContent()
                            ) {
                                uiState.message?.let { msg ->
                                    AuthFeedbackBanner(
                                        text = msg,
                                        isError = uiState.messageIsError,
                                        onResendVerification = if (uiState.unverifiedEmail != null) {
                                            viewModel::resendVerification
                                        } else null
                                    )
                                }
                            }

                            RemindMePrimaryButton(
                                onClick = viewModel::submit,
                                enabled = !uiState.isLoading,
                                loading = uiState.isLoading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (uiState.isSignUpMode) {
                                        stringResource(R.string.auth_create_account)
                                    } else {
                                        stringResource(R.string.auth_sign_in)
                                    }
                                )
                            }

                            RemindMeTextButton(
                                onClick = { if (!uiState.isLoading) viewModel.toggleMode() },
                                enabled = !uiState.isLoading,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = if (uiState.isSignUpMode) {
                                        stringResource(R.string.auth_switch_to_sign_in)
                                    } else {
                                        stringResource(R.string.auth_switch_to_sign_up)
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(SpacingTokens.xl))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Text(
                            text = stringResource(R.string.auth_or),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = SpacingTokens.lg)
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(SpacingTokens.xl))

                    RemindMeOutlinedButton(
                        onClick = { viewModel.googleSignIn(context, onAuthenticatedNavigationDeferred) },
                        enabled = !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GoogleLogoMark(size = SizeTokens.iconMd)
                        Spacer(modifier = Modifier.width(SpacingTokens.md))
                        Text(text = stringResource(R.string.auth_continue_google))
                    }

                    Spacer(modifier = Modifier.height(SpacingTokens.md))

                    RemindMeTonalButton(
                        onClick = onNavigateToMagicLink,
                        enabled = !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RemindMeIcon(
                            iconRes = AppIcons.MailOutline,
                            contentDescription = null,
                            size = SizeTokens.iconSm
                        )
                        Spacer(modifier = Modifier.width(SpacingTokens.sm))
                        Text(text = stringResource(R.string.auth_send_magic_link))
                    }
                }
            }
        }
        }
    }

    if (uiState.showGoogleConflictDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissConflictDialog,
            shape = ShapeTokens.extraLarge,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text(text = stringResource(R.string.auth_google_conflict_title)) },
            text = {
                Text(
                    text = if (uiState.showGoogleConflictSignUp) {
                        stringResource(R.string.auth_google_conflict_signup)
                    } else {
                        stringResource(R.string.auth_google_conflict_signin)
                    }
                )
            },
            confirmButton = {
                RemindMeTextButton(onClick = {
                    viewModel.dismissConflictDialog()
                    viewModel.googleSignIn(context, onAuthenticatedNavigationDeferred)
                }) {
                    Text(text = stringResource(R.string.auth_continue_google))
                }
            },
            dismissButton = {
                RemindMeTextButton(onClick = viewModel::dismissConflictDialog) {
                    Text(text = stringResource(R.string.auth_set_password_cta))
                }
            }
        )
    }

    if (uiState.showSetPasswordDialog) {
        RemindMeSetPasswordDialog(
            title = stringResource(R.string.auth_set_password_title),
            body = stringResource(R.string.auth_set_password_body),
            externalError = uiState.error,
            isSaving = uiState.isLoading,
            onSave = { password ->
                viewModel.savePassword(password) {
                    onAuthenticatedNavigationDeferred(false)
                }
            },
            onDismiss = {
                onAuthenticatedNavigationDeferred(false)
                viewModel.dismissSetPasswordDialog()
            }
        )
    }

    if (uiState.showForgotPasswordDialog) {
        var resetEmail by rememberSaveable(uiState.email) { mutableStateOf(uiState.email) }
        AlertDialog(
            onDismissRequest = viewModel::dismissForgotPasswordDialog,
            shape = ShapeTokens.extraLarge,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text(text = stringResource(R.string.auth_forgot_password_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)) {
                    Text(
                        text = stringResource(R.string.auth_forgot_password_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    RemindMeTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        label = stringResource(R.string.auth_email),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { viewModel.sendPasswordReset(context, resetEmail) }
                        )
                    )
                }
            },
            confirmButton = {
                RemindMeTextButton(onClick = { viewModel.sendPasswordReset(context, resetEmail) }) {
                    Text(text = stringResource(R.string.auth_forgot_password_send))
                }
            },
            dismissButton = {
                RemindMeTextButton(onClick = viewModel::dismissForgotPasswordDialog) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
fun RemindMeSetPasswordDialog(
    title: String,
    body: String,
    externalError: String? = null,
    isSaving: Boolean = false,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    val mismatchText = stringResource(R.string.auth_passwords_mismatch_short)

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        shape = ShapeTokens.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text(text = title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RemindMePasswordField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        validationError = null
                    },
                    label = stringResource(R.string.auth_new_password),
                    enabled = !isSaving
                )
                RemindMePasswordField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        validationError = null
                    },
                    label = stringResource(R.string.auth_confirm_password),
                    enabled = !isSaving
                )
                val shownError = validationError ?: externalError
                shownError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            RemindMeTextButton(
                onClick = {
                    if (newPassword == confirmPassword && newPassword.length >= 8) {
                        onSave(newPassword)
                    } else {
                        validationError = mismatchText
                    }
                },
                enabled = !isSaving
            ) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            RemindMeTextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun AuthFeedbackBanner(
    text: String,
    isError: Boolean,
    onResendVerification: (() -> Unit)?
) {
    val extended = RemindMeThemeTokens.extendedColors
    val container = if (isError) MaterialTheme.colorScheme.errorContainer else extended.successContainer
    val content = if (isError) MaterialTheme.colorScheme.onErrorContainer else extended.onSuccessContainer

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ShapeTokens.medium,
        color = container,
        contentColor = content
    ) {
        Column(modifier = Modifier.padding(SpacingTokens.md)) {
            Row(verticalAlignment = Alignment.Top) {
                RemindMeIcon(
                    iconRes = if (isError) AppIcons.Error else AppIcons.CheckCircle,
                    contentDescription = null,
                    tint = content,
                    size = SizeTokens.iconSm
                )
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = content,
                    modifier = Modifier.weight(1f)
                )
            }
            if (onResendVerification != null) {
                Spacer(modifier = Modifier.height(SpacingTokens.xs))
                RemindMeTextButton(onClick = onResendVerification) {
                    Text(
                        text = stringResource(R.string.auth_resend_verification),
                        color = content
                    )
                }
            }
        }
    }
}
