package app.ember.domain.usecase

import app.ember.core.date.DateUtils
import app.ember.domain.model.CategoryId
import app.ember.domain.model.CategorySpend
import app.ember.domain.model.MonthTrendPoint
import app.ember.domain.model.MonthlyAnalytics
import app.ember.domain.model.Transaction
import app.ember.domain.model.TransactionType
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

class CalculateAnalyticsUseCase {
    operator fun invoke(
        transactions: List<Transaction>,
        yearMonth: YearMonth,
        zone: ZoneId = ZoneId.systemDefault()
    ): MonthlyAnalytics {
        val (start, endExclusive) = DateUtils.monthRangeMillis(yearMonth, zone)
        val inMonth = transactions.filter { it.timestampMillis in start until endExclusive }

        var totalIncome = 0L
        var totalExpense = 0L
        val expenseTotals = LinkedHashMap<CategoryId, Pair<Long, Int>>()
        val incomeTotals = LinkedHashMap<CategoryId, Pair<Long, Int>>()

        for (tx in inMonth) {
            when (tx.type) {
                TransactionType.INCOME -> {
                    totalIncome += tx.amountPaise
                    val prev = incomeTotals[tx.category] ?: (0L to 0)
                    incomeTotals[tx.category] = (prev.first + tx.amountPaise) to (prev.second + 1)
                }
                TransactionType.EXPENSE -> {
                    totalExpense += tx.amountPaise
                    val prev = expenseTotals[tx.category] ?: (0L to 0)
                    expenseTotals[tx.category] = (prev.first + tx.amountPaise) to (prev.second + 1)
                }
            }
        }

        val spending = expenseTotals.entries
            .map { (cat, pair) ->
                val pct = if (totalExpense > 0L) {
                    (pair.first.toDouble() / totalExpense.toDouble() * 100.0).toFloat()
                } else 0f
                CategorySpend(
                    category = cat,
                    amountPaise = pair.first,
                    percentage = pct,
                    count = pair.second
                )
            }
            .sortedByDescending { it.amountPaise }

        val incomeBreakdown = incomeTotals.entries
            .map { (cat, pair) ->
                val pct = if (totalIncome > 0L) {
                    (pair.first.toDouble() / totalIncome.toDouble() * 100.0).toFloat()
                } else 0f
                CategorySpend(
                    category = cat,
                    amountPaise = pair.first,
                    percentage = pct,
                    count = pair.second
                )
            }
            .sortedByDescending { it.amountPaise }

        return MonthlyAnalytics(
            totalIncomePaise = totalIncome,
            totalExpensePaise = totalExpense,
            netChangePaise = totalIncome - totalExpense,
            spendingByCategory = spending,
            incomeByCategory = incomeBreakdown,
            transactionCount = inMonth.size
        )
    }

    fun buildTrend(
        transactions: List<Transaction>,
        endMonth: YearMonth,
        months: Int = 6,
        zone: ZoneId = ZoneId.systemDefault()
    ): List<MonthTrendPoint> {
        val result = ArrayList<MonthTrendPoint>(months)
        for (offset in (months - 1) downTo 0) {
            val m = endMonth.minusMonths(offset.toLong())
            val (start, endEx) = DateUtils.monthRangeMillis(m, zone)
            var inc = 0L
            var exp = 0L
            for (tx in transactions) {
                if (tx.timestampMillis in start until endEx) {
                    if (tx.type == TransactionType.INCOME) inc += tx.amountPaise
                    else exp += tx.amountPaise
                }
            }
            result.add(
                MonthTrendPoint(
                    month = m,
                    shortLabel = m.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).uppercase(Locale.ENGLISH),
                    incomePaise = inc,
                    expensePaise = exp
                )
            )
        }
        return result
    }
}
