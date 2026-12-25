package app.nivra.data.repository

import androidx.room.withTransaction
import app.nivra.core.date.DateUtils
import app.nivra.core.qr.IouQrCodec
import app.nivra.data.local.NivraDatabase
import app.nivra.data.local.dao.IouDao
import app.nivra.data.local.dao.PersonDao
import app.nivra.data.local.entity.IouEntity
import app.nivra.data.local.entity.IouPaymentEntity
import app.nivra.data.local.entity.PersonEntity
import app.nivra.domain.model.Iou
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.IouPayment
import app.nivra.domain.model.IouWithDetails
import app.nivra.domain.model.Person
import app.nivra.domain.usecase.ComputeIouStatusUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class IouRepository(
    private val database: NivraDatabase,
    private val iouDao: IouDao,
    private val personDao: PersonDao,
    private val computeIouStatus: ComputeIouStatusUseCase = ComputeIouStatusUseCase()
) {
    fun observePeople(): Flow<List<Person>> =
        personDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeIous(todayEpochDay: Long = DateUtils.todayEpochDay()): Flow<List<IouWithDetails>> =
        iouDao.observeAllWithRelations().map { rows ->
            val today = DateUtils.todayEpochDay().coerceAtLeast(todayEpochDay)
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
