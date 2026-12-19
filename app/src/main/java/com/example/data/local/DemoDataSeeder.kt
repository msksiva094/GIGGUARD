package com.example.data.local

import com.example.data.model.AppLanguage
import com.example.data.model.AppNotificationEntity
import com.example.data.model.EarningEntity
import com.example.data.model.EmergencyContactEntity
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.GrievanceTicketEntity
import com.example.data.model.HazardType
import com.example.data.model.MedicalIdEntity
import com.example.data.model.PaymentMode
import com.example.data.model.PayoutStatus
import com.example.data.model.RoadHazardEntity
import com.example.data.model.SavingsContributionEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.SchemeApplicationEntity
import com.example.data.model.SchemeApplicationStatus
import com.example.data.model.SchemeDocumentProgressEntity
import com.example.data.model.TicketCategory
import com.example.data.model.TicketStatus
import com.example.data.model.VehicleProfileEntity
import com.example.data.model.VehicleServiceLogEntity
import com.example.data.model.WelfareBookmarkEntity
import com.example.data.model.WorkerProfileEntity
import java.util.Calendar

object DemoDataSeeder {

    fun daysAgoMillis(daysAgo: Int, hourOfDay: Int = 14): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun daysFromNowMillis(daysAhead: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysAhead)
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    suspend fun seedArunDemoData(dao: GigGuardDao) {
        dao.clearEarnings()
        dao.clearExpenses()
        dao.clearContributions()
        dao.clearSavingsGoals()
        dao.clearWelfareBookmarks()
        dao.clearSchemeDocumentProgress()
        dao.clearSchemeApplications()
        dao.clearEmergencyContacts()
        dao.clearMedicalId()
        dao.clearAccidentAlerts()
        dao.clearRoadHazards()
        dao.clearSafeJourneys()
        dao.clearVehicleServiceLogs()
        dao.clearVaultDocuments()
        dao.clearAssistantMessages()
        dao.clearTickets()
        dao.clearNotifications()

        dao.upsertProfile(
            WorkerProfileEntity(
                id = 1,
                fullName = "Arun Kumar",
                workCategory = "Delivery Partner",
                preferredLanguage = AppLanguage.ENGLISH.code,
                city = "Chennai",
                primaryPlatform = "Swiggy",
                monthlySavingsTarget = 10000.0,
                emailOrPhone = "arun.demo@gigguard.local",
                notificationsEnabled = true,
                compactDashboard = false,
                workerAge = 27,
                stateName = "Tamil Nadu",
                annualIncomeApprox = 190000.0,
                isEshramRegistered = true,
                hasBankAccount = true,
                isIncomeTaxPayer = false,
                enabledPlatformsCsv = "Swiggy,Zomato,Blinkit",
                fatigueWarningHours = 9.0,
                accidentDetectionSensitivity = "MEDIUM"
            )
        )

        // Realistic 14-day earnings preserving Arun's base amounts + enriched orders/incentives/shifts
        val demoEarnings = listOf(
            EarningEntity(
                amount = 670.0, incentives = 100.0, tips = 50.0, completedOrders = 13,
                shiftLabel = "Lunch Peak", paymentMode = PaymentMode.ONLINE.name, payoutStatus = PayoutStatus.RECEIVED.name,
                dateMillis = daysAgoMillis(0, 13), platform = "Swiggy", workHours = 5.5, notes = "Lunch peak + rain bonus (T. Nagar)"
            ),
            EarningEntity(
                amount = 420.0, tips = 40.0, completedOrders = 8,
                shiftLabel = "Evening", paymentMode = PaymentMode.CASH.name, payoutStatus = PayoutStatus.RECEIVED.name,
                dateMillis = daysAgoMillis(0, 19), platform = "Zomato", workHours = 3.0, notes = "Evening dinner orders (cash + COD tips)"
            ),
            EarningEntity(
                amount = 1000.0, incentives = 100.0, bonuses = 50.0, completedOrders = 18,
                shiftLabel = "Full Day", paymentMode = PaymentMode.ONLINE.name, payoutStatus = PayoutStatus.RECEIVED.name,
                dateMillis = daysAgoMillis(1, 20), platform = "Swiggy", workHours = 8.0, notes = "Full weekday shift + 18 deliveries"
            ),
            EarningEntity(
                amount = 900.0, incentives = 80.0, completedOrders = 15,
                shiftLabel = "Full Day", paymentMode = PaymentMode.ONLINE.name, payoutStatus = PayoutStatus.PENDING.name,
                discrepancyAmount = 40.0, discrepancyNote = "Long-distance return drop fee pending check",
                dateMillis = daysAgoMillis(2, 19), platform = "Zomato", workHours = 7.0, notes = "Velachery & Guindy zone"
            ),
            EarningEntity(
                amount = 1040.0, bonuses = 150.0, tips = 50.0, completedOrders = 20,
                shiftLabel = "Weekend Surge", paymentMode = PaymentMode.ONLINE.name, payoutStatus = PayoutStatus.DISPUTED.name,
                discrepancyAmount = 450.0, discrepancyNote = "Linked to GG-2026-4812 rain-surge incentive",
                dateMillis = daysAgoMillis(3, 21), platform = "Swiggy", workHours = 8.5, notes = "Weekend dinner surge"
            ),
            EarningEntity(
                amount = 980.0, incentives = 80.0, completedOrders = 22,
                shiftLabel = "Morning Batch", paymentMode = PaymentMode.ONLINE.name, payoutStatus = PayoutStatus.RECEIVED.name,
                dateMillis = daysAgoMillis(4, 20), platform = "Blinkit", workHours = 7.5, notes = "Morning grocery quick-commerce batch"
            ),
            EarningEntity(
                amount = 860.0, tips = 50.0, completedOrders = 14,
                shiftLabel = "Afternoon", paymentMode = PaymentMode.ONLINE.name, payoutStatus = PayoutStatus.RECEIVED.name,
                dateMillis = daysAgoMillis(5, 18), platform = "Swiggy", workHours = 6.5, notes = "Regular afternoon shift"
            ),
            EarningEntity(
                amount = 830.0, completedOrders = 13,
                shiftLabel = "Evening", paymentMode = PaymentMode.ONLINE.name, payoutStatus = PayoutStatus.RECEIVED.name,
                dateMillis = daysAgoMillis(6, 17), platform = "Zomato", workHours = 6.0, notes = "Adyar & Mylapore orders"
            ),
            // Prior 7 days
            EarningEntity(amount = 940.0, incentives = 80.0, completedOrders = 16, shiftLabel = "Full Day", dateMillis = daysAgoMillis(8, 19), platform = "Swiggy", workHours = 7.5, notes = "Steady weekday shift"),
            EarningEntity(amount = 900.0, tips = 40.0, completedOrders = 15, shiftLabel = "Evening", dateMillis = daysAgoMillis(9, 18), platform = "Zomato", workHours = 7.0, notes = "Evening orders"),
            EarningEntity(amount = 1030.0, bonuses = 150.0, completedOrders = 19, shiftLabel = "Sunday Surge", dateMillis = daysAgoMillis(10, 21), platform = "Swiggy", workHours = 8.5, notes = "Sunday incentive target met"),
            EarningEntity(amount = 890.0, completedOrders = 18, shiftLabel = "Morning Batch", dateMillis = daysAgoMillis(11, 19), platform = "Blinkit", workHours = 6.5, notes = "Express grocery slots"),
            EarningEntity(amount = 980.0, incentives = 60.0, completedOrders = 17, shiftLabel = "Full Day", dateMillis = daysAgoMillis(12, 20), platform = "Swiggy", workHours = 7.5, notes = "Anna Nagar zone"),
            EarningEntity(amount = 910.0, completedOrders = 14, shiftLabel = "Evening", dateMillis = daysAgoMillis(13, 18), platform = "Zomato", workHours = 6.5, notes = "Regular shift")
        )
        dao.insertEarnings(demoEarnings)

        // Realistic expenses with distanceKm on fuel logs for true fuel cost per km calculation
        val demoExpenses = listOf(
            ExpenseEntity(amount = 320.0, category = ExpenseCategory.FUEL.name, distanceKm = 132.0, dateMillis = daysAgoMillis(0, 10), notes = "Petrol refill — 3.1L before morning shift"),
            ExpenseEntity(amount = 130.0, category = ExpenseCategory.FOOD.name, dateMillis = daysAgoMillis(0, 15), notes = "Lunch & water during shift break"),
            ExpenseEntity(amount = 290.0, category = ExpenseCategory.FUEL.name, distanceKm = 118.0, dateMillis = daysAgoMillis(2, 9), notes = "Petrol refill — Guindy pump"),
            ExpenseEntity(amount = 650.0, category = ExpenseCategory.VEHICLE_MAINTENANCE.name, dateMillis = daysAgoMillis(3, 11), notes = "Engine oil change & chain lubrication"),
            ExpenseEntity(amount = 299.0, category = ExpenseCategory.MOBILE_DATA.name, dateMillis = daysAgoMillis(4, 10), notes = "Monthly 5G unlimited navigation data pack"),
            ExpenseEntity(amount = 340.0, category = ExpenseCategory.FUEL.name, distanceKm = 140.0, dateMillis = daysAgoMillis(5, 9), notes = "Petrol refill for weekend orders"),
            ExpenseEntity(amount = 150.0, category = ExpenseCategory.FOOD.name, dateMillis = daysAgoMillis(6, 16), notes = "Tea & evening tiffin"),
            ExpenseEntity(amount = 310.0, category = ExpenseCategory.FUEL.name, distanceKm = 126.0, dateMillis = daysAgoMillis(9, 10), notes = "Petrol refill"),
            ExpenseEntity(amount = 250.0, category = ExpenseCategory.INSURANCE.name, dateMillis = daysAgoMillis(10, 12), notes = "Monthly two-wheeler policy reserve"),
            ExpenseEntity(amount = 300.0, category = ExpenseCategory.FUEL.name, distanceKm = 120.0, dateMillis = daysAgoMillis(12, 9), notes = "Petrol refill"),
            ExpenseEntity(amount = 200.0, category = ExpenseCategory.EQUIPMENT.name, dateMillis = daysAgoMillis(13, 14), notes = "Waterproof phone mount & rain pouch")
        )
        dao.insertExpenses(demoExpenses)

        // Savings Goals & Contributions
        val emergencyGoalId = dao.insertSavingsGoal(
            SavingsGoalEntity(
                name = "Emergency Savings",
                targetAmount = 10000.0,
                savedAmount = 3000.0,
                targetDateMillis = daysFromNowMillis(70),
                createdAt = daysAgoMillis(14)
            )
        )
        val bikeGoalId = dao.insertSavingsGoal(
            SavingsGoalEntity(
                name = "Bike Tyre & Service Fund",
                targetAmount = 4000.0,
                savedAmount = 1600.0,
                targetDateMillis = daysFromNowMillis(42),
                createdAt = daysAgoMillis(10)
            )
        )
        dao.insertContribution(SavingsContributionEntity(goalId = emergencyGoalId, goalName = "Emergency Savings", amount = 1500.0, dateMillis = daysAgoMillis(10), note = "Weekly payout reserve"))
        dao.insertContribution(SavingsContributionEntity(goalId = emergencyGoalId, goalName = "Emergency Savings", amount = 1500.0, dateMillis = daysAgoMillis(3), note = "Weekend surge bonus saved"))
        dao.insertContribution(SavingsContributionEntity(goalId = bikeGoalId, goalName = "Bike Tyre & Service Fund", amount = 1600.0, dateMillis = daysAgoMillis(5), note = "Monthly maintenance set-aside"))

        // Welfare Bookmarks, Sample Document Checklist & Application Tracker
        dao.insertWelfareBookmark(WelfareBookmarkEntity("eshram_nduw", daysAgoMillis(7)))
        dao.insertWelfareBookmark(WelfareBookmarkEntity("tn_gig_welfare_board", daysAgoMillis(4)))

        dao.upsertSchemeDocumentProgress(SchemeDocumentProgressEntity("tn_gig_welfare_board", "Aadhaar Card", true))
        dao.upsertSchemeDocumentProgress(SchemeDocumentProgressEntity("tn_gig_welfare_board", "Bank Passbook Copy", true))
        dao.upsertSchemeDocumentProgress(SchemeDocumentProgressEntity("eshram_nduw", "Aadhaar Card / Number", true))
        dao.upsertSchemeDocumentProgress(SchemeDocumentProgressEntity("eshram_nduw", "Aadhaar-linked Active Mobile Number", true))
        dao.upsertSchemeDocumentProgress(SchemeDocumentProgressEntity("eshram_nduw", "Savings Bank Account & IFSC", true))

        dao.upsertSchemeApplication(
            SchemeApplicationEntity(
                schemeId = "tn_gig_welfare_board",
                schemeName = "Tamil Nadu Platform-Based Gig Workers Welfare Board",
                applicationDateMillis = daysAgoMillis(4),
                referenceNumber = "DEMO-TN-2026-019",
                status = SchemeApplicationStatus.PREPARING_DOCUMENTS.name,
                notes = "Sample tracker entry: collecting active platform partner ID screenshot.",
                pendingDocumentsCsv = "Tamil Nadu Residence / Address Proof,Active Platform Partner ID / Work Proof,Passport-size Photograph",
                updatedAt = daysAgoMillis(2)
            )
        )

        // Emergency Contacts & Sample Medical ID
        dao.insertEmergencyContact(EmergencyContactEntity(name = "Karthik Kumar", relation = "Brother (Sample Contact)", phoneNumber = "+91 98401 00001", isSample = true))
        dao.insertEmergencyContact(EmergencyContactEntity(name = "Meena Devi", relation = "Mother (Sample Contact)", phoneNumber = "+91 98401 00002", isSample = true))

        dao.upsertMedicalId(
            MedicalIdEntity(
                id = 1,
                bloodGroup = "O+",
                allergies = "None recorded (Demo)",
                medicalConditions = "None (Demo sample — replace with real info)",
                currentMedications = "",
                emergencyNotes = "Keep helmet emergency card updated",
                consentToShareOnSos = false
            )
        )

        // Vehicle Profile & Service Log (Sample)
        dao.upsertVehicleProfile(
            VehicleProfileEntity(
                id = 1,
                vehicleType = "Two-Wheeler (Bike/Scooter)",
                brandModel = "Honda Activa / Commuter (Demo)",
                registrationNumber = "TN-09-DEMO-1024",
                odometerKm = 18450.0,
                avgMileageKmpl = 44.0,
                insuranceExpiryMillis = daysFromNowMillis(28),
                pucExpiryMillis = daysFromNowMillis(14),
                lastServiceDateMillis = daysAgoMillis(3),
                nextServiceOdometerKm = 21000.0,
                nextTyreCheckDateMillis = daysFromNowMillis(20),
                nextBatteryCheckDateMillis = daysFromNowMillis(45)
            )
        )
        dao.insertVehicleServiceLog(
            VehicleServiceLogEntity(
                serviceType = "Engine Oil & Chain Lubrication",
                dateMillis = daysAgoMillis(3),
                odometerKm = 18300.0,
                cost = 650.0,
                notes = "Sample log matching recorded maintenance expense"
            )
        )

        // Sample Community Road Hazards (Clearly marked as Demo Sample)
        dao.insertRoadHazards(
            listOf(
                RoadHazardEntity(
                    hazardType = HazardType.WATERLOGGING.name,
                    description = "Sample Demo Report: Slow traffic after evening rain near subway underpass.",
                    areaLabel = "Velachery Main Rd (Demo)",
                    reportedAtMillis = daysAgoMillis(1, 18),
                    verificationCount = 3,
                    isUserSubmitted = false
                ),
                RoadHazardEntity(
                    hazardType = HazardType.POTHOLE.name,
                    description = "Sample Demo Report: Deep pothole on left lane near signal.",
                    areaLabel = "Guindy Industrial Estate (Demo)",
                    reportedAtMillis = daysAgoMillis(2, 11),
                    verificationCount = 2,
                    isUserSubmitted = false
                )
            )
        )

        // Sample Simulated Grievance Tickets
        dao.insertTickets(
            listOf(
                GrievanceTicketEntity(
                    ticketId = "GG-2026-4812",
                    category = TicketCategory.PAYMENT_DELAY.name,
                    platform = "Swiggy",
                    incidentDateMillis = daysAgoMillis(2),
                    description = "Weekend rain-surge incentive of ₹450 completed on Sunday evening has not yet reflected in Monday's weekly settlement summary.",
                    referenceNumber = "PAY-IND-99412",
                    status = TicketStatus.UNDER_REVIEW.name,
                    createdAt = daysAgoMillis(2, 11),
                    updatedAt = daysAgoMillis(1, 16),
                    isSimulated = true
                ),
                GrievanceTicketEntity(
                    ticketId = "GG-2026-4705",
                    category = TicketCategory.ACCOUNT_PROBLEM.name,
                    platform = "Zomato",
                    incidentDateMillis = daysAgoMillis(9),
                    description = "Requested primary delivery zone transfer to Velachery hub after relocation.",
                    referenceNumber = "ZN-REQ-3108",
                    status = TicketStatus.RESOLVED.name,
                    createdAt = daysAgoMillis(9, 10),
                    updatedAt = daysAgoMillis(6, 15),
                    isSimulated = true
                )
            )
        )

        // Notifications
        dao.insertNotifications(
            listOf(
                AppNotificationEntity(
                    title = "Earnings Recorded",
                    message = "Added ₹820 total (₹670 base + ₹100 incentive + ₹50 tip) from Swiggy.",
                    eventType = "INCOME",
                    timestampMillis = daysAgoMillis(0, 13),
                    isRead = false
                ),
                AppNotificationEntity(
                    title = "PUC Expiry Reminder",
                    message = "Sample vehicle PUC certificate is due in 14 days.",
                    eventType = "VEHICLE",
                    timestampMillis = daysAgoMillis(1, 9),
                    isRead = false
                ),
                AppNotificationEntity(
                    title = "Savings Milestone · 30%",
                    message = "Emergency Savings reached ₹3,000 of your ₹10,000 target.",
                    eventType = "SAVINGS",
                    timestampMillis = daysAgoMillis(3, 18),
                    isRead = false
                ),
                AppNotificationEntity(
                    title = "Simulated Ticket Updated",
                    message = "Ticket GG-2026-4812 (Payment Delay · Swiggy) moved to Under Review.",
                    eventType = "TICKET",
                    timestampMillis = daysAgoMillis(1, 16),
                    isRead = true
                )
            )
        )
    }

    suspend fun clearAllUserData(dao: GigGuardDao, keepProfile: WorkerProfileEntity) {
        dao.clearEarnings()
        dao.clearExpenses()
        dao.clearContributions()
        dao.clearSavingsGoals()
        dao.clearWelfareBookmarks()
        dao.clearSchemeDocumentProgress()
        dao.clearSchemeApplications()
        dao.clearEmergencyContacts()
        dao.clearMedicalId()
        dao.clearAccidentAlerts()
        dao.clearRoadHazards()
        dao.clearSafeJourneys()
        dao.clearVehicleServiceLogs()
        dao.clearVaultDocuments()
        dao.clearAssistantMessages()
        dao.clearTickets()
        dao.clearNotifications()
        dao.clearVehicleProfile()
        dao.upsertProfile(keepProfile)
    }

    suspend fun deleteAccountAndAllData(dao: GigGuardDao) {
        dao.clearEarnings()
        dao.clearExpenses()
        dao.clearContributions()
        dao.clearSavingsGoals()
        dao.clearWelfareBookmarks()
        dao.clearSchemeDocumentProgress()
        dao.clearSchemeApplications()
        dao.clearEmergencyContacts()
        dao.clearMedicalId()
        dao.clearAccidentAlerts()
        dao.clearRoadHazards()
        dao.clearSafeJourneys()
        dao.clearVehicleServiceLogs()
        dao.clearVaultDocuments()
        dao.clearAssistantMessages()
        dao.clearTickets()
        dao.clearNotifications()
        dao.clearVehicleProfile()
        dao.clearWorkerProfile()
    }
}
