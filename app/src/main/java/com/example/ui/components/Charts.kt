package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.CategoryBreakdownItem
import com.example.domain.DailyChartPoint
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun EarningsVsExpensesBarChart(
    points: List<DailyChartPoint>,
    modifier: Modifier = Modifier
) {
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(points) { played = true }
    val animProgress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "bar_anim"
    )

    val maxVal = max(
        100.0,
        points.maxOfOrNull { max(it.earnings, it.expenses) } ?: 100.0
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendDot("Earnings", ElectricCyan)
            ChartLegendDot("Expenses", CoralExpense)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val w = size.width
            val h = size.height
            val gridLines = 3
            for (i in 0..gridLines) {
                val y = h * (i.toFloat() / gridLines)
                drawLine(
                    color = SubtleBorder.copy(alpha = 0.35f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val groupWidth = w / points.size
            val barWidth = (groupWidth * 0.28f).coerceAtMost(14.dp.toPx())
            val gap = 4.dp.toPx()

            points.forEachIndexed { idx, pt ->
                val cx = groupWidth * idx + groupWidth / 2f
                val earnH = ((pt.earnings / maxVal).toFloat() * (h - 8.dp.toPx()) * animProgress).coerceAtLeast(2.dp.toPx())
                val expH = ((pt.expenses / maxVal).toFloat() * (h - 8.dp.toPx()) * animProgress).coerceAtLeast(2.dp.toPx())

                // Earnings bar
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(ElectricCyan, NeonViolet)),
                    topLeft = Offset(cx - barWidth - gap / 2f, h - earnH),
                    size = Size(barWidth, earnH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                // Expenses bar
                drawRoundRect(
                    color = CoralExpense,
                    topLeft = Offset(cx + gap / 2f, h - expH),
                    size = Size(barWidth, expH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun IncomeTrendLineChart(
    points: List<DailyChartPoint>,
    showNetLine: Boolean = false,
    modifier: Modifier = Modifier
) {
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(points) { played = true }
    val animProgress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "line_anim"
    )

    val maxVal = max(
        100.0,
        points.maxOfOrNull { max(it.earnings, max(0.0, it.net)) } ?: 100.0
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendDot("Gross Income", ElectricCyan)
            if (showNetLine) {
                ChartLegendDot("Net Income", EmeraldIncome)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            if (points.size < 2) return@Canvas
            val w = size.width
            val h = size.height
            val padTop = 10.dp.toPx()
            val usableH = h - padTop - 6.dp.toPx()

            for (i in 0..3) {
                val y = padTop + usableH * (i / 3f)
                drawLine(
                    color = SubtleBorder.copy(alpha = 0.35f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val stepX = w / (points.size - 1)
            val earnCoords = points.mapIndexed { idx, pt ->
                val x = idx * stepX
                val y = h - 6.dp.toPx() - ((pt.earnings / maxVal).toFloat() * usableH * animProgress)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(earnCoords.first().x, earnCoords.first().y)
                for (i in 1 until earnCoords.size) {
                    val prev = earnCoords[i - 1]
                    val curr = earnCoords[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(earnCoords.last().x, h)
                lineTo(earnCoords.first().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.25f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = ElectricCyan,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
            )

            earnCoords.forEach { pt ->
                drawCircle(color = ElectricCyan, radius = 4.dp.toPx(), center = pt)
                drawCircle(color = Color(0xFF070A12), radius = 1.8.dp.toPx(), center = pt)
            }

            if (showNetLine) {
                val netCoords = points.mapIndexed { idx, pt ->
                    val x = idx * stepX
                    val safeNet = max(0.0, pt.net)
                    val y = h - 6.dp.toPx() - ((safeNet / maxVal).toFloat() * usableH * animProgress)
                    Offset(x, y)
                }
                val netPath = Path().apply {
                    moveTo(netCoords.first().x, netCoords.first().y)
                    for (i in 1 until netCoords.size) {
                        val prev = netCoords[i - 1]
                        val curr = netCoords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                drawPath(
                    path = netPath,
                    color = EmeraldIncome,
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun ExpenseDonutChart(
    items: List<CategoryBreakdownItem>,
    totalAmount: Double,
    modifier: Modifier = Modifier
) {
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(items) { played = true }
    val animProgress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "donut_anim"
    )

    if (items.isEmpty() || totalAmount <= 0.0) {
        Text(
            text = "Record expenses to view category breakdown.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        return
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(136.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(136.dp)) {
                val strokeWidth = 20.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                drawArc(
                    color = SubtleBorder.copy(alpha = 0.35f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                var startAngle = -90f
                items.forEach { item ->
                    val sweep = (item.percentage / 100.0).toFloat() * 360f * animProgress
                    if (sweep > 0.5f) {
                        drawArc(
                            color = expenseCategoryColor(item.category),
                            startAngle = startAngle,
                            sweepAngle = (sweep - 1.5f).coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = formatInr(totalAmount),
                    style = MonoMetricSmall,
                    color = TextPrimary
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.take(5).forEach { item ->
                val color = expenseCategoryColor(item.category)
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
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.category.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "${item.percentage.roundToInt()}% · ${formatInr(item.amount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun ExpenseOnlyBarChart(
    points: List<DailyChartPoint>,
    modifier: Modifier = Modifier
) {
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(points) { played = true }
    val animProgress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "exp_bar_anim"
    )
    val maxVal = max(100.0, points.maxOfOrNull { it.expenses } ?: 100.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val w = size.width
            val h = size.height
            val slotW = w / points.size
            val barW = (slotW * 0.45f).coerceAtMost(20.dp.toPx())

            points.forEachIndexed { i, pt ->
                val cx = slotW * i + slotW / 2f
                val barH = ((pt.expenses / maxVal).toFloat() * (h - 8.dp.toPx()) * animProgress).coerceAtLeast(3.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(CoralExpense, NeonViolet)),
                    topLeft = Offset(cx - barW / 2f, h - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun ChartLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
    }
}
