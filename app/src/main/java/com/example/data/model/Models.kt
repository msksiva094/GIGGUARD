package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ExpenseCategory(val label: String, val tamilLabel: String) {
    FUEL("Fuel", "எரிபொருள்"),
    VEHICLE_MAINTENANCE("Vehicle Maintenance", "வாகன பராமரிப்பு"),
    MOBILE_DATA("Mobile Data", "மொபைல் டேட்டா"),
    FOOD("Food", "உணவு"),
    INSURANCE("Insurance", "காப்பீடு"),
    EQUIPMENT("Equipment", "உபகரணங்கள்"),
    PARKING("Parking", "பார்க்கிங்"),
    REPAIR("Repair", "பழுதுபார்ப்பு"),
    OTHER("Other", "மற்றவை");

    companion object {
        fun fromName(name: String): ExpenseCategory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true) } ?: OTHER
    }
}

enum class PaymentMode(val label: String) {
    ONLINE("Online"),
    CASH("Cash");

    companion object {
        fun fromName(name: String): PaymentMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ONLINE
    }
}

enum class PayoutStatus(val label: String) {
    RECEIVED("Received"),
    PENDING("Pending"),
    DISPUTED("Disputed");

    companion object {
        fun fromName(name: String): PayoutStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: RECEIVED
    }
}

enum class TicketCategory(val label: String) {
    PAYMENT_DELAY("Payment Delay"),
    INCORRECT_PAYMENT("Incorrect Payment"),
    ACCOUNT_PROBLEM("Account Problem"),
    WORK_PLATFORM_ISSUE("Work Platform Issue"),
    ACCIDENT_SAFETY("Accident or Safety Concern"),
    OTHER("Other");

    companion object {
        fun fromName(name: String): TicketCategory =
            entries.firstOrNull { it.name == name || it.label.equals(name, ignoreCase = true) } ?: OTHER
    }
}

enum class TicketStatus(val label: String, val stepIndex: Int) {
    SUBMITTED("Submitted", 0),
    UNDER_REVIEW("Under Review", 1),
    RESOLVED("Resolved", 2);

    companion object {
        fun fromName(name: String): TicketStatus =
            entries.firstOrNull { it.name == name || it.label.equals(name, ignoreCase = true) } ?: SUBMITTED
    }
}

enum class WelfareCategory(val label: String) {
    GOVERNMENT_SCHEMES("Government Welfare Schemes"),
    SOCIAL_SECURITY("Social Security"),
    HEALTH_SUPPORT("Health Support"),
    ACCIDENT_ASSISTANCE("Accident Assistance Information"),
    WORKER_REGISTRATION("Worker Registration"),
    FINANCIAL_ASSISTANCE("Financial Assistance"),
    LABOUR_RESOURCES("Labour Resources")
}

enum class VerificationStatus(val label: String) {
    VERIFIED_PORTAL("Official Portal Verified"),
    VERIFICATION_REQUIRED("Verification Required"),
    VERIFICATION_PENDING("Verification Pending")
}

enum class ApplicationMethod(val label: String) {
    ONLINE("Online Portal"),
    BANK_OR_CSC("Bank Branch / CSC"),
    HYBRID("Online + Offline"),
    INFORMATIONAL("Informational Reference")
}

enum class EligibilityStatus(val label: String) {
    LIKELY_ELIGIBLE("Likely Eligible"),
    NOT_ELIGIBLE("Not Eligible"),
    ADDITIONAL_VERIFICATION_REQUIRED("Additional Verification Required")
}

enum class SchemeApplicationStatus(val label: String, val stepIndex: Int) {
    NOT_STARTED("Not Started", 0),
    PREPARING_DOCUMENTS("Preparing Documents", 1),
    READY_TO_APPLY("Ready to Apply", 2),
    SUBMITTED("Submitted", 3),
    UNDER_REVIEW("Under Review", 4),
    APPROVED("Approved", 5),
    REJECTED("Rejected", 6);

    companion object {
        fun fromName(name: String): SchemeApplicationStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true) } ?: NOT_STARTED
    }
}

enum class DatePeriodFilter(val label: String, val tamilLabel: String) {
    TODAY("Today", "இன்று"),
    THIS_WEEK("7 Days", "7 நாட்கள்"),
    THIS_MONTH("30 Days", "30 நாட்கள்"),
    ALL_TIME("All Time", "அனைத்தும்")
}

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    TAMIL("ta", "தமிழ் (Tamil)"),
    HINDI("hi", "हिन्दी (Hindi)"),
    TANGLISH("ta-en", "Tanglish");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class NotificationCategory(val key: String, val label: String) {
    INCOME("INCOME", "Earnings"),
    EXPENSE("EXPENSE", "Expenses"),
    PAYOUT("PAYOUT", "Payouts"),
    SAVINGS("SAVINGS", "Savings"),
    WELFARE("WELFARE", "Welfare Schemes"),
    APPLICATION("APPLICATION", "Application Reminders"),
    VEHICLE("VEHICLE", "Vehicle Maintenance"),
    WEATHER("WEATHER", "Weather Alerts"),
    HAZARD("HAZARD", "Road Hazards"),
    JOURNEY("JOURNEY", "Safe Journey"),
    EMERGENCY("EMERGENCY", "Emergency Alerts"),
    TICKET("TICKET", "Grievances")
}

object WorkCategories {
    val options = listOf(
        "Delivery Partner",
        "Ride-Sharing Driver",
        "E-Commerce Courier",
        "Independent Freelancer",
        "Home & Care Services"
    )
}

object WorkPlatforms {
    val options = listOf(
        "Swiggy",
        "Zomato",
        "Blinkit",
        "Zepto",
        "Amazon",
        "Flipkart",
        "Uber",
        "Ola",
        "Rapido",
        "Urban Company",
        "Porter",
        "Independent"
    )
}

@Entity(tableName = "worker_profile")
data class WorkerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "Arun Kumar",
    val workCategory: String = "Delivery Partner",
    val preferredLanguage: String = AppLanguage.ENGLISH.code,
    val city: String = "Chennai",
    val primaryPlatform: String = "Swiggy",
    val monthlySavingsTarget: Double = 10000.0,
    val emailOrPhone: String = "arun.demo@gigguard.local",
    val notificationsEnabled: Boolean = true,
    val compactDashboard: Boolean = false,
    // v2 additive columns (all have defaults to preserve existing rows)
    val workerAge: Int = 27,
    val stateName: String = "Tamil Nadu",
    val annualIncomeApprox: Double = 180000.0,
    val isEshramRegistered: Boolean = false,
    val hasBankAccount: Boolean = true,
    val isIncomeTaxPayer: Boolean = false,
    val enabledPlatformsCsv: String = "Swiggy,Zomato,Blinkit",
    val hiddenDashboardSectionsCsv: String = "",
    val fatigueWarningHours: Double = 9.0,
    val disabledNotificationCatsCsv: String = "",
    val accidentDetectionSensitivity: String = "MEDIUM"
)

@Entity(tableName = "earnings")
data class EarningEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val dateMillis: Long,
    val platform: String,
    val workHours: Double? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    // v2 additive columns
    val completedOrders: Int = 0,
    val incentives: Double = 0.0,
    val bonuses: Double = 0.0,
    val tips: Double = 0.0,
    val paymentMode: String = PaymentMode.ONLINE.name,
    val payoutStatus: String = PayoutStatus.RECEIVED.name,
    val discrepancyAmount: Double = 0.0,
    val discrepancyNote: String = "",
    val shiftLabel: String = "",
    val isPendingSync: Boolean = false
) {
    val totalGrossAmount: Double get() = amount + incentives + bonuses + tips
}

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val category: String,
    val dateMillis: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    // v2 additive columns
    val receiptUri: String = "",
    val distanceKm: Double = 0.0,
    val isPendingSync: Boolean = false
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val targetDateMillis: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings_contributions")
data class SavingsContributionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val goalName: String,
    val amount: Double,
    val dateMillis: Long,
    val note: String = ""
)

@Entity(tableName = "welfare_bookmarks")
data class WelfareBookmarkEntity(
    @PrimaryKey val schemeId: String,
    val bookmarkedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val relation: String,
    val phoneNumber: String,
    val isSample: Boolean = false
)

@Entity(tableName = "grievance_tickets")
data class GrievanceTicketEntity(
    @PrimaryKey val ticketId: String,
    val category: String,
    val platform: String,
    val incidentDateMillis: Long,
    val description: String,
    val referenceNumber: String = "",
    val status: String = TicketStatus.SUBMITTED.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSimulated: Boolean = true,
    // v2 additive column
    val evidenceUri: String = ""
)

@Entity(tableName = "app_notifications")
data class AppNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val eventType: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

data class SchemeDocumentSpec(
    val name: String,
    val isMandatory: Boolean = true,
    val note: String = ""
)

data class SchemeEligibilityRule(
    val minAge: Int? = null,
    val maxAge: Int? = null,
    val requiredState: String? = null, // e.g., "Tamil Nadu"
    val maxAnnualIncome: Double? = null,
    val requiresBankAccount: Boolean = false,
    val excludesIncomeTaxPayers: Boolean = false,
    val requiresGigOrUnorganisedWork: Boolean = true,
    val requiresGovernmentDatabaseCheck: Boolean = false,
    val isInformationalOnly: Boolean = false,
    val additionalConditionNote: String? = null
)

data class WelfareScheme(
    val id: String,
    val name: String,
    val category: WelfareCategory,
    val description: String,
    val eligibility: String,
    val benefits: String,
    val requiredDocuments: List<String>,
    val applicationProcess: String,
    val officialSource: String,
    val officialUrl: String,
    val verificationRequired: Boolean = false,
    val verificationNote: String? = null,
    // Scalable v2 fields (with sensible defaults for backward compatibility)
    val department: String = officialSource,
    val guidelinesUrl: String = officialUrl,
    val applicationMethod: ApplicationMethod = ApplicationMethod.ONLINE,
    val offlineInstructions: String = "",
    val state: String = "Central (All India)",
    val verificationStatus: VerificationStatus = if (verificationRequired) VerificationStatus.VERIFICATION_REQUIRED else VerificationStatus.VERIFIED_PORTAL,
    val sourceUrl: String = officialUrl,
    val lastVerifiedDate: String = "2026-11",
    val documentSpecs: List<SchemeDocumentSpec> = requiredDocuments.map { SchemeDocumentSpec(it, true) },
    val eligibilityRule: SchemeEligibilityRule = SchemeEligibilityRule(),
    val officialContact: String = ""
)

data class EmergencyHelpline(
    val id: String,
    val title: String,
    val number: String,
    val description: String,
    val scope: String
)

data class SafetyGuidanceItem(
    val id: String,
    val title: String,
    val summary: String,
    val steps: List<String>,
    val category: String
)
