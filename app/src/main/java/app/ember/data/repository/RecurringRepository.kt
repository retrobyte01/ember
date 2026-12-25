package app.ember.data.repository

import androidx.room.withTransaction
import app.ember.core.date.DateUtils
import app.ember.data.local.EmberDatabase
import app.ember.data.local.dao.RecurringRuleDao
import app.ember.data.local.dao.TransactionDao
import app.ember.data.local.entity.RecurringRuleEntity
import app.ember.data.local.entity.TransactionEntity
import app.ember.domain.model.RecurringRule
import app.ember.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecurringRepository(
    private val database: EmberDatabase,
    private val recurringDao: RecurringRuleDao,
    private val transactionDao: TransactionDao
) {
    fun observeAll(): Flow<List<RecurringRule>> =
        recurringDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun addRule(rule: RecurringRule): Long =
        recurringDao.insert(RecurringRuleEntity.fromDomain(rule))

    suspend fun setActive(rule: RecurringRule, active: Boolean) {
        recurringDao.update(RecurringRuleEntity.fromDomain(rule.copy(active = active)))
    }

    suspend fun deleteRule(id: Long) {
        recurringDao.deleteById(id)
    }

    suspend fun deleteAll() {
        recurringDao.deleteAll()
    }

    /**
     * Atomically posts any active recurring rules whose nextDueEpochDay <= today,
     * advancing their schedule without duplicates. Caps catch-up per rule at 24 cycles.
     */
    suspend fun processDueRules(todayEpochDay: Long = DateUtils.todayEpochDay()): Int =
        database.withTransaction {
            val due = recurringDao.getDueRules(todayEpochDay)
            var posted = 0
            for (entity in due) {
                val rule = entity.toDomain()
                var dueDay = rule.nextDueEpochDay
                var cycles = 0
                while (dueDay <= todayEpochDay && cycles < 24) {
                    val ts = DateUtils.epochDayToMillis(dueDay)
                    val tx = Transaction(
                        type = rule.type,
                        amountPaise = rule.amountPaise,
                        category = rule.category,
                        timestampMillis = ts,
                        note = rule.note.ifBlank { "Recurring (${rule.frequency.label})" },
                        createdAtMillis = ts
                    )
                    transactionDao.insert(TransactionEntity.fromDomain(tx))
                    dueDay = rule.frequency.advance(dueDay)
                    posted++
                    cycles++
                }
                while (dueDay <= todayEpochDay) {
                    dueDay = rule.frequency.advance(dueDay)
                }
                recurringDao.update(
                    RecurringRuleEntity.fromDomain(rule.copy(nextDueEpochDay = dueDay))
                )
            }
            posted
        }
}
