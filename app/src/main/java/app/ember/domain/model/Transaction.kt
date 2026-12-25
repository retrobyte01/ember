package app.ember.domain.model

enum class TransactionType(val id: String) {
    INCOME("INCOME"),
    EXPENSE("EXPENSE");

    companion object {
        fun fromId(id: String): TransactionType =
            entries.firstOrNull { it.id == id } ?: EXPENSE
    }
}

data class Transaction(
    val id: Long = 0L,
    val type: TransactionType,
    val amountPaise: Long,
    val category: CategoryId,
    val timestampMillis: Long,
    val note: String = "",
    val createdAtMillis: Long = timestampMillis
)
