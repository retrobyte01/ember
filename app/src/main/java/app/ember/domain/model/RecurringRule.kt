package app.ember.domain.model

import java.time.LocalDate

enum class RecurringFrequency(val id: String, val label: String) {
    WEEKLY("WEEKLY", "Weekly"),
    MONTHLY("MONTHLY", "Monthly"),
    YEARLY("YEARLY", "Yearly");

    fun advance(epochDay: Long): Long {
        val date = LocalDate.ofEpochDay(epochDay)
        val next = when (this) {
            WEEKLY -> date.plusWeeks(1)
            MONTHLY -> date.plusMonths(1)
            YEARLY -> date.plusYears(1)
        }
        return next.toEpochDay()
    }

    companion object {
        fun fromId(id: String): RecurringFrequency =
            entries.firstOrNull { it.id == id } ?: MONTHLY
    }
}

data class RecurringRule(
    val id: Long = 0L,
    val type: TransactionType,
    val amountPaise: Long,
    val category: CategoryId,
    val note: String = "",
    val frequency: RecurringFrequency,
    val nextDueEpochDay: Long,
    val active: Boolean = true
)
