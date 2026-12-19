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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.example.data.model.GrievanceTicketEntity
import com.example.data.model.TicketCategory
import com.example.data.model.TicketStatus
import com.example.data.model.WorkPlatforms
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassPanel
import com.example.ui.components.QuickDateOffsetPicker
import com.example.ui.components.StatusPill
import com.example.ui.components.formatDateTime
import com.example.ui.components.formatShortDate
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SubtleMagenta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GigGuardUiState

@Composable
fun GrievanceScreen(
    state: GigGuardUiState,
    openNewTicketImmediately: Boolean = false,
    onConsumeNewTicketTrigger: () -> Unit = {},
    onCreateTicket: (TicketCategory, String, Long, String, String) -> Unit,
    onUpdateTicketStatus: (GrievanceTicketEntity, TicketStatus) -> Unit,
    onDeleteTicket: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<TicketStatus?>(null) }
    var showCreateDialog by remember(openNewTicketImmediately) { mutableStateOf(openNewTicketImmediately) }
    var selectedTicket by remember { mutableStateOf<GrievanceTicketEntity?>(null) }
    var deletingTicket by remember { mutableStateOf<GrievanceTicketEntity?>(null) }

    if (openNewTicketImmediately) {
        onConsumeNewTicketTrigger()
    }

    // Keep selectedTicket synchronized with live list updates
    val liveSelectedTicket = selectedTicket?.let { sel ->
        state.grievanceTickets.firstOrNull { it.ticketId == sel.ticketId }
    }

    val filteredTickets = remember(state.grievanceTickets, searchQuery, statusFilter) {
        state.grievanceTickets.filter { t ->
            val st = TicketStatus.fromName(t.status)
            val cat = TicketCategory.fromName(t.category)
            val matchesStatus = statusFilter == null || st == statusFilter
            val matchesSearch = searchQuery.isBlank() ||
                t.ticketId.contains(searchQuery, ignoreCase = true) ||
                t.platform.contains(searchQuery, ignoreCase = true) ||
                cat.label.contains(searchQuery, ignoreCase = true) ||
                t.description.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("grievance_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.copy.grievance,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Organize payment, account & safety dispute logs",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SubtleMagenta,
                        contentColor = OnAccentDark
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("create_ticket_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Ticket", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Honest Local / Demo Ticket Disclosure
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AmberWarning.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (state.session.isDemoMode)
                            "Simulated Demo Mode Tickets — Stored locally on your device for documentation & demo workflow. Tickets are not transmitted to work platforms or government agencies."
                        else
                            "Personal Local Grievance Log — Stored on device to help you track evidence & reference numbers. Submit official escalations directly via your platform or labour portal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Search & Status Filter
        item {
            GlassPanel(accentColor = SubtleMagenta) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search ticket ID, platform, or issue...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search tickets") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grievance_search_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { statusFilter = null },
                            label = { Text("All (${state.grievanceTickets.size})") }
                        )
                    }
                    items(TicketStatus.entries) { st ->
                        val color = ticketStatusColor(st)
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = if (statusFilter == st) null else st },
                            label = { Text(st.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.22f),
                                selectedLabelColor = color
                            )
                        )
                    }
                }
            }
        }

        if (filteredTickets.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.SupportAgent,
                    title = "No grievance tickets found",
                    description = "Create a structured ticket with incident dates and reference numbers to keep your dispute records organized.",
                    actionLabel = "Create Support Ticket",
                    onAction = { showCreateDialog = true }
                )
            }
        } else {
            items(filteredTickets, key = { it.ticketId }) { ticket ->
                val cat = TicketCategory.fromName(ticket.category)
                val status = TicketStatus.fromName(ticket.status)
                val stColor = ticketStatusColor(status)

                GlassPanel(
                    accentColor = stColor,
                    onClick = { selectedTicket = ticket },
                    modifier = Modifier.testTag("ticket_card_${ticket.ticketId}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = ticket.ticketId,
                                style = MonoMetricSmall,
                                color = ElectricCyan
                            )
                            if (ticket.isSimulated) {
                                StatusPill(text = "Simulated", color = AmberWarning)
                            }
                        }
                        StatusPill(text = status.label, color = stColor)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${cat.label} · ${ticket.platform}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ticket.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Incident: ${formatShortDate(ticket.incidentDateMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Tap for timeline →",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showCreateDialog) {
        CreateTicketDialog(
            defaultPlatform = state.profile.primaryPlatform,
            onDismiss = { showCreateDialog = false },
            onCreate = { cat, plat, incDate, desc, ref ->
                onCreateTicket(cat, plat, incDate, desc, ref)
                showCreateDialog = false
            }
        )
    }

    liveSelectedTicket?.let { ticket ->
        TicketDetailDialog(
            ticket = ticket,
            isDemoMode = state.session.isDemoMode,
            onUpdateStatus = { newStatus -> onUpdateTicketStatus(ticket, newStatus) },
            onRequestDelete = {
                selectedTicket = null
                deletingTicket = ticket
            },
            onDismiss = { selectedTicket = null }
        )
    }

    deletingTicket?.let { target ->
        ConfirmActionDialog(
            title = "Delete Ticket ${target.ticketId}?",
            message = "Permanently remove this support ticket record from your local log?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteTicket(target.ticketId)
                deletingTicket = null
            },
            onDismiss = { deletingTicket = null }
        )
    }
}

private fun ticketStatusColor(status: TicketStatus) = when (status) {
    TicketStatus.SUBMITTED -> SkyInfo
    TicketStatus.UNDER_REVIEW -> AmberWarning
    TicketStatus.RESOLVED -> EmeraldIncome
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateTicketDialog(
    defaultPlatform: String,
    onDismiss: () -> Unit,
    onCreate: (TicketCategory, String, Long, String, String) -> Unit
) {
    var category by remember { mutableStateOf(TicketCategory.PAYMENT_DELAY) }
    var platform by remember { mutableStateOf(defaultPlatform.ifBlank { "Swiggy" }) }
    var incidentDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var description by remember { mutableStateOf("") }
    var referenceNumber by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepNavySurface,
        title = { Text("Create Support Ticket", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Complaint Category", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TicketCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SubtleMagenta.copy(alpha = 0.22f),
                                selectedLabelColor = SubtleMagenta
                            )
                        )
                    }
                }

                Text("Work Platform", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorkPlatforms.options.take(8).forEach { plat ->
                        FilterChip(
                            selected = platform == plat,
                            onClick = { platform = plat },
                            label = { Text(plat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCyan
                            )
                        )
                    }
                }

                QuickDateOffsetPicker(
                    selectedMillis = incidentDateMillis,
                    onSelectMillis = { incidentDateMillis = it }
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMsg = null },
                    label = { Text("Issue Description *") },
                    placeholder = { Text("Explain what happened, amount affected, shift time...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ticket_description_input")
                )

                OutlinedTextField(
                    value = referenceNumber,
                    onValueChange = { referenceNumber = it },
                    label = { Text("Reference / Order ID (Optional)") },
                    placeholder = { Text("e.g., ORD-88120") },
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
                    if (description.trim().length < 10) {
                        errorMsg = "Please provide at least 10 characters describing the issue."
                    } else {
                        onCreate(category, platform, incidentDateMillis, description, referenceNumber)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SubtleMagenta, contentColor = OnAccentDark),
                modifier = Modifier.testTag("submit_ticket_button")
            ) {
                Text("Create Ticket", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun TicketDetailDialog(
    ticket: GrievanceTicketEntity,
    isDemoMode: Boolean,
    onUpdateStatus: (TicketStatus) -> Unit,
    onRequestDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val currentStatus = TicketStatus.fromName(ticket.status)
    val category = TicketCategory.fromName(ticket.category)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepNavySurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(ticket.ticketId, style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                if (ticket.isSimulated) {
                    StatusPill(text = "Simulated", color = AmberWarning)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("${category.label} · ${ticket.platform}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(ticket.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Incident: ${formatShortDate(ticket.incidentDateMillis)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    if (ticket.referenceNumber.isNotBlank()) {
                        Text("Ref: ${ticket.referenceNumber}", style = MonoMetricSmall, color = ElectricCyan)
                    }
                }

                HorizontalDivider(color = SubtleBorder)

                // Status Timeline
                Text("Status Timeline", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TicketStatus.entries.forEach { step ->
                        val reached = currentStatus.stepIndex >= step.stepIndex
                        val isCurrent = currentStatus == step
                        val tint = if (reached) ticketStatusColor(step) else TextSecondary.copy(alpha = 0.5f)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(tint.copy(alpha = if (reached) 0.18f else 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (reached) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = step.label + if (isCurrent) " (Current)" else "",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (reached) TextPrimary else TextSecondary
                                )
                                if (step == TicketStatus.SUBMITTED) {
                                    Text("Logged ${formatDateTime(ticket.createdAt)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                } else if (isCurrent) {
                                    Text("Updated ${formatDateTime(ticket.updatedAt)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = SubtleBorder)

                Text(
                    text = if (isDemoMode) "Update Simulated Status (Demo Mode)" else "Update Local Tracking Status",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberWarning
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TicketStatus.entries.forEach { st ->
                        val selected = currentStatus == st
                        val color = ticketStatusColor(st)
                        OutlinedButton(
                            onClick = { onUpdateStatus(st) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("set_status_${st.name.lowercase()}"),
                            border = BorderStroke(1.dp, if (selected) color else SubtleBorder),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = st.label.replace(" ", "\n"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) color else TextSecondary
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onRequestDelete,
                    border = BorderStroke(1.dp, CoralExpense.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_ticket_button")
                ) {
                    Icon(Icons.Outlined.Delete, contentDescription = null, tint = CoralExpense, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete Ticket", color = CoralExpense)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = ElectricCyan) }
        }
    )
}
