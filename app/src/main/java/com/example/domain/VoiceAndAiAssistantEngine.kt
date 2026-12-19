package com.example.domain

import com.example.data.model.AppLanguage
import com.example.data.model.EarningEntity
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.WelfareCatalog
import com.example.data.model.WorkerProfileEntity
import java.util.Locale
import kotlin.math.roundToInt

data class AssistantReply(
    val text: String,
    val suggestedActionType: String = "", // "" | ADD_INCOME | ADD_EXPENSE | OPEN_EMERGENCY | OPEN_WELFARE
    val suggestedActionPayload: String = ""
)

/**
 * Clean AI assistant interface.
 * Because cloud Firebase AI Logic was declined in this session, LocalFinancialIntelligenceEngine
 * provides deterministic, real-data answers directly from Room records without inventing figures.
 */
interface AiAssistantEngine {
    suspend fun respond(
        query: String,
        language: AppLanguage,
        profile: WorkerProfileEntity,
        summary: FinancialSummary,
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        goals: List<SavingsGoalEntity>
    ): AssistantReply
}

class LocalFinancialIntelligenceEngine : AiAssistantEngine {

    override suspend fun respond(
        query: String,
        language: AppLanguage,
        profile: WorkerProfileEntity,
        summary: FinancialSummary,
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        goals: List<SavingsGoalEntity>
    ): AssistantReply {
        val q = query.trim().lowercase(Locale.US)

        // 1. Voice-style quick action parsing (ALWAYS requires user confirmation in UI!)
        val addExpenseMatch = Regex("(?:add|log|spent|spend|expense|selavu|kharch)\\s+(?:rs\\.?|₹|inr)?\\s*(\\d+(?:\\.\\d+)?)").find(q)
        if (addExpenseMatch != null && (q.contains("expense") || q.contains("spent") || q.contains("spend") || q.contains("fuel") || q.contains("petrol") || q.contains("food") || q.contains("selavu") || q.contains("kharch") || q.contains("recharge") || q.contains("parking") || q.contains("repair"))) {
            val amt = addExpenseMatch.groupValues[1]
            val cat = when {
                q.contains("fuel") || q.contains("petrol") || q.contains("diesel") -> ExpenseCategory.FUEL.name
                q.contains("food") || q.contains("lunch") || q.contains("tea") || q.contains("unavu") -> ExpenseCategory.FOOD.name
                q.contains("data") || q.contains("recharge") || q.contains("mobile") || q.contains("internet") -> ExpenseCategory.MOBILE_DATA.name
                q.contains("parking") -> ExpenseCategory.PARKING.name
                q.contains("repair") || q.contains("puncture") -> ExpenseCategory.REPAIR.name
                q.contains("service") || q.contains("oil") || q.contains("maintenance") -> ExpenseCategory.VEHICLE_MAINTENANCE.name
                q.contains("insurance") -> ExpenseCategory.INSURANCE.name
                else -> ExpenseCategory.OTHER.name
            }
            val msg = when (language) {
                AppLanguage.TAMIL -> "₹$amt செலவை (${ExpenseCategory.fromName(cat).tamilLabel}) பதிவு செய்ய தயார். உறுதிப்படுத்த கீழே தட்டவும்."
                AppLanguage.HINDI -> "₹$amt का खर्च (${ExpenseCategory.fromName(cat).label}) जोड़ने के लिए तैयार। कृपया पुष्टि करें।"
                AppLanguage.TANGLISH -> "₹$amt selavu (${ExpenseCategory.fromName(cat).label}) add panna ready. Confirm pannunga."
                else -> "Ready to record an expense of ₹$amt under ${ExpenseCategory.fromName(cat).label}. Please confirm below before saving."
            }
            return AssistantReply(msg, "ADD_EXPENSE", "$amt|$cat|Logged via AI Assistant")
        }

        val addIncomeMatch = Regex("(?:add|log|earned|income|varumanam|kamai)\\s+(?:rs\\.?|₹|inr)?\\s*(\\d+(?:\\.\\d+)?)").find(q)
        if (addIncomeMatch != null && (q.contains("income") || q.contains("earn") || q.contains("varumanam") || q.contains("kamai") || q.contains("swiggy") || q.contains("zomato") || q.contains("blinkit") || q.contains("zepto") || q.contains("amazon") || q.contains("flipkart"))) {
            val amt = addIncomeMatch.groupValues[1]
            val platform = listOf("Swiggy", "Zomato", "Blinkit", "Zepto", "Amazon", "Flipkart", "Uber", "Ola", "Rapido", "Porter")
                .firstOrNull { q.contains(it.lowercase(Locale.US)) } ?: profile.primaryPlatform.ifBlank { "Swiggy" }
            val msg = when (language) {
                AppLanguage.TAMIL -> "₹$amt வருமானத்தை ($platform) பதிவு செய்ய தயார். உறுதிப்படுத்த கீழே தட்டவும்."
                AppLanguage.HINDI -> "₹$amt की कमाई ($platform) जोड़ने के लिए तैयार। कृपया नीचे पुष्टि करें।"
                AppLanguage.TANGLISH -> "₹$amt varumanam ($platform) add panna ready. Confirm pannunga."
                else -> "Ready to log ₹$amt earnings for $platform. Please confirm below before saving."
            }
            return AssistantReply(msg, "ADD_INCOME", "$amt|$platform|Logged via AI Assistant")
        }

        // 2. Emergency guidance
        if (q.contains("emergency") || q.contains("accident") || q.contains("sos") || q.contains("help") || q.contains("avasar")) {
            val msg = when (language) {
                AppLanguage.TAMIL -> "அவசர நிலையில் உடனே 112 (காவல்/தீயணைப்பு/மருத்துவம்) அல்லது 108 (ஆம்புலன்ஸ்) ஐ அழைக்கவும். இந்த தகவல் மருத்துவ ஆலோசனைக்கு மாற்று அல்ல."
                AppLanguage.HINDI -> "आपातकाल में तुरंत 112 या 108 (एम्बुलेंस) पर कॉल करें। यह केवल सूचना मार्गदर्शन है, चिकित्सा सहायता का विकल्प नहीं।"
                AppLanguage.TANGLISH -> "Emergency na udane 112 allathu 108 (ambulance) call pannunga. Safety module-la SOS contacts irukku."
                else -> "In an emergency, call 112 (National Emergency) or 108 (Ambulance) immediately. This assistant provides guidance only and is not a substitute for medical or emergency professionals."
            }
            return AssistantReply(msg, "OPEN_EMERGENCY", "")
        }

        // 3. Welfare & Tamil Nadu Board questions
        if (q.contains("welfare") || q.contains("scheme") || q.contains("eshram") || q.contains("e-shram") || q.contains("tamil nadu") || q.contains("nala") || q.contains("yojana") || q.contains("eligible")) {
            val tn = WelfareCatalog.schemes.firstOrNull { it.id == "tn_gig_welfare_board" }
            val msg = if (profile.stateName.equals("Tamil Nadu", ignoreCase = true) && tn != null) {
                "You can explore ${WelfareCatalog.schemes.size} verified resources in Welfare Navigator, including e-Shram (eshram.gov.in) and the ${tn.name} (tnuwwb.tn.gov.in). Always run the scheme-specific eligibility checker and verify final terms on official portals."
            } else {
                "Welfare Navigator lists ${WelfareCatalog.schemes.size} verified government resources including e-Shram, PMSBY, PMJJBY, PM-JAY, APY, and JanSamarth. Open Welfare Navigator to check scheme-specific eligibility."
            }
            return AssistantReply(msg, "OPEN_WELFARE", "")
        }

        // 4. Today's earnings
        if (q.contains("today") || q.contains("indru") || q.contains("aaj")) {
            val earn = summary.todayEarnings.roundToInt()
            val exp = summary.todayExpenses.roundToInt()
            val net = earn - exp
            val msg = when (language) {
                AppLanguage.TAMIL -> "இன்றைய வருமானம்: ₹$earn · செலவு: ₹$exp · நிகர லாபம்: ₹$net (${summary.todayOrders} ஆர்டர்கள்)."
                AppLanguage.HINDI -> "आज की कमाई: ₹$earn · खर्च: ₹$exp · वास्तविक लाभ: ₹$net (${summary.todayOrders} ऑर्डर)।"
                AppLanguage.TANGLISH -> "Innaiku earnings: ₹$earn · selavu: ₹$exp · actual profit: ₹$net (${summary.todayOrders} orders)."
                else -> "Today's recorded earnings: ₹$earn across ${summary.todayOrders} orders. Expenses today: ₹$exp. Actual profit today: ₹$net."
            }
            return AssistantReply(msg)
        }

        // 5. Fuel or highest expense
        if (q.contains("fuel") || q.contains("petrol") || q.contains("expense") || q.contains("spend") || q.contains("highest") || q.contains("selavu") || q.contains("kharch")) {
            val fuelAmt = summary.fuelTotalExpense.roundToInt()
            val topCat = summary.categoryBreakdown.firstOrNull()
            val fuelPerKm = if (summary.fuelCostPerKm > 0) " (avg ₹${String.format(Locale.US, "%.2f", summary.fuelCostPerKm)}/km)" else ""
            val msg = if (topCat == null) {
                "You haven't recorded any expenses yet. Try saying 'Add expense 250 fuel'."
            } else {
                when (language) {
                    AppLanguage.TAMIL -> "எரிபொருள் செலவு: ₹$fuelAmt$fuelPerKm. அதிகபட்ச செலவு பிரிவு: ${topCat.category.tamilLabel} (₹${topCat.amount.roundToInt()}, ${topCat.percentage.roundToInt()}%)."
                    AppLanguage.TANGLISH -> "Fuel selavu: ₹$fuelAmt$fuelPerKm. Highest expense: ${topCat.category.label} (₹${topCat.amount.roundToInt()}, ${topCat.percentage.roundToInt()}%)."
                    AppLanguage.HINDI -> "ईंधन खर्च: ₹$fuelAmt$fuelPerKm। सबसे बड़ा खर्च: ${topCat.category.label} (₹${topCat.amount.roundToInt()}, ${topCat.percentage.roundToInt()}%)।"
                    else -> "Fuel spending is ₹$fuelAmt$fuelPerKm. Highest expense category: ${topCat.category.label} at ₹${topCat.amount.roundToInt()} (${topCat.percentage.roundToInt()}% of recorded expenses)."
                }
            }
            return AssistantReply(msg)
        }

        // 6. Which platform generated more income
        if (q.contains("platform") || q.contains("swiggy") || q.contains("zomato") || q.contains("blinkit") || q.contains("more income") || q.contains("best")) {
            val top = summary.platformStats.firstOrNull()
            val msg = if (top == null) {
                "No platform earnings recorded yet. Add your shifts to compare platform profitability."
            } else {
                val others = summary.platformStats.drop(1).joinToString(", ") { "${it.platform}: ₹${it.grossEarnings.roundToInt()}" }
                "Top platform by gross income: ${top.platform} (₹${top.grossEarnings.roundToInt()}, est. profit ₹${top.estimatedProfit.roundToInt()}" +
                    (if (top.orders > 0) ", ₹${top.earningsPerOrder.roundToInt()}/order" else "") + ")." +
                    (if (others.isNotBlank()) " Others: $others." else "")
            }
            return AssistantReply(msg)
        }

        // 7. Savings / target advice
        if (q.contains("save") || q.contains("saving") || q.contains("goal") || q.contains("semippu") || q.contains("bachat")) {
            val pct = summary.savingsProgressPercent.roundToInt()
            val monthlyTarget = profile.monthlySavingsTarget.roundToInt()
            val netMonth = (summary.monthlyEarnings - summary.monthlyExpenses).roundToInt()
            val suggested = (netMonth * 0.20).roundToInt().coerceAtLeast(0)
            val msg = "Savings progress: $pct% (₹${summary.totalSavingsSaved.roundToInt()} / ₹${summary.totalSavingsTarget.roundToInt()}). " +
                "Based on your recorded 30-day profit of ₹$netMonth, setting aside ~20% (₹$suggested/month) keeps you moving steadily toward your ₹$monthlyTarget target. (No earnings guaranteed.)"
            return AssistantReply(msg)
        }

        // 8. Discrepancy / pending payouts
        if (q.contains("pending") || q.contains("discrepancy") || q.contains("missing") || q.contains("payout")) {
            val msg = "Recorded pending payouts: ₹${summary.pendingPayoutTotal.roundToInt()}. " +
                "Recorded payment discrepancies: ₹${summary.disputedAmountTotal.roundToInt()}. " +
                "Log any missing incentive inside Grievance Center to preserve your reference trail."
            return AssistantReply(msg)
        }

        // 9. Monthly profit / projection / performance summary (default smart answer)
        val monthNet = (summary.monthlyEarnings - summary.monthlyExpenses).roundToInt()
        val projectionNote = if (summary.estimatedMonthlyProjection > 0) {
            " Historical projection (26 active days, estimate only): ~₹${summary.estimatedMonthlyProjection.roundToInt()}/month gross."
        } else ""
        val trend = summary.weeklyIncomeTrendPercent?.let {
            val sign = if (it >= 0) "+" else ""
            " Weekly trend: $sign${it.roundToInt()}% vs prior week."
        } ?: ""

        val defaultMsg = when (language) {
            AppLanguage.TAMIL -> "மாதாந்திர நிகர லாபம்: ₹$monthNet (வருமானம் ₹${summary.monthlyEarnings.roundToInt()} − செலவு ₹${summary.monthlyExpenses.roundToInt()}).$trend 'Add income 500 Swiggy' அல்லது 'Add expense 200 fuel' என்றும் கேட்கலாம்."
            AppLanguage.HINDI -> "इस महीने का वास्तविक लाभ: ₹$monthNet (कमाई ₹${summary.monthlyEarnings.roundToInt()} − खर्च ₹${summary.monthlyExpenses.roundToInt()})।$trend आप 'Add expense 200 fuel' भी कह सकते हैं।"
            AppLanguage.TANGLISH -> "Indha maasam actual profit: ₹$monthNet (earnings ₹${summary.monthlyEarnings.roundToInt()} − selavu ₹${summary.monthlyExpenses.roundToInt()}).$trend 'Add income 500 Swiggy' nu sollalam."
            else -> "30-day actual profit: ₹$monthNet (Gross ₹${summary.monthlyEarnings.roundToInt()} − Expenses ₹${summary.monthlyExpenses.roundToInt()}).$trend$projectionNote\nTip: Ask about today's earnings, fuel cost, best platform, savings, pending payouts, or say 'Add expense 250 fuel'."
        }
        return AssistantReply(defaultMsg)
    }
}
