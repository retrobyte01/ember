package app.nivra.domain.usecase

import app.nivra.core.date.DateUtils
import app.nivra.domain.model.FinanceSummary
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.IouStatus
import app.nivra.domain.model.IouWithDetails
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
import java.time.YearMonth
import java.time.ZoneId

class CalculateBalanceUseCase {
    /**
     * Computes actual available balance strictly from openingBalance + income - expense.
     * IOUs are calculated separately and NEVER alter availableBalancePaise.
     */
    operator fun invoke(
        openingBalancePaise: Long,
        transactions: List<Transaction>,
        ious: List<IouWithDetails>,
        yearMonth: YearMonth = DateUtils.currentYearMonth(),
        zone: ZoneId = ZoneId.systemDefault()
    ): FinanceSummary {
        var totalIncome = 0L
        var totalExpense = 0L
        var monthIncome = 0L
        var monthExpense = 0L

        val (monthStart, monthEndExclusive) = DateUtils.monthRangeMillis(yearMonth, zone)

        for (tx in transactions) {
            val inMonth = tx.timestampMillis in monthStart until monthEndExclusive
            when (tx.type) {
                TransactionType.INCOME -> {
                    totalIncome += tx.amountPaise
                    if (inMonth) monthIncome += tx.amountPaise
                }
                TransactionType.EXPENSE -> {
                    totalExpense += tx.amountPaise
                    if (inMonth) monthExpense += tx.amountPaise
                }
            }
        }

        val available = openingBalancePaise + totalIncome - totalExpense

        var owedToMe = 0L
        var iOwe = 0L
        var overdueCount = 0

        for (item in ious) {
            if (item.remainingPaise > 0L) {
                when (item.iou.direction) {
                    IouDirection.THEY_OWE_ME -> owedToMe += item.remainingPaise
                    IouDirection.I_OWE_THEM -> iOwe += item.remainingPaise
                }
                if (item.status == IouStatus.OVERDUE) {
                    overdueCount++
                }
            }
        }

        return FinanceSummary(
            openingBalancePaise = openingBalancePaise,
            totalIncomePaise = totalIncome,
            totalExpensePaise = totalExpense,
            availableBalancePaise = available,
            monthIncomePaise = monthIncome,
            monthExpensePaise = monthExpense,
            owedToMePaise = owedToMe,
            iOwePaise = iOwe,
            overdueCount = overdueCount
        )
    }
}
