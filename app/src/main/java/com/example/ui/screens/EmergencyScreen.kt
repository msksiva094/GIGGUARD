package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContactEmergency
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.EmergencyCatalog
import com.example.data.model.EmergencyContactEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarning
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

@Composable
fun EmergencyScreen(
    state: GigGuardUiState,
    onSaveContact: (EmergencyContactEntity, Boolean) -> Unit,
    onDeleteContact: (Long) -> Unit,
    onOpenAccidentWelfare: () -> Unit
) {
    val context = LocalContext.current
    var expandedGuidanceId by remember { mutableStateOf<String?>(EmergencyCatalog.guidanceItems.first().id) }
    var showContactEditor by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<EmergencyContactEntity?>(null) }
    var deletingContact by remember { mutableStateOf<EmergencyContactEntity?>(null) }

    fun dialNumber(number: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${number.trim()}"))
            context.startActivity(intent)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("emergency_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = state.copy.emergency,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Verified emergency helplines, safety guidance & personal SOS contacts",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Mandatory Non-Dispatch Disclaimer Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CoralExpense.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, CoralExpense.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = "Emergency Disclaimer",
                        tint = CoralExpense,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Informational Guidance Only — No Automatic Dispatch",
                            style = MaterialTheme.typography.titleSmall,
                            color = CoralExpense
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "GigGuard does not dispatch ambulances, police, or emergency responders. Tapping 'Open Dialer' opens your phone's dialer so you can place an actual call directly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Verified National Helplines
        item {
            SectionHeader(
                title = "Verified Official Helplines (India)",
                subtitle = "Direct public emergency services"
            )
        }

        items(EmergencyCatalog.helplines, key = { it.id }) { helpline ->
            GlassPanel(accentColor = CoralExpense, secondaryAccent = AmberWarning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(text = helpline.scope, color = AmberWarning)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = helpline.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = helpline.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = helpline.number,
                            style = MonoMetricMedium,
                            color = CoralExpense
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { dialNumber(helpline.number) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoralExpense,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("dial_helpline_${helpline.number}")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Dialer", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Personal Emergency Contacts Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Personal Emergency Contacts",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Saved locally for quick one-tap dialing",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = {
                        editingContact = null
                        showContactEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = OnAccentDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_emergency_contact_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (state.emergencyContacts.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.ContactEmergency,
                    title = "No personal emergency contacts saved",
                    description = "Add a trusted family member or friend for immediate access on duty.",
                    actionLabel = "Add Contact",
                    onAction = {
                        editingContact = null
                        showContactEditor = true
                    }
                )
            }
        } else {
            items(state.emergencyContacts, key = { it.id }) { contact ->
                GlassPanel(accentColor = ElectricCyan) {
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(ElectricCyan.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.ContactEmergency, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(contact.relation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(contact.phoneNumber, style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { dialNumber(contact.phoneNumber) },
                                modifier = Modifier.testTag("dial_contact_${contact.id}")
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = "Open dialer for ${contact.name}", tint = EmeraldIncome)
                            }
                            IconButton(
                                onClick = {
                                    editingContact = contact
                                    showContactEditor = true
                                }
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit contact", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { deletingContact = contact }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete contact", tint = CoralExpense, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Safety & Accident Guidance Cards
        item {
            SectionHeader(
                title = "Worker Safety & Accident Guidance",
                subtitle = "Step-by-step preparedness information"
            )
        }

        items(EmergencyCatalog.guidanceItems, key = { it.id }) { item ->
            val expanded = expandedGuidanceId == item.id
            GlassPanel(
                accentColor = NeonViolet,
                onClick = { expandedGuidanceId = if (expanded) null else item.id }
            ) {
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
                            imageVector = if (item.category.contains("Medical")) Icons.Rounded.LocalHospital else Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(item.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
                AnimatedVisibility(visible = expanded) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item.steps.forEachIndexed { idx, step ->
                            Text(
                                text = "${idx + 1}. $step",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Link to Accident Assistance Welfare Resources
        item {
            OutlinedButton(
                onClick = onOpenAccidentWelfare,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_accident_welfare_button"),
                border = BorderStroke(1.dp, EmeraldIncome.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = EmeraldIncome)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Explore Accident & Health Welfare Schemes", color = EmeraldIncome, fontWeight = FontWeight.SemiBold)
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showContactEditor) {
        EmergencyContactEditorDialog(
            initial = editingContact,
            onDismiss = { showContactEditor = false },
            onSave = { contact, isEdit ->
                onSaveContact(contact, isEdit)
                showContactEditor = false
            }
        )
    }

    deletingContact?.let { target ->
        ConfirmActionDialog(
            title = "Remove Emergency Contact?",
            message = "Delete ${target.name} (${target.phoneNumber}) from your emergency contacts?",
            confirmLabel = "Remove",
            onConfirm = {
                onDeleteContact(target.id)
                deletingContact = null
            },
            onDismiss = { deletingContact = null }
        )
    }
}

@Composable
private fun EmergencyContactEditorDialog(
    initial: EmergencyContactEntity?,
    onDismiss: () -> Unit,
    onSave: (EmergencyContactEntity, Boolean) -> Unit
) {
    val isEdit = initial != null
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var relation by remember(initial) { mutableStateOf(initial?.relation ?: "") }
    var phone by remember(initial) { mutableStateOf(initial?.phoneNumber ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepNavySurface,
        title = { Text(if (isEdit) "Edit Emergency Contact" else "Add Emergency Contact", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Contact Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it; errorMsg = null },
                    label = { Text("Relationship *") },
                    placeholder = { Text("Brother, Spouse, Friend...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; errorMsg = null },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("+91 98XXXXXXXX") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                    val digits = phone.filter { it.isDigit() }
                    when {
                        name.trim().length < 2 -> errorMsg = "Enter a valid contact name."
                        relation.trim().isBlank() -> errorMsg = "Enter relationship."
                        digits.length < 7 -> errorMsg = "Enter a valid phone number."
                        else -> onSave(
                            EmergencyContactEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                relation = relation.trim(),
                                phoneNumber = phone.trim(),
                                isSample = false
                            ),
                            isEdit
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnAccentDark)
            ) {
                Text(if (isEdit) "Update" else "Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
