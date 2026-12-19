package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DevicesOther
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.ExpenseCategory
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CatEquipmentColor
import com.example.ui.theme.CatFoodColor
import com.example.ui.theme.CatFuelColor
import com.example.ui.theme.CatInsuranceColor
import com.example.ui.theme.CatMaintenanceColor
import com.example.ui.theme.CatMobileDataColor
import com.example.ui.theme.CatOtherColor
import com.example.ui.theme.CatParkingColor
import com.example.ui.theme.CatRepairColor
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

fun formatInr(amount: Double, showSign: Boolean = false): String {
    val nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
    nf.maximumFractionDigits = 0
    val absVal = nf.format(abs(amount).roundToInt())
    return when {
        amount < 0 -> "-₹$absVal"
        showSign && amount > 0 -> "+₹$absVal"
        else -> "₹$absVal"
    }
}

fun formatShortDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))

fun formatCompactDate(millis: Long): String =
    SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(millis))

fun formatDateTime(millis: Long): String =
    SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))

fun expenseCategoryIcon(category: ExpenseCategory): ImageVector = when (category) {
    ExpenseCategory.FUEL -> Icons.Outlined.LocalGasStation
    ExpenseCategory.VEHICLE_MAINTENANCE -> Icons.Outlined.Build
    ExpenseCategory.MOBILE_DATA -> Icons.Outlined.Smartphone
    ExpenseCategory.FOOD -> Icons.Outlined.Restaurant
    ExpenseCategory.INSURANCE -> Icons.Outlined.HealthAndSafety
    ExpenseCategory.EQUIPMENT -> Icons.Outlined.DevicesOther
    ExpenseCategory.PARKING -> Icons.Outlined.LocalParking
    ExpenseCategory.REPAIR -> Icons.Outlined.Handyman
    ExpenseCategory.OTHER -> Icons.Outlined.MoreHoriz
}

fun expenseCategoryColor(category: ExpenseCategory): Color = when (category) {
    ExpenseCategory.FUEL -> CatFuelColor
    ExpenseCategory.VEHICLE_MAINTENANCE -> CatMaintenanceColor
    ExpenseCategory.MOBILE_DATA -> CatMobileDataColor
    ExpenseCategory.FOOD -> CatFoodColor
    ExpenseCategory.INSURANCE -> CatInsuranceColor
    ExpenseCategory.EQUIPMENT -> CatEquipmentColor
    ExpenseCategory.PARKING -> CatParkingColor
    ExpenseCategory.REPAIR -> CatRepairColor
    ExpenseCategory.OTHER -> CatOtherColor
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    accentColor: Color = ElectricCyan,
    secondaryAccent: Color = NeonViolet,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            accentColor.copy(alpha = 0.32f),
            SubtleBorder.copy(alpha = 0.55f),
            secondaryAccent.copy(alpha = 0.24f)
        )
    )
    val surfaceBrush = Brush.verticalGradient(
        colors = listOf(
            ElevatedCardSurface.copy(alpha = 0.88f),
            GlassPanelSurface.copy(alpha = 0.94f)
        )
    )

    val baseModifier = modifier
        .clip(shape)
        .background(surfaceBrush)
        .border(width = 1.dp, brush = borderBrush, shape = shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Column(
        modifier = baseModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricCyan
                )
            }
        }
    }
}

@Composable
fun MetricTile(
    label: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    GlassPanel(
        modifier = modifier,
        accentColor = accent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MonoMetricMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = accent.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DemoAndStorageBanner(
    isDemoMode: Boolean,
    demoText: String,
    resetLabel: String,
    onResetDemoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isDemoMode) AmberWarning.copy(alpha = 0.11f) else ElectricCyan.copy(alpha = 0.09f),
        border = BorderStroke(
            1.dp,
            if (isDemoMode) AmberWarning.copy(alpha = 0.35f) else ElectricCyan.copy(alpha = 0.30f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isDemoMode) Icons.Rounded.VerifiedUser else Icons.Rounded.Storage,
                    contentDescription = "Storage and demo mode indicator",
                    tint = if (isDemoMode) AmberWarning else ElectricCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isDemoMode) demoText else "Personal Local Workspace",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isDemoMode) AmberWarning else ElectricCyan
                    )
                    Text(
                        text = "Stored locally on device · Cloud-ready architecture",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            if (isDemoMode) {
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onResetDemoClick,
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarning),
                    modifier = Modifier.testTag("reset_demo_banner_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = resetLabel,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = resetLabel, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    GlassPanel(modifier = modifier.fillMaxWidth(), accentColor = NeonViolet) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(NeonViolet.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = ElectricCyan,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = OnAccentDark
                    )
                ) {
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepNavySurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) CoralExpense else ElectricCyan,
                    contentColor = if (isDestructive) TextPrimary else OnAccentDark
                ),
                modifier = Modifier.testTag("confirm_dialog_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun QuickDateOffsetPicker(
    selectedMillis: Long,
    onSelectMillis: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        "Today" to com.example.data.local.DemoDataSeeder.daysAgoMillis(0),
        "Yesterday" to com.example.data.local.DemoDataSeeder.daysAgoMillis(1),
        "2d ago" to com.example.data.local.DemoDataSeeder.daysAgoMillis(2),
        "5d ago" to com.example.data.local.DemoDataSeeder.daysAgoMillis(5)
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Date: ${formatShortDate(selectedMillis)}",
            style = MonoMetricSmall,
            color = ElectricCyan
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (label, millis) ->
                val isSelected = com.example.domain.FinancialCalculator.startOfDayMillis(selectedMillis) ==
                    com.example.domain.FinancialCalculator.startOfDayMillis(millis)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) ElectricCyan.copy(alpha = 0.2f) else ElevatedCardSurface,
                    border = BorderStroke(1.dp, if (isSelected) ElectricCyan else SubtleBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectMillis(millis) }
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) ElectricCyan else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
