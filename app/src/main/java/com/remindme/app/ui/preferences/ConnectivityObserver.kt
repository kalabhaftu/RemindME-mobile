package com.remindme.app.ui.preferences

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

val LocalIsOffline = staticCompositionLocalOf { false }

internal fun hasValidatedInternet(hasInternet: Boolean, isValidated: Boolean): Boolean =
    hasInternet && isValidated

fun observeOfflineState(context: Context): Flow<Boolean> = callbackFlow {
    val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    if (cm == null) {
        trySend(false)
        close()
        return@callbackFlow
    }

    fun computeIsOnline(): Boolean = runCatching {
        val network = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
        hasValidatedInternet(
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        )
    }.getOrDefault(false)

    trySend(!computeIsOnline())

    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            trySend(!computeIsOnline())
        }

        override fun onLost(network: Network) {
            trySend(!computeIsOnline())
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            val online = hasValidatedInternet(
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            )
            trySend(!online)
        }
    }

    val registered = runCatching {
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(request, callback)
    }.isSuccess

    awaitClose {
        if (registered) {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }
}.distinctUntilChanged()

@Composable
fun rememberIsOffline(): State<Boolean> {
    val context = LocalContext.current
    return produceState(initialValue = false, key1 = context) {
        observeOfflineState(context).collect { offline ->
            value = offline
        }
    }
}
