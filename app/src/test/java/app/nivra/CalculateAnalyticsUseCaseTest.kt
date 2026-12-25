package app.nivra

import app.nivra.domain.model.CategoryId
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
import app.nivra.domain.usecase.CalculateAnalyticsUseCase
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class CalculateAnalyticsUseCaseTest {
    private val useCase = CalculateAnalyticsUseCase()
    private val zone = ZoneId.of("Asia/Kolkata")
    private val dec2026 = YearMonth.of(2026, 12)

    private fun millis(day: Int, month: Int = 12): Long =
        LocalDate.of(2026, month, day).atTime(14, 0).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun computesTotalsAndSortedCategoryBreakdownForMonth() {
        val txs = listOf(
            Transaction(1, TransactionType.INCOME, 12000_00L, CategoryId.SALARY, millis(1)),
            Transaction(2, TransactionType.EXPENSE, 1800_00L, CategoryId.FOOD, millis(2)),
            Transaction(3, TransactionType.EXPENSE, 1250_00L, CategoryId.SHOPPING, millis(3)),
            Transaction(4, TransactionType.EXPENSE, 700_00L, CategoryId.TRANSPORT, millis(4)),
            Transaction(5, TransactionType.EXPENSE, 900_00L, CategoryId.OTHER, millis(5)),
            Transaction(6, TransactionType.EXPENSE, 5000_00L, CategoryId.BILLS, millis(10, 11)) // excluded
        )

        val result = useCase(txs, dec2026, zone)
        assertEquals(12000_00L, result.totalIncomePaise)
        assertEquals(4650_00L, result.totalExpensePaise)
        assertEquals(7350_00L, result.netChangePaise)
        assertEquals(5, result.transactionCount)
        assertEquals(4, result.spendingByCategory.size)
        assertEquals(CategoryId.FOOD, result.spendingByCategory[0].category)
        assertEquals(CategoryId.SHOPPING, result.spendingByCategory[1].category)
        assertEquals(CategoryId.OTHER, result.spendingByCategory[2].category)
        assertEquals(CategoryId.TRANSPORT, result.spendingByCategory[3].category)
    }

    @Test
    fun buildsSixMonthCashflowTrendInChronologicalOrder() {
        val txs = listOf(
            Transaction(1, TransactionType.INCOME, 10000_00L, CategoryId.SALARY, millis(5, 11)),
            Transaction(2, TransactionType.EXPENSE, 4000_00L, CategoryId.BILLS, millis(10, 11)),
            Transaction(3, TransactionType.INCOME, 12000_00L, CategoryId.SALARY, millis(1, 12)),
            Transaction(4, TransactionType.EXPENSE, 2500_00L, CategoryId.FOOD, millis(4, 12))
        )

        val trend = useCase.buildTrend(txs, dec2026, months = 6, zone = zone)
        assertEquals(6, trend.size)
        assertEquals(YearMonth.of(2026, 7), trend.first().month)
        assertEquals(YearMonth.of(2026, 12), trend.last().month)
        assertEquals(10000_00L, trend[4].incomePaise)
        assertEquals(4000_00L, trend[4].expensePaise)
        assertEquals(12000_00L, trend[5].incomePaise)
        assertEquals(2500_00L, trend[5].expensePaise)
    }
}
