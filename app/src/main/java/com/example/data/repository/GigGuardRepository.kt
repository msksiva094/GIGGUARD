package com.example.data.repository

import com.example.data.local.DemoDataSeeder
import com.example.data.local.GigGuardDao
import com.example.data.local.SessionPreferences
import com.example.data.local.SessionState
import com.example.data.model.AccidentAlertEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppNotificationEntity
import com.example.data.model.AssistantMessageEntity
import com.example.data.model.EarningEntity
import com.example.data.model.EmergencyContactEntity
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.GrievanceTicketEntity
import com.example.data.model.MedicalIdEntity
import com.example.data.model.RoadHazardEntity
import com.example.data.model.SafeJourneyEntity
import com.example.data.model.SavingsContributionEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.SchemeApplicationEntity
import com.example.data.model.SchemeApplicationStatus
import com.example.data.model.SchemeDocumentProgressEntity
import com.example.data.model.TicketCategory
import com.example.data.model.TicketStatus
import com.example.data.model.VaultDocumentEntity
import com.example.data.model.VehicleProfileEntity
import com.example.data.model.VehicleServiceLogEntity
import com.example.data.model.WelfareBookmarkEntity
import com.example.data.model.WorkerProfileEntity
import com.example.domain.AiAssistantEngine
import com.example.domain.FinancialSummary
import com.example.domain.LocalFinancialIntelligenceEngine
import kotlinx.coroutines.flow.Flow
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Cloud-ready Repository interface preserving all v1 operations and adding v2 ecosystem modules.
 */
interface GigGuardRepository {
    val sessionState: Flow<SessionState>
    val profile: Flow<WorkerProfileEntity?>
    val earnings: Flow<List<EarningEntity>>
    val expenses: Flow<List<ExpenseEntity>>
    val savingsGoals: Flow<List<SavingsGoalEntity>>
    val savingsContributions: Flow<List<SavingsContributionEntity>>
    val welfareBookmarks: Flow<List<WelfareBookmarkEntity>>
    val schemeDocumentProgress: Flow<List<SchemeDocumentProgressEntity>>
    val schemeApplications: Flow<List<SchemeApplicationEntity>>
    val emergencyContacts: Flow<List<EmergencyContactEntity>>
    val medicalId: Flow<MedicalIdEntity?>
    val accidentAlerts: Flow<List<AccidentAlertEntity>>
    val roadHazards: Flow<List<RoadHazardEntity>>
    val safeJourneys: Flow<List<SafeJourneyEntity>>
    val vehicleProfile: Flow<VehicleProfileEntity?>
    val vehicleServiceLogs: Flow<List<VehicleServiceLogEntity>>
    val vaultDocuments: Flow<List<VaultDocumentEntity>>
    val assistantMessages: Flow<List<AssistantMessageEntity>>
    val grievanceTickets: Flow<List<GrievanceTicketEntity>>
    val notifications: Flow<List<AppNotificationEntity>>

    suspend fun enterDemoMode()
    suspend fun resetDemoData()
    suspend fun createLocalAccount(profile: WorkerProfileEntity, seedSampleData: Boolean)
    suspend fun signInLocalDemo(emailOrPhone: String)
    suspend fun signOut()
    suspend fun deleteAccountAndAllData()
    suspend fun updateProfile(profile: WorkerProfileEntity)
    suspend fun updateLanguage(languageCode: String)

    suspend fun saveEarning(earning: EarningEntity, isEdit: Boolean)
    suspend fun deleteEarning(id: Long)

    suspend fun saveExpense(expense: ExpenseEntity, isEdit: Boolean)
    suspend fun deleteExpense(id: Long)

    suspend fun saveSavingsGoal(goal: SavingsGoalEntity, isEdit: Boolean)
    suspend fun deleteSavingsGoal(id: Long)
    suspend fun addSavingsContribution(goalId: Long, amount: Double, note: String)

    suspend fun toggleWelfareBookmark(schemeId: String, currentlyBookmarked: Boolean)
    suspend fun setSchemeDocumentCollected(schemeId: String, docName: String, isCollected: Boolean)
    suspend fun saveSchemeApplication(application: SchemeApplicationEntity)
    suspend fun deleteSchemeApplication(schemeId: String)

    suspend fun saveEmergencyContact(contact: EmergencyContactEntity, isEdit: Boolean)
    suspend fun deleteEmergencyContact(id: Long)
    suspend fun saveMedicalId(medicalId: MedicalIdEntity)
    suspend fun recordAccidentAlert(alert: AccidentAlertEntity)
    suspend fun deleteAccidentAlert(id: Long)

    suspend fun addRoadHazard(hazard: RoadHazardEntity)
    suspend fun verifyRoadHazard(hazard: RoadHazardEntity)
    suspend fun flagHazardOutdated(hazard: RoadHazardEntity)
    suspend fun deleteRoadHazard(id: Long)

    suspend fun startSafeJourney(journey: SafeJourneyEntity)
    suspend fun checkInSafeJourney(journey: SafeJourneyEntity)
    suspend fun endSafeJourney(journey: SafeJourneyEntity)
    suspend fun markJourneyOverdue(journey: SafeJourneyEntity)

    suspend fun saveVehicleProfile(profile: VehicleProfileEntity)
    suspend fun addVehicleServiceLog(log: VehicleServiceLogEntity)
    suspend fun deleteVehicleServiceLog(id: Long)

    suspend fun addVaultDocument(doc: VaultDocumentEntity)
    suspend fun deleteVaultDocument(id: Long)

    suspend fun askAssistant(
        query: String,
        language: AppLanguage,
        profile: WorkerProfileEntity,
        summary: FinancialSummary,
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        goals: List<SavingsGoalEntity>
    )
    suspend fun clearAssistantMessages()

    suspend fun createGrievanceTicket(
        category: TicketCategory,
        platform: String,
        incidentDateMillis: Long,
        description: String,
        referenceNumber: String,
        isDemoMode: Boolean,
        evidenceUri: String = ""
    ): String

    suspend fun updateTicketStatus(ticket: GrievanceTicketEntity, newStatus: TicketStatus)
    suspend fun deleteTicket(ticketId: String)

    suspend fun markNotificationRead(id: Long)
    suspend fun markAllNotificationsRead()
    suspend fun clearNotifications()
    suspend fun pushNotification(title: String, message: String, eventType: String)

    suspend fun syncPendingOfflineQueue()
}

class LocalGigGuardRepository(
    private val dao: GigGuardDao,
    private val sessionPreferences: SessionPreferences,
    private val aiEngine: AiAssistantEngine = LocalFinancialIntelligenceEngine()
) : GigGuardRepository {

    override val sessionState: Flow<SessionState> = sessionPreferences.sessionState
    override val profile: Flow<WorkerProfileEntity?> = dao.observeProfile()
    override val earnings: Flow<List<EarningEntity>> = dao.observeEarnings()
    override val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    override val savingsGoals: Flow<List<SavingsGoalEntity>> = dao.observeSavingsGoals()
    override val savingsContributions: Flow<List<SavingsContributionEntity>> = dao.observeContributions()
    override val welfareBookmarks: Flow<List<WelfareBookmarkEntity>> = dao.observeWelfareBookmarks()
    override val schemeDocumentProgress: Flow<List<SchemeDocumentProgressEntity>> = dao.observeSchemeDocumentProgress()
    override val schemeApplications: Flow<List<SchemeApplicationEntity>> = dao.observeSchemeApplications()
    override val emergencyContacts: Flow<List<EmergencyContactEntity>> = dao.observeEmergencyContacts()
    override val medicalId: Flow<MedicalIdEntity?> = dao.observeMedicalId()
    override val accidentAlerts: Flow<List<AccidentAlertEntity>> = dao.observeAccidentAlerts()
    override val roadHazards: Flow<List<RoadHazardEntity>> = dao.observeRoadHazards()
    override val safeJourneys: Flow<List<SafeJourneyEntity>> = dao.observeSafeJourneys()
    override val vehicleProfile: Flow<VehicleProfileEntity?> = dao.observeVehicleProfile()
    override val vehicleServiceLogs: Flow<List<VehicleServiceLogEntity>> = dao.observeVehicleServiceLogs()
    override val vaultDocuments: Flow<List<VaultDocumentEntity>> = dao.observeVaultDocuments()
    override val assistantMessages: Flow<List<AssistantMessageEntity>> = dao.observeAssistantMessages()
    override val grievanceTickets: Flow<List<GrievanceTicketEntity>> = dao.observeTickets()
    override val notifications: Flow<List<AppNotificationEntity>> = dao.observeNotifications()

    private fun formatRupee(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
        nf.maximumFractionDigits = 0
        return "₹${nf.format(amount.roundToInt())}"
    }

    private suspend fun emitNotification(title: String, message: String, eventType: String) {
        val currentProfile = dao.getProfileOnce()
        if (currentProfile?.notificationsEnabled == false) return
        val disabledSet = currentProfile?.disabledNotificationCatsCsv
            ?.split(",")
            ?.map { it.trim().uppercase(Locale.US) }
            ?.toSet() ?: emptySet()
        // Emergency notifications cannot be muted silently unless master notifications are off
        if (eventType.uppercase(Locale.US) != "EMERGENCY" && disabledSet.contains(eventType.uppercase(Locale.US))) {
            return
        }
        dao.insertNotification(
            AppNotificationEntity(
                title = title,
                message = message,
                eventType = eventType,
                timestampMillis = System.currentTimeMillis(),
                isRead = false
            )
        )
    }

    override suspend fun enterDemoMode() {
        val existingProfile = dao.getProfileOnce()
        if (existingProfile == null) {
            DemoDataSeeder.seedArunDemoData(dao)
        }
        sessionPreferences.setAuthenticated(
            authenticated = true,
            isDemoMode = true,
            accountEmail = existingProfile?.emailOrPhone ?: "arun.demo@gigguard.local"
        )
    }

    override suspend fun resetDemoData() {
        DemoDataSeeder.seedArunDemoData(dao)
        sessionPreferences.setLanguage("en")
        sessionPreferences.setAuthenticated(
            authenticated = true,
            isDemoMode = true,
            accountEmail = "arun.demo@gigguard.local"
        )
    }

    override suspend fun createLocalAccount(profile: WorkerProfileEntity, seedSampleData: Boolean) {
        if (seedSampleData) {
            DemoDataSeeder.seedArunDemoData(dao)
            dao.upsertProfile(profile.copy(id = 1))
        } else {
            DemoDataSeeder.clearAllUserData(dao, profile.copy(id = 1))
        }
        sessionPreferences.setLanguage(profile.preferredLanguage)
        sessionPreferences.setAuthenticated(
            authenticated = true,
            isDemoMode = seedSampleData,
            accountEmail = profile.emailOrPhone.ifBlank { "worker@gigguard.local" }
        )
    }

    override suspend fun signInLocalDemo(emailOrPhone: String) {
        val existing = dao.getProfileOnce()
        if (existing == null) {
            DemoDataSeeder.seedArunDemoData(dao)
        }
        val cleanId = emailOrPhone.trim().ifBlank { existing?.emailOrPhone ?: "arun.demo@gigguard.local" }
        if (existing != null && cleanId != existing.emailOrPhone) {
            dao.upsertProfile(existing.copy(emailOrPhone = cleanId))
        }
        sessionPreferences.setAuthenticated(authenticated = true, isDemoMode = true, accountEmail = cleanId)
    }

    override suspend fun signOut() {
        sessionPreferences.signOut()
    }

    override suspend fun deleteAccountAndAllData() {
        DemoDataSeeder.deleteAccountAndAllData(dao)
        sessionPreferences.signOut()
    }

    override suspend fun updateProfile(profile: WorkerProfileEntity) {
        dao.upsertProfile(profile.copy(id = 1))
        sessionPreferences.setLanguage(profile.preferredLanguage)
    }

    override suspend fun updateLanguage(languageCode: String) {
        val existing = dao.getProfileOnce()
        if (existing != null) {
            dao.upsertProfile(existing.copy(preferredLanguage = languageCode))
        }
        sessionPreferences.setLanguage(languageCode)
    }

    override suspend fun saveEarning(earning: EarningEntity, isEdit: Boolean) {
        if (isEdit) {
            dao.updateEarning(earning)
            emitNotification("Income Updated", "Updated ${formatRupee(earning.totalGrossAmount)} on ${earning.platform}.", "INCOME")
        } else {
            dao.insertEarning(earning)
            val hrsText = earning.workHours?.let { " (${it} hrs)" } ?: ""
            emitNotification("New Income Added", "Recorded ${formatRupee(earning.totalGrossAmount)} from ${earning.platform}$hrsText.", "INCOME")
            if (earning.payoutStatus == "PENDING" || earning.discrepancyAmount > 0.0) {
                emitNotification("Payout Review Logged", "${earning.platform}: status ${earning.payoutStatus}" + if (earning.discrepancyAmount > 0) " (diff ${formatRupee(earning.discrepancyAmount)})" else "", "PAYOUT")
            }
        }
    }

    override suspend fun deleteEarning(id: Long) {
        dao.deleteEarningById(id)
    }

    override suspend fun saveExpense(expense: ExpenseEntity, isEdit: Boolean) {
        val catLabel = ExpenseCategory.fromName(expense.category).label
        if (isEdit) {
            dao.updateExpense(expense)
            emitNotification("Expense Updated", "Updated ${formatRupee(expense.amount)} under $catLabel.", "EXPENSE")
        } else {
            dao.insertExpense(expense)
            emitNotification("Expense Recorded", "Logged ${formatRupee(expense.amount)} for $catLabel.", "EXPENSE")
        }
    }

    override suspend fun deleteExpense(id: Long) {
        dao.deleteExpenseById(id)
    }

    override suspend fun saveSavingsGoal(goal: SavingsGoalEntity, isEdit: Boolean) {
        if (isEdit) {
            dao.updateSavingsGoal(goal)
        } else {
            dao.insertSavingsGoal(goal)
            emitNotification("Savings Goal Created", "Target set: ${goal.name} (${formatRupee(goal.targetAmount)}).", "SAVINGS")
        }
    }

    override suspend fun deleteSavingsGoal(id: Long) {
        dao.deleteContributionsForGoal(id)
        dao.deleteSavingsGoalById(id)
    }

    override suspend fun addSavingsContribution(goalId: Long, amount: Double, note: String) {
        val goal = dao.getSavingsGoalById(goalId) ?: return
        val newSaved = goal.savedAmount + amount
        dao.updateSavingsGoal(goal.copy(savedAmount = newSaved))
        dao.insertContribution(
            SavingsContributionEntity(goalId = goal.id, goalName = goal.name, amount = amount, dateMillis = System.currentTimeMillis(), note = note.trim())
        )
        val pct = if (goal.targetAmount > 0) ((newSaved / goal.targetAmount) * 100).roundToInt().coerceAtMost(100) else 0
        emitNotification("Savings Contribution Recorded", "Added ${formatRupee(amount)} to ${goal.name}. Progress is now $pct%.", "SAVINGS")
    }

    override suspend fun toggleWelfareBookmark(schemeId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.deleteWelfareBookmark(schemeId)
        } else {
            dao.insertWelfareBookmark(WelfareBookmarkEntity(schemeId = schemeId))
            emitNotification("Scheme Saved", "Bookmarked welfare scheme for quick offline access.", "WELFARE")
        }
    }

    override suspend fun setSchemeDocumentCollected(schemeId: String, docName: String, isCollected: Boolean) {
        dao.upsertSchemeDocumentProgress(
            SchemeDocumentProgressEntity(schemeId = schemeId, documentName = docName, isCollected = isCollected, updatedAt = System.currentTimeMillis())
        )
    }

    override suspend fun saveSchemeApplication(application: SchemeApplicationEntity) {
        dao.upsertSchemeApplication(application.copy(updatedAt = System.currentTimeMillis()))
        val label = SchemeApplicationStatus.fromName(application.status).label
        emitNotification("Scheme Tracker Updated", "${application.schemeName}: marked as $label.", "APPLICATION")
    }

    override suspend fun deleteSchemeApplication(schemeId: String) {
        dao.deleteSchemeApplication(schemeId)
    }

    override suspend fun saveEmergencyContact(contact: EmergencyContactEntity, isEdit: Boolean) {
        if (isEdit) dao.updateEmergencyContact(contact) else dao.insertEmergencyContact(contact)
    }

    override suspend fun deleteEmergencyContact(id: Long) {
        dao.deleteEmergencyContactById(id)
    }

    override suspend fun saveMedicalId(medicalId: MedicalIdEntity) {
        dao.upsertMedicalId(medicalId.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    override suspend fun recordAccidentAlert(alert: AccidentAlertEntity) {
        dao.insertAccidentAlert(alert)
        emitNotification("Emergency Event Logged", "${alert.triggerType} — status: ${alert.status}.", "EMERGENCY")
    }

    override suspend fun deleteAccidentAlert(id: Long) {
        dao.deleteAccidentAlertById(id)
    }

    override suspend fun addRoadHazard(hazard: RoadHazardEntity) {
        dao.insertRoadHazard(hazard)
        emitNotification("Road Hazard Reported", "${hazard.hazardType} in ${hazard.areaLabel}.", "HAZARD")
    }

    override suspend fun verifyRoadHazard(hazard: RoadHazardEntity) {
        dao.updateRoadHazard(hazard.copy(verificationCount = hazard.verificationCount + 1, flaggedOutdated = false))
    }

    override suspend fun flagHazardOutdated(hazard: RoadHazardEntity) {
        dao.updateRoadHazard(hazard.copy(flaggedOutdated = true))
    }

    override suspend fun deleteRoadHazard(id: Long) {
        dao.deleteRoadHazardById(id)
    }

    override suspend fun startSafeJourney(journey: SafeJourneyEntity) {
        dao.insertSafeJourney(journey)
        emitNotification("Safe Journey Started", "Destination: ${journey.destinationLabel}. Remember to check in safely.", "JOURNEY")
    }

    override suspend fun checkInSafeJourney(journey: SafeJourneyEntity) {
        dao.updateSafeJourney(journey.copy(lastCheckInMillis = System.currentTimeMillis(), status = "ACTIVE"))
    }

    override suspend fun endSafeJourney(journey: SafeJourneyEntity) {
        dao.updateSafeJourney(journey.copy(endedAtMillis = System.currentTimeMillis(), status = "COMPLETED"))
        emitNotification("Journey Completed", "Marked arrival at ${journey.destinationLabel}.", "JOURNEY")
    }

    override suspend fun markJourneyOverdue(journey: SafeJourneyEntity) {
        if (journey.status != "OVERDUE") {
            dao.updateSafeJourney(journey.copy(status = "OVERDUE"))
            emitNotification("Check-In Overdue", "Expected arrival passed for ${journey.destinationLabel}. Please check in or call contact.", "EMERGENCY")
        }
    }

    override suspend fun saveVehicleProfile(profile: VehicleProfileEntity) {
        dao.upsertVehicleProfile(profile.copy(id = 1))
    }

    override suspend fun addVehicleServiceLog(log: VehicleServiceLogEntity) {
        dao.insertVehicleServiceLog(log)
        emitNotification("Vehicle Service Logged", "${log.serviceType} (${formatRupee(log.cost)}).", "VEHICLE")
    }

    override suspend fun deleteVehicleServiceLog(id: Long) {
        dao.deleteVehicleServiceLogById(id)
    }

    override suspend fun addVaultDocument(doc: VaultDocumentEntity) {
        dao.insertVaultDocument(doc)
    }

    override suspend fun deleteVaultDocument(id: Long) {
        dao.deleteVaultDocumentById(id)
    }

    override suspend fun askAssistant(
        query: String,
        language: AppLanguage,
        profile: WorkerProfileEntity,
        summary: FinancialSummary,
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        goals: List<SavingsGoalEntity>
    ) {
        val now = System.currentTimeMillis()
        dao.insertAssistantMessage(
            AssistantMessageEntity(isUser = true, text = query.trim(), languageCode = language.code, timestampMillis = now)
        )
        val reply = aiEngine.respond(query, language, profile, summary, earnings, expenses, goals)
        dao.insertAssistantMessage(
            AssistantMessageEntity(
                isUser = false,
                text = reply.text,
                languageCode = language.code,
                timestampMillis = now + 10L,
                suggestedActionType = reply.suggestedActionType,
                suggestedActionPayload = reply.suggestedActionPayload
            )
        )
    }

    override suspend fun clearAssistantMessages() {
        dao.clearAssistantMessages()
    }

    override suspend fun createGrievanceTicket(
        category: TicketCategory,
        platform: String,
        incidentDateMillis: Long,
        description: String,
        referenceNumber: String,
        isDemoMode: Boolean,
        evidenceUri: String
    ): String {
        val ticketId = "GG-2026-${Random.nextInt(1000, 9999)}"
        val now = System.currentTimeMillis()
        dao.insertTicket(
            GrievanceTicketEntity(
                ticketId = ticketId,
                category = category.name,
                platform = platform,
                incidentDateMillis = incidentDateMillis,
                description = description.trim(),
                referenceNumber = referenceNumber.trim(),
                status = TicketStatus.SUBMITTED.name,
                createdAt = now,
                updatedAt = now,
                isSimulated = isDemoMode,
                evidenceUri = evidenceUri
            )
        )
        emitNotification("Support Ticket Created", "Ticket $ticketId (${category.label} · $platform) recorded locally.", "TICKET")
        return ticketId
    }

    override suspend fun updateTicketStatus(ticket: GrievanceTicketEntity, newStatus: TicketStatus) {
        dao.updateTicket(ticket.copy(status = newStatus.name, updatedAt = System.currentTimeMillis()))
        emitNotification("Ticket Status Updated", "Ticket ${ticket.ticketId} marked as ${newStatus.label}.", "TICKET")
    }

    override suspend fun deleteTicket(ticketId: String) {
        dao.deleteTicketById(ticketId)
    }

    override suspend fun markNotificationRead(id: Long) {
        dao.markNotificationRead(id)
    }

    override suspend fun markAllNotificationsRead() {
        dao.markAllNotificationsRead()
    }

    override suspend fun clearNotifications() {
        dao.clearNotifications()
    }

    override suspend fun pushNotification(title: String, message: String, eventType: String) {
        emitNotification(title, message, eventType)
    }

    override suspend fun syncPendingOfflineQueue() {
        dao.markAllEarningsSynced()
        dao.markAllExpensesSynced()
        dao.markAllHazardsSynced()
    }
}
