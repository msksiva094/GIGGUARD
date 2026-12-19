package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scheme_document_progress", primaryKeys = ["schemeId", "documentName"])
data class SchemeDocumentProgressEntity(
    val schemeId: String,
    val documentName: String,
    val isCollected: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scheme_applications")
data class SchemeApplicationEntity(
    @PrimaryKey val schemeId: String,
    val schemeName: String,
    val applicationDateMillis: Long = System.currentTimeMillis(),
    val referenceNumber: String = "",
    val status: String = SchemeApplicationStatus.NOT_STARTED.name,
    val notes: String = "",
    val pendingDocumentsCsv: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "medical_id")
data class MedicalIdEntity(
    @PrimaryKey val id: Int = 1,
    val bloodGroup: String = "",
    val allergies: String = "",
    val medicalConditions: String = "",
    val currentMedications: String = "",
    val emergencyNotes: String = "",
    val consentToShareOnSos: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "accident_alerts")
data class AccidentAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val triggerType: String = "MANUAL_SOS", // MANUAL_SOS | SENSOR_IMPACT | POST_INCIDENT
    val latitude: Double? = null,
    val longitude: Double? = null,
    val peakAccelerationMs2: Double = 0.0,
    val status: String = "RECORDED", // CANCELLED | DIALER_OPENED | SMS_DRAFTED | RECORDED
    val notes: String = "",
    val evidenceUri: String = "",
    val notifiedContactsSummary: String = ""
)

enum class HazardType(val label: String) {
    POTHOLE("Pothole"),
    DAMAGED_ROAD("Damaged Road"),
    WATERLOGGING("Waterlogging"),
    DANGEROUS_CONDITION("Dangerous Road"),
    ACCIDENT_ZONE("Accident-Prone Area"),
    CONSTRUCTION("Construction Hazard"),
    OTHER("Other");

    companion object {
        fun fromName(name: String): HazardType =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true) } ?: OTHER
    }
}

@Entity(tableName = "road_hazards")
data class RoadHazardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hazardType: String,
    val description: String,
    val areaLabel: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val photoUri: String = "",
    val reportedAtMillis: Long = System.currentTimeMillis(),
    val verificationCount: Int = 0,
    val flaggedOutdated: Boolean = false,
    val isUserSubmitted: Boolean = true,
    val isPendingSync: Boolean = false
)

@Entity(tableName = "safe_journeys")
data class SafeJourneyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val destinationLabel: String,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val expectedArrivalMillis: Long,
    val endedAtMillis: Long? = null,
    val lastCheckInMillis: Long = System.currentTimeMillis(),
    val trustedContactId: Long? = null,
    val trustedContactName: String = "",
    val status: String = "ACTIVE" // ACTIVE | COMPLETED | OVERDUE
)

@Entity(tableName = "vehicle_profile")
data class VehicleProfileEntity(
    @PrimaryKey val id: Int = 1,
    val vehicleType: String = "Two-Wheeler (Bike/Scooter)",
    val brandModel: String = "Honda Activa / Commuter Bike",
    val registrationNumber: String = "",
    val odometerKm: Double = 0.0,
    val avgMileageKmpl: Double = 45.0,
    val insuranceExpiryMillis: Long? = null,
    val pucExpiryMillis: Long? = null,
    val lastServiceDateMillis: Long? = null,
    val nextServiceOdometerKm: Double = 0.0,
    val nextTyreCheckDateMillis: Long? = null,
    val nextBatteryCheckDateMillis: Long? = null
)

@Entity(tableName = "vehicle_service_logs")
data class VehicleServiceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serviceType: String,
    val dateMillis: Long = System.currentTimeMillis(),
    val odometerKm: Double = 0.0,
    val cost: Double = 0.0,
    val notes: String = ""
)

enum class VaultCategory(val label: String) {
    IDENTITY("Identity Document"),
    BANK("Bank Document"),
    VEHICLE("Vehicle Document"),
    INSURANCE("Insurance Policy"),
    WELFARE("Welfare Application"),
    OTHER("Other");

    companion object {
        fun fromName(name: String): VaultCategory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: OTHER
    }
}

@Entity(tableName = "document_vault")
data class VaultDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val fileUri: String,
    val mimeType: String = "",
    val expiryDateMillis: Long? = null,
    val notes: String = "",
    val addedAtMillis: Long = System.currentTimeMillis(),
    val isProtected: Boolean = true
)

@Entity(tableName = "assistant_messages")
data class AssistantMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isUser: Boolean,
    val text: String,
    val languageCode: String = "en",
    val timestampMillis: Long = System.currentTimeMillis(),
    val suggestedActionType: String = "", // "" | ADD_INCOME | ADD_EXPENSE | OPEN_EMERGENCY | OPEN_WELFARE
    val suggestedActionPayload: String = "" // e.g., "amount|platform|notes" or "amount|category|notes"
)
