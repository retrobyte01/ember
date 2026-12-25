package app.ember.domain.model

enum class IouDirection(val id: String) {
    THEY_OWE_ME("THEY_OWE_ME"),
    I_OWE_THEM("I_OWE_THEM");

    companion object {
        fun fromId(id: String): IouDirection =
            entries.firstOrNull { it.id == id } ?: THEY_OWE_ME
    }
}

enum class IouStatus(val label: String) {
    PENDING("Pending"),
    PARTIALLY_PAID("Partially Paid"),
    PAID("Paid"),
    OVERDUE("Overdue")
}

data class IouPayment(
    val id: Long = 0L,
    val iouId: Long,
    val amountPaise: Long,
    val paidAtMillis: Long,
    val note: String = "",
    val nonce: String? = null
)

data class Iou(
    val id: Long = 0L,
    val personId: Long,
    val direction: IouDirection,
    val originalAmountPaise: Long,
    val reason: String,
    val createdEpochDay: Long,
    val dueEpochDay: Long?,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val externalRef: String? = null
)

data class IouWithDetails(
    val iou: Iou,
    val person: Person,
    val payments: List<IouPayment>,
    val paidPaise: Long,
    val remainingPaise: Long,
    val status: IouStatus
) {
    val progressFraction: Float
        get() = if (iou.originalAmountPaise <= 0L) 0f
        else (paidPaise.toDouble() / iou.originalAmountPaise.toDouble()).toFloat().coerceIn(0f, 1f)
}
