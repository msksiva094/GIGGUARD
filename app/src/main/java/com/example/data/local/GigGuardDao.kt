package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AccidentAlertEntity
import com.example.data.model.AppNotificationEntity
import com.example.data.model.AssistantMessageEntity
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
import com.example.data.model.VaultDocumentEntity
import com.example.data.model.VehicleProfileEntity
import com.example.data.model.VehicleServiceLogEntity
import com.example.data.model.WelfareBookmarkEntity
import com.example.data.model.WorkerProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GigGuardDao {

    // Worker Profile
    @Query("SELECT * FROM worker_profile WHERE id = 1")
    fun observeProfile(): Flow<WorkerProfileEntity?>

    @Query("SELECT * FROM worker_profile WHERE id = 1")
    suspend fun getProfileOnce(): WorkerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: WorkerProfileEntity)

    // Earnings
    @Query("SELECT * FROM earnings ORDER BY dateMillis DESC, id DESC")
    fun observeEarnings(): Flow<List<EarningEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEarning(earning: EarningEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEarnings(earnings: List<EarningEntity>)

    @Update
    suspend fun updateEarning(earning: EarningEntity)

    @Query("DELETE FROM earnings WHERE id = :id")
    suspend fun deleteEarningById(id: Long)

    @Query("DELETE FROM earnings")
    suspend fun clearEarnings()

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC, id DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    // Savings Goals & Contributions
    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC, id DESC")
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun getSavingsGoalById(id: Long): SavingsGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(goal: SavingsGoalEntity): Long

    @Update
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteSavingsGoalById(id: Long)

    @Query("DELETE FROM savings_goals")
    suspend fun clearSavingsGoals()

    @Query("SELECT * FROM savings_contributions ORDER BY dateMillis DESC, id DESC")
    fun observeContributions(): Flow<List<SavingsContributionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: SavingsContributionEntity): Long

    @Query("DELETE FROM savings_contributions WHERE goalId = :goalId")
    suspend fun deleteContributionsForGoal(goalId: Long)

    @Query("DELETE FROM savings_contributions")
    suspend fun clearContributions()

    // Welfare Bookmarks
    @Query("SELECT * FROM welfare_bookmarks ORDER BY bookmarkedAt DESC")
    fun observeWelfareBookmarks(): Flow<List<WelfareBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWelfareBookmark(bookmark: WelfareBookmarkEntity)

    @Query("DELETE FROM welfare_bookmarks WHERE schemeId = :schemeId")
    suspend fun deleteWelfareBookmark(schemeId: String)

    @Query("DELETE FROM welfare_bookmarks")
    suspend fun clearWelfareBookmarks()

    // Scheme Document Checklist (v2)
    @Query("SELECT * FROM scheme_document_progress")
    fun observeSchemeDocumentProgress(): Flow<List<SchemeDocumentProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchemeDocumentProgress(item: SchemeDocumentProgressEntity)

    @Query("DELETE FROM scheme_document_progress")
    suspend fun clearSchemeDocumentProgress()

    // Scheme Application Tracker (v2)
    @Query("SELECT * FROM scheme_applications ORDER BY updatedAt DESC")
    fun observeSchemeApplications(): Flow<List<SchemeApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchemeApplication(app: SchemeApplicationEntity)

    @Query("DELETE FROM scheme_applications WHERE schemeId = :schemeId")
    suspend fun deleteSchemeApplication(schemeId: String)

    @Query("DELETE FROM scheme_applications")
    suspend fun clearSchemeApplications()

    // Emergency Contacts
    @Query("SELECT * FROM emergency_contacts ORDER BY id ASC")
    fun observeEmergencyContacts(): Flow<List<EmergencyContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmergencyContact(contact: EmergencyContactEntity): Long

    @Update
    suspend fun updateEmergencyContact(contact: EmergencyContactEntity)

    @Query("DELETE FROM emergency_contacts WHERE id = :id")
    suspend fun deleteEmergencyContactById(id: Long)

    @Query("DELETE FROM emergency_contacts")
    suspend fun clearEmergencyContacts()

    // Medical ID (v2)
    @Query("SELECT * FROM medical_id WHERE id = 1")
    fun observeMedicalId(): Flow<MedicalIdEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMedicalId(medicalId: MedicalIdEntity)

    @Query("DELETE FROM medical_id")
    suspend fun clearMedicalId()

    // Accident & SOS Alerts (v2)
    @Query("SELECT * FROM accident_alerts ORDER BY timestampMillis DESC")
    fun observeAccidentAlerts(): Flow<List<AccidentAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccidentAlert(alert: AccidentAlertEntity): Long

    @Query("DELETE FROM accident_alerts WHERE id = :id")
    suspend fun deleteAccidentAlertById(id: Long)

    @Query("DELETE FROM accident_alerts")
    suspend fun clearAccidentAlerts()

    // Road Hazards (v2)
    @Query("SELECT * FROM road_hazards ORDER BY reportedAtMillis DESC")
    fun observeRoadHazards(): Flow<List<RoadHazardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadHazard(hazard: RoadHazardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadHazards(hazards: List<RoadHazardEntity>)

    @Update
    suspend fun updateRoadHazard(hazard: RoadHazardEntity)

    @Query("DELETE FROM road_hazards WHERE id = :id")
    suspend fun deleteRoadHazardById(id: Long)

    @Query("DELETE FROM road_hazards")
    suspend fun clearRoadHazards()

    // Safe Journeys (v2)
    @Query("SELECT * FROM safe_journeys ORDER BY startedAtMillis DESC")
    fun observeSafeJourneys(): Flow<List<SafeJourneyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafeJourney(journey: SafeJourneyEntity): Long

    @Update
    suspend fun updateSafeJourney(journey: SafeJourneyEntity)

    @Query("DELETE FROM safe_journeys")
    suspend fun clearSafeJourneys()

    // Vehicle Health (v2)
    @Query("SELECT * FROM vehicle_profile WHERE id = 1")
    fun observeVehicleProfile(): Flow<VehicleProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVehicleProfile(profile: VehicleProfileEntity)

    @Query("SELECT * FROM vehicle_service_logs ORDER BY dateMillis DESC, id DESC")
    fun observeVehicleServiceLogs(): Flow<List<VehicleServiceLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicleServiceLog(log: VehicleServiceLogEntity): Long

    @Query("DELETE FROM vehicle_service_logs WHERE id = :id")
    suspend fun deleteVehicleServiceLogById(id: Long)

    @Query("DELETE FROM vehicle_service_logs")
    suspend fun clearVehicleServiceLogs()

    // Document Vault (v2)
    @Query("SELECT * FROM document_vault ORDER BY addedAtMillis DESC")
    fun observeVaultDocuments(): Flow<List<VaultDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultDocument(doc: VaultDocumentEntity): Long

    @Query("DELETE FROM document_vault WHERE id = :id")
    suspend fun deleteVaultDocumentById(id: Long)

    @Query("DELETE FROM document_vault")
    suspend fun clearVaultDocuments()

    // AI Assistant Messages (v2)
    @Query("SELECT * FROM assistant_messages ORDER BY timestampMillis ASC, id ASC")
    fun observeAssistantMessages(): Flow<List<AssistantMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssistantMessage(message: AssistantMessageEntity): Long

    @Query("DELETE FROM assistant_messages")
    suspend fun clearAssistantMessages()

    // Grievance Tickets
    @Query("SELECT * FROM grievance_tickets ORDER BY createdAt DESC")
    fun observeTickets(): Flow<List<GrievanceTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: GrievanceTicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTickets(tickets: List<GrievanceTicketEntity>)

    @Update
    suspend fun updateTicket(ticket: GrievanceTicketEntity)

    @Query("DELETE FROM grievance_tickets WHERE ticketId = :ticketId")
    suspend fun deleteTicketById(ticketId: String)

    @Query("DELETE FROM grievance_tickets")
    suspend fun clearTickets()

    // Notifications
    @Query("SELECT * FROM app_notifications ORDER BY timestampMillis DESC, id DESC")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<AppNotificationEntity>)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM app_notifications")
    suspend fun clearNotifications()

    // Offline Sync Queue Maintenance (v2)
    @Query("UPDATE earnings SET isPendingSync = 0 WHERE isPendingSync = 1")
    suspend fun markAllEarningsSynced()

    @Query("UPDATE expenses SET isPendingSync = 0 WHERE isPendingSync = 1")
    suspend fun markAllExpensesSynced()

    @Query("UPDATE road_hazards SET isPendingSync = 0 WHERE isPendingSync = 1")
    suspend fun markAllHazardsSynced()

    @Query("DELETE FROM worker_profile")
    suspend fun clearWorkerProfile()

    @Query("DELETE FROM vehicle_profile")
    suspend fun clearVehicleProfile()
}
