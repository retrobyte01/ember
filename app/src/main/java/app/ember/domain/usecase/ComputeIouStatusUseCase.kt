package app.ember.domain.usecase

import app.ember.domain.model.Iou
import app.ember.domain.model.IouPayment
import app.ember.domain.model.IouStatus
import app.ember.domain.model.IouWithDetails
import app.ember.domain.model.Person

class ComputeIouStatusUseCase {

    fun computeStatus(
        originalAmountPaise: Long,
        paidPaise: Long,
        dueEpochDay: Long?,
        todayEpochDay: Long
    ): IouStatus {
        val remaining = (originalAmountPaise - paidPaise).coerceAtLeast(0L)
        if (remaining == 0L && originalAmountPaise > 0L) return IouStatus.PAID
        if (dueEpochDay != null && dueEpochDay < todayEpochDay) return IouStatus.OVERDUE
        if (paidPaise > 0L) return IouStatus.PARTIALLY_PAID
        return IouStatus.PENDING
    }

    fun buildDetails(
        iou: Iou,
        person: Person,
        payments: List<IouPayment>,
        todayEpochDay: Long
    ): IouWithDetails {
        val sortedPayments = payments.sortedByDescending { it.paidAtMillis }
        val paid = sortedPayments.sumOf { it.amountPaise }
        val remaining = (iou.originalAmountPaise - paid).coerceAtLeast(0L)
        val status = computeStatus(
            originalAmountPaise = iou.originalAmountPaise,
            paidPaise = paid,
            dueEpochDay = iou.dueEpochDay,
            todayEpochDay = todayEpochDay
        )
        return IouWithDetails(
            iou = iou,
            person = person,
            payments = sortedPayments,
            paidPaise = paid,
            remainingPaise = remaining,
            status = status
        )
    }
}
