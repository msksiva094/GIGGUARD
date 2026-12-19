package com.example.domain

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.model.EarningEntity
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.WorkerProfileEntity
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object ReportExporter {

    private fun dateStr(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

    private fun csvEscape(raw: String): String {
        val clean = raw.replace("\"", "\"\"")
        return "\"$clean\""
    }

    fun buildFinancialCsv(
        profile: WorkerProfileEntity,
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        summary: FinancialSummary
    ): String {
        val sb = StringBuilder()
        sb.appendLine("GIGGUARD FINANCIAL REPORT")
        sb.appendLine("Worker,${csvEscape(profile.fullName)},City,${csvEscape(profile.city)},State,${csvEscape(profile.stateName)}")
        sb.appendLine("Gross Earnings,${summary.allTimeEarnings.roundToInt()},Total Expenses,${summary.allTimeExpenses.roundToInt()},Actual Profit,${summary.allTimeNetEarnings.roundToInt()}")
        sb.appendLine("Completed Orders,${summary.totalCompletedOrders},Work Hours,${String.format(Locale.US, "%.1f", summary.totalWorkHours)},Avg/Hour,${summary.avgEarningsPerHour.roundToInt()},Avg/Order,${summary.avgEarningsPerOrder.roundToInt()}")
        sb.appendLine()
        sb.appendLine("EARNINGS")
        sb.appendLine("Date,Platform,BaseAmount,Incentives,Bonuses,Tips,TotalGross,Orders,Hours,PaymentMode,PayoutStatus,Discrepancy,Shift,Notes")
        earnings.forEach { e ->
            sb.appendLine(
                listOf(
                    dateStr(e.dateMillis),
                    csvEscape(e.platform),
                    e.amount.roundToInt(),
                    e.incentives.roundToInt(),
                    e.bonuses.roundToInt(),
                    e.tips.roundToInt(),
                    e.totalGrossAmount.roundToInt(),
                    e.completedOrders,
                    e.workHours ?: 0.0,
                    e.paymentMode,
                    e.payoutStatus,
                    e.discrepancyAmount.roundToInt(),
                    csvEscape(e.shiftLabel),
                    csvEscape(e.notes)
                ).joinToString(",")
            )
        }
        sb.appendLine()
        sb.appendLine("EXPENSES")
        sb.appendLine("Date,Category,Amount,DistanceKm,Notes")
        expenses.forEach { x ->
            sb.appendLine(
                listOf(
                    dateStr(x.dateMillis),
                    csvEscape(ExpenseCategory.fromName(x.category).label),
                    x.amount.roundToInt(),
                    x.distanceKm,
                    csvEscape(x.notes)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun writeCsvToUri(
        context: Context,
        uri: Uri,
        profile: WorkerProfileEntity,
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        summary: FinancialSummary
    ): Result<Unit> = runCatching {
        val content = buildFinancialCsv(profile, earnings, expenses, summary)
        val stream: OutputStream = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Unable to open destination file.")
        stream.bufferedWriter().use { it.write(content) }
    }

    fun writePdfToUri(
        context: Context,
        uri: Uri,
        profile: WorkerProfileEntity,
        earnings: List<EarningEntity>,
        expenses: List<ExpenseEntity>,
        summary: FinancialSummary
    ): Result<Unit> = runCatching {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply { color = Color.rgb(8, 145, 178); textSize = 20f; isFakeBoldText = true }
        val headingPaint = Paint().apply { color = Color.rgb(15, 23, 42); textSize = 14f; isFakeBoldText = true }
        val bodyPaint = Paint().apply { color = Color.rgb(51, 65, 85); textSize = 11f }

        var y = 48f
        canvas.drawText("GIGGUARD — Financial Summary Report", 40f, y, titlePaint)
        y += 20f
        canvas.drawText("Worker: ${profile.fullName} | ${profile.workCategory} | ${profile.city}, ${profile.stateName}", 40f, y, bodyPaint)
        y += 16f
        canvas.drawText("Generated: ${dateStr(System.currentTimeMillis())} | Local Device Records", 40f, y, bodyPaint)
        y += 28f

        canvas.drawText("Profit Summary", 40f, y, headingPaint)
        y += 18f
        canvas.drawText("Gross Earnings: ₹${summary.allTimeEarnings.roundToInt()}   |   Total Expenses: ₹${summary.allTimeExpenses.roundToInt()}   |   Actual Profit: ₹${summary.allTimeNetEarnings.roundToInt()}", 40f, y, bodyPaint)
        y += 16f
        canvas.drawText("Orders: ${summary.totalCompletedOrders}   |   Hours: ${String.format(Locale.US, "%.1f", summary.totalWorkHours)}   |   Avg/Hr: ₹${summary.avgEarningsPerHour.roundToInt()}   |   Avg/Order: ₹${summary.avgEarningsPerOrder.roundToInt()}", 40f, y, bodyPaint)
        y += 16f
        canvas.drawText("Fuel Cost/Km: ${if (summary.fuelCostPerKm > 0) "₹${String.format(Locale.US, "%.2f", summary.fuelCostPerKm)}" else "N/A"}   |   Pending: ₹${summary.pendingPayoutTotal.roundToInt()}   |   Disputed: ₹${summary.disputedAmountTotal.roundToInt()}", 40f, y, bodyPaint)
        y += 26f

        canvas.drawText("Platform Breakdown", 40f, y, headingPaint)
        y += 18f
        summary.platformStats.take(6).forEach { p ->
            canvas.drawText("• ${p.platform}: Gross ₹${p.grossEarnings.roundToInt()} | Est. Profit ₹${p.estimatedProfit.roundToInt()} | ${p.orders} orders", 48f, y, bodyPaint)
            y += 15f
        }
        y += 16f

        canvas.drawText("Recent Earnings (${earnings.size} total)", 40f, y, headingPaint)
        y += 18f
        earnings.take(12).forEach { e ->
            if (y > 760f) return@forEach
            canvas.drawText("${dateStr(e.dateMillis)}  ${e.platform}  ₹${e.totalGrossAmount.roundToInt()}  (${e.payoutStatus}, ${e.paymentMode})", 48f, y, bodyPaint)
            y += 14f
        }
        y += 16f

        if (y < 720f) {
            canvas.drawText("Recent Expenses (${expenses.size} total)", 40f, y, headingPaint)
            y += 18f
            expenses.take(10).forEach { x ->
                if (y > 800f) return@forEach
                canvas.drawText("${dateStr(x.dateMillis)}  ${ExpenseCategory.fromName(x.category).label}  ₹${x.amount.roundToInt()}  ${x.notes.take(40)}", 48f, y, bodyPaint)
                y += 14f
            }
        }

        pdf.finishPage(page)
        val stream = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Unable to open PDF output stream.")
        stream.use { pdf.writeTo(it) }
        pdf.close()
    }
}
