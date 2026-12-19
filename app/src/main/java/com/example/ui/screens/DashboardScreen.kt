package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DatePeriodFilter
import com.example.data.model.TicketCategory
import com.example.data.model.TicketStatus
import com.example.data.model.WelfareCatalog
import com.example.domain.InsightSentiment
import com.example.ui.components.DemoAndStorageBanner
import com.example.ui.components.EarningsVsExpensesBarChart
import com.example.ui.components.ExpenseDonutChart
import com.example.ui.components.GlassPanel
import com.example.ui.components.IncomeTrendLineChart
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCompactDate
import com.example.ui.components.formatInr
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SubtleMagenta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GigGuardUiState
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: GigGuardUiState,
    onSelectPeriod: (DatePeriodFilter) -> Unit,
    onResetDemoClick: () -> Unit,
    onAddIncomeClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenSupportTicket: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenExpenses: () -> Unit,
    onOpenSavings: () -> Unit,
    onOpenWelfare: () -> Unit,
    onOpenGrievance: () -> Unit
) {
    val summary = state.financialSummary
    val copy = state.copy

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Demo Mode & Local Storage Indicator Banner
        item {
            DemoAndStorageBanner(
                isDemoMode = state.session.isDemoMode,
                demoText = copy.demoBanner,
                resetLabel = copy.resetDemo,
                onResetDemoClick = onResetDemoClick
            )
        }

        // Greeting + Date Period Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome, ${state.profile.fullName}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${state.profile.workCategory} · ${state.profile.primaryPlatform}" +
                                if (state.profile.city.isNotBlank()) " · ${state.profile.city}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    StatusPill(text = "SDG 10", color = NeonViolet)
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(DatePeriodFilter.entries) { period ->
                        val selected = state.selectedPeriod == period
                        val label = if (state.language == AppLanguage.TAMIL) period.tamilLabel else period.label
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectPeriod(period) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCyan,
                                containerColor = ElevatedCardSurface,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("period_chip_${period.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Hero Net Earnings Card (Automatic Formula: Total Earnings - Total Expenses)
        item {
            GlassPanel(
                accentColor = if (summary.periodNetEarnings >= 0) ElectricCyan else CoralExpense,
                secondaryAccent = NeonViolet,
                onClick = onOpenAnalytics
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${copy.netEarnings} (${state.selectedPeriod.label})",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    StatusPill(
                        text = "Retention ${summary.savingsRatioPercent.roundToInt()}%",
                        color = if (summary.savingsRatioPercent >= 60) EmeraldIncome else AmberWarning
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formatInr(summary.periodNetEarnings),
                    style = MonoMetricLarge,
                    color = if (summary.periodNetEarnings >= 0) ElectricCyan else CoralExpense
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Gross ${formatInr(summary.periodGrossEarnings)} − Work Expenses ${formatInr(summary.periodTotalExpenses)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                val netRatio = if (summary.periodGrossEarnings > 0) {
                    (summary.periodNetEarnings / summary.periodGrossEarnings).toFloat().coerceIn(0f, 1f)
                } else 0f
                LinearProgressIndicator(
                    progress = { netRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = ElectricCyan,
                    trackColor = CoralExpense.copy(alpha = 0.28f)
                )
            }
        }

        // 4-Card Summary Grid (Today's Earnings, Total Expenses, Weekly Earnings, Savings Progress)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(
                        label = copy.todaysEarnings,
                        value = formatInr(summary.todayEarnings),
                        subtitle = "Today exp: ${formatInr(summary.todayExpenses)}",
                        icon = Icons.Rounded.Payments,
                        accent = EmeraldIncome,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_todays_earnings"),
                        onClick = onOpenEarnings
                    )
                    MetricTile(
                        label = copy.totalExpenses,
                        value = formatInr(summary.periodTotalExpenses),
                        subtitle = "${state.expenses.size} records total",
                        icon = Icons.Rounded.ReceiptLong,
                        accent = CoralExpense,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_total_expenses"),
                        onClick = onOpenExpenses
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val trendText = summary.weeklyIncomeTrendPercent?.let {
                        val sign = if (it >= 0) "+" else ""
                        "$sign${it.roundToInt()}% vs last wk"
                    } ?: "Avg ${formatInr(summary.averageDailyEarnings)}/day"
                    MetricTile(
                        label = copy.weeklyEarnings,
                        value = formatInr(summary.weeklyEarnings),
                        subtitle = trendText,
                        icon = Icons.Rounded.CalendarMonth,
                        accent = ElectricCyan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_weekly_earnings"),
                        onClick = onOpenEarnings
                    )
                    MetricTile(
                        label = copy.savingsProgress,
                        value = "${summary.savingsProgressPercent.roundToInt()}%",
                        subtitle = "${formatInr(summary.totalSavingsSaved)} / ${formatInr(summary.totalSavingsTarget)}",
                        icon = Icons.Rounded.Savings,
                        accent = NeonViolet,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_savings_progress"),
                        onClick = onOpenSavings
                    )
                }
            }
        }

        // Quick Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Quick Actions")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        label = copy.addIncome,
                        icon = Icons.Rounded.AddCircle,
                        accent = EmeraldIncome,
                        onClick = onAddIncomeClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_income")
                    )
                    QuickActionButton(
                        label = copy.addExpense,
                        icon = Icons.Rounded.RemoveCircle,
                        accent = CoralExpense,
                        onClick = onAddExpenseClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_expense")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        label = copy.viewAnalytics,
                        icon = Icons.Rounded.Analytics,
                        accent = ElectricCyan,
                        onClick = onOpenAnalytics,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_view_analytics")
                    )
                    QuickActionButton(
                        label = copy.supportTicket,
                        icon = Icons.Rounded.SupportAgent,
                        accent = SubtleMagenta,
                        onClick = onOpenSupportTicket,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_support_ticket")
                    )
                }
            }
        }

        // Chart 1: Earnings vs Expenses (7 Days)
        item {
            GlassPanel(accentColor = ElectricCyan) {
                SectionHeader(
                    title = "Earnings vs Expenses",
                    subtitle = "Last 7 days live comparison",
                    actionLabel = "Analytics",
                    onActionClick = onOpenAnalytics
                )
                Spacer(modifier = Modifier.height(12.dp))
                EarningsVsExpensesBarChart(points = summary.last7DaysPoints)
            }
        }

        // Chart 2: Weekly Income Trend
        item {
            GlassPanel(accentColor = NeonViolet) {
                SectionHeader(
                    title = "Weekly Income Trend",
                    subtitle = "Daily gross income trajectory"
                )
                Spacer(modifier = Modifier.height(12.dp))
                IncomeTrendLineChart(points = summary.last7DaysPoints)
            }
        }

        // Chart 3: Expense Breakdown
        item {
            GlassPanel(accentColor = CoralExpense) {
                SectionHeader(
                    title = "Expense Breakdown",
                    subtitle = "Work cost distribution by category",
                    actionLabel = "All Expenses",
                    onActionClick = onOpenExpenses
                )
                Spacer(modifier = Modifier.height(12.dp))
                ExpenseDonutChart(
                    items = summary.categoryBreakdown,
                    totalAmount = summary.categoryBreakdown.sumOf { it.amount }
                )
            }
        }

        // Rule-Based Financial Insights Panel
        item {
            GlassPanel(accentColor = SkyInfo) {
                SectionHeader(
                    title = copy.financialInsights,
                    subtitle = "Computed directly from your recorded data",
                    actionLabel = "More",
                    onActionClick = onOpenAnalytics
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (!summary.hasEnoughDataForInsights || summary.insights.isEmpty()) {
                    Text(
                        text = "Add more transactions to unlock financial insights.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        summary.insights.take(3).forEach { insight ->
                            val tint = when (insight.sentiment) {
                                InsightSentiment.POSITIVE -> EmeraldIncome
                                InsightSentiment.WARNING -> AmberWarning
                                InsightSentiment.INFO -> SkyInfo
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tint.copy(alpha = 0.08f))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = insight.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = tint
                                    )
                                    Text(
                                        text = insight.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Savings Progress Panel
        item {
            GlassPanel(accentColor = NeonViolet, onClick = onOpenSavings) {
                SectionHeader(
                    title = "Savings Planner",
                    subtitle = "${state.savingsGoals.size} active goals",
                    actionLabel = "Manage",
                    onActionClick = onOpenSavings
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (state.savingsGoals.isEmpty()) {
                    Text(
                        text = "No savings goals yet. Tap Manage to create your emergency safety buffer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.savingsGoals.take(2).forEach { goal ->
                            val pct = if (goal.targetAmount > 0) ((goal.savedAmount / goal.targetAmount) * 100).roundToInt().coerceIn(0, 100) else 0
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(goal.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("$pct%", style = MonoMetricSmall, color = ElectricCyan)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = NeonViolet,
                                    trackColor = SubtleBorder
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${formatInr(goal.savedAmount)} saved of ${formatInr(goal.targetAmount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Transactions Panel
        item {
            GlassPanel(accentColor = ElectricCyan) {
                SectionHeader(
                    title = copy.recentTransactions,
                    subtitle = "Latest income & work expenses"
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (summary.recentTransactions.isEmpty()) {
                    Text(
                        text = "No transactions recorded yet. Add your first income or expense above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        summary.recentTransactions.take(5).forEach { tx ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (tx.isIncome) EmeraldIncome.copy(alpha = 0.14f)
                                                else CoralExpense.copy(alpha = 0.14f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (tx.isIncome) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                                            contentDescription = null,
                                            tint = if (tx.isIncome) EmeraldIncome else CoralExpense,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${formatCompactDate(tx.dateMillis)} · ${tx.subtitle}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (tx.isIncome) "+${formatInr(tx.amount)}" else "-${formatInr(tx.amount)}",
                                    style = MonoMetricSmall,
                                    color = if (tx.isIncome) EmeraldIncome else CoralExpense
                                )
                            }
                        }
                    }
                }
            }
        }

        // Welfare Recommendations + Recent Grievance Tickets
        item {
            GlassPanel(accentColor = EmeraldIncome, onClick = onOpenWelfare) {
                SectionHeader(
                    title = "Welfare Recommendations",
                    subtitle = "${state.bookmarkedSchemeIds.size} saved schemes",
                    actionLabel = "Explore",
                    onActionClick = onOpenWelfare
                )
                Spacer(modifier = Modifier.height(8.dp))
                WelfareCatalog.schemes.take(2).forEach { scheme ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = EmeraldIncome,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = scheme.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = scheme.officialSource,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Welfare Navigator",
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        item {
            GlassPanel(accentColor = SubtleMagenta, onClick = onOpenGrievance) {
                SectionHeader(
                    title = "Recent Grievance Tickets",
                    subtitle = if (state.session.isDemoMode) "Simulated Demo Tickets" else "Local Support Log",
                    actionLabel = "View All",
                    onActionClick = onOpenGrievance
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (state.grievanceTickets.isEmpty()) {
                    Text(
                        text = "No support tickets filed yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                } else {
                    state.grievanceTickets.take(2).forEach { ticket ->
                        val status = TicketStatus.fromName(ticket.status)
                        val cat = TicketCategory.fromName(ticket.category)
                        val statusColor = when (status) {
                            TicketStatus.SUBMITTED -> SkyInfo
                            TicketStatus.UNDER_REVIEW -> AmberWarning
                            TicketStatus.RESOLVED -> EmeraldIncome
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${ticket.ticketId} · ${cat.label}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ticket.platform} · ${formatCompactDate(ticket.incidentDateMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPill(text = status.label, color = statusColor)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.36f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
