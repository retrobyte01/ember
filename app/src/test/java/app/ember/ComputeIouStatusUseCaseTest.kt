package app.ember

import app.ember.domain.model.Iou
import app.ember.domain.model.IouDirection
import app.ember.domain.model.IouPayment
import app.ember.domain.model.IouStatus
import app.ember.domain.model.Person
import app.ember.domain.usecase.ComputeIouStatusUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class ComputeIouStatusUseCaseTest {
    private val useCase = ComputeIouStatusUseCase()
    private val person = Person(1, "Rahul")

    @Test
    fun pendingWhenNoPaymentsAndNotPastDue() {
        val iou = Iou(1, 1, IouDirection.THEY_OWE_ME, 5000_00L, "Tickets", 100, 110)
        val details = useCase.buildDetails(iou, person, emptyList(), todayEpochDay = 105)
        assertEquals(0L, details.paidPaise)
        assertEquals(5000_00L, details.remainingPaise)
        assertEquals(IouStatus.PENDING, details.status)
    }

    @Test
    fun partiallyPaidWhenSomePaidAndNotOverdue() {
        val iou = Iou(1, 1, IouDirection.THEY_OWE_ME, 5000_00L, "Tickets", 100, 110)
        val payments = listOf(IouPayment(1, 1, 2000_00L, 1000L))
        val details = useCase.buildDetails(iou, person, payments, todayEpochDay = 105)
        assertEquals(2000_00L, details.paidPaise)
        assertEquals(3000_00L, details.remainingPaise)
        assertEquals(IouStatus.PARTIALLY_PAID, details.status)
        assertEquals(0.4f, details.progressFraction, 0.001f)
    }

    @Test
    fun paidTakesPrecedenceOverPastDueDate() {
        val iou = Iou(1, 1, IouDirection.I_OWE_THEM, 5000_00L, "Rent", 100, 105)
        val payments = listOf(
            IouPayment(1, 1, 2000_00L, 1000L),
            IouPayment(2, 1, 3000_00L, 2000L)
        )
        val details = useCase.buildDetails(iou, person, payments, todayEpochDay = 120)
        assertEquals(5000_00L, details.paidPaise)
        assertEquals(0L, details.remainingPaise)
        assertEquals(IouStatus.PAID, details.status)
        assertEquals(1f, details.progressFraction, 0.001f)
    }

    @Test
    fun overdueWhenPastDueDateAndRemainingGreaterThanZero() {
        val iou = Iou(1, 1, IouDirection.THEY_OWE_ME, 5000_00L, "Tickets", 100, 105)
        val payments = listOf(IouPayment(1, 1, 1000_00L, 1000L))
        val details = useCase.buildDetails(iou, person, payments, todayEpochDay = 106)
        assertEquals(4000_00L, details.remainingPaise)
        assertEquals(IouStatus.OVERDUE, details.status)
    }
}
