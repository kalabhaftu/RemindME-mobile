package com.remindme.app.ui.screens.add
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import com.remindme.app.data.AuthCache
import com.remindme.app.data.remote.SupabaseManager
import com.remindme.app.data.repository.ReminderRepository
import com.remindme.app.data.repository.OfflineReminderRepository
import com.remindme.app.ui.preferences.ChannelPref
import com.remindme.app.ui.preferences.NotificationPrefsStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import io.github.jan.supabase.auth.auth
import com.remindme.app.services.LogoResolver
import com.remindme.app.services.BrandSearchResult

data class AddSubscriptionUiState(
    val name: String = "",
    val amount: String = "",
    val currency: String = "USD",
    val cycle: String = "monthly",
    val renewalDate: LocalDateTime? = null,
    val notes: String = "",
    val logoUrl: String? = null,
    val logoCandidates: List<String> = emptyList(),
    val logoSearchResults: List<BrandSearchResult> = emptyList(),
    val logoSearchCompleted: Boolean = false,
    val logoDomain: String? = null,
    val logoLoaded: Boolean = false,
    val isResolvingLogo: Boolean = false,
    val notificationPrefs: Map<String, ChannelPref> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val existingSubscriptionId: String? = null
)

class AddSubscriptionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = OfflineReminderRepository(ReminderRepository(SupabaseManager.client, application.applicationContext), application.applicationContext)
    private val _uiState = MutableStateFlow(AddSubscriptionUiState())
    val uiState: StateFlow<AddSubscriptionUiState> = _uiState.asStateFlow()
    
    private var resolveLogoJob: Job? = null

    init {
        _uiState.update { it.copy(notificationPrefs = NotificationPrefsStore.load(application)) }
    }

    fun updateName(name: String) {
        _uiState.update {
            it.copy(
                name = name,
                logoUrl = null,
                logoCandidates = emptyList(),
                logoSearchResults = emptyList(),
                logoSearchCompleted = false,
                logoDomain = null,
                logoLoaded = false,
                isResolvingLogo = false
            )
        }
        resolveLogoJob?.cancel()
        resolveLogoJob = viewModelScope.launch {
            delay(800)
            searchLogos(name)
        }
    }

    fun updateAmount(amount: String) = _uiState.update { it.copy(amount = amount) }
    fun updateCurrency(currency: String) = _uiState.update { it.copy(currency = currency) }
    fun updateCycle(cycle: String) = _uiState.update { it.copy(cycle = cycle) }
    fun updateRenewalDate(date: LocalDateTime?) = _uiState.update { it.copy(renewalDate = date) }
    fun updateNotes(notes: String) = _uiState.update { it.copy(notes = notes) }
    fun updateNotificationPrefs(prefs: Map<String, ChannelPref>) = _uiState.update { it.copy(notificationPrefs = prefs) }

    fun resetForNewSubscription(initialName: String? = null, initialNotes: String? = null) {
        _uiState.update {
            it.copy(
                name = initialName.orEmpty(),
                amount = "",
                currency = "USD",
                cycle = "monthly",
                renewalDate = null,
                notes = initialNotes.orEmpty(),
                logoUrl = null,
                logoCandidates = emptyList(),
                logoSearchResults = emptyList(),
                logoSearchCompleted = false,
                logoDomain = null,
                logoLoaded = false,
                isResolvingLogo = false,
                isLoading = false,
                error = null,
                isSuccess = false,
                existingSubscriptionId = null
            )
        }
        if (!initialName.isNullOrBlank()) {
            updateName(initialName)
        }
    }
    
    fun clearError() = _uiState.update { it.copy(error = null) }
    fun clearSuccess() = _uiState.update { it.copy(isSuccess = false) }
    fun setError(error: String) = _uiState.update { it.copy(error = error) }

    fun loadSubscription(subscriptionId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isSuccess = false, existingSubscriptionId = subscriptionId) }
            try {
                val item = repository.getReminder(subscriptionId)
                if (item?.category != com.remindme.app.domain.models.CategoryType.SUBSCRIPTION) {
                    _uiState.update { it.copy(isLoading = false, error = "Subscription not found") }
                    return@launch
                }
                val subscription = item.subscription
                _uiState.update {
                    it.copy(
                        name = item.name,
                        amount = subscription?.billingAmount?.toString() ?: "",
                        currency = subscription?.billingCurrency ?: "USD",
                        cycle = subscription?.cycle ?: "monthly",
                        renewalDate = subscription?.renewalDate?.let { value ->
                            runCatching { java.time.LocalDate.parse(value.take(10)).atStartOfDay() }.getOrNull()
                        },
                        notes = item.notes ?: "",
                        logoUrl = LogoResolver.logoUrl(subscription?.logoDomain) ?: subscription?.logoUrl,
                        logoCandidates = (
                            listOfNotNull(LogoResolver.logoUrl(subscription?.logoDomain), subscription?.logoUrl) +
                                LogoResolver.fallbackUrls(subscription?.logoDomain)
                            ).distinct(),
                        logoSearchResults = emptyList(),
                        logoSearchCompleted = false,
                        logoDomain = subscription?.logoDomain,
                        logoLoaded = false,
                        notificationPrefs = item.notificationPreferences
                            ?.associate { pref ->
                                pref.channel to ChannelPref(
                                    enabled = pref.enabled,
                                    leadTime = pref.leadTime,
                                    customTime = pref.customTime,
                                    offsetDays = pref.offsetDays
                                )
                            }
                            ?: it.notificationPrefs,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to load subscription: ${e.message ?: "Unknown error"}") }
            }
        }
    }

    private suspend fun searchLogos(query: String) {
        if (query.isBlank()) return
        _uiState.update { it.copy(isResolvingLogo = true) }
        try {
            val results = LogoResolver.search(query)
            _uiState.update {
                it.copy(
                    logoSearchResults = results,
                    logoSearchCompleted = true,
                    isResolvingLogo = false
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update { it.copy(isResolvingLogo = false) }
        }
    }

    fun selectLogo(result: BrandSearchResult) {
        val candidates = buildList {
            result.iconUrl
                .takeIf { it.startsWith("https://cdn.brandfetch.io/") }
                ?.let(::add)
            addAll(LogoResolver.fallbackUrls(result.domain))
        }.distinct()
        _uiState.update {
            it.copy(
                logoUrl = candidates.firstOrNull(),
                logoCandidates = candidates,
                logoDomain = result.domain,
                logoSearchResults = emptyList(),
                logoSearchCompleted = false,
                logoLoaded = false,
                isResolvingLogo = false
            )
        }
        resolveLogoJob?.cancel()
    }

    fun markLogoLoaded(logoUrl: String) = _uiState.update { state ->
        if (state.logoUrl == logoUrl && state.logoLoaded) {
            state
        } else {
            state.copy(
                logoUrl = logoUrl,
                logoCandidates = (listOf(logoUrl) + state.logoCandidates).distinct(),
                logoLoaded = true
            )
        }
    }

    fun markLogoFailed() = _uiState.update {
        it.copy(logoUrl = null, logoCandidates = emptyList(), logoLoaded = false)
    }

    fun saveSubscription() {
        val currentName = _uiState.value.name
        val currentRenewalDate = _uiState.value.renewalDate
        if (currentName.isBlank()) {
            _uiState.update { it.copy(error = "Service name is required") }
            return
        }
        if (currentRenewalDate == null) {
            _uiState.update { it.copy(error = "Please select a renewal date") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val userId = SupabaseManager.client.auth.currentSessionOrNull()?.user?.id
                    ?: AuthCache.getUserId(getApplication())
                    ?: throw Exception("Not logged in")
                val id = _uiState.value.existingSubscriptionId ?: java.util.UUID.randomUUID().toString()
                val now = LocalDateTime.now()
                val renewalDateStr = currentRenewalDate.toLocalDate().toString()
                
                val nextOccurrence = com.remindme.app.utils.OccurrenceScheduler.computeInitialNextOccurrence(
                    category = "subscription",
                    renewalDate = renewalDateStr,
                    cycle = _uiState.value.cycle
                )

                val subscriptionDetails = com.remindme.app.domain.models.SubscriptionDetails(
                    billingAmount = _uiState.value.amount.toDoubleOrNull(),
                    billingCurrency = _uiState.value.currency,
                    cycle = _uiState.value.cycle,
                    renewalDate = renewalDateStr,
                    logoUrl = if (_uiState.value.logoDomain.isNullOrBlank()) _uiState.value.logoUrl else null,
                    logoDomain = _uiState.value.logoDomain
                )
                
                val recurrenceRules = com.remindme.app.domain.models.RecurrenceRules(
                    frequency = _uiState.value.cycle,
                    ends = "never",
                    nextOccurrenceAt = nextOccurrence
                )

                val notificationPrefs = _uiState.value.notificationPrefs.map { (channel, pref) ->
                    com.remindme.app.domain.models.NotificationPreference(
                        channel = channel,
                        enabled = pref.enabled,
                        leadTime = pref.leadTime,
                        customTime = pref.customTime,
                        offsetDays = pref.offsetDays
                    )
                }

                val item = com.remindme.app.domain.models.ReminderItem(
                    id = id,
                    userId = userId,
                    category = com.remindme.app.domain.models.CategoryType.SUBSCRIPTION,
                    name = currentName,
                    notes = _uiState.value.notes,
                    iconKey = null,
                    createdAt = now,
                    updatedAt = now,
                    subscriptionDetails = subscriptionDetails,
                    recurrenceRules = recurrenceRules,
                    notificationPreferences = notificationPrefs
                )

                if (_uiState.value.existingSubscriptionId != null) {
                    repository.updateReminder(item)
                } else {
                    repository.addReminder(item)
                }
                NotificationPrefsStore.save(getApplication(), _uiState.value.notificationPrefs)
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to save subscription: ${e.message ?: "Unknown error"}") }
            }
        }
    }
}
