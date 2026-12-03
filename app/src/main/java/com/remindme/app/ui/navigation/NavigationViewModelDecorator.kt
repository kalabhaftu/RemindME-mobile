package com.remindme.app.ui.navigation

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.SAVED_STATE_REGISTRY_OWNER_KEY
import androidx.lifecycle.SavedStateViewModelFactory
import androidx.lifecycle.VIEW_MODEL_STORE_OWNER_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.enableSavedStateHandles
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.compose.LocalSavedStateRegistryOwner

/**
 * Per-entry ViewModelStore container stored inside the host [ViewModelStoreOwner].
 */
internal class NavEntryViewModelStoreHolder : ViewModel() {
    private val stores = LinkedHashMap<Any, ViewModelStore>()

    fun storeFor(key: Any): ViewModelStore = stores.getOrPut(key) { ViewModelStore() }

    fun clearFor(key: Any) {
        stores.remove(key)?.clear()
    }

    override fun onCleared() {
        stores.values.forEach { it.clear() }
        stores.clear()
    }
}

/**
 * Isolated [ViewModelStoreOwner] + [SavedStateRegistryOwner] for a single [NavEntry].
 *
 * Supplies [ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] in
 * [defaultViewModelCreationExtras] and uses an initialized [LifecycleRegistry] so
 * [SavedStateHandleSupport.enableSavedStateHandles] succeeds even when navigating
 * after the host Activity has reached RESUMED.
 */
internal class NavEntryOwner(
    override val viewModelStore: ViewModelStore,
    private val application: Application?
) : ViewModelStoreOwner, SavedStateRegistryOwner, HasDefaultViewModelProviderFactory {

    val lifecycleRegistry: LifecycleRegistry = LifecycleRegistry(this)
    val savedStateController: SavedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateController.savedStateRegistry

    fun attachAndRestore(savedState: Bundle?) {
        savedStateController.performAttach()
        enableSavedStateHandles()
        savedStateController.performRestore(savedState)
    }

    override val defaultViewModelProviderFactory: ViewModelProvider.Factory
        get() = if (application != null) {
            SavedStateViewModelFactory(application, this)
        } else {
            SavedStateViewModelFactory()
        }

    override val defaultViewModelCreationExtras: CreationExtras
        get() = MutableCreationExtras().apply {
            if (application != null) {
                set(ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY, application)
            }
            set(SAVED_STATE_REGISTRY_OWNER_KEY, this@NavEntryOwner)
            set(VIEW_MODEL_STORE_OWNER_KEY, this@NavEntryOwner)
        }
}

/**
 * Replaces `rememberViewModelStoreNavEntryDecorator()` (lifecycle-viewmodel-navigation3:2.10.0),
 * whose internal `ViewModelStoreOwner` omits `APPLICATION_KEY` and asserts that the incoming
 * `LocalSavedStateRegistryOwner` lifecycle is still `INITIALIZED`.
 */
@Composable
fun <T : Any> rememberRemindMeViewModelStoreNavEntryDecorator(): NavEntryDecorator<T> {
    val hostStoreOwner = checkNotNull(LocalViewModelStoreOwner.current) {
        "No ViewModelStoreOwner provided via LocalViewModelStoreOwner"
    }
    val context = LocalContext.current
    val application = context.applicationContext as? Application
    val activity = context as? Activity

    val holder = remember(hostStoreOwner) {
        ViewModelProvider(hostStoreOwner)[NavEntryViewModelStoreHolder::class.java]
    }

    return remember(holder, application, activity) {
        NavEntryDecorator<T>(
            onPop = { contentKey ->
                if (activity?.isChangingConfigurations != true) {
                    holder.clearFor(contentKey)
                }
            },
            decorate = { entry: NavEntry<T> ->
                val contentKey = entry.contentKey
                val savedBundleState = rememberSaveable(contentKey.toString()) {
                    mutableStateOf(Bundle())
                }
                val entryStore = remember(holder, contentKey) { holder.storeFor(contentKey) }
                val parentLifecycleOwner = LocalLifecycleOwner.current
                val owner = remember(entryStore, application, contentKey) {
                    NavEntryOwner(entryStore, application).apply {
                        attachAndRestore(savedBundleState.value.takeIf { !it.isEmpty })
                    }
                }

                DisposableEffect(owner, parentLifecycleOwner) {
                    val syncState: () -> Unit = {
                        val target = parentLifecycleOwner.lifecycle.currentState
                        if (target != Lifecycle.State.DESTROYED) {
                            owner.lifecycleRegistry.currentState = target
                        }
                    }
                    syncState()
                    val observer = LifecycleEventObserver { _, _ -> syncState() }
                    parentLifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        parentLifecycleOwner.lifecycle.removeObserver(observer)
                        val outBundle = Bundle()
                        owner.savedStateController.performSave(outBundle)
                        savedBundleState.value = outBundle
                    }
                }

                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides owner,
                    LocalSavedStateRegistryOwner provides owner
                ) {
                    entry.Content()
                }
            }
        )
    }
}
