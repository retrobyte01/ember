package app.nivra

import app.nivra.domain.model.CategoryId
import app.nivra.domain.model.Iou
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.IouPayment
import app.nivra.domain.model.IouStatus
import app.nivra.domain.model.IouWithDetails
import app.nivra.domain.model.Person
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
import app.nivra.domain.usecase.CalculateBalanceUseCase
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class CalculateBalanceUseCaseTest {
    private val useCase = CalculateBalanceUseCase()
    private val zone = ZoneId.of("Asia/Kolkata")
    private val dec2026 = YearMonth.of(2026, 12)

    private fun millis(day: Int, month: Int = 12, year: Int = 2026): Long =
        LocalDate.of(year, month, day).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun startingBalanceWithNoTransactions() {
        val summary = useCase(
            openingBalancePaise = 25000_00L,
            transactions = emptyList(),
            ious = emptyList(),
            yearMonth = dec2026,
            zone = zone
        )
        assertEquals(25000_00L, summary.availableBalancePaise)
        assertEquals(25000_00L, summary.potentialBalancePaise)
        assertEquals(0L, summary.monthIncomePaise)
        assertEquals(0L, summary.monthExpensePaise)
    }

    @Test
    fun incomeAndExpenseUpdateAvailableBalanceAndMonthTotals() {
        val txs = listOf(
            Transaction(1, TransactionType.INCOME, 5000_00L, CategoryId.SALARY, millis(1, 11)), // prev month
            Transaction(2, TransactionType.INCOME, 12000_00L, CategoryId.POCKET_MONEY, millis(5, 12)),
            Transaction(3, TransactionType.EXPENSE, 4650_00L, CategoryId.FOOD, millis(10, 12)),
            Transaction(4, TransactionType.EXPENSE, 1000_00L, CategoryId.BILLS, millis(15, 11)) // prev month
        )
        val summary = useCase(
            openingBalancePaise = 10000_00L,
            transactions = txs,
            ious = emptyList(),
            yearMonth = dec2026,
            zone = zone
        )
        // 10,000 + (5,000 + 12,000) - (4,650 + 1,000) = 21,350
        assertEquals(21350_00L, summary.availableBalancePaise)
        assertEquals(12000_00L, summary.monthIncomePaise)
        assertEquals(4650_00L, summary.monthExpensePaise)
        assertEquals(7350_00L, summary.monthNetPaise)
    }

    @Test
    fun iousDoNotAffectActualAvailableBalanceButAffectPotentialBalance() {
        val rahul = Person(1, "Rahul")
        val aarav = Person(2, "Aarav")
        val ious = listOf(
            IouWithDetails(
                iou = Iou(1, 1, IouDirection.THEY_OWE_ME, 5000_00L, "Tickets", 100, 120),
                person = rahul,
                payments = listOf(IouPayment(1, 1, 2000_00L, millis(10))),
                paidPaise = 2000_00L,
                remainingPaise = 3000_00L,
                status = IouStatus.PARTIALLY_PAID
            ),
            IouWithDetails(
                iou = Iou(2, 2, IouDirection.I_OWE_THEM, 1500_00L, "Dinner", 100, 90),
                person = aarav,
                payments = emptyList(),
                paidPaise = 0L,
                remainingPaise = 1500_00L,
                status = IouStatus.OVERDUE
            )
        )
        val summary = useCase(
            openingBalancePaise = 10000_00L,
            transactions = emptyList(),
            ious = ious,
            yearMonth = dec2026,
            zone = zone
        )
        assertEquals(10000_00L, summary.availableBalancePaise)
        assertEquals(3000_00L, summary.owedToMePaise)
        assertEquals(1500_00L, summary.iOwePaise)
        assertEquals(11500_00L, summary.potentialBalancePaise)
        assertEquals(1, summary.overdueCount)
    }
}
