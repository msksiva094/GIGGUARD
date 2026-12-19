package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.InsightSentiment
import com.example.ui.components.EarningsVsExpensesBarChart
import com.example.ui.components.ExpenseDonutChart
import com.example.ui.components.ExpenseOnlyBarChart
import com.example.ui.components.GlassPanel
import com.example.ui.components.IncomeTrendLineChart
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GigGuardUiState
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    state: GigGuardUiState
) {
    val summary = state.financialSummary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("analytics_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = state.copy.analytics,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Real-time calculations derived exclusively from recorded transactions",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Core Formula Panel: Net Earnings = Gross Earnings - Total Work-Related Expenses
        item {
            GlassPanel(accentColor = ElectricCyan, secondaryAccent = NeonViolet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "All-Time Net Take-Home",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    StatusPill(
                        text = "Savings Ratio ${summary.savingsRatioPercent.roundToInt()}%",
                        color = if (summary.savingsRatioPercent >= 60) EmeraldIncome else AmberWarning
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatInr(summary.allTimeNetEarnings),
                    style = MonoMetricLarge,
                    color = if (summary.allTimeNetEarnings >= 0) ElectricCyan else CoralExpense
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = SubtleBorder.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FormulaColumn("Gross Earnings", formatInr(summary.allTimeEarnings), EmeraldIncome)
                    FormulaColumn("Work Expenses", formatInr(summary.allTimeExpenses), CoralExpense)
                    FormulaColumn("Net Income", formatInr(summary.allTimeNetEarnings), ElectricCyan)
                }
            }
        }

        // Key Averages & Performance Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = "Avg Daily Earnings",
                        value = formatInr(summary.averageDailyEarnings),
                        subtitle = "Active earning days",
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        accent = EmeraldIncome,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Avg Daily Expenses",
                        value = formatInr(summary.averageDailyExpenses),
                        subtitle = "Active expense days",
                        icon = Icons.Rounded.ReceiptLong,
                        accent = CoralExpense,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = "Weekly Net",
                        value = formatInr(summary.weeklyEarnings - summary.weeklyExpenses),
                        subtitle = "Prior wk: ${formatInr(summary.priorWeekEarnings - summary.priorWeekExpenses)}",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Monthly Net",
                        value = formatInr(summary.monthlyEarnings - summary.monthlyExpenses),
                        subtitle = "30d gross ${formatInr(summary.monthlyEarnings)}",
                        icon = Icons.Rounded.Savings,
                        accent = NeonViolet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Chart 1: Income & Net Income Line Chart
        item {
            GlassPanel(accentColor = ElectricCyan) {
                SectionHeader(
                    title = "Income & Net Income Trend",
                    subtitle = "7-day gross income vs net take-home curve"
                )
                Spacer(modifier = Modifier.height(12.dp))
                IncomeTrendLineChart(
                    points = summary.last7DaysPoints,
                    showNetLine = true
                )
            }
        }

        // Chart 2: Income vs Expense Grouped Comparison
        item {
            GlassPanel(accentColor = NeonViolet) {
                SectionHeader(
                    title = "Income vs Expense Comparison",
                    subtitle = "Daily side-by-side cashflow"
                )
                Spacer(modifier = Modifier.height(12.dp))
                EarningsVsExpensesBarChart(points = summary.last7DaysPoints)
            }
        }

        // Chart 3: Expense Bar Chart
        item {
            GlassPanel(accentColor = CoralExpense) {
                SectionHeader(
                    title = "Daily Expense Bar Chart",
                    subtitle = "Work-related spending intensity"
                )
                Spacer(modifier = Modifier.height(12.dp))
                ExpenseOnlyBarChart(points = summary.last7DaysPoints)
            }
        }

        // Chart 4: Expense Category Pie / Donut Chart
        item {
            GlassPanel(accentColor = SkyInfo) {
                SectionHeader(
                    title = "Expense Category Share",
                    subtitle = "Distribution across all 7 gig expense types"
                )
                Spacer(modifier = Modifier.height(12.dp))
                ExpenseDonutChart(
                    items = summary.categoryBreakdown,
                    totalAmount = summary.categoryBreakdown.sumOf { it.amount }
                )
            }
        }

        // Rule-Based Financial Insights
        item {
            GlassPanel(accentColor = EmeraldIncome) {
                SectionHeader(
                    title = "Rule-Based Financial Insights",
                    subtitle = "Deterministic observations from your actual records"
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (!summary.hasEnoughDataForInsights || summary.insights.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SkyInfo.copy(alpha = 0.08f))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.PieChart, contentDescription = null, tint = SkyInfo)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Add more transactions to unlock financial insights.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        summary.insights.forEach { insight ->
                            val tint = when (insight.sentiment) {
                                InsightSentiment.POSITIVE -> EmeraldIncome
                                InsightSentiment.WARNING -> AmberWarning
                                InsightSentiment.INFO -> SkyInfo
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(tint.copy(alpha = 0.09f))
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
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tint
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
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

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun FormulaColumn(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, style = MonoMetricSmall, color = color)
    }
}
