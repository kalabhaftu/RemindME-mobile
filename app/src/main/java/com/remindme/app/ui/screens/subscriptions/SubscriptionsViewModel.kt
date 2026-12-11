package com.remindme.app.ui.screens.subscriptions
import com.remindme.app.domain.models.CategoryType

import androidx.lifecycle.ViewModel
import androidx.lifecycle.AndroidViewModel
import android.app.Application
import androidx.lifecycle.viewModelScope
import com.remindme.app.data.remote.SupabaseManager
import com.remindme.app.data.repository.ReminderRepository
import com.remindme.app.data.repository.OfflineReminderRepository
import com.remindme.app.domain.models.ReminderItem
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.concurrent.atomic.AtomicLong

data class SubscriptionsUiState(
    val isLoading: Boolean = true,
    val error: String? = null
)

class SubscriptionsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = OfflineReminderRepository(ReminderRepository(SupabaseManager.client, application.applicationContext), application.applicationContext)
    private val _uiState = MutableStateFlow(SubscriptionsUiState())
    val uiState: StateFlow<SubscriptionsUiState> = _uiState.asStateFlow()

    private val _allSubscriptions = MutableStateFlow<List<ReminderItem>>(emptyList())

    val sortedSubscriptions: StateFlow<List<ReminderItem>> = combine(_allSubscriptions, _uiState) { subs, _ ->
        subs.sortedWith(Comparator { a, b ->
            val ra = a.subscription?.renewalDate?.takeIf { it.isNotBlank() }
            val rb = b.subscription?.renewalDate?.takeIf { it.isNotBlank() }
            if (ra == null && rb == null) return@Comparator 0
            if (ra == null) return@Comparator 1
            if (rb == null) return@Comparator -1
            try {
                val da = LocalDate.parse(ra)
                val db = LocalDate.parse(rb)
                da.compareTo(db)
            } catch (e: DateTimeParseException) {
                0
            }
        })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var realtimeChannel: RealtimeChannel? = null
    private val fetchGeneration = AtomicLong()

    init {
        fetchSubscriptions()
        setupRealtime()
    }

    private fun setupRealtime() {
        viewModelScope.launch {
            realtimeChannel = SupabaseManager.client.channel("mobile_subscriptions")
            val tables = listOf("reminder_items", "subscription_details")
            
            tables.forEach { table ->
                launch {
                    realtimeChannel?.postgresChangeFlow<PostgresAction>(schema = "public") {
                        this.table = table
                    }?.collect {
                        fetchSubscriptions(showLoading = false)
                    }
                }
            }
            realtimeChannel?.subscribe()
        }
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            realtimeChannel?.unsubscribe()
        }
    }

    fun fetchSubscriptions(showLoading: Boolean = true) {
        val requestGeneration = fetchGeneration.incrementAndGet()
        viewModelScope.launch {
            if (showLoading) {
                _uiState.update { it.copy(isLoading = true, error = null) }
            }
            if (_allSubscriptions.value.isEmpty()) {
                _allSubscriptions.value = repository.cachedSnapshot().filter { it.category == CategoryType.SUBSCRIPTION }
            }
            try {
                val all = repository.getReminders()
                if (requestGeneration != fetchGeneration.get()) return@launch
                val subscriptions = all.filter { it.category == CategoryType.SUBSCRIPTION }
                _allSubscriptions.value = subscriptions
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                if (requestGeneration == fetchGeneration.get()) {
                    _uiState.update { it.copy(isLoading = false, error = "Failed to load subscriptions") }
                }
            }
        }
    }

    fun deleteSubscription(id: String) {
        viewModelScope.launch {
            try {
                _allSubscriptions.update { list -> list.filter { it.id != id } }
                repository.deleteReminder(id)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to delete subscription") }
                fetchSubscriptions(showLoading = false)
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
