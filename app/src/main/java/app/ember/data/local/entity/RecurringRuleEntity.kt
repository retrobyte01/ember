package app.ember.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import app.ember.domain.model.CategoryId
import app.ember.domain.model.RecurringFrequency
import app.ember.domain.model.RecurringRule
import app.ember.domain.model.TransactionType

@Entity(
    tableName = "recurring_rules",
    indices = [Index(value = ["nextDueEpochDay"]), Index(value = ["active"])]
)
data class RecurringRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,
    val amountPaise: Long,
    val categoryId: String,
    val note: String,
    val frequency: String,
    val nextDueEpochDay: Long,
    val active: Boolean
) {
    fun toDomain(): RecurringRule = RecurringRule(
        id = id,
        type = TransactionType.fromId(type),
        amountPaise = amountPaise,
        category = CategoryId.fromId(categoryId),
        note = note,
        frequency = RecurringFrequency.fromId(frequency),
        nextDueEpochDay = nextDueEpochDay,
        active = active
    )

    companion object {
        fun fromDomain(rule: RecurringRule): RecurringRuleEntity = RecurringRuleEntity(
            id = rule.id,
            type = rule.type.id,
            amountPaise = rule.amountPaise,
            categoryId = rule.category.id,
            note = rule.note.trim(),
            frequency = rule.frequency.id,
            nextDueEpochDay = rule.nextDueEpochDay,
            active = rule.active
        )
    }
}
