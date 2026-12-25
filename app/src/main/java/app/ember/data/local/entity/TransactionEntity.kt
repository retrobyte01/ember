package app.ember.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import app.ember.domain.model.CategoryId
import app.ember.domain.model.Transaction
import app.ember.domain.model.TransactionType

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["timestampMillis"]),
        Index(value = ["type"]),
        Index(value = ["categoryId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,
    val amountPaise: Long,
    val categoryId: String,
    val timestampMillis: Long,
    val note: String,
    val createdAtMillis: Long
) {
    fun toDomain(): Transaction = Transaction(
        id = id,
        type = TransactionType.fromId(type),
        amountPaise = amountPaise,
        category = CategoryId.fromId(categoryId),
        timestampMillis = timestampMillis,
        note = note,
        createdAtMillis = createdAtMillis
    )

    companion object {
        fun fromDomain(tx: Transaction): TransactionEntity = TransactionEntity(
            id = tx.id,
            type = tx.type.id,
            amountPaise = tx.amountPaise,
            categoryId = tx.category.id,
            timestampMillis = tx.timestampMillis,
            note = tx.note.trim(),
            createdAtMillis = tx.createdAtMillis
        )
    }
}
