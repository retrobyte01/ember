package app.nivra.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import app.nivra.domain.model.IouPayment

@Entity(
    tableName = "iou_payments",
    foreignKeys = [
        ForeignKey(
            entity = IouEntity::class,
            parentColumns = ["id"],
            childColumns = ["iouId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["iouId"]),
        Index(value = ["nonce"], unique = true)
    ]
)
data class IouPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val iouId: Long,
    val amountPaise: Long,
    val paidAtMillis: Long,
    val note: String,
    val nonce: String? = null
) {
    fun toDomain(): IouPayment = IouPayment(
        id = id,
        iouId = iouId,
        amountPaise = amountPaise,
        paidAtMillis = paidAtMillis,
        note = note,
        nonce = nonce
    )

    companion object {
        fun fromDomain(payment: IouPayment): IouPaymentEntity = IouPaymentEntity(
            id = payment.id,
            iouId = payment.iouId,
            amountPaise = payment.amountPaise,
            paidAtMillis = payment.paidAtMillis,
            note = payment.note.trim(),
            nonce = payment.nonce
        )
    }
}
