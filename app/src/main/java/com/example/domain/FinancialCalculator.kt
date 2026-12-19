package com.example.domain

import com.example.data.model.DatePeriodFilter
import com.example.data.model.EarningEntity
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.PaymentMode
import com.example.data.model.PayoutStatus
import com.example.data.model.SavingsGoalEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.round
import kotlin.math.roundToInt

data class DailyChartPoint(
    val dayLabel: String,
    val dayKey: Long,
    val earnings: Double,
    val expenses: Double
) {
    val net: Double get() = earnings - expenses
}

data class CategoryBreakdownItem(
    val category: ExpenseCategory,
    val amount: Double,
    val percentage: Double,
    val count: Int
)

data class PlatformProfitItem(
    val platform: String,
    val grossEarnings: Double,
    val allocatedExpenses: Double,
    val estimatedProfit: Double,
    val orders: Int,
    val hours: Double,
    val earningsPerOrder: Double,
    val earningsPerHour: Double
)

data class FinancialInsight(
    val title: String,
    val body: String,
    val sentiment: InsightSentiment
)

enum class InsightSentiment { POSITIVE, WARNING, INFO }

data class RecentTransactionItem(
    val id: String,
    val isIncome: Boolean,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val dateMillis: Long
)

data class FinancialSummary(
    // Selected period metrics
    val periodGrossEarnings: Double = 0.0,
    val periodTotalExpenses: Double = 0.0,
    val periodNetEarnings: Double = 0.0,
    // Fixed windows
    val todayEarnings: Double = 0.0,
    val todayExpenses: Double = 0.0,
    val todayOrders: Int = 0,
    val todayHours: Double = 0.0,
    val weeklyEarnings: Double = 0.0,
    val weeklyExpenses: Double = 0.0,
    val priorWeekEarnings: Double = 0.0,
    val priorWeekExpenses: Double = 0.0,
    val monthlyEarnings: Double = 0.0,
    val monthlyExpenses: Double = 0.0,
    val allTimeEarnings: Double = 0.0,
    val allTimeExpenses: Double = 0.0,
    val allTimeNetEarnings: Double = 0.0,
    val averageDailyEarnings: Double = 0.0,
    val averageDailyExpenses: Double = 0.0,
    val savingsRatioPercent: Double = 0.0,
    val weeklyIncomeTrendPercent: Double? = null,
    // Advanced Profit Calculator (v2)
    val totalCompletedOrders: Int = 0,
    val totalWorkHours: Double = 0.0,
    val avgEarningsPerHour: Double = 0.0,
    val avgEarningsPerOrder: Double = 0.0,
    val fuelTotalExpense: Double = 0.0,
    val fuelTotalDistanceKm: Double = 0.0,
    val fuelCostPerKm: Double = 0.0,
    val totalIncentives: Double = 0.0,
    val totalBonuses: Double = 0.0,
    val totalTips: Double = 0.0,
    val cashEarningsTotal: Double = 0.0,
    val onlineEarningsTotal: Double = 0.0,
    val pendingPayoutTotal: Double = 0.0,
    val disputedAmountTotal: Double = 0.0,
    val estimatedMonthlyProjection: Double = 0.0,
    val platformStats: List<PlatformProfitItem> = emptyList(),
    // Savings
    val totalSavingsSaved: Double = 0.0,
    val totalSavingsTarget: Double = 0.0,
    val savingsProgressPercent: Double = 0.0,
    // Charts & insights
    val last7DaysPoints: List<DailyChartPoint> = emptyList(),
    val categoryBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val insights: List<FinancialInsight> = emptyList(),
    val hasEnoughDataForInsights: Boolean = false,
    val recentTransactions: List<RecentTransactionItem> = emptyList()
)

object FinancialCalculator {

    fun startOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun daysAgoStartMillis(daysAgo: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun calculateWeeklySavingsNeeded(
        goal: SavingsGoalEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): Double {
        val remaining = max(0.0, goal.targetAmount - goal.savedAmount)
        if (remaining <= 0.0) return 0.0
        val dayMs = 24.0 * 60.0 * 60.0 * 1000.0
        val daysLeft = round((startOfDayMillis(goal.targetDateMillis) - startOfDayMillis(nowMillis)) / dayMs)
        val weeksLeft = max(1.0, ceil(daysLeft / 7.0))
        return remaining / weeksLeft
    }

    fun compute(
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        savingsGoals: List<SavingsGoalEntity>,
        selectedPeriod: DatePeriodFilter
    ): FinancialSummary {
        val todayStart = daysAgoStartMillis(0)
        val weekStart = daysAgoStartMillis(6)
        val priorWeekStart = daysAgoStartMillis(13)
        val monthStart = daysAgoStartMillis(29)

        val todayEarnList = earnings.filter { it.dateMillis >= todayStart }
        val todayEarnings = todayEarnList.sumOf { it.totalGrossAmount }
        val todayExpenses = expenses.filter { it.dateMillis >= todayStart }.sumOf { it.amount }
        val todayOrders = todayEarnList.sumOf { it.completedOrders }
        val todayHours = todayEarnList.sumOf { it.workHours ?: 0.0 }

        val weeklyEarnings = earnings.filter { it.dateMillis >= weekStart }.sumOf { it.totalGrossAmount }
        val weeklyExpenses = expenses.filter { it.dateMillis >= weekStart }.sumOf { it.amount }

        val priorWeekEarnings = earnings.filter { it.dateMillis in priorWeekStart until weekStart }.sumOf { it.totalGrossAmount }
        val priorWeekExpenses = expenses.filter { it.dateMillis in priorWeekStart until weekStart }.sumOf { it.amount }

        val monthlyEarnings = earnings.filter { it.dateMillis >= monthStart }.sumOf { it.totalGrossAmount }
        val monthlyExpenses = expenses.filter { it.dateMillis >= monthStart }.sumOf { it.amount }

        val allTimeEarnings = earnings.sumOf { it.totalGrossAmount }
        val allTimeExpenses = expenses.sumOf { it.amount }
        val allTimeNet = allTimeEarnings - allTimeExpenses

        val periodStart = when (selectedPeriod) {
            DatePeriodFilter.TODAY -> todayStart
            DatePeriodFilter.THIS_WEEK -> weekStart
            DatePeriodFilter.THIS_MONTH -> monthStart
            DatePeriodFilter.ALL_TIME -> Long.MIN_VALUE
        }
        val periodEarningsList = earnings.filter { it.dateMillis >= periodStart }
        val periodExpensesList = expenses.filter { it.dateMillis >= periodStart }

        val periodGross = periodEarningsList.sumOf { it.totalGrossAmount }
        val periodExp = periodExpensesList.sumOf { it.amount }
        val periodNet = periodGross - periodExp

        val distinctEarningDays = earnings.map { startOfDayMillis(it.dateMillis) }.distinct().size
        val distinctExpenseDays = expenses.map { startOfDayMillis(it.dateMillis) }.distinct().size

        val avgDailyEarnings = if (distinctEarningDays > 0) allTimeEarnings / distinctEarningDays else 0.0
        val avgDailyExpenses = if (distinctExpenseDays > 0) allTimeExpenses / distinctExpenseDays else 0.0

        val savingsRatio = if (allTimeEarnings > 0.0) {
            ((allTimeNet / allTimeEarnings) * 100.0).coerceIn(-100.0, 100.0)
        } else 0.0

        val weeklyTrendPercent: Double? = if (priorWeekEarnings > 0.0) {
            ((weeklyEarnings - priorWeekEarnings) / priorWeekEarnings) * 100.0
        } else null

        // Advanced Profit Calculator Metrics
        val totalOrders = earnings.sumOf { it.completedOrders }
        val totalHours = earnings.sumOf { it.workHours ?: 0.0 }
        val timedGross = earnings.filter { (it.workHours ?: 0.0) > 0.0 }.sumOf { it.totalGrossAmount }
        val orderedGross = earnings.filter { it.completedOrders > 0 }.sumOf { it.totalGrossAmount }

        val avgPerHour = if (totalHours > 0.0) timedGross / totalHours else 0.0
        val avgPerOrder = if (totalOrders > 0) orderedGross / totalOrders else 0.0

        val fuelExpenses = expenses.filter { ExpenseCategory.fromName(it.category) == ExpenseCategory.FUEL }
        val fuelTotal = fuelExpenses.sumOf { it.amount }
        val fuelKmTotal = fuelExpenses.sumOf { it.distanceKm }
        val fuelWithKmAmount = fuelExpenses.filter { it.distanceKm > 0.0 }.sumOf { it.amount }
        val fuelCostPerKm = if (fuelKmTotal > 0.0) fuelWithKmAmount / fuelKmTotal else 0.0

        val totalIncentives = earnings.sumOf { it.incentives }
        val totalBonuses = earnings.sumOf { it.bonuses }
        val totalTips = earnings.sumOf { it.tips }
        val cashTotal = earnings.filter { PaymentMode.fromName(it.paymentMode) == PaymentMode.CASH }.sumOf { it.totalGrossAmount }
        val onlineTotal = earnings.filter { PaymentMode.fromName(it.paymentMode) == PaymentMode.ONLINE }.sumOf { it.totalGrossAmount }

        val pendingPayoutTotal = earnings
            .filter { PayoutStatus.fromName(it.payoutStatus) == PayoutStatus.PENDING }
            .sumOf { it.totalGrossAmount }
        val disputedTotal = earnings
            .filter { it.discrepancyAmount > 0.0 || PayoutStatus.fromName(it.payoutStatus) == PayoutStatus.DISPUTED }
            .sumOf { it.discrepancyAmount }

        // Historical 30-day extrapolation (only if data exists)
        val estimatedMonthlyProjection = if (distinctEarningDays >= 2) avgDailyEarnings * 26.0 else 0.0

        // Platform-wise profitability (allocates expenses proportionally by share of gross earnings)
        val platformStats = earnings
            .groupBy { it.platform }
            .map { (plat, list) ->
                val gross = list.sumOf { it.totalGrossAmount }
                val ord = list.sumOf { it.completedOrders }
                val hrs = list.sumOf { it.workHours ?: 0.0 }
                val share = if (allTimeEarnings > 0.0) gross / allTimeEarnings else 0.0
                val allocExp = allTimeExpenses * share
                PlatformProfitItem(
                    platform = plat,
                    grossEarnings = gross,
                    allocatedExpenses = allocExp,
                    estimatedProfit = gross - allocExp,
                    orders = ord,
                    hours = hrs,
                    earningsPerOrder = if (ord > 0) gross / ord else 0.0,
                    earningsPerHour = if (hrs > 0.0) gross / hrs else 0.0
                )
            }
            .sortedByDescending { it.grossEarnings }

        // Savings Progress
        val totalSaved = savingsGoals.sumOf { it.savedAmount }
        val totalTarget = savingsGoals.sumOf { it.targetAmount }
        val savingsProgressPct = if (totalTarget > 0.0) {
            ((totalSaved / totalTarget) * 100.0).coerceIn(0.0, 100.0)
        } else 0.0

        // Last 7 days daily series
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val last7Days = (6 downTo 0).map { offset ->
            val dayStart = daysAgoStartMillis(offset)
            val nextDayStart = dayStart + 24L * 60L * 60L * 1000L
            val dayEarn = earnings.filter { it.dateMillis in dayStart until nextDayStart }.sumOf { it.totalGrossAmount }
            val dayExp = expenses.filter { it.dateMillis in dayStart until nextDayStart }.sumOf { it.amount }
            DailyChartPoint(
                dayLabel = if (offset == 0) "Today" else dayFmt.format(Date(dayStart)),
                dayKey = dayStart,
                earnings = dayEarn,
                expenses = dayExp
            )
        }

        // Category breakdown
        val expSource = if (periodExpensesList.isNotEmpty()) periodExpensesList else expenses
        val expTotalForBreakdown = expSource.sumOf { it.amount }
        val breakdown = expSource
            .groupBy { ExpenseCategory.fromName(it.category) }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                val pct = if (expTotalForBreakdown > 0.0) (sum / expTotalForBreakdown) * 100.0 else 0.0
                CategoryBreakdownItem(category = cat, amount = sum, percentage = pct, count = list.size)
            }
            .sortedByDescending { it.amount }

        // Recent Transactions
        val mergedRecent = (
            earnings.map { e ->
                RecentTransactionItem(
                    id = "E_${e.id}",
                    isIncome = true,
                    title = e.platform,
                    subtitle = e.notes.ifBlank {
                        buildString {
                            if (e.completedOrders > 0) append("${e.completedOrders} orders")
                            if (e.workHours != null) {
                                if (isNotEmpty()) append(" · ")
                                append("${e.workHours}h")
                            }
                            if (isEmpty()) append("Income recorded")
                        }
                    },
                    amount = e.totalGrossAmount,
                    dateMillis = e.dateMillis
                )
            } + expenses.map { x ->
                val cat = ExpenseCategory.fromName(x.category)
                RecentTransactionItem(
                    id = "X_${x.id}",
                    isIncome = false,
                    title = cat.label,
                    subtitle = x.notes.ifBlank { "Work expense" },
                    amount = x.amount,
                    dateMillis = x.dateMillis
                )
            }
            ).sortedByDescending { it.dateMillis }.take(8)

        val totalRecords = earnings.size + expenses.size
        val hasEnoughData = totalRecords >= 3
        val insights = if (hasEnoughData) {
            buildRuleBasedInsights(
                earnings = earnings,
                expenses = expenses,
                weeklyEarnings = weeklyEarnings,
                priorWeekEarnings = priorWeekEarnings,
                weeklyExpenses = weeklyExpenses,
                priorWeekExpenses = priorWeekExpenses,
                allTimeEarnings = allTimeEarnings,
                allTimeExpenses = allTimeExpenses,
                weekStart = weekStart,
                priorWeekStart = priorWeekStart,
                breakdown = breakdown,
                savingsProgressPct = savingsProgressPct,
                totalTarget = totalTarget,
                totalSaved = totalSaved,
                avgPerOrder = avgPerOrder,
                avgPerHour = avgPerHour,
                disputedTotal = disputedTotal,
                pendingPayoutTotal = pendingPayoutTotal,
                fuelCostPerKm = fuelCostPerKm,
                topPlatform = platformStats.firstOrNull()
            )
        } else {
            emptyList()
        }

        return FinancialSummary(
            periodGrossEarnings = periodGross,
            periodTotalExpenses = periodExp,
            periodNetEarnings = periodNet,
            todayEarnings = todayEarnings,
            todayExpenses = todayExpenses,
            todayOrders = todayOrders,
            todayHours = todayHours,
            weeklyEarnings = weeklyEarnings,
            weeklyExpenses = weeklyExpenses,
            priorWeekEarnings = priorWeekEarnings,
            priorWeekExpenses = priorWeekExpenses,
            monthlyEarnings = monthlyEarnings,
            monthlyExpenses = monthlyExpenses,
            allTimeEarnings = allTimeEarnings,
            allTimeExpenses = allTimeExpenses,
            allTimeNetEarnings = allTimeNet,
            averageDailyEarnings = avgDailyEarnings,
            averageDailyExpenses = avgDailyExpenses,
            savingsRatioPercent = savingsRatio,
            weeklyIncomeTrendPercent = weeklyTrendPercent,
            totalCompletedOrders = totalOrders,
            totalWorkHours = totalHours,
            avgEarningsPerHour = avgPerHour,
            avgEarningsPerOrder = avgPerOrder,
            fuelTotalExpense = fuelTotal,
            fuelTotalDistanceKm = fuelKmTotal,
            fuelCostPerKm = fuelCostPerKm,
            totalIncentives = totalIncentives,
            totalBonuses = totalBonuses,
            totalTips = totalTips,
            cashEarningsTotal = cashTotal,
            onlineEarningsTotal = onlineTotal,
            pendingPayoutTotal = pendingPayoutTotal,
            disputedAmountTotal = disputedTotal,
            estimatedMonthlyProjection = estimatedMonthlyProjection,
            platformStats = platformStats,
            totalSavingsSaved = totalSaved,
            totalSavingsTarget = totalTarget,
            savingsProgressPercent = savingsProgressPct,
            last7DaysPoints = last7Days,
            categoryBreakdown = breakdown,
            insights = insights,
            hasEnoughDataForInsights = hasEnoughData,
            recentTransactions = mergedRecent
        )
    }

    private fun buildRuleBasedInsights(
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        weeklyEarnings: Double,
        priorWeekEarnings: Double,
        weeklyExpenses: Double,
        priorWeekExpenses: Double,
        allTimeEarnings: Double,
        allTimeExpenses: Double,
        weekStart: Long,
        priorWeekStart: Long,
        breakdown: List<CategoryBreakdownItem>,
        savingsProgressPct: Double,
        totalTarget: Double,
        totalSaved: Double,
        avgPerOrder: Double,
        avgPerHour: Double,
        disputedTotal: Double,
        pendingPayoutTotal: Double,
        fuelCostPerKm: Double,
        topPlatform: PlatformProfitItem?
    ): List<FinancialInsight> {
        val list = mutableListOf<FinancialInsight>()

        if (priorWeekEarnings > 0.0 && weeklyEarnings > 0.0) {
            val deltaPct = (((weeklyEarnings - priorWeekEarnings) / priorWeekEarnings) * 100.0).roundToInt()
            if (deltaPct > 0) {
                list += FinancialInsight(
                    title = "Weekly Earnings Momentum",
                    body = "Your recorded earnings increased by $deltaPct% compared with last week (₹${weeklyEarnings.roundToInt()} vs ₹${priorWeekEarnings.roundToInt()}).",
                    sentiment = InsightSentiment.POSITIVE
                )
            } else if (deltaPct < 0) {
                list += FinancialInsight(
                    title = "Weekly Earnings Dip",
                    body = "Your recorded earnings decreased by ${abs(deltaPct)}% compared with last week (₹${weeklyEarnings.roundToInt()} vs ₹${priorWeekEarnings.roundToInt()}).",
                    sentiment = InsightSentiment.WARNING
                )
            }
        }

        if (disputedTotal > 0.0 || pendingPayoutTotal > 0.0) {
            list += FinancialInsight(
                title = "Payout Attention Required",
                body = "Pending payouts: ₹${pendingPayoutTotal.roundToInt()} · Recorded discrepancies: ₹${disputedTotal.roundToInt()}. Review in Earnings or log a grievance.",
                sentiment = InsightSentiment.WARNING
            )
        }

        val topCategory = breakdown.firstOrNull()
        if (topCategory != null && topCategory.amount > 0.0) {
            val pct = topCategory.percentage.roundToInt()
            val extra = if (topCategory.category == ExpenseCategory.FUEL && fuelCostPerKm > 0.0) {
                " Fuel averages ₹${String.format(Locale.US, "%.2f", fuelCostPerKm)}/km."
            } else ""
            list += FinancialInsight(
                title = "${topCategory.category.label} Expense Share",
                body = "${topCategory.category.label} represents $pct% of recorded expenses (₹${topCategory.amount.roundToInt()}).$extra",
                sentiment = if (pct >= 40) InsightSentiment.WARNING else InsightSentiment.INFO
            )
        }

        if (topPlatform != null) {
            list += FinancialInsight(
                title = "Top Platform: ${topPlatform.platform}",
                body = "${topPlatform.platform} generated ₹${topPlatform.grossEarnings.roundToInt()} gross" +
                    (if (topPlatform.orders > 0) " across ${topPlatform.orders} orders (₹${topPlatform.earningsPerOrder.roundToInt()}/order)" else "") + ".",
                sentiment = InsightSentiment.POSITIVE
            )
        }

        // Unusual spending detector (any single expense > 2.2x average expense)
        if (expenses.size >= 4) {
            val avgExp = allTimeExpenses / expenses.size
            val spike = expenses.maxByOrNull { it.amount }
            if (spike != null && spike.amount > avgExp * 2.2) {
                list += FinancialInsight(
                    title = "Unusual Expense Spike Detected",
                    body = "${ExpenseCategory.fromName(spike.category).label} entry of ₹${spike.amount.roundToInt()} is higher than your usual average of ₹${avgExp.roundToInt()}.",
                    sentiment = InsightSentiment.WARNING
                )
            }
        }

        if (avgPerHour > 0.0 || avgPerOrder > 0.0) {
            val retentionPct = if (allTimeEarnings > 0) (((allTimeEarnings - allTimeExpenses) / allTimeEarnings) * 100.0).roundToInt() else 0
            list += FinancialInsight(
                title = "Take-Home Efficiency",
                body = "You keep $retentionPct% after expenses" +
                    (if (avgPerHour > 0) " · ₹${avgPerHour.roundToInt()}/hr" else "") +
                    (if (avgPerOrder > 0) " · ₹${avgPerOrder.roundToInt()}/order" else "") + ".",
                sentiment = if (retentionPct >= 70) InsightSentiment.POSITIVE else InsightSentiment.WARNING
            )
        }

        if (totalTarget > 0.0) {
            val pct = savingsProgressPct.roundToInt()
            list += FinancialInsight(
                title = "Savings Goal Progress",
                body = "Current savings progress is $pct% of target (₹${totalSaved.roundToInt()} / ₹${totalTarget.roundToInt()}).",
                sentiment = if (pct >= 50) InsightSentiment.POSITIVE else InsightSentiment.INFO
            )
        }

        return list
    }
}
