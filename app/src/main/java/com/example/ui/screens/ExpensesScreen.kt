package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.domain.FinancialCalculator
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ExpenseOnlyBarChart
import com.example.ui.components.GlassPanel
import com.example.ui.components.QuickDateOffsetPicker
import com.example.ui.components.SectionHeader
import com.example.ui.components.expenseCategoryColor
import com.example.ui.components.expenseCategoryIcon
import com.example.ui.components.formatInr
import com.example.ui.components.formatShortDate
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GigGuardUiState
import kotlin.math.roundToInt

@Composable
fun ExpensesScreen(
    state: GigGuardUiState,
    openAddImmediately: Boolean = false,
    onConsumeAddTrigger: () -> Unit = {},
    onSaveExpense: (ExpenseEntity, Boolean) -> Unit,
    onDeleteExpense: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var dateFilter by remember { mutableStateOf(DatePeriodFilter.ALL_TIME) }
    var selectedCategory by remember { mutableStateOf<ExpenseCategory?>(null) }

    var showEditor by remember(openAddImmediately) { mutableStateOf(openAddImmediately) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<ExpenseEntity?>(null) }

    if (openAddImmediately) {
        onConsumeAddTrigger()
    }

    val summary = state.financialSummary
    val filteredExpenses = remember(state.expenses, searchQuery, dateFilter, selectedCategory) {
        val cutoff = when (dateFilter) {
            DatePeriodFilter.TODAY -> FinancialCalculator.daysAgoStartMillis(0)
            DatePeriodFilter.THIS_WEEK -> FinancialCalculator.daysAgoStartMillis(6)
            DatePeriodFilter.THIS_MONTH -> FinancialCalculator.daysAgoStartMillis(29)
            DatePeriodFilter.ALL_TIME -> Long.MIN_VALUE
        }
        state.expenses.filter { exp ->
            val cat = ExpenseCategory.fromName(exp.category)
            val matchesDate = exp.dateMillis >= cutoff
            val matchesCat = selectedCategory == null || cat == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                cat.label.contains(searchQuery, ignoreCase = true) ||
                exp.notes.contains(searchQuery, ignoreCase = true)
            matchesDate && matchesCat && matchesSearch
        }
    }

    val totalRecordedExpenses = state.expenses.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("expenses_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.copy.expenses,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Fuel, vehicle upkeep, data & shift costs",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = {
                        editingExpense = null
                        showEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralExpense,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("add_expense_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Expense", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Total Expenses Hero + Expense Chart
        item {
            GlassPanel(accentColor = CoralExpense) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Recorded Expenses",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatInr(totalRecordedExpenses),
                            style = MonoMetricLarge,
                            color = CoralExpense
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "This Month",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = formatInr(summary.monthlyExpenses),
                            style = MonoMetricSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Avg ${formatInr(summary.averageDailyExpenses)}/day",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "7-Day Expense Trend",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                ExpenseOnlyBarChart(points = summary.last7DaysPoints)
            }
        }

        // Category-Based Breakdown
        if (summary.categoryBreakdown.isNotEmpty()) {
            item {
                GlassPanel(accentColor = ElectricCyan) {
                    SectionHeader(
                        title = "Category Breakdown",
                        subtitle = "Share of recorded work expenses"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        summary.categoryBreakdown.forEach { item ->
                            val color = expenseCategoryColor(item.category)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = expenseCategoryIcon(item.category),
                                            contentDescription = null,
                                            tint = color,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.category.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                    }
                                    Text(
                                        text = "${formatInr(item.amount)} (${item.percentage.roundToInt()}%)",
                                        style = MonoMetricSmall,
                                        color = color
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { (item.percentage / 100.0).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = color,
                                    trackColor = SubtleBorder
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search & Filter Panel
        item {
            GlassPanel(accentColor = CoralExpense) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search expenses or notes...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search expenses") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expenses_search_input")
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
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All Categories") }
                        )
                    }
                    items(ExpenseCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = expenseCategoryColor(cat).copy(alpha = 0.22f),
                                selectedLabelColor = expenseCategoryColor(cat)
                            )
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Showing ${filteredExpenses.size} expenses",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Text(
                    text = "Filtered Total: ${formatInr(filteredExpenses.sumOf { it.amount })}",
                    style = MaterialTheme.typography.labelLarge,
                    color = CoralExpense
                )
            }
        }

        if (filteredExpenses.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "No expenses found",
                    description = "Log fuel, maintenance, mobile data, and food costs to know your real net pay.",
                    actionLabel = "Add Expense",
                    onAction = {
                        editingExpense = null
                        showEditor = true
                    }
                )
            }
        } else {
            items(filteredExpenses, key = { it.id }) { expense ->
                val cat = ExpenseCategory.fromName(expense.category)
                val color = expenseCategoryColor(cat)
                GlassPanel(accentColor = color) {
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
                                    .background(color.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = expenseCategoryIcon(cat),
                                    contentDescription = cat.label,
                                    tint = color,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = formatShortDate(expense.dateMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (expense.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = expense.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "-${formatInr(expense.amount)}",
                                style = MonoMetricMedium,
                                color = CoralExpense
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        editingExpense = expense
                                        showEditor = true
                                    },
                                    modifier = Modifier.testTag("edit_expense_${expense.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit expense",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { pendingDelete = expense },
                                    modifier = Modifier.testTag("delete_expense_${expense.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Delete expense",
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
        ExpenseEditorDialog(
            initial = editingExpense,
            onDismiss = { showEditor = false },
            onSave = { entity, isEdit ->
                onSaveExpense(entity, isEdit)
                showEditor = false
            }
        )
    }

    pendingDelete?.let { target ->
        val cat = ExpenseCategory.fromName(target.category)
        ConfirmActionDialog(
            title = "Delete Expense Record?",
            message = "Remove ${formatInr(target.amount)} (${cat.label}) on ${formatShortDate(target.dateMillis)}? Net earnings and expense charts will recalculate immediately.",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteExpense(target.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpenseEditorDialog(
    initial: ExpenseEntity?,
    onDismiss: () -> Unit,
    onSave: (ExpenseEntity, Boolean) -> Unit
) {
    val isEdit = initial != null
    var amountText by remember(initial) { mutableStateOf(initial?.amount?.roundToInt()?.toString() ?: "") }
    var category by remember(initial) { mutableStateOf(initial?.let { ExpenseCategory.fromName(it.category) } ?: ExpenseCategory.FUEL) }
    var dateMillis by remember(initial) { mutableLongStateOf(initial?.dateMillis ?: System.currentTimeMillis()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepNavySurface,
        title = {
            Text(
                text = if (isEdit) "Edit Expense" else "Record Work Expense",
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
                    placeholder = { Text("e.g., 320") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_amount_input")
                )

                Text("Expense Category", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExpenseCategory.entries.forEach { cat ->
                        val color = expenseCategoryColor(cat)
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.22f),
                                selectedLabelColor = color
                            )
                        )
                    }
                }

                QuickDateOffsetPicker(
                    selectedMillis = dateMillis,
                    onSelectMillis = { dateMillis = it }
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    placeholder = { Text("Petrol refill, oil change, data pack...") },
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
                    val parsed = amountText.trim().toDoubleOrNull()
                    when {
                        parsed == null -> errorMsg = "Enter a valid numeric amount."
                        parsed <= 0.0 -> errorMsg = "Expense amount must be greater than ₹0."
                        else -> {
                            onSave(
                                ExpenseEntity(
                                    id = initial?.id ?: 0,
                                    amount = parsed,
                                    category = category.name,
                                    dateMillis = dateMillis,
                                    notes = notes.trim(),
                                    createdAt = initial?.createdAt ?: System.currentTimeMillis()
                                ),
                                isEdit
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralExpense,
                    contentColor = TextPrimary
                ),
                modifier = Modifier.testTag("save_expense_button")
            ) {
                Text(if (isEdit) "Update" else "Save Expense", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
