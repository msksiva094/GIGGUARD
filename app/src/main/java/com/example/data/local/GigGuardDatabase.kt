package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

@Database(
    entities = [
        WorkerProfileEntity::class,
        EarningEntity::class,
        ExpenseEntity::class,
        SavingsGoalEntity::class,
        SavingsContributionEntity::class,
        WelfareBookmarkEntity::class,
        EmergencyContactEntity::class,
        GrievanceTicketEntity::class,
        AppNotificationEntity::class,
        // v2 new ecosystem entities
        SchemeDocumentProgressEntity::class,
        SchemeApplicationEntity::class,
        MedicalIdEntity::class,
        AccidentAlertEntity::class,
        RoadHazardEntity::class,
        SafeJourneyEntity::class,
        VehicleProfileEntity::class,
        VehicleServiceLogEntity::class,
        VaultDocumentEntity::class,
        AssistantMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class GigGuardDatabase : RoomDatabase() {
    abstract fun dao(): GigGuardDao

    companion object {
        @Volatile
        private var INSTANCE: GigGuardDatabase? = null

        /**
         * Explicit non-destructive migration preserving 100% of v1 user data.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Extend worker_profile
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN workerAge INTEGER NOT NULL DEFAULT 27")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN stateName TEXT NOT NULL DEFAULT 'Tamil Nadu'")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN annualIncomeApprox REAL NOT NULL DEFAULT 180000.0")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN isEshramRegistered INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN hasBankAccount INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN isIncomeTaxPayer INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN enabledPlatformsCsv TEXT NOT NULL DEFAULT 'Swiggy,Zomato,Blinkit'")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN hiddenDashboardSectionsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN fatigueWarningHours REAL NOT NULL DEFAULT 9.0")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN disabledNotificationCatsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE worker_profile ADD COLUMN accidentDetectionSensitivity TEXT NOT NULL DEFAULT 'MEDIUM'")

                // Extend earnings
                db.execSQL("ALTER TABLE earnings ADD COLUMN completedOrders INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE earnings ADD COLUMN incentives REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE earnings ADD COLUMN bonuses REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE earnings ADD COLUMN tips REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE earnings ADD COLUMN paymentMode TEXT NOT NULL DEFAULT 'ONLINE'")
                db.execSQL("ALTER TABLE earnings ADD COLUMN payoutStatus TEXT NOT NULL DEFAULT 'RECEIVED'")
                db.execSQL("ALTER TABLE earnings ADD COLUMN discrepancyAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE earnings ADD COLUMN discrepancyNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE earnings ADD COLUMN shiftLabel TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE earnings ADD COLUMN isPendingSync INTEGER NOT NULL DEFAULT 0")

                // Extend expenses
                db.execSQL("ALTER TABLE expenses ADD COLUMN receiptUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE expenses ADD COLUMN distanceKm REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE expenses ADD COLUMN isPendingSync INTEGER NOT NULL DEFAULT 0")

                // Extend grievance_tickets
                db.execSQL("ALTER TABLE grievance_tickets ADD COLUMN evidenceUri TEXT NOT NULL DEFAULT ''")

                // Create v2 tables
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `scheme_document_progress` (
                        `schemeId` TEXT NOT NULL,
                        `documentName` TEXT NOT NULL,
                        `isCollected` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`schemeId`, `documentName`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `scheme_applications` (
                        `schemeId` TEXT NOT NULL,
                        `schemeName` TEXT NOT NULL,
                        `applicationDateMillis` INTEGER NOT NULL,
                        `referenceNumber` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `pendingDocumentsCsv` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`schemeId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `medical_id` (
                        `id` INTEGER NOT NULL,
                        `bloodGroup` TEXT NOT NULL,
                        `allergies` TEXT NOT NULL,
                        `medicalConditions` TEXT NOT NULL,
                        `currentMedications` TEXT NOT NULL,
                        `emergencyNotes` TEXT NOT NULL,
                        `consentToShareOnSos` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `accident_alerts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `timestampMillis` INTEGER NOT NULL,
                        `triggerType` TEXT NOT NULL,
                        `latitude` REAL,
                        `longitude` REAL,
                        `peakAccelerationMs2` REAL NOT NULL,
                        `status` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `evidenceUri` TEXT NOT NULL,
                        `notifiedContactsSummary` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `road_hazards` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `hazardType` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `areaLabel` TEXT NOT NULL,
                        `latitude` REAL,
                        `longitude` REAL,
                        `photoUri` TEXT NOT NULL,
                        `reportedAtMillis` INTEGER NOT NULL,
                        `verificationCount` INTEGER NOT NULL,
                        `flaggedOutdated` INTEGER NOT NULL,
                        `isUserSubmitted` INTEGER NOT NULL,
                        `isPendingSync` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `safe_journeys` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `destinationLabel` TEXT NOT NULL,
                        `startedAtMillis` INTEGER NOT NULL,
                        `expectedArrivalMillis` INTEGER NOT NULL,
                        `endedAtMillis` INTEGER,
                        `lastCheckInMillis` INTEGER NOT NULL,
                        `trustedContactId` INTEGER,
                        `trustedContactName` TEXT NOT NULL,
                        `status` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `vehicle_profile` (
                        `id` INTEGER NOT NULL,
                        `vehicleType` TEXT NOT NULL,
                        `brandModel` TEXT NOT NULL,
                        `registrationNumber` TEXT NOT NULL,
                        `odometerKm` REAL NOT NULL,
                        `avgMileageKmpl` REAL NOT NULL,
                        `insuranceExpiryMillis` INTEGER,
                        `pucExpiryMillis` INTEGER,
                        `lastServiceDateMillis` INTEGER,
                        `nextServiceOdometerKm` REAL NOT NULL,
                        `nextTyreCheckDateMillis` INTEGER,
                        `nextBatteryCheckDateMillis` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `vehicle_service_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `serviceType` TEXT NOT NULL,
                        `dateMillis` INTEGER NOT NULL,
                        `odometerKm` REAL NOT NULL,
                        `cost` REAL NOT NULL,
                        `notes` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `document_vault` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `fileUri` TEXT NOT NULL,
                        `mimeType` TEXT NOT NULL,
                        `expiryDateMillis` INTEGER,
                        `notes` TEXT NOT NULL,
                        `addedAtMillis` INTEGER NOT NULL,
                        `isProtected` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `assistant_messages` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `isUser` INTEGER NOT NULL,
                        `text` TEXT NOT NULL,
                        `languageCode` TEXT NOT NULL,
                        `timestampMillis` INTEGER NOT NULL,
                        `suggestedActionType` TEXT NOT NULL,
                        `suggestedActionPayload` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): GigGuardDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GigGuardDatabase::class.java,
                    "gigguard_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
