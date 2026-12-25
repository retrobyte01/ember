package app.ember.data.repository

import androidx.room.withTransaction
import app.ember.core.date.DateUtils
import app.ember.core.qr.IouQrCodec
import app.ember.data.local.EmberDatabase
import app.ember.data.local.dao.IouDao
import app.ember.data.local.dao.PersonDao
import app.ember.data.local.entity.IouEntity
import app.ember.data.local.entity.IouPaymentEntity
import app.ember.data.local.entity.PersonEntity
import app.ember.domain.model.Iou
import app.ember.domain.model.IouDirection
import app.ember.domain.model.IouPayment
import app.ember.domain.model.IouWithDetails
import app.ember.domain.model.Person
import app.ember.domain.usecase.ComputeIouStatusUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class IouRepository(
    private val database: EmberDatabase,
    private val iouDao: IouDao,
    private val personDao: PersonDao,
    private val computeIouStatus: ComputeIouStatusUseCase = ComputeIouStatusUseCase(),
    private val clockTick: Flow<Long> = flowOf(0L)
) {
    fun observePeople(): Flow<List<Person>> =
        personDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeIous(todayEpochDay: Long? = null): Flow<List<IouWithDetails>> =
        combine(iouDao.observeAllWithRelations(), clockTick) { rows, _ ->
            val today = todayEpochDay ?: DateUtils.todayEpochDay()
            rows.map { row ->
                computeIouStatus.buildDetails(
                    iou = row.iou.toDomain(),
                    person = row.person.toDomain(),
                    payments = row.payments.map { it.toDomain() },
                    todayEpochDay = today
                )
            }
        }

    suspend fun createIou(
        personName: String,
        direction: IouDirection,
        amountPaise: Long,
        reason: String,
        createdEpochDay: Long,
        dueEpochDay: Long?,
        note: String,
        externalRef: String? = IouQrCodec.newRef()
    ): Long = database.withTransaction {
        val cleanName = personName.trim()
        val normalized = PersonEntity.normalize(cleanName)
        val existing = personDao.findByNormalizedName(normalized)
        val personId = if (existing != null) {
            existing.id
        } else {
            val inserted = personDao.insertIgnore(PersonEntity.create(cleanName))
            if (inserted > 0L) inserted
            else checkNotNull(personDao.findByNormalizedName(normalized)).id
        }
        val iou = Iou(
            personId = personId,
            direction = direction,
            originalAmountPaise = amountPaise,
            reason = reason.trim(),
            createdEpochDay = createdEpochDay,
            dueEpochDay = dueEpochDay,
            note = note.trim(),
            externalRef = externalRef
        )
        iouDao.insertIou(IouEntity.fromDomain(iou))
    }

    suspend fun updateIou(
        iouId: Long,
        personName: String,
        direction: IouDirection,
        amountPaise: Long,
        reason: String,
        createdEpochDay: Long,
        dueEpochDay: Long?,
        note: String
    ): Result<Unit> = runCatching {
        database.withTransaction {
            val existingRow = iouDao.getWithRelationsById(iouId) ?: error("IOU not found")
            val paidSoFar = iouDao.sumPaymentsForIou(iouId)
            require(amountPaise >= paidSoFar) {
                "Amount cannot be less than already paid"
            }
            val cleanName = personName.trim()
            val normalized = PersonEntity.normalize(cleanName)
            val existingPerson = personDao.findByNormalizedName(normalized)
            val personId = if (existingPerson != null) {
                existingPerson.id
            } else {
                val inserted = personDao.insertIgnore(PersonEntity.create(cleanName))
                if (inserted > 0L) inserted
                else checkNotNull(personDao.findByNormalizedName(normalized)).id
            }
            iouDao.updateIou(
                existingRow.iou.copy(
                    personId = personId,
                    direction = direction.id,
                    originalAmountPaise = amountPaise,
                    reason = reason.trim(),
                    createdEpochDay = createdEpochDay,
                    dueEpochDay = dueEpochDay,
                    note = note.trim()
                )
            )
        }
    }

    suspend fun ensureExternalRef(iouId: Long): String = database.withTransaction {
        val row = iouDao.getWithRelationsById(iouId) ?: error("IOU not found")
        val existing = row.iou.externalRef
        if (!existing.isNullOrBlank()) return@withTransaction existing
        val generated = IouQrCodec.newRef()
        iouDao.setExternalRef(iouId, generated)
        generated
    }

    suspend fun findByExternalRef(ref: String): IouWithDetails? {
        val row = iouDao.getWithRelationsByRef(ref) ?: return null
        return computeIouStatus.buildDetails(
            iou = row.iou.toDomain(),
            person = row.person.toDomain(),
            payments = row.payments.map { it.toDomain() },
            todayEpochDay = DateUtils.todayEpochDay()
        )
    }

    suspend fun hasPaymentNonce(nonce: String): Boolean =
        iouDao.countPaymentsWithNonce(nonce) > 0

    suspend fun recordPayment(
        iouId: Long,
        amountPaise: Long,
        paidAtMillis: Long = System.currentTimeMillis(),
        note: String = "",
        nonce: String? = null
    ): Result<Long> = runCatching {
        database.withTransaction {
            if (nonce != null && iouDao.countPaymentsWithNonce(nonce) > 0) {
                error("This settlement QR was already applied")
            }
            val row = iouDao.getWithRelationsById(iouId)
                ?: error("IOU not found")
            val paidSoFar = iouDao.sumPaymentsForIou(iouId)
            val remaining = (row.iou.originalAmountPaise - paidSoFar).coerceAtLeast(0L)
            require(amountPaise > 0L) { "Payment must be greater than zero" }
            require(amountPaise <= remaining) { "Payment exceeds remaining balance" }
            val payment = IouPayment(
                iouId = iouId,
                amountPaise = amountPaise,
                paidAtMillis = paidAtMillis,
                note = note.trim(),
                nonce = nonce
            )
            iouDao.insertPayment(IouPaymentEntity.fromDomain(payment))
        }
    }

    suspend fun deletePayment(paymentId: Long) {
        iouDao.deletePaymentById(paymentId)
    }

    suspend fun deleteIou(iouId: Long) {
        iouDao.deleteIouById(iouId)
    }

    suspend fun deleteAll() {
        database.withTransaction {
            iouDao.deleteAll()
            personDao.deleteAll()
        }
    }
}
