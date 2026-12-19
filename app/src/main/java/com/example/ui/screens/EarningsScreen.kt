package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.DatePeriodFilter
import com.example.data.model.EarningEntity
import com.example.data.model.WorkPlatforms
import com.example.domain.FinancialCalculator
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassPanel
import com.example.ui.components.MetricTile
import com.example.ui.components.QuickDateOffsetPicker
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.components.formatShortDate
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GigGuardUiState
import kotlin.math.roundToInt

@Composable
fun EarningsScreen(
    state: GigGuardUiState,
    openAddImmediately: Boolean = false,
    onConsumeAddTrigger: () -> Unit = {},
    onSaveEarning: (EarningEntity, Boolean) -> Unit,
    onDeleteEarning: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var dateFilter by remember { mutableStateOf(DatePeriodFilter.ALL_TIME) }
    var platformFilter by remember { mutableStateOf("All") }

    var showEditor by remember(openAddImmediately) { mutableStateOf(openAddImmediately) }
    var editingEarning by remember { mutableStateOf<EarningEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<EarningEntity?>(null) }

    if (openAddImmediately) {
        onConsumeAddTrigger()
    }

    val summary = state.financialSummary
    val availablePlatforms = remember(state.earnings) {
        listOf("All") + (state.earnings.map { it.platform } + WorkPlatforms.options.take(6)).distinct()
    }

    val filteredEarnings = remember(state.earnings, searchQuery, dateFilter, platformFilter) {
        val cutoff = when (dateFilter) {
            DatePeriodFilter.TODAY -> FinancialCalculator.daysAgoStartMillis(0)
            DatePeriodFilter.THIS_WEEK -> FinancialCalculator.daysAgoStartMillis(6)
            DatePeriodFilter.THIS_MONTH -> FinancialCalculator.daysAgoStartMillis(29)
            DatePeriodFilter.ALL_TIME -> Long.MIN_VALUE
        }
        state.earnings.filter { item ->
            val matchesDate = item.dateMillis >= cutoff
            val matchesPlatform = platformFilter == "All" || item.platform.equals(platformFilter, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                item.platform.contains(searchQuery, ignoreCase = true) ||
                item.notes.contains(searchQuery, ignoreCase = true)
            matchesDate && matchesPlatform && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("earnings_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.copy.earnings,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Track daily payouts across platforms",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = {
                        editingEarning = null
                        showEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldIncome,
                        contentColor = OnAccentDark
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("add_earning_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Income", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Auto-Calculated Metrics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = "Daily Income",
                        value = formatInr(summary.todayEarnings),
                        subtitle = "Today",
                        icon = Icons.Rounded.Payments,
                        accent = EmeraldIncome,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Weekly Income",
                        value = formatInr(summary.weeklyEarnings),
                        subtitle = summary.weeklyIncomeTrendPercent?.let {
                            val sign = if (it >= 0) "+" else ""
                            "$sign${it.roundToInt()}% vs prior wk"
                        } ?: "Last 7 days",
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = "Monthly Income",
                        value = formatInr(summary.monthlyEarnings),
                        subtitle = "Last 30 days",
                        icon = Icons.Rounded.Payments,
                        accent = NeonViolet,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Avg Daily",
                        value = formatInr(summary.averageDailyEarnings),
                        subtitle = "${state.earnings.size} total entries",
                        icon = Icons.Rounded.Schedule,
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Search & Filters
        item {
            GlassPanel(accentColor = ElectricCyan) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search platform or shift notes...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search earnings") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("earnings_search_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DatePeriodFilter.entries) { period ->
                        FilterChip(
                            selected = dateFilter == period,
                            onClick = { dateFilter = period },
                            label = { Text(period.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCyan
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availablePlatforms) { plat ->
                        FilterChip(
                            selected = platformFilter == plat,
                            onClick = { platformFilter = plat },
                            label = { Text(plat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldIncome.copy(alpha = 0.2f),
                                selectedLabelColor = EmeraldIncome
                            )
                        )
                    }
                }
            }
        }

        // Filtered List Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Showing ${filteredEarnings.size} records",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Text(
                    text = "Subtotal: ${formatInr(filteredEarnings.sumOf { it.amount })}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldIncome
                )
            }
        }

        if (filteredEarnings.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Payments,
                    title = "No earnings match your filter",
                    description = "Record your daily shift payouts to track true take-home pay.",
                    actionLabel = "Add Income",
                    onAction = {
                        editingEarning = null
                        showEditor = true
                    }
                )
            }
        } else {
            items(filteredEarnings, key = { it.id }) { earning ->
                GlassPanel(accentColor = EmeraldIncome) {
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
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldIncome.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                    contentDescription = earning.platform,
                                    tint = EmeraldIncome,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = earning.platform,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    if (earning.workHours != null && earning.workHours > 0) {
                                        StatusPill(text = "${earning.workHours}h", color = ElectricCyan)
                                    }
                                }
                                Text(
                                    text = formatShortDate(earning.dateMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (earning.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = earning.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+${formatInr(earning.amount)}",
                                style = MonoMetricMedium,
                                color = EmeraldIncome
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        editingEarning = earning
                                        showEditor = true
                                    },
                                    modifier = Modifier.testTag("edit_earning_${earning.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit earning",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { pendingDelete = earning },
                                    modifier = Modifier.testTag("delete_earning_${earning.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Delete earning",
                                        tint = CoralExpense,
                                        modifier = Modifier.size(18.dp)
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

    if (showEditor) {
        EarningEditorDialog(
            initial = editingEarning,
            defaultPlatform = state.profile.primaryPlatform,
            onDismiss = { showEditor = false },
            onSave = { entity, isEdit ->
                onSaveEarning(entity, isEdit)
                showEditor = false
            }
        )
    }

    pendingDelete?.let { target ->
        ConfirmActionDialog(
            title = "Delete Income Record?",
            message = "Remove ${formatInr(target.amount)} from ${target.platform} (${formatShortDate(target.dateMillis)})? Dashboard & Analytics totals will update automatically.",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteEarning(target.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EarningEditorDialog(
    initial: EarningEntity?,
    defaultPlatform: String,
    onDismiss: () -> Unit,
    onSave: (EarningEntity, Boolean) -> Unit
) {
    val isEdit = initial != null
    var amountText by remember(initial) { mutableStateOf(initial?.amount?.roundToInt()?.toString() ?: "") }
    var platform by remember(initial) { mutableStateOf(initial?.platform ?: defaultPlatform.ifBlank { "Swiggy" }) }
    var workHoursText by remember(initial) { mutableStateOf(initial?.workHours?.toString() ?: "") }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var dateMillis by remember(initial) { mutableLongStateOf(initial?.dateMillis ?: System.currentTimeMillis()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepNavySurface,
        title = {
            Text(
                text = if (isEdit) "Edit Income Record" else "Add New Income",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; errorMsg = null },
                    label = { Text("Amount (₹) *") },
                    placeholder = { Text("e.g., 950") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("earning_amount_input")
                )

                Text("Platform / Work Source", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorkPlatforms.options.forEach { plat ->
                        FilterChip(
                            selected = platform == plat,
                            onClick = { platform = plat },
                            label = { Text(plat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldIncome.copy(alpha = 0.2f),
                                selectedLabelColor = EmeraldIncome
                            )
                        )
                    }
                }

                QuickDateOffsetPicker(
                    selectedMillis = dateMillis,
                    onSelectMillis = { dateMillis = it }
                )

                OutlinedTextField(
                    value = workHoursText,
                    onValueChange = { workHoursText = it; errorMsg = null },
                    label = { Text("Work Hours (Optional)") },
                    placeholder = { Text("e.g., 6.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    placeholder = { Text("Shift area, peak bonus, tips...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = CoralExpense)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedAmount = amountText.trim().toDoubleOrNull()
                    val parsedHours = if (workHoursText.isBlank()) null else workHoursText.trim().toDoubleOrNull()
                    when {
                        parsedAmount == null -> errorMsg = "Enter a valid numeric amount."
                        parsedAmount <= 0.0 -> errorMsg = "Earnings amount must be greater than ₹0 (no negative values)."
                        workHoursText.isNotBlank() && (parsedHours == null || parsedHours < 0.0 || parsedHours > 24.0) ->
                            errorMsg = "Work hours must be between 0 and 24."
                        else -> {
                            onSave(
                                EarningEntity(
                                    id = initial?.id ?: 0,
                                    amount = parsedAmount,
                                    dateMillis = dateMillis,
                                    platform = platform,
                                    workHours = parsedHours,
                                    notes = notes.trim(),
                                    createdAt = initial?.createdAt ?: System.currentTimeMillis()
                                ),
                                isEdit
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldIncome,
                    contentColor = OnAccentDark
                ),
                modifier = Modifier.testTag("save_earning_button")
            ) {
                Text(if (isEdit) "Update" else "Save Income", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
