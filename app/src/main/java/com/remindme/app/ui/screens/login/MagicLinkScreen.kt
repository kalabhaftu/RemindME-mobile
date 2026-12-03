package com.remindme.app.ui.screens.login

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeLoadingIndicator
import com.remindme.app.ui.designsystem.components.RemindMeOfflineBanner
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMeTextButton
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTonalButton
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.preferences.LocalIsOffline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MagicLinkScreen(
    viewModel: MagicLinkViewModel = viewModel(),
    deepLinkError: String? = null,
    onConsumeDeepLinkError: () -> Unit = {},
    onNavigateHome: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deepLinkState by AuthDeepLinkHandler.state.collectAsStateWithLifecycle()
    val spacing = RemindMeThemeTokens.spacing
    val motion = RemindMeThemeTokens.motion

    LaunchedEffect(deepLinkError) {
        if (!deepLinkError.isNullOrBlank()) {
            viewModel.showExternalError(deepLinkError)
            onConsumeDeepLinkError()
        }
    }

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) onNavigateHome()
    }

    val isOffline = LocalIsOffline.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(R.string.magic_link_title),
                onBack = onBack
            )
        }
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
                RemindMeCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    AnimatedContent(
                        targetState = if (deepLinkState is AuthDeepLinkState.Processing) MagicLinkStep.SENDING else uiState.step,
                        transitionSpec = { motion.tabEnter() togetherWith motion.tabExit() },
                        label = "magic_link_step"
                    ) { step ->
                        when (step) {
                            MagicLinkStep.INPUT -> InputStep(uiState, viewModel)
                            MagicLinkStep.SENDING -> SendingStep(isVerifying = deepLinkState is AuthDeepLinkState.Processing)
                            MagicLinkStep.SENT -> SentStep(viewModel)
                            MagicLinkStep.NOT_FOUND -> NotFoundStep(viewModel, onBack)
                            MagicLinkStep.ERROR -> ErrorStep(uiState, viewModel)
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun InputStep(
    uiState: MagicLinkUiState,
    viewModel: MagicLinkViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SpacingTokens.xxl),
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
                    iconRes = AppIcons.MailOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    size = SizeTokens.iconXl
                )
            }
        }
        Spacer(modifier = Modifier.height(SpacingTokens.lg))
        Text(
            text = stringResource(R.string.magic_link_heading),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpacingTokens.sm))
        Text(
            text = stringResource(R.string.magic_link_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpacingTokens.xxl))

        RemindMeTextField(
            value = uiState.email,
            onValueChange = viewModel::updateEmail,
            label = stringResource(R.string.auth_email),
            placeholder = stringResource(R.string.magic_link_placeholder),
            isError = uiState.error != null,
            supportingText = uiState.error,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { viewModel.sendMagicLink() })
        )
        Spacer(modifier = Modifier.height(SpacingTokens.xl))

        RemindMePrimaryButton(
            onClick = viewModel::sendMagicLink,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.auth_send_magic_link))
        }
    }
}

@Composable
private fun SendingStep(isVerifying: Boolean = false) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(SpacingTokens.xxxl)
    ) {
        RemindMeLoadingIndicator(
            size = SizeTokens.iconHero,
            contained = true
        )
        Spacer(modifier = Modifier.height(SpacingTokens.xl))
        Text(
            text = stringResource(if (isVerifying) R.string.auth_link_verifying else R.string.magic_link_sending),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SentStep(viewModel: MagicLinkViewModel) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(SpacingTokens.xxl)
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
                    iconRes = AppIcons.MailOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    size = SizeTokens.iconXl
                )
            }
        }
        Spacer(modifier = Modifier.height(SpacingTokens.lg))
        Text(
            text = stringResource(R.string.magic_link_sent_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpacingTokens.sm))
        Text(
            text = stringResource(R.string.magic_link_sent_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpacingTokens.xxl))
        RemindMeLoadingIndicator(size = SizeTokens.iconXl)
        Spacer(modifier = Modifier.height(SpacingTokens.md))
        Text(
            text = stringResource(R.string.magic_link_waiting),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpacingTokens.lg))
        RemindMeTonalButton(
            onClick = { viewModel.resendMagicLink() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.magic_link_resend))
        }
        Spacer(modifier = Modifier.height(SpacingTokens.xs))
        RemindMeTextButton(
            onClick = { viewModel.retry() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.magic_link_try_different))
        }
    }
}

@Composable
private fun NotFoundStep(
    viewModel: MagicLinkViewModel,
    onBack: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(SpacingTokens.xxl)
    ) {
        RemindMeIcon(
            iconRes = AppIcons.PersonSearch,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            size = SizeTokens.iconHero
        )
        Spacer(modifier = Modifier.height(SpacingTokens.lg))
        Text(
            text = stringResource(R.string.magic_link_not_found_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpacingTokens.sm))
        Text(
            text = stringResource(R.string.magic_link_not_found_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpacingTokens.xxl))

        RemindMePrimaryButton(
            onClick = { viewModel.retry() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.magic_link_try_another))
        }
        Spacer(modifier = Modifier.height(SpacingTokens.md))
        RemindMeTonalButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.magic_link_sign_up_instead))
        }
    }
}

@Composable
private fun ErrorStep(
    uiState: MagicLinkUiState,
    viewModel: MagicLinkViewModel
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(SpacingTokens.xxl)
    ) {
        RemindMeIcon(
            iconRes = AppIcons.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            size = SizeTokens.iconHero
        )
        Spacer(modifier = Modifier.height(SpacingTokens.lg))
        Text(
            text = stringResource(R.string.magic_link_error_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpacingTokens.sm))
        Text(
            text = uiState.error ?: stringResource(R.string.magic_link_error_fallback),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(SpacingTokens.xxl))

        RemindMePrimaryButton(
            onClick = { viewModel.retry() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.magic_link_try_again))
        }
    }
}
