package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionState
import com.example.data.model.AccidentAlertEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppNotificationEntity
import com.example.data.model.AssistantMessageEntity
import com.example.data.model.DatePeriodFilter
import com.example.data.model.EarningEntity
import com.example.data.model.EmergencyContactEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.GrievanceTicketEntity
import com.example.data.model.MedicalIdEntity
import com.example.data.model.RoadHazardEntity
import com.example.data.model.SafeJourneyEntity
import com.example.data.model.SavingsContributionEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.SchemeApplicationEntity
import com.example.data.model.SchemeDocumentProgressEntity
import com.example.data.model.TicketCategory
import com.example.data.model.TicketStatus
import com.example.data.model.VaultDocumentEntity
import com.example.data.model.VehicleProfileEntity
import com.example.data.model.VehicleServiceLogEntity
import com.example.data.model.WorkerProfileEntity
import com.example.data.repository.GigGuardRepository
import com.example.domain.AppStrings
import com.example.domain.FinancialCalculator
import com.example.domain.FinancialSummary
import com.example.domain.GigGuardCopy
import com.example.domain.LiveWeatherReport
import com.example.domain.WeatherApiClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GigGuardUiState(
    val isReady: Boolean = false,
    val isOnline: Boolean = true,
    val session: SessionState = SessionState(),
    val profile: WorkerProfileEntity = WorkerProfileEntity(),
    val language: AppLanguage = AppLanguage.ENGLISH,
    val copy: GigGuardCopy = AppStrings.forLanguage(AppLanguage.ENGLISH),
    val selectedPeriod: DatePeriodFilter = DatePeriodFilter.THIS_WEEK,
    val earnings: List<EarningEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val savingsContributions: List<SavingsContributionEntity> = emptyList(),
    val bookmarkedSchemeIds: Set<String> = emptySet(),
    val schemeDocProgress: List<SchemeDocumentProgressEntity> = emptyList(),
    val schemeApplications: List<SchemeApplicationEntity> = emptyList(),
    val emergencyContacts: List<EmergencyContactEntity> = emptyList(),
    val medicalId: MedicalIdEntity = MedicalIdEntity(),
    val accidentAlerts: List<AccidentAlertEntity> = emptyList(),
    val roadHazards: List<RoadHazardEntity> = emptyList(),
    val safeJourneys: List<SafeJourneyEntity> = emptyList(),
    val vehicleProfile: VehicleProfileEntity = VehicleProfileEntity(),
    val vehicleServiceLogs: List<VehicleServiceLogEntity> = emptyList(),
    val vaultDocuments: List<VaultDocumentEntity> = emptyList(),
    val assistantMessages: List<AssistantMessageEntity> = emptyList(),
    val grievanceTickets: List<GrievanceTicketEntity> = emptyList(),
    val notifications: List<AppNotificationEntity> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val financialSummary: FinancialSummary = FinancialSummary(),
    val weatherReport: LiveWeatherReport? = null,
    val weatherLoading: Boolean = false,
    val weatherError: String? = null,
    val pendingOfflineCount: Int = 0
)

class GigGuardViewModel(
    private val repository: GigGuardRepository
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(DatePeriodFilter.THIS_WEEK)
    private val _isOnline = MutableStateFlow(true)
    private val _weatherState = MutableStateFlow(WeatherUiBundle())
    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 12)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val coreDataFlow = combine(
        repository.sessionState,
        repository.profile,
        repository.earnings,
        repository.expenses,
        repository.savingsGoals
    ) { session, profile, earnings, expenses, goals ->
        CoreBundle(session, profile, earnings, expenses, goals)
    }

    private val welfareDataFlow = combine(
        repository.savingsContributions,
        repository.welfareBookmarks,
        repository.schemeDocumentProgress,
        repository.schemeApplications,
        repository.grievanceTickets
    ) { contributions, bookmarks, docProgress, apps, tickets ->
        WelfareBundle(
            contributions = contributions,
            bookmarkIds = bookmarks.map { it.schemeId }.toSet(),
            docProgress = docProgress,
            applications = apps,
            tickets = tickets
        )
    }

    private val safetyDataFlow = combine(
        repository.emergencyContacts,
        repository.medicalId,
        repository.accidentAlerts,
        repository.roadHazards,
        repository.safeJourneys
    ) { contacts, medId, alerts, hazards, journeys ->
        SafetyBundle(contacts, medId ?: MedicalIdEntity(), alerts, hazards, journeys)
    }

    private val protectionDataFlow = combine(
        repository.vehicleProfile,
        repository.vehicleServiceLogs,
        repository.vaultDocuments,
        repository.assistantMessages,
        repository.notifications
    ) { veh, logs, docs, msgs, notifs ->
        ProtectionBundle(veh ?: VehicleProfileEntity(), logs, docs, msgs, notifs)
    }

    private val runtimeFlow = combine(_selectedPeriod, _isOnline, _weatherState) { period, online, weather ->
        RuntimeBundle(period, online, weather)
    }

    val uiState: StateFlow<GigGuardUiState> = combine(
        coreDataFlow,
        welfareDataFlow,
        safetyDataFlow,
        protectionDataFlow,
        runtimeFlow
    ) { core, welfare, safety, protection, runtime ->
        val resolvedProfile = core.profile ?: WorkerProfileEntity()
        val lang = AppLanguage.fromCode(
            core.session.languageCode.ifBlank { resolvedProfile.preferredLanguage }
        )
        val summary = FinancialCalculator.compute(
            earnings = core.earnings,
            expenses = core.expenses,
            savingsGoals = core.goals,
            selectedPeriod = runtime.period
        )
        val pendingCount = core.earnings.count { it.isPendingSync } +
            core.expenses.count { it.isPendingSync } +
            safety.hazards.count { it.isPendingSync }

        GigGuardUiState(
            isReady = true,
            isOnline = runtime.isOnline,
            session = core.session,
            profile = resolvedProfile,
            language = lang,
            copy = AppStrings.forLanguage(lang),
            selectedPeriod = runtime.period,
            earnings = core.earnings,
            expenses = core.expenses,
            savingsGoals = core.goals,
            savingsContributions = welfare.contributions,
            bookmarkedSchemeIds = welfare.bookmarkIds,
            schemeDocProgress = welfare.docProgress,
            schemeApplications = welfare.applications,
            emergencyContacts = safety.contacts,
            medicalId = safety.medicalId,
            accidentAlerts = safety.alerts,
            roadHazards = safety.hazards,
            safeJourneys = safety.journeys,
            vehicleProfile = protection.vehicleProfile,
            vehicleServiceLogs = protection.serviceLogs,
            vaultDocuments = protection.vaultDocuments,
            assistantMessages = protection.assistantMessages,
            grievanceTickets = welfare.tickets,
            notifications = protection.notifications,
            unreadNotificationCount = protection.notifications.count { !it.isRead },
            financialSummary = summary,
            weatherReport = runtime.weather.report,
            weatherLoading = runtime.weather.loading,
            weatherError = runtime.weather.error,
            pendingOfflineCount = pendingCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GigGuardUiState()
    )

    fun updateConnectivity(online: Boolean) {
        val wasOffline = !_isOnline.value
        _isOnline.value = online
        if (online && wasOffline) {
            viewModelScope.launch {
                val pending = uiState.value.pendingOfflineCount
                if (pending > 0) {
                    repository.syncPendingOfflineQueue()
                    _snackbarEvents.tryEmit("Back online — $pending local queued record(s) validated (local storage)")
                }
            }
        }
    }

    fun fetchWeather(latitude: Double, longitude: Double, locationLabel: String) {
        if (!_isOnline.value) {
            _weatherState.value = WeatherUiBundle(error = "Device is offline. Live weather unavailable.")
            return
        }
        viewModelScope.launch {
            _weatherState.value = WeatherUiBundle(report = _weatherState.value.report, loading = true, error = null)
            val result = WeatherApiClient.fetchCurrentWeather(latitude, longitude, locationLabel)
            result.onSuccess { report ->
                _weatherState.value = WeatherUiBundle(report = report, loading = false, error = null)
                if (report.riskLevel.name == "HIGH") {
                    repository.pushNotification(
                        title = "Weather Alert: ${report.conditionLabel}",
                        message = report.safetyAdvice,
                        eventType = "WEATHER"
                    )
                }
            }.onFailure { err ->
                _weatherState.value = WeatherUiBundle(
                    report = _weatherState.value.report,
                    loading = false,
                    error = "Unable to load live weather: ${err.message ?: "Network error"}"
                )
            }
        }
    }

    fun setDatePeriod(period: DatePeriodFilter) {
        _selectedPeriod.value = period
    }

    fun enterDemoMode() {
        viewModelScope.launch {
            repository.enterDemoMode()
            _snackbarEvents.tryEmit("Entered Demo Mode (Arun Kumar · Sample Data)")
        }
    }

    fun signInLocalDemo(emailOrPhone: String) {
        viewModelScope.launch {
            repository.signInLocalDemo(emailOrPhone)
            _snackbarEvents.tryEmit("Signed in via Demo Local Authentication")
        }
    }

    fun createLocalAccount(profile: WorkerProfileEntity, seedSampleData: Boolean) {
        viewModelScope.launch {
            repository.createLocalAccount(profile, seedSampleData)
            _snackbarEvents.tryEmit(
                if (seedSampleData) "Profile ready with Demo Sample Data"
                else "Welcome to GigGuard, ${profile.fullName}!"
            )
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            _selectedPeriod.value = DatePeriodFilter.THIS_WEEK
            _snackbarEvents.tryEmit("Demo data restored to Arun Kumar sample records")
        }
    }

    fun startFreshWithoutDemo() {
        viewModelScope.launch {
            repository.createLocalAccount(uiState.value.profile, seedSampleData = false)
            _snackbarEvents.tryEmit("Cleared sample records — ready for your personal data")
        }
    }

    fun signOut() {
        viewModelScope.launch { repository.signOut() }
    }

    fun deleteAccountAndData() {
        viewModelScope.launch {
            repository.deleteAccountAndAllData()
            _snackbarEvents.tryEmit("All local account data permanently deleted")
        }
    }

    fun updateProfile(profile: WorkerProfileEntity) {
        viewModelScope.launch {
            repository.updateProfile(profile)
            _snackbarEvents.tryEmit("Worker profile saved locally")
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updateLanguage(language.code)
            _snackbarEvents.tryEmit("Language switched to ${language.displayName}")
        }
    }

    fun saveEarning(earning: EarningEntity, isEdit: Boolean) {
        viewModelScope.launch {
            val marked = earning.copy(isPendingSync = !_isOnline.value)
            repository.saveEarning(marked, isEdit)
            _snackbarEvents.tryEmit(if (isEdit) "Earning updated" else "Income added")
        }
    }

    fun deleteEarning(id: Long) {
        viewModelScope.launch {
            repository.deleteEarning(id)
            _snackbarEvents.tryEmit("Earning deleted")
        }
    }

    fun saveExpense(expense: ExpenseEntity, isEdit: Boolean) {
        viewModelScope.launch {
            val marked = expense.copy(isPendingSync = !_isOnline.value)
            repository.saveExpense(marked, isEdit)
            _snackbarEvents.tryEmit(if (isEdit) "Expense updated" else "Expense recorded")
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            repository.deleteExpense(id)
            _snackbarEvents.tryEmit("Expense deleted")
        }
    }

    fun saveSavingsGoal(goal: SavingsGoalEntity, isEdit: Boolean) {
        viewModelScope.launch {
            repository.saveSavingsGoal(goal, isEdit)
            _snackbarEvents.tryEmit(if (isEdit) "Savings goal updated" else "Savings goal created")
        }
    }

    fun deleteSavingsGoal(id: Long) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(id)
            _snackbarEvents.tryEmit("Savings goal deleted")
        }
    }

    fun addSavingsContribution(goalId: Long, amount: Double, note: String) {
        viewModelScope.launch {
            repository.addSavingsContribution(goalId, amount, note)
            _snackbarEvents.tryEmit("Savings contribution recorded")
        }
    }

    fun toggleWelfareBookmark(schemeId: String) {
        viewModelScope.launch {
            val isBookmarked = uiState.value.bookmarkedSchemeIds.contains(schemeId)
            repository.toggleWelfareBookmark(schemeId, isBookmarked)
            _snackbarEvents.tryEmit(if (isBookmarked) "Removed from saved schemes" else "Scheme bookmarked")
        }
    }

    fun setSchemeDocCollected(schemeId: String, docName: String, collected: Boolean) {
        viewModelScope.launch { repository.setSchemeDocumentCollected(schemeId, docName, collected) }
    }

    fun saveSchemeApplication(app: SchemeApplicationEntity) {
        viewModelScope.launch {
            repository.saveSchemeApplication(app)
            _snackbarEvents.tryEmit("Application tracker updated")
        }
    }

    fun deleteSchemeApplication(schemeId: String) {
        viewModelScope.launch {
            repository.deleteSchemeApplication(schemeId)
            _snackbarEvents.tryEmit("Application entry removed")
        }
    }

    fun saveEmergencyContact(contact: EmergencyContactEntity, isEdit: Boolean) {
        viewModelScope.launch {
            repository.saveEmergencyContact(contact, isEdit)
            _snackbarEvents.tryEmit(if (isEdit) "Contact updated" else "Emergency contact saved")
        }
    }

    fun deleteEmergencyContact(id: Long) {
        viewModelScope.launch {
            repository.deleteEmergencyContact(id)
            _snackbarEvents.tryEmit("Emergency contact removed")
        }
    }

    fun saveMedicalId(medicalId: MedicalIdEntity) {
        viewModelScope.launch {
            repository.saveMedicalId(medicalId)
            _snackbarEvents.tryEmit("Emergency Medical ID saved locally")
        }
    }

    fun recordAccidentAlert(alert: AccidentAlertEntity) {
        viewModelScope.launch {
            repository.recordAccidentAlert(alert)
            _snackbarEvents.tryEmit("Incident record saved")
        }
    }

    fun deleteAccidentAlert(id: Long) {
        viewModelScope.launch {
            repository.deleteAccidentAlert(id)
            _snackbarEvents.tryEmit("Incident record removed")
        }
    }

    fun addRoadHazard(hazard: RoadHazardEntity) {
        viewModelScope.launch {
            val marked = hazard.copy(isPendingSync = !_isOnline.value)
            repository.addRoadHazard(marked)
            _snackbarEvents.tryEmit(if (!_isOnline.value) "Hazard saved offline (queued)" else "Road hazard reported")
        }
    }

    fun verifyRoadHazard(hazard: RoadHazardEntity) {
        viewModelScope.launch {
            repository.verifyRoadHazard(hazard)
            _snackbarEvents.tryEmit("Marked hazard as confirmed")
        }
    }

    fun flagHazardOutdated(hazard: RoadHazardEntity) {
        viewModelScope.launch {
            repository.flagHazardOutdated(hazard)
            _snackbarEvents.tryEmit("Flagged report as outdated")
        }
    }

    fun deleteRoadHazard(id: Long) {
        viewModelScope.launch {
            repository.deleteRoadHazard(id)
            _snackbarEvents.tryEmit("Hazard report deleted")
        }
    }

    fun startSafeJourney(journey: SafeJourneyEntity) {
        viewModelScope.launch {
            repository.startSafeJourney(journey)
            _snackbarEvents.tryEmit("Safe Journey started")
        }
    }

    fun checkInSafeJourney(journey: SafeJourneyEntity) {
        viewModelScope.launch {
            repository.checkInSafeJourney(journey)
            _snackbarEvents.tryEmit("Checked in safely!")
        }
    }

    fun endSafeJourney(journey: SafeJourneyEntity) {
        viewModelScope.launch {
            repository.endSafeJourney(journey)
            _snackbarEvents.tryEmit("Safe Journey completed")
        }
    }

    fun markJourneyOverdue(journey: SafeJourneyEntity) {
        viewModelScope.launch { repository.markJourneyOverdue(journey) }
    }

    fun saveVehicleProfile(profile: VehicleProfileEntity) {
        viewModelScope.launch {
            repository.saveVehicleProfile(profile)
            _snackbarEvents.tryEmit("Vehicle profile saved")
        }
    }

    fun addVehicleServiceLog(log: VehicleServiceLogEntity) {
        viewModelScope.launch {
            repository.addVehicleServiceLog(log)
            _snackbarEvents.tryEmit("Service log added")
        }
    }

    fun deleteVehicleServiceLog(id: Long) {
        viewModelScope.launch {
            repository.deleteVehicleServiceLog(id)
            _snackbarEvents.tryEmit("Service log deleted")
        }
    }

    fun addVaultDocument(doc: VaultDocumentEntity) {
        viewModelScope.launch {
            repository.addVaultDocument(doc)
            _snackbarEvents.tryEmit("Document saved to local vault")
        }
    }

    fun deleteVaultDocument(id: Long) {
        viewModelScope.launch {
            repository.deleteVaultDocument(id)
            _snackbarEvents.tryEmit("Document removed from vault")
        }
    }

    fun askAssistant(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        val s = uiState.value
        viewModelScope.launch {
            repository.askAssistant(
                query = trimmed,
                language = s.language,
                profile = s.profile,
                summary = s.financialSummary,
                earnings = s.earnings,
                expenses = s.expenses,
                goals = s.savingsGoals
            )
        }
    }

    fun clearAssistantMessages() {
        viewModelScope.launch {
            repository.clearAssistantMessages()
            _snackbarEvents.tryEmit("Assistant history cleared")
        }
    }

    fun createGrievanceTicket(
        category: TicketCategory,
        platform: String,
        incidentDateMillis: Long,
        description: String,
        referenceNumber: String,
        evidenceUri: String = ""
    ) {
        viewModelScope.launch {
            val id = repository.createGrievanceTicket(
                category = category,
                platform = platform,
                incidentDateMillis = incidentDateMillis,
                description = description,
                referenceNumber = referenceNumber,
                isDemoMode = uiState.value.session.isDemoMode,
                evidenceUri = evidenceUri
            )
            _snackbarEvents.tryEmit("Ticket $id created")
        }
    }

    fun updateTicketStatus(ticket: GrievanceTicketEntity, newStatus: TicketStatus) {
        viewModelScope.launch {
            repository.updateTicketStatus(ticket, newStatus)
            _snackbarEvents.tryEmit("Ticket ${ticket.ticketId} → ${newStatus.label}")
        }
    }

    fun deleteTicket(ticketId: String) {
        viewModelScope.launch {
            repository.deleteTicket(ticketId)
            _snackbarEvents.tryEmit("Ticket $ticketId deleted")
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            _snackbarEvents.tryEmit("All notifications marked as read")
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
            _snackbarEvents.tryEmit("Notifications cleared")
        }
    }

    fun showMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    private data class CoreBundle(
        val session: SessionState,
        val profile: WorkerProfileEntity?,
        val earnings: List<EarningEntity>,
        val expenses: List<ExpenseEntity>,
        val goals: List<SavingsGoalEntity>
    )

    private data class WelfareBundle(
        val contributions: List<SavingsContributionEntity>,
        val bookmarkIds: Set<String>,
        val docProgress: List<SchemeDocumentProgressEntity>,
        val applications: List<SchemeApplicationEntity>,
        val tickets: List<GrievanceTicketEntity>
    )

    private data class SafetyBundle(
        val contacts: List<EmergencyContactEntity>,
        val medicalId: MedicalIdEntity,
        val alerts: List<AccidentAlertEntity>,
        val hazards: List<RoadHazardEntity>,
        val journeys: List<SafeJourneyEntity>
    )

    private data class ProtectionBundle(
        val vehicleProfile: VehicleProfileEntity,
        val serviceLogs: List<VehicleServiceLogEntity>,
        val vaultDocuments: List<VaultDocumentEntity>,
        val assistantMessages: List<AssistantMessageEntity>,
        val notifications: List<AppNotificationEntity>
    )

    private data class WeatherUiBundle(
        val report: LiveWeatherReport? = null,
        val loading: Boolean = false,
        val error: String? = null
    )

    private data class RuntimeBundle(
        val period: DatePeriodFilter,
        val isOnline: Boolean,
        val weather: WeatherUiBundle
    )

    class Factory(private val repository: GigGuardRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GigGuardViewModel(repository) as T
        }
    }
}
