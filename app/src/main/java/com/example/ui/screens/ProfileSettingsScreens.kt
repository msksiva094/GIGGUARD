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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.AppLanguage
import com.example.data.model.WorkCategories
import com.example.data.model.WorkPlatforms
import com.example.data.model.WorkerProfileEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.GlassPanel
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GigGuardUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: GigGuardUiState,
    onSaveProfile: (WorkerProfileEntity) -> Unit
) {
    val profile = state.profile
    var fullName by remember(profile) { mutableStateOf(profile.fullName) }
    var workCategory by remember(profile) { mutableStateOf(profile.workCategory) }
    var primaryPlatform by remember(profile) { mutableStateOf(profile.primaryPlatform) }
    var language by remember(profile) { mutableStateOf(AppLanguage.fromCode(profile.preferredLanguage)) }
    var city by remember(profile) { mutableStateOf(profile.city) }
    var savingsTarget by remember(profile) { mutableStateOf(profile.monthlySavingsTarget.roundToInt().toString()) }
    var notificationsEnabled by remember(profile) { mutableStateOf(profile.notificationsEnabled) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val initials = fullName.trim().split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("").ifBlank { "GG" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassPanel(accentColor = ElectricCyan, secondaryAccent = NeonViolet) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(ElectricCyan.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.headlineSmall,
                            color = ElectricCyan
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(fullName.ifBlank { "Gig Worker" }, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        Text("$workCategory · $primaryPlatform", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusPill(
                            text = if (state.session.isDemoMode) "Demo Profile · Local SQLite" else "Local Worker Profile",
                            color = if (state.session.isDemoMode) AmberWarning else EmeraldIncome
                        )
                    }
                }
            }
        }

        item {
            GlassPanel(accentColor = NeonViolet) {
                Text("Edit Worker Details", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; errorMsg = null },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Work Category", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorkCategories.options.forEach { cat ->
                        FilterChip(
                            selected = workCategory == cat,
                            onClick = { workCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCyan
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Text("Primary Work Platform", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorkPlatforms.options.forEach { plat ->
                        FilterChip(
                            selected = primaryPlatform == plat,
                            onClick = { primaryPlatform = plat },
                            label = { Text(plat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonViolet.copy(alpha = 0.24f),
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Text("Preferred Language (UI)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { language = lang },
                            label = { Text(lang.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldIncome.copy(alpha = 0.22f),
                                selectedLabelColor = EmeraldIncome
                            ),
                            modifier = Modifier.testTag("profile_lang_${lang.code}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City / Region (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = savingsTarget,
                    onValueChange = { savingsTarget = it; errorMsg = null },
                    label = { Text("Monthly Savings Goal (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("App Event Notifications", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Log notifications when income, expenses, savings or tickets update", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = OnAccentDark, checkedTrackColor = ElectricCyan)
                    )
                }

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = CoralExpense)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val parsedTarget = savingsTarget.trim().toDoubleOrNull()
                        when {
                            fullName.trim().length < 2 -> errorMsg = "Name must be at least 2 characters."
                            parsedTarget == null || parsedTarget < 0 -> errorMsg = "Enter a valid non-negative savings target."
                            else -> onSaveProfile(
                                profile.copy(
                                    fullName = fullName.trim(),
                                    workCategory = workCategory,
                                    primaryPlatform = primaryPlatform,
                                    preferredLanguage = language.code,
                                    city = city.trim(),
                                    monthlySavingsTarget = parsedTarget,
                                    notificationsEnabled = notificationsEnabled
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_profile_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnAccentDark),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Profile Changes", fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun SettingsScreen(
    state: GigGuardUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onResetDemoData: () -> Unit,
    onStartFresh: () -> Unit,
    onSignOut: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = state.copy.settings,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Language, local storage, demo controls & SDG 10 mission",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Language Switcher
        item {
            GlassPanel(accentColor = ElectricCyan) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Interface Language", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = state.language == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCyan
                            ),
                            modifier = Modifier.testTag("settings_lang_${lang.code}")
                        )
                    }
                }
            }
        }

        // Data Storage Transparency Card
        item {
            GlassPanel(accentColor = NeonViolet) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = NeonViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Data Persistence & Cloud Readiness", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                StatusPill(text = "LOCAL SQLITE (ROOM) · DEVICE ONLY", color = ElectricCyan)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "All earnings, expenses, savings goals, contributions, welfare bookmarks, emergency contacts, grievance tickets, and notifications are persisted locally on this device. Cloud sync (Firebase) is not active in this session; the Repository layer is architected to support Firestore sync when enabled.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Demo Mode Controls
        item {
            GlassPanel(accentColor = AmberWarning) {
                Text("Demo & Workspace Controls", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Restore Arun Kumar's complete sample dataset for live presentation or start fresh with an empty ledger.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { confirmReset = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_reset_demo_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberWarning, contentColor = OnAccentDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("RESET DEMO DATA (Arun · ₹)", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { confirmClear = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_start_fresh_button"),
                    border = BorderStroke(1.dp, CoralExpense.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = CoralExpense)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear Sample Data & Start Fresh", color = CoralExpense)
                }
            }
        }

        // Session Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Switch Account / Return to Welcome", color = ElectricCyan, fontWeight = FontWeight.SemiBold)
            }
        }

        // SDG 10 Mission Card
        item {
            GlassPanel(accentColor = EmeraldIncome) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = EmeraldIncome)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SDG 10: Reduced Inequalities", style = MaterialTheme.typography.titleMedium, color = EmeraldIncome)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "GIGGUARD – Beyond Earnings, Towards Security. Empowering food delivery partners, ride-sharing drivers, and independent freelancers with real net-income transparency, emergency preparedness, and verified social welfare access.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (confirmReset) {
        ConfirmActionDialog(
            title = "Reset Demo Data?",
            message = "This will restore Arun Kumar's original 14-day earnings, expenses, savings goals, welfare bookmarks, emergency contacts, and simulated grievance tickets.",
            confirmLabel = "RESET DEMO",
            isDestructive = false,
            onConfirm = {
                onResetDemoData()
                confirmReset = false
            },
            onDismiss = { confirmReset = false }
        )
    }

    if (confirmClear) {
        ConfirmActionDialog(
            title = "Clear All Demo Records?",
            message = "This removes all sample transactions, goals, bookmarks, and tickets so you can enter your own data from scratch.",
            confirmLabel = "Clear Data",
            isDestructive = true,
            onConfirm = {
                onStartFresh()
                confirmClear = false
            },
            onDismiss = { confirmClear = false }
        )
    }
}
