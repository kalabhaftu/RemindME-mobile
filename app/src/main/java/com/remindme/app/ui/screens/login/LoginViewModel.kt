package com.remindme.app.ui.screens.login

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.remindme.app.BuildConfig
import com.remindme.app.R
import com.remindme.app.data.remote.AuthDeepLinkHandler
import com.remindme.app.data.remote.SupabaseManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSignUpMode: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val messageIsError: Boolean = false,
    val showGoogleConflictDialog: Boolean = false,
    val showGoogleConflictSignUp: Boolean = false,
    val showSetPasswordDialog: Boolean = false,
    val showForgotPasswordDialog: Boolean = false,
    val unverifiedEmail: String? = null
)

class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _navigateHome = MutableSharedFlow<Unit>()
    val navigateHome: SharedFlow<Unit> = _navigateHome.asSharedFlow()

    fun updateEmail(e: String) = _uiState.update { it.copy(email = e, error = null) }
    fun updatePassword(p: String) = _uiState.update { it.copy(password = p, error = null) }
    fun toggleMode() = _uiState.update { it.copy(isSignUpMode = !it.isSignUpMode, error = null, message = null, unverifiedEmail = null) }
    fun clearError() = _uiState.update { it.copy(error = null) }
    fun clearMessage() = _uiState.update { it.copy(message = null) }
    fun showExternalError(msg: String) = _uiState.update { it.copy(error = msg, message = null) }
    fun openForgotPasswordDialog() = _uiState.update { it.copy(showForgotPasswordDialog = true, error = null) }
    fun dismissForgotPasswordDialog() = _uiState.update { it.copy(showForgotPasswordDialog = false) }
    fun dismissConflictDialog() = _uiState.update { it.copy(showGoogleConflictDialog = false) }
    fun dismissSetPasswordDialog() {
        _uiState.update { it.copy(showSetPasswordDialog = false) }
        viewModelScope.launch { _navigateHome.emit(Unit) }
    }

    fun resetDialogs() = _uiState.update {
        it.copy(
            error = null,
            showGoogleConflictDialog = false,
            showGoogleConflictSignUp = false,
            showSetPasswordDialog = false,
            showForgotPasswordDialog = false,
            message = null
        )
    }

    fun resendVerification() {
        val email = _uiState.value.email.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                SupabaseManager.client.auth.signUpWith(Email) {
                    this.email = email
                    this.password = _uiState.value.password
                }
                _uiState.update { it.copy(message = "Verification email sent! Check your inbox.", messageIsError = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to resend verification. Try again.") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun submit() {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        if (email.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(error = "Please enter email and password") }
            return
        }

        val isSignUp = _uiState.value.isSignUpMode
        if (isSignUp && password.length < 8) {
            _uiState.update { it.copy(error = "Password must be at least 8 characters") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, message = null, unverifiedEmail = null) }
            try {
                if (isSignUp) {
                    SupabaseManager.client.auth.signUpWith(Email) {
                        this.email = email
                        this.password = password
                    }
                    _uiState.update { it.copy(message = "Account created! Check your email to verify before signing in.", messageIsError = false, isSignUpMode = false) }
                } else {
                    SupabaseManager.client.auth.signInWith(Email) {
                        this.email = email
                        this.password = password
                    }
                    _navigateHome.emit(Unit)
                }
            } catch (e: Exception) {
                val msg = e.message?.lowercase() ?: ""
                if (isSignUp && (msg.contains("user already registered") || msg.contains("already in use") || msg.contains("exists"))) {
                    _uiState.update { it.copy(showGoogleConflictDialog = true, showGoogleConflictSignUp = true) }
                } else if (!isSignUp && msg.contains("email not confirmed")) {
                    _uiState.update { it.copy(message = "Email not yet verified. Check your inbox or request a new verification email.", messageIsError = true, unverifiedEmail = email) }
                } else if (!isSignUp && (msg.contains("invalid login credentials") || msg.contains("invalid password"))) {
                    _uiState.update { it.copy(message = "Incorrect email or password. If you previously used Google, try \"Continue with Google\".", messageIsError = true) }
                } else {
                    _uiState.update { it.copy(error = "Authentication failed. Please try again.") }
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun sendPasswordReset(context: Context, emailInput: String) {
        val cleanEmail = emailInput.trim().lowercase()
        if (!cleanEmail.matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))) {
            _uiState.update {
                it.copy(
                    error = context.getString(R.string.auth_invalid_email_error),
                    showForgotPasswordDialog = false
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    message = null,
                    showForgotPasswordDialog = false
                )
            }
            try {
                AuthDeepLinkHandler.markPendingPasswordRecovery(context)
                SupabaseManager.client.auth.resetPasswordForEmail(
                    email = cleanEmail,
                    redirectUrl = SupabaseManager.magicLinkRedirectUrl
                )
                _uiState.update {
                    it.copy(
                        email = cleanEmail,
                        message = context.getString(R.string.auth_forgot_password_sent, cleanEmail),
                        messageIsError = false
                    )
                }
            } catch (e: Exception) {
                Log.e("LoginViewModel", "Failed to send password reset email", e)
                AuthDeepLinkHandler.clearPendingPasswordRecovery(context)
                _uiState.update {
                    it.copy(error = context.getString(R.string.auth_forgot_password_error))
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun googleSignIn(
        context: Context,
        onAuthenticatedNavigationDeferred: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            var keepNavigationDeferred = false
            _uiState.update { it.copy(isLoading = true, error = null, message = null) }
            AuthDeepLinkHandler.clearPendingPasswordRecovery(context)
            try {
                val serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
                    .ifBlank { context.getString(R.string.default_web_client_id) }
                if (serverClientId.isBlank()) {
                    startGoogleOAuthFallback(context, IllegalStateException("Google web client ID is missing"))
                    return@launch
                }
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(serverClientId)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = try {
                    credentialManager.getCredential(context, request)
                } catch (_: GetCredentialCancellationException) {
                    return@launch
                } catch (e: NoCredentialException) {
                    // The credential bottom sheet may have no eligible credentials even when
                    // Google accounts exist on the device. Try Credential Manager's explicit
                    // native Google button flow before leaving the native sign-in experience.
                    Log.w("LoginViewModel", "No Google credential in the account chooser; trying native Google flow", e)
                    val nativeGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
                    val nativeGoogleRequest = GetCredentialRequest.Builder()
                        .addCredentialOption(nativeGoogleOption)
                        .build()
                    try {
                        credentialManager.getCredential(context, nativeGoogleRequest)
                    } catch (_: GetCredentialCancellationException) {
                        return@launch
                    } catch (nativeError: GetCredentialException) {
                        startGoogleOAuthFallback(context, nativeError)
                        return@launch
                    }
                } catch (e: GetCredentialException) {
                    startGoogleOAuthFallback(context, e)
                    return@launch
                }
                val credential = result.credential

                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleIdTokenCredential.idToken

                    // Supabase emits Authenticated as soon as the ID token is exchanged.
                    // Keep the login destination alive until the user saves or cancels the
                    // optional password setup prompt.
                    onAuthenticatedNavigationDeferred(true)
                    SupabaseManager.client.auth.signInWith(IDToken) {
                        this.provider = Google
                        this.idToken = idToken
                    }

                    keepNavigationDeferred = true
                    _uiState.update { it.copy(showSetPasswordDialog = true) }
                } else {
                    _uiState.update { it.copy(error = "Unexpected credential type") }
                }
            } catch (e: GetCredentialException) {
                Log.e("LoginViewModel", "Google Credential Manager setup failed", e)
                startGoogleOAuthFallback(context, e)
            } catch (e: Exception) {
                Log.e("LoginViewModel", "Google sign-in failed", e)
                _uiState.update { it.copy(error = "Google sign-in failed. Please try again.") }
            } finally {
                if (!keepNavigationDeferred) {
                    onAuthenticatedNavigationDeferred(false)
                }
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun startGoogleOAuthFallback(context: Context, credentialError: Throwable) {
        Log.w("LoginViewModel", "Falling back to Supabase Google OAuth", credentialError)
        try {
            SupabaseManager.client.auth.signInWith(Google)
        } catch (e: Exception) {
            Log.e("LoginViewModel", "Google OAuth fallback failed", e)
            _uiState.update { it.copy(error = context.getString(R.string.auth_google_no_credential)) }
        }
    }

    fun savePassword(password: String, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                SupabaseManager.client.auth.updateUser {
                    this.password = password
                }
                _uiState.update { it.copy(message = "Password set! You can now sign in with email too.", messageIsError = false, showSetPasswordDialog = false) }
                onSaved()
                _navigateHome.emit(Unit)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to set password. Please try again.") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
