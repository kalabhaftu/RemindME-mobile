package com.remindme.app.ui.lifecycle

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import org.junit.Assert.assertEquals
import org.junit.Test

class RefreshAfterPauseObserverTest {
    @Test
    fun refreshesAfterStartedTransitionAndDoesNotRefreshOnInitialResume() {
        val owner = TestLifecycleOwner()
        var refreshCount = 0
        val observer = RefreshAfterPauseObserver { refreshCount++ }
        owner.lifecycleRegistry.addObserver(observer)

        owner.lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        assertEquals(0, refreshCount)

        owner.lifecycleRegistry.currentState = Lifecycle.State.STARTED
        owner.lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        assertEquals(1, refreshCount)

        owner.lifecycleRegistry.currentState = Lifecycle.State.CREATED
        owner.lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        assertEquals(2, refreshCount)
    }

    private class TestLifecycleOwner : LifecycleOwner {
        val lifecycleRegistry = LifecycleRegistry.createUnsafe(this)

        override val lifecycle: Lifecycle
            get() = lifecycleRegistry
    }
}
