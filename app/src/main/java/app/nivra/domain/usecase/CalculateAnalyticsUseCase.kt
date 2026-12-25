package app.nivra.domain.usecase

import app.nivra.core.date.DateUtils
import app.nivra.domain.model.CategoryId
import app.nivra.domain.model.CategorySpend
import app.nivra.domain.model.MonthlyAnalytics
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
import java.time.YearMonth
import java.time.ZoneId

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
}
