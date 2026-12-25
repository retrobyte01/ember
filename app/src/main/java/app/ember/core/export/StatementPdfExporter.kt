package app.ember.core.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import app.ember.core.date.DateUtils
import app.ember.core.money.MoneyFormatter
import app.ember.domain.model.AppCurrency
import app.ember.domain.model.IouDirection
import app.ember.domain.model.IouStatus
import app.ember.domain.model.IouWithDetails
import app.ember.domain.model.MonthlyAnalytics
import app.ember.domain.model.Transaction
import app.ember.domain.model.TransactionType
import java.io.OutputStream
import java.time.YearMonth
import kotlin.math.roundToInt

/**
 * Generates an offline A4 PDF monthly statement via Android's [PdfDocument].
 */
object StatementPdfExporter {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f

    fun writeMonthlyStatement(
        output: OutputStream,
        month: YearMonth,
        currency: AppCurrency,
        availableBalancePaise: Long,
        analytics: MonthlyAnalytics,
        transactions: List<Transaction>,
        activeIous: List<IouWithDetails>,
        accountHolder: String
    ) {
        val doc = PdfDocument()
        try {
            val contentWidth = PAGE_WIDTH - MARGIN * 2f

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 10f
            }
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 9f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 10.5f
            }
            val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val amountRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            val dividerPaint = Paint().apply {
                color = Color.parseColor("#E2E8F0")
                strokeWidth = 1f
            }
            val boxPaint = Paint().apply {
                color = Color.parseColor("#F8FAFC")
                style = Paint.Style.FILL
            }
            val boxStrokePaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }

            var pageNumber = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            var canvas = page.canvas
            var y = MARGIN + 10f

            fun newPageIfNeeded(requiredHeight: Float) {
                if (y + requiredHeight > PAGE_HEIGHT - MARGIN) {
                    drawFooter(canvas, pageNumber, subPaint)
                    doc.finishPage(page)
                    pageNumber++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                    canvas = page.canvas
                    y = MARGIN + 10f
                }
            }

            // Header bar
            val monthTitle = DateUtils.formatMonthYear(month)
            canvas.drawText("EMBER · MONTHLY STATEMENT", MARGIN, y, labelPaint)
            y += 22f
            canvas.drawText(monthTitle, MARGIN, y, titlePaint)
            val holderLine = buildString {
                if (accountHolder.isNotBlank()) append(accountHolder).append(" · ")
                append("Currency: ").append(currency.code)
                append(" · Generated ").append(DateUtils.formatFullDateTime(System.currentTimeMillis()))
            }
            y += 16f
            canvas.drawText(holderLine, MARGIN, y, subPaint)
            y += 14f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
            y += 18f

            // Summary KPI grid (2x2)
            val colW = (contentWidth - 12f) / 2f
            val cardH = 54f
            val kpis = listOf(
                Triple("AVAILABLE BALANCE", MoneyFormatter.format(availableBalancePaise, currency), "#0F172A"),
                Triple("NET THIS MONTH", MoneyFormatter.format(analytics.netChangePaise, currency, includePlus = analytics.netChangePaise > 0L, spacedSign = true), if (analytics.netChangePaise >= 0L) "#059669" else "#DC2626"),
                Triple("INCOME ($monthTitle)", MoneyFormatter.format(analytics.totalIncomePaise, currency, includePlus = true, spacedSign = true), "#059669"),
                Triple("EXPENSES ($monthTitle)", MoneyFormatter.format(-analytics.totalExpensePaise, currency, spacedSign = true), "#DC2626")
            )
            for (idx in kpis.indices) {
                val (lbl, valStr, hex) = kpis[idx]
                val row = idx / 2
                val col = idx % 2
                val left = MARGIN + col * (colW + 12f)
                val top = y + row * (cardH + 10f)
                val rect = RectF(left, top, left + colW, top + cardH)
                canvas.drawRoundRect(rect, 8f, 8f, boxPaint)
                canvas.drawRoundRect(rect, 8f, 8f, boxStrokePaint)
                canvas.drawText(lbl, left + 12f, top + 18f, labelPaint)
                val kpiValPaint = Paint(boldPaint).apply {
                    color = Color.parseColor(hex)
                    textSize = 15f
                }
                canvas.drawText(valStr, left + 12f, top + 40f, kpiValPaint)
            }
            y += cardH * 2f + 28f

            // Spending by category
            if (analytics.spendingByCategory.isNotEmpty()) {
                newPageIfNeeded(44f)
                canvas.drawText("SPENDING BY CATEGORY", MARGIN, y, labelPaint)
                y += 14f
                for (cat in analytics.spendingByCategory) {
                    newPageIfNeeded(24f)
                    canvas.drawText("${cat.category.label} (${cat.count} tx · ${cat.percentage.roundToInt()}%)", MARGIN, y + 4f, bodyPaint)
                    amountRightPaint.color = Color.parseColor("#0F172A")
                    canvas.drawText(MoneyFormatter.format(cat.amountPaise, currency), PAGE_WIDTH - MARGIN, y + 4f, amountRightPaint)
                    y += 10f
                    val barBg = Paint().apply { color = Color.parseColor("#E2E8F0") }
                    val barFill = Paint().apply { color = Color.parseColor("#0F172A") }
                    val fillW = (contentWidth * (cat.percentage / 100f).coerceIn(0f, 1f)).coerceAtLeast(3f)
                    canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 4f), 2f, 2f, barBg)
                    canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + fillW, y + 4f), 2f, 2f, barFill)
                    y += 14f
                }
                y += 10f
            }

            // Open IOUs summary
            val openIous = activeIous.filter { it.status != IouStatus.PAID }
            if (openIous.isNotEmpty()) {
                newPageIfNeeded(44f)
                canvas.drawText("ACTIVE IOUS", MARGIN, y, labelPaint)
                y += 16f
                for (item in openIous.take(15)) {
                    newPageIfNeeded(20f)
                    val dirTag = if (item.iou.direction == IouDirection.THEY_OWE_ME) "Owed to you" else "You owe"
                    val dueStr = item.iou.dueEpochDay?.let { " · Due ${DateUtils.formatShortDate(it)}" } ?: ""
                    canvas.drawText("${item.person.name} — ${item.iou.reason} ($dirTag$dueStr)", MARGIN, y, bodyPaint)
                    amountRightPaint.color = if (item.iou.direction == IouDirection.THEY_OWE_ME) {
                        Color.parseColor("#0284C7")
                    } else {
                        Color.parseColor("#D97706")
                    }
                    canvas.drawText(MoneyFormatter.format(item.remainingPaise, currency), PAGE_WIDTH - MARGIN, y, amountRightPaint)
                    y += 16f
                }
                y += 10f
            }

            // Itemized monthly transactions
            val (start, endEx) = DateUtils.monthRangeMillis(month)
            val monthTxs = transactions.filter { it.timestampMillis in start until endEx }
            newPageIfNeeded(48f)
            canvas.drawText("TRANSACTIONS (${monthTxs.size})", MARGIN, y, labelPaint)
            y += 14f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
            y += 14f

            if (monthTxs.isEmpty()) {
                canvas.drawText("No transactions recorded in $monthTitle.", MARGIN, y, subPaint)
            } else {
                for (tx in monthTxs) {
                    newPageIfNeeded(28f)
                    val dateStr = DateUtils.formatFullDateTime(tx.timestampMillis)
                    val isIncome = tx.type == TransactionType.INCOME
                    val signed = if (isIncome) tx.amountPaise else -tx.amountPaise
                    val title = if (tx.note.isNotBlank()) "${tx.category.label} · ${tx.note}" else tx.category.label
                    canvas.drawText(title.take(54), MARGIN, y, boldPaint)
                    amountRightPaint.color = if (isIncome) Color.parseColor("#059669") else Color.parseColor("#DC2626")
                    canvas.drawText(
                        MoneyFormatter.format(signed, currency, includePlus = isIncome, spacedSign = true),
                        PAGE_WIDTH - MARGIN,
                        y,
                        amountRightPaint
                    )
                    y += 12f
                    canvas.drawText(dateStr, MARGIN, y, subPaint)
                    y += 14f
                }
            }

            drawFooter(canvas, pageNumber, subPaint)
            doc.finishPage(page)
            doc.writeTo(output)
            output.flush()
        } finally {
            doc.close()
        }
    }

    private fun drawFooter(canvas: Canvas, pageNum: Int, paint: Paint) {
        canvas.drawText(
            "Generated offline by Ember · Page $pageNum",
            MARGIN,
            PAGE_HEIGHT - 22f,
            paint
        )
    }
}
