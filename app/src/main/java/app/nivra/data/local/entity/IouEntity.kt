package app.nivra.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import app.nivra.domain.model.Iou
import app.nivra.domain.model.IouDirection

@Entity(
    tableName = "ious",
    foreignKeys = [
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["personId"]),
        Index(value = ["direction"]),
        Index(value = ["dueEpochDay"]),
        Index(value = ["externalRef"], unique = true)
    ]
)
data class IouEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val personId: Long,
    val direction: String,
    val originalAmountPaise: Long,
    val reason: String,
    val createdEpochDay: Long,
    val dueEpochDay: Long?,
    val note: String,
    val createdAtMillis: Long,
    val externalRef: String? = null
) {
    fun toDomain(): Iou = Iou(
        id = id,
        personId = personId,
        direction = IouDirection.fromId(direction),
        originalAmountPaise = originalAmountPaise,
        reason = reason,
        createdEpochDay = createdEpochDay,
        dueEpochDay = dueEpochDay,
        note = note,
        createdAtMillis = createdAtMillis,
        externalRef = externalRef
    )

    companion object {
        fun fromDomain(iou: Iou): IouEntity = IouEntity(
            id = iou.id,
            personId = iou.personId,
            direction = iou.direction.id,
            originalAmountPaise = iou.originalAmountPaise,
            reason = iou.reason.trim(),
            createdEpochDay = iou.createdEpochDay,
            dueEpochDay = iou.dueEpochDay,
            note = iou.note.trim(),
            createdAtMillis = iou.createdAtMillis,
            externalRef = iou.externalRef
        )
    }
}
