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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.DemoDataSeeder
import com.example.data.model.SavingsGoalEntity
import com.example.domain.FinancialCalculator
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCompactDate
import com.example.ui.components.formatInr
import com.example.ui.components.formatShortDate
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GigGuardUiState
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun SavingsScreen(
    state: GigGuardUiState,
    onSaveGoal: (SavingsGoalEntity, Boolean) -> Unit,
    onDeleteGoal: (Long) -> Unit,
    onAddContribution: (Long, Double, String) -> Unit
) {
    var showGoalEditor by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var contributingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var deletingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    val summary = state.financialSummary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("savings_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.copy.savings,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Build an emergency cushion step by step",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = {
                        editingGoal = null
                        showGoalEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonViolet,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("create_savings_goal_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Goal", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Combined Savings Overview Card
        item {
            GlassPanel(accentColor = NeonViolet, secondaryAccent = ElectricCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Saved Across Goals",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    StatusPill(
                        text = "${summary.savingsProgressPercent.roundToInt()}% Overall",
                        color = ElectricCyan
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatInr(summary.totalSavingsSaved),
                    style = MonoMetricLarge,
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Target: ${formatInr(summary.totalSavingsTarget)} · Remaining: ${formatInr(max(0.0, summary.totalSavingsTarget - summary.totalSavingsSaved))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (summary.savingsProgressPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = NeonViolet,
                    trackColor = SubtleBorder
                )
            }
        }

        // Goals List
        if (state.savingsGoals.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Savings,
                    title = "No savings goals yet",
                    description = "Set a realistic emergency or vehicle maintenance goal to track your weekly progress.",
                    actionLabel = "Create First Goal",
                    onAction = {
                        editingGoal = null
                        showGoalEditor = true
                    }
                )
            }
        } else {
            items(state.savingsGoals, key = { it.id }) { goal ->
                val remaining = max(0.0, goal.targetAmount - goal.savedAmount)
                val progressPct = if (goal.targetAmount > 0.0) {
                    ((goal.savedAmount / goal.targetAmount) * 100.0).coerceIn(0.0, 100.0)
                } else 0.0
                val weeklyNeeded = FinancialCalculator.calculateWeeklySavingsNeeded(goal)

                GlassPanel(accentColor = if (progressPct >= 100.0) EmeraldIncome else ElectricCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = goal.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Target Date: ${formatShortDate(goal.targetDateMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    editingGoal = goal
                                    showGoalEditor = true
                                },
                                modifier = Modifier.testTag("edit_goal_${goal.id}")
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit goal", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { deletingGoal = goal },
                                modifier = Modifier.testTag("delete_goal_${goal.id}")
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete goal", tint = CoralExpense, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GoalStat("Saved", formatInr(goal.savedAmount), EmeraldIncome)
                        GoalStat("Remaining", formatInr(remaining), CoralExpense)
                        GoalStat("Target", formatInr(goal.targetAmount), TextPrimary)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (remaining > 0) "Est. needed: ${formatInr(weeklyNeeded)} / week" else "Goal Reached!",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (remaining > 0) ElectricCyan else EmeraldIncome
                        )
                        Text(
                            text = "${progressPct.roundToInt()}%",
                            style = MonoMetricSmall,
                            color = ElectricCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (progressPct / 100.0).toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (progressPct >= 100.0) EmeraldIncome else ElectricCyan,
                        trackColor = SubtleBorder
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { contributingGoal = goal },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_contribution_${goal.id}"),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.AddCard, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Savings Contribution", color = ElectricCyan, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Contribution History
        if (state.savingsContributions.isNotEmpty()) {
            item {
                GlassPanel(accentColor = EmeraldIncome) {
                    SectionHeader(
                        title = "Contribution History",
                        subtitle = "${state.savingsContributions.size} recorded deposits"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.savingsContributions.take(10).forEach { c ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(c.goalName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        text = "${formatCompactDate(c.dateMillis)}" + if (c.note.isNotBlank()) " · ${c.note}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = "+${formatInr(c.amount)}",
                                    style = MonoMetricSmall,
                                    color = EmeraldIncome
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showGoalEditor) {
        SavingsGoalEditorDialog(
            initial = editingGoal,
            onDismiss = { showGoalEditor = false },
            onSave = { entity, isEdit ->
                onSaveGoal(entity, isEdit)
                showGoalEditor = false
            }
        )
    }

    contributingGoal?.let { goal ->
        AddContributionDialog(
            goal = goal,
            onDismiss = { contributingGoal = null },
            onConfirm = { amount, note ->
                onAddContribution(goal.id, amount, note)
                contributingGoal = null
            }
        )
    }

    deletingGoal?.let { target ->
        ConfirmActionDialog(
            title = "Delete Savings Goal?",
            message = "Delete '${target.name}' (${formatInr(target.savedAmount)} saved) and its contribution history?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteGoal(target.id)
                deletingGoal = null
            },
            onDismiss = { deletingGoal = null }
        )
    }
}

@Composable
private fun GoalStat(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(text = value, style = MonoMetricSmall, color = color)
    }
}

@Composable
private fun SavingsGoalEditorDialog(
    initial: SavingsGoalEntity?,
    onDismiss: () -> Unit,
    onSave: (SavingsGoalEntity, Boolean) -> Unit
) {
    val isEdit = initial != null
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var targetText by remember(initial) { mutableStateOf(initial?.targetAmount?.roundToInt()?.toString() ?: "") }
    var savedText by remember(initial) { mutableStateOf(initial?.savedAmount?.roundToInt()?.toString() ?: "0") }
    var horizonDays by remember(initial) { mutableIntStateOf(60) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val targetDateMillis = remember(initial, horizonDays) {
        if (isEdit && horizonDays == 60) initial!!.targetDateMillis
        else DemoDataSeeder.daysFromNowMillis(horizonDays)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepNavySurface,
        title = {
            Text(
                text = if (isEdit) "Edit Savings Goal" else "Create Savings Goal",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Goal Name *") },
                    placeholder = { Text("e.g., Emergency Savings") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_name_input")
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it; errorMsg = null },
                    label = { Text("Target Amount (₹) *") },
                    placeholder = { Text("e.g., 10000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_target_input")
                )
                OutlinedTextField(
                    value = savedText,
                    onValueChange = { savedText = it; errorMsg = null },
                    label = { Text("Current Saved Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Target Date: ${formatShortDate(targetDateMillis)}",
                    style = MonoMetricSmall,
                    color = ElectricCyan
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(30 to "1 mo", 60 to "2 mo", 90 to "3 mo", 180 to "6 mo").forEach { (days, lbl) ->
                        val selected = horizonDays == days
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) ElectricCyan.copy(alpha = 0.2f) else ElevatedCardSurface,
                            border = BorderStroke(1.dp, if (selected) ElectricCyan else SubtleBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { horizonDays = days }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) ElectricCyan else TextSecondary
                                )
                            }
                        }
                    }
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = CoralExpense)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetText.trim().toDoubleOrNull()
                    val saved = savedText.trim().toDoubleOrNull() ?: 0.0
                    when {
                        name.trim().length < 2 -> errorMsg = "Enter a goal name."
                        target == null || target <= 0 -> errorMsg = "Target amount must be greater than ₹0."
                        saved < 0 -> errorMsg = "Saved amount cannot be negative."
                        else -> {
                            onSave(
                                SavingsGoalEntity(
                                    id = initial?.id ?: 0,
                                    name = name.trim(),
                                    targetAmount = target,
                                    savedAmount = saved,
                                    targetDateMillis = targetDateMillis,
                                    createdAt = initial?.createdAt ?: System.currentTimeMillis()
                                ),
                                isEdit
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnAccentDark),
                modifier = Modifier.testTag("save_goal_button")
            ) {
                Text(if (isEdit) "Update" else "Save Goal", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun AddContributionDialog(
    goal: SavingsGoalEntity,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepNavySurface,
        title = { Text("Add to ${goal.name}", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Current: ${formatInr(goal.savedAmount)} / ${formatInr(goal.targetAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; errorMsg = null },
                    label = { Text("Contribution Amount (₹) *") },
                    placeholder = { Text("e.g., 500") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contribution_amount_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text("Weekly payout savings") },
                    singleLine = true,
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
                    val amt = amountText.trim().toDoubleOrNull()
                    if (amt == null || amt <= 0.0) {
                        errorMsg = "Enter a valid positive amount."
                    } else {
                        onConfirm(amt, note)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldIncome, contentColor = OnAccentDark),
                modifier = Modifier.testTag("confirm_contribution_button")
            ) {
                Text("Record Savings", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
