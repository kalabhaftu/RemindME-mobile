package com.remindme.app.ui.lifecycle

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner

/** Refresh a screen when it resumes after it was active and then paused. */
@Composable
fun RefreshOnReturnEffect(onReturn: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnReturn = rememberUpdatedState(onReturn)

    DisposableEffect(lifecycleOwner) {
        val observer = RefreshAfterPauseObserver {
            currentOnReturn.value()
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

internal class RefreshAfterPauseObserver(
    private val onReturn: () -> Unit
) : LifecycleEventObserver {
    private var hasResumed = false
    private var pausedAfterResume = false

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_RESUME -> {
                if (pausedAfterResume) {
                    pausedAfterResume = false
                    onReturn()
                } else {
                    hasResumed = true
                }
            }
            Lifecycle.Event.ON_PAUSE -> if (hasResumed) pausedAfterResume = true
            Lifecycle.Event.ON_DESTROY -> {
                hasResumed = false
                pausedAfterResume = false
            }
            else -> Unit
        }
    }
}
