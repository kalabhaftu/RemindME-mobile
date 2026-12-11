package com.remindme.app.ui.lifecycle

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/** Refresh a screen after it has been left and then becomes active again. */
@Composable
fun RefreshOnReturnEffect(onReturn: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnReturn = rememberUpdatedState(onReturn)

    DisposableEffect(lifecycleOwner) {
        var hasLeftScreen = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> hasLeftScreen = true
                Lifecycle.Event.ON_START -> if (hasLeftScreen) {
                    hasLeftScreen = false
                    currentOnReturn.value()
                }
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}
