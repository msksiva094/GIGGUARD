package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.WorkCategories
import com.example.data.model.WorkPlatforms
import com.example.data.model.WorkerProfileEntity
import com.example.ui.components.GlassPanel
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    onEnterDemoMode: () -> Unit,
    onSignInDemo: (String) -> Unit,
    onCreateAccount: (WorkerProfileEntity, Boolean) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Welcome/Demo, 1 = Sign In, 2 = Create Account

    // Demo Login state
    var loginId by remember { mutableStateOf("arun.demo@gigguard.local") }
    var loginPass by remember { mutableStateOf("demo2026") }
    var loginError by remember { mutableStateOf<String?>(null) }

    // Worker Onboarding / Create Account state
    var fullName by remember { mutableStateOf("") }
    var workCategory by remember { mutableStateOf(WorkCategories.options.first()) }
    var primaryPlatform by remember { mutableStateOf(WorkPlatforms.options.first()) }
    var language by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var city by remember { mutableStateOf("") }
    var savingsTargetText by remember { mutableStateOf("10000") }
    var includeDemoData by remember { mutableStateOf(true) }
    var registerError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Futuristic Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gigguard_hero),
                    contentDescription = "GigGuard futuristic financial shield banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.92f),
                                    ObsidianBg.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_gigguard_logo),
                            contentDescription = "GigGuard Logo",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        StatusPill(text = "SDG 10 · REDUCED INEQUALITIES", color = ElectricCyan)
                    }
                    Column {
                        Text(
                            text = "GIGGUARD",
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Beyond Earnings, Towards Security.",
                            style = MaterialTheme.typography.titleMedium,
                            color = ElectricCyan
                        )
                    }
                }
            }

            // Transparent Storage & Auth Disclosure
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GlassPanelSurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = "Local Storage",
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Demo Authentication · Data persists locally on this device via Room SQLite (Cloud-ready repository architecture).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Mode Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = GlassPanelSurface,
                contentColor = ElectricCyan,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Demo Access") },
                    modifier = Modifier.testTag("auth_tab_demo")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Sign In") },
                    modifier = Modifier.testTag("auth_tab_signin")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Worker Setup") },
                    modifier = Modifier.testTag("auth_tab_register")
                )
            }

            when (selectedTab) {
                0 -> {
                    GlassPanel(accentColor = ElectricCyan, secondaryAccent = NeonViolet) {
                        StatusPill(text = "PRESENTATION DEMO MODE", color = AmberWarning)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Explore with Sample Gig Worker Data",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Launch instantly as Arun Kumar (Delivery Partner · Chennai · ₹) with realistic 14-day earnings, fuel & maintenance expenses, savings goals, welfare bookmarks, and sample support tickets.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onEnterDemoMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("enter_demo_mode_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = OnAccentDark
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Launch Demo Mode (Arun · ₹)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { selectedTab = 2 },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("setup_custom_profile_button"),
                            border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = NeonViolet)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Create Custom Worker Profile", color = TextPrimary)
                        }
                    }

                    // Key Value Pillars
                    GlassPanel(accentColor = NeonViolet) {
                        Text(
                            text = "Built for Financial Dignity",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FeatureBullet("Real Take-Home Clarity: Net Earnings = Gross Income − Work Expenses")
                        FeatureBullet("Live Interactive Charts & Data-Backed Financial Insights")
                        FeatureBullet("Verified Government Welfare Navigator & Emergency Safety Center")
                        FeatureBullet("Organized Grievance Ticket Tracker & English / தமிழ் UI")
                    }
                }

                1 -> {
                    GlassPanel(accentColor = ElectricCyan) {
                        StatusPill(text = "DEMO LOCAL AUTHENTICATION", color = AmberWarning)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Sign In to Local Profile",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = loginId,
                            onValueChange = { loginId = it; loginError = null },
                            label = { Text("Email or Phone") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_identifier_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = loginPass,
                            onValueChange = { loginPass = it; loginError = null },
                            label = { Text("Passcode (Demo)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_passcode_input")
                        )
                        if (loginError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(loginError!!, style = MaterialTheme.typography.bodySmall, color = CoralExpense)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (loginId.isBlank()) {
                                    loginError = "Please enter an email or phone number."
                                } else if (loginPass.length < 4) {
                                    loginError = "Passcode must be at least 4 characters."
                                } else {
                                    onSignInDemo(loginId)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("login_submit_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = OnAccentDark
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign In (Demo Auth)", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                2 -> {
                    GlassPanel(accentColor = NeonViolet) {
                        Text(
                            text = "Worker Profile Setup",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Customize your GigGuard financial safety workspace.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; registerError = null },
                            label = { Text("Full Name *") },
                            placeholder = { Text("e.g., Arun Kumar") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Work Category", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                        Text("Primary Platform", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WorkPlatforms.options.take(6).forEach { plat ->
                                FilterChip(
                                    selected = primaryPlatform == plat,
                                    onClick = { primaryPlatform = plat },
                                    label = { Text(plat) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonViolet.copy(alpha = 0.22f),
                                        selectedLabelColor = TextPrimary
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Preferred Language", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = language == lang,
                                    onClick = { language = lang },
                                    label = { Text(lang.displayName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = ElectricCyan
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("Location / City (Optional)") },
                            placeholder = { Text("e.g., Chennai, Bengaluru") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = savingsTargetText,
                            onValueChange = { savingsTargetText = it; registerError = null },
                            label = { Text("Monthly Savings Target (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { includeDemoData = !includeDemoData }
                        ) {
                            Checkbox(
                                checked = includeDemoData,
                                onCheckedChange = { includeDemoData = it },
                                colors = CheckboxDefaults.colors(checkedColor = ElectricCyan)
                            )
                            Text(
                                text = "Pre-load realistic Demo Sample Data for exploration",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (registerError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(registerError!!, style = MaterialTheme.typography.bodySmall, color = CoralExpense)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                val trimmedName = fullName.trim()
                                val target = savingsTargetText.toDoubleOrNull()
                                when {
                                    trimmedName.length < 2 -> registerError = "Please enter your name (at least 2 characters)."
                                    target == null || target < 0 -> registerError = "Enter a valid non-negative savings target."
                                    else -> {
                                        onCreateAccount(
                                            WorkerProfileEntity(
                                                id = 1,
                                                fullName = trimmedName,
                                                workCategory = workCategory,
                                                preferredLanguage = language.code,
                                                city = city.trim(),
                                                primaryPlatform = primaryPlatform,
                                                monthlySavingsTarget = target,
                                                emailOrPhone = "${trimmedName.lowercase().replace(" ", ".")}@gigguard.local"
                                            ),
                                            includeDemoData
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("create_profile_submit_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = OnAccentDark
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Create Local Profile & Continue", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FeatureBullet(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(EmeraldIncome)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
