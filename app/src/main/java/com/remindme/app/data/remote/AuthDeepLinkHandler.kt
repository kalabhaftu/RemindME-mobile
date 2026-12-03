package com.remindme.app.data.remote

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.remindme.app.R
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.util.concurrent.atomic.AtomicLong

sealed interface AuthDeepLinkState {
    data object Idle : AuthDeepLinkState
    data object Processing : AuthDeepLinkState
    data class RecoveryReady(val eventId: Long) : AuthDeepLinkState
    data class Error(
        val eventId: Long,
        val message: String,
        val isExpired: Boolean = false
    ) : AuthDeepLinkState
}

/**
 * Handles `remindme://login-callback` deep links (Magic Link, Signup, and Password Recovery).
 *
 * Unlike `SupabaseClient.handleDeeplinks(intent)`, this parses both query parameters and URL
 * fragments, wraps PKCE / token exchanges cleanly in error handling, and surfaces expired,
 * invalid, or cross-session link failures to the UI instead of ignoring them silently.
 */
object AuthDeepLinkHandler {
    private const val TAG = "AuthDeepLinkHandler"
    private const val AUTH_PREFS = "auth_flow_prefs"
    private const val KEY_PENDING_RECOVERY_AT = "pending_password_recovery_at"
    private const val RECOVERY_TTL_MS = 30L * 60L * 1000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val eventSeq = AtomicLong(0L)

    private val _state = MutableStateFlow<AuthDeepLinkState>(AuthDeepLinkState.Idle)
    val state: StateFlow<AuthDeepLinkState> = _state.asStateFlow()

    fun markPendingPasswordRecovery(context: Context) {
        context.applicationContext
            .getSharedPreferences(AUTH_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_PENDING_RECOVERY_AT, System.currentTimeMillis())
            .apply()
    }

    fun clearPendingPasswordRecovery(context: Context) {
        context.applicationContext
            .getSharedPreferences(AUTH_PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_PENDING_RECOVERY_AT)
            .apply()
    }

    private fun consumePendingPasswordRecovery(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(AUTH_PREFS, Context.MODE_PRIVATE)
        val ts = prefs.getLong(KEY_PENDING_RECOVERY_AT, 0L)
        if (ts == 0L) return false
        prefs.edit().remove(KEY_PENDING_RECOVERY_AT).apply()
        return System.currentTimeMillis() - ts in 0L..RECOVERY_TTL_MS
    }

    fun consumeEvent(eventId: Long) {
        val current = _state.value
        val matches = when (current) {
            is AuthDeepLinkState.Error -> current.eventId == eventId
            is AuthDeepLinkState.RecoveryReady -> current.eventId == eventId
            else -> false
        }
        if (matches) {
            _state.value = AuthDeepLinkState.Idle
        }
    }

    /**
     * Processes [intent] if it targets `remindme://login-callback`.
     * Returns `true` when the intent was recognized as an auth callback URI.
     */
    fun handleIntent(context: Context, intent: Intent?): Boolean {
        val uri = intent?.data ?: return false
        if (uri.scheme != "remindme" || uri.host != "login-callback") {
            return false
        }
        // Prevent activity recreation from replaying an already-consumed deep link.
        intent.data = null

        val appCtx = context.applicationContext
        val params = parseUriParameters(uri)
        Log.d(TAG, "Received auth callback keys=${params.keys}")

        val errorCode = params["error_code"] ?: params["error"]
        val errorDesc = params["error_description"]
        if (!errorCode.isNullOrBlank() || !errorDesc.isNullOrBlank()) {
            val combined = "${errorCode.orEmpty()} ${errorDesc.orEmpty()}".lowercase()
            val isExpired = combined.contains("otp_expired") ||
                combined.contains("expired") ||
                combined.contains("invalid") ||
                combined.contains("access_denied")
            val message = if (isExpired) {
                appCtx.getString(R.string.auth_link_expired_error)
            } else {
                errorDesc?.takeIf { it.isNotBlank() }
                    ?: appCtx.getString(R.string.auth_link_failed_generic)
            }
            clearPendingPasswordRecovery(appCtx)
            _state.value = AuthDeepLinkState.Error(
                eventId = eventSeq.incrementAndGet(),
                message = message,
                isExpired = isExpired
            )
            return true
        }

        val callbackType = params["type"]?.lowercase()
        // Consume the marker for every callback. A pending reset must not turn a later OAuth
        // or magic-link callback into a password-recovery flow.
        val hadPendingRecovery = consumePendingPasswordRecovery(appCtx)
        val isRecovery = isPasswordRecoveryCallback(callbackType, hadPendingRecovery)

        val code = params["code"]?.takeIf { it.isNotBlank() }
        val accessToken = params["access_token"]?.takeIf { it.isNotBlank() }
        val refreshToken = params["refresh_token"]?.takeIf { it.isNotBlank() }
        val tokenHash = params["token_hash"]?.takeIf { it.isNotBlank() }

        when {
            code != null -> {
                _state.value = AuthDeepLinkState.Processing
                scope.launch {
                    try {
                        SupabaseManager.client.auth.exchangeCodeForSession(code, saveSession = true)
                        _state.value = if (isRecovery) {
                            AuthDeepLinkState.RecoveryReady(eventSeq.incrementAndGet())
                        } else {
                            AuthDeepLinkState.Idle
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "PKCE code exchange failed", e)
                        _state.value = AuthDeepLinkState.Error(
                            eventId = eventSeq.incrementAndGet(),
                            message = mapExchangeError(appCtx, e),
                            isExpired = isExpiredLike(e.message)
                        )
                    }
                }
            }

            accessToken != null && refreshToken != null -> {
                _state.value = AuthDeepLinkState.Processing
                scope.launch {
                    try {
                        SupabaseManager.client.auth.importAuthToken(
                            accessToken = accessToken,
                            refreshToken = refreshToken,
                            retrieveUser = true,
                            autoRefresh = true
                        )
                        _state.value = if (isRecovery) {
                            AuthDeepLinkState.RecoveryReady(eventSeq.incrementAndGet())
                        } else {
                            AuthDeepLinkState.Idle
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "Token import from magic link failed", e)
                        _state.value = AuthDeepLinkState.Error(
                            eventId = eventSeq.incrementAndGet(),
                            message = mapExchangeError(appCtx, e),
                            isExpired = isExpiredLike(e.message)
                        )
                    }
                }
            }

            tokenHash != null -> {
                val otpType = when (params["type"]?.lowercase()) {
                    "recovery" -> OtpType.Email.RECOVERY
                    "signup" -> OtpType.Email.SIGNUP
                    "email_change" -> OtpType.Email.EMAIL_CHANGE
                    "email" -> OtpType.Email.EMAIL
                    else -> OtpType.Email.MAGIC_LINK
                }
                _state.value = AuthDeepLinkState.Processing
                scope.launch {
                    try {
                        SupabaseManager.client.auth.verifyEmailOtp(
                            type = otpType,
                            tokenHash = tokenHash
                        )
                        _state.value = if (isRecovery) {
                            AuthDeepLinkState.RecoveryReady(eventSeq.incrementAndGet())
                        } else {
                            AuthDeepLinkState.Idle
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "OTP token_hash verification failed", e)
                        _state.value = AuthDeepLinkState.Error(
                            eventId = eventSeq.incrementAndGet(),
                            message = mapExchangeError(appCtx, e),
                            isExpired = isExpiredLike(e.message)
                        )
                    }
                }
            }

            else -> {
                clearPendingPasswordRecovery(appCtx)
                _state.value = AuthDeepLinkState.Error(
                    eventId = eventSeq.incrementAndGet(),
                    message = appCtx.getString(R.string.auth_link_missing_params),
                    isExpired = false
                )
            }
        }
        return true
    }

    internal fun parseUriParameters(uri: Uri): Map<String, String> {
        val result = linkedMapOf<String, String>()
        for (name in uri.queryParameterNames) {
            val value = uri.getQueryParameter(name)
            if (value != null) {
                result[name] = value
            }
        }
        val fragment = uri.encodedFragment ?: uri.fragment
        if (!fragment.isNullOrBlank()) {
            fragment.split("&").forEach { pair ->
                val idx = pair.indexOf('=')
                if (idx > 0) {
                    val key = decodePart(pair.substring(0, idx))
                    val value = decodePart(pair.substring(idx + 1))
                    if (key.isNotEmpty()) {
                        result[key] = value
                    }
                }
            }
        }
        return result
    }

    internal fun isPasswordRecoveryCallback(callbackType: String?, hadPendingRecovery: Boolean): Boolean =
        callbackType.equals("recovery", ignoreCase = true) ||
            (callbackType.isNullOrBlank() && hadPendingRecovery)

    private fun decodePart(raw: String): String = runCatching {
        URLDecoder.decode(raw, Charsets.UTF_8.name())
    }.getOrDefault(raw)

    private fun isExpiredLike(rawMessage: String?): Boolean {
        val m = rawMessage?.lowercase().orEmpty()
        return m.contains("expired") || m.contains("otp_expired") || m.contains("invalid")
    }

    private fun mapExchangeError(context: Context, error: Exception): String {
        val m = error.message?.lowercase().orEmpty()
        return when {
            m.contains("code verifier") || m.contains("code_verifier") || m.contains("pkce") ->
                context.getString(R.string.auth_link_pkce_mismatch)
            isExpiredLike(m) ->
                context.getString(R.string.auth_link_expired_error)
            else ->
                context.getString(R.string.auth_link_failed_generic)
        }
    }
}
