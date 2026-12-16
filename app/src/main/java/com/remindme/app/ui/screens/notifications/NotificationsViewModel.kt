package com.remindme.app.ui.screens.notifications
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.utils.OccurrenceCalculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import com.remindme.app.data.remote.SupabaseManager
import com.remindme.app.data.repository.ReminderRepository
import com.remindme.app.data.repository.OfflineReminderRepository
import com.remindme.app.domain.models.OccurrenceStatus
import com.remindme.app.domain.models.ReminderOccurrence
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicLong

@Serializable
data class InAppNotification(
    val id: String,
    val user_id: String,
    val reminder_item_id: String? = null,
    val title: String? = null,
    val body: String? = null,
    val created_at: String,
    val read_at: String? = null
)

data class NotificationsUiState(
    val inAppNotifications: List<InAppNotification> = emptyList(),
    val allOccurrences: List<ReminderOccurrence> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class NotificationsViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    private val supabase = SupabaseManager.client
    private val repository = OfflineReminderRepository(ReminderRepository(SupabaseManager.client, application.applicationContext), application.applicationContext)
    private var realtimeChannel: RealtimeChannel? = null
    private val loadGeneration = AtomicLong()

    init {
        loadData()
        setupRealtime()
    }

    private fun setupRealtime() {
        val channel = supabase.channel("mobile_in_app_notifications")
        realtimeChannel = channel
        val inAppFlow = channel.postgresChangeFlow<PostgresAction>("public") { table = "in_app_notifications" }
        inAppFlow.onEach { loadData() }.launchIn(viewModelScope)
        
        val itemsFlow = channel.postgresChangeFlow<PostgresAction>("public") { table = "reminder_items" }
        itemsFlow.onEach { loadData() }.launchIn(viewModelScope)
        
        viewModelScope.launch {
            runCatching { channel.subscribe() }
        }
    }

    override fun onCleared() {
        super.onCleared()
        val channelToClose = realtimeChannel ?: return
        val cleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        cleanupScope.launch {
            try {
                runCatching { channelToClose.unsubscribe() }
            } finally {
                cleanupScope.cancel()
            }
        }
    }

    fun loadData() {
        val requestGeneration = loadGeneration.incrementAndGet()
        viewModelScope.launch(Dispatchers.IO) {
            if (requestGeneration != loadGeneration.get()) return@launch
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val user = supabase.auth.currentUserOrNull()
                if (user == null) {
                    val reminders = repository.getReminders()
                    val today = LocalDate.now()
                    val end = today.plusDays(30)
                    val occurrences = OccurrenceCalculator.generateOccurrences(reminders, today, end, today)
                    if (requestGeneration != loadGeneration.get()) return@launch
                    _uiState.update {
                        it.copy(
                            inAppNotifications = emptyList(),
                            allOccurrences = occurrences,
                            isLoading = false
                        )
                    }
                    return@launch
                }

                val inAppList = supabase.postgrest["in_app_notifications"]
                    .select {
                        filter { eq("user_id", user.id) }
                        order("created_at", Order.DESCENDING)
                        limit(50)
                    }
                    .decodeList<InAppNotification>()

                val reminders = repository.getReminders()
                val today = LocalDate.now()
                val end = today.plusDays(30)
                val occurrences = OccurrenceCalculator.generateOccurrences(reminders, today, end, today)

                if (requestGeneration != loadGeneration.get()) return@launch

                val notificationScheduler = com.remindme.app.services.NotificationSchedulingService(getApplication())
                notificationScheduler.scheduleReminders(reminders)

                _uiState.update {
                    it.copy(
                        inAppNotifications = inAppList,
                        allOccurrences = occurrences,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                if (requestGeneration == loadGeneration.get()) {
                    _uiState.update { it.copy(error = "Failed to load notifications", isLoading = false) }
                }
            }
        }
    }

    fun markRead(id: String) = viewModelScope.launch(Dispatchers.IO) {
        try {
            supabase.postgrest["in_app_notifications"].update(
                {
                    set("read_at", Instant.now().toString())
                }
            ) {
                filter { eq("id", id) }
            }
            loadData()
        } catch (e: Exception) {
            _uiState.update { it.copy(error = "Failed to mark notification as read") }
        }
    }

    fun markAllRead() = viewModelScope.launch(Dispatchers.IO) {
        try {
            val user = supabase.auth.currentUserOrNull() ?: return@launch
            supabase.postgrest["in_app_notifications"].update(
                {
                    set("read_at", Instant.now().toString())
                }
            ) {
                filter {
                    eq("user_id", user.id)
                }
            }
            loadData()
        } catch (e: Exception) {
            _uiState.update { it.copy(error = "Failed to mark all as read") }
        }
    }

    fun getUpcoming(): List<ReminderOccurrence> {
        val today = LocalDate.now()
        val day7 = today.plusDays(7)
        return _uiState.value.allOccurrences.filter {
            (it.status == OccurrenceStatus.TODAY || it.status == OccurrenceStatus.UPCOMING) &&
            !it.date.isAfter(day7)
        }
    }

    fun getMissed(): List<ReminderOccurrence> {
        return _uiState.value.allOccurrences.filter { it.status == OccurrenceStatus.MISSED_PAST }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
