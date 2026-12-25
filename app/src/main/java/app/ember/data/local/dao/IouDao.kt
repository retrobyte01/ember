package app.ember.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import app.ember.data.local.entity.IouEntity
import app.ember.data.local.entity.IouPaymentEntity
import app.ember.data.local.entity.PersonEntity
import kotlinx.coroutines.flow.Flow

data class IouWithRelations(
    @Embedded val iou: IouEntity,
    @Relation(
        parentColumn = "personId",
        entityColumn = "id"
    )
    val person: PersonEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "iouId"
    )
    val payments: List<IouPaymentEntity>
)

@Dao
interface IouDao {
    @Transaction
    @Query("SELECT * FROM ious ORDER BY createdAtMillis DESC, id DESC")
    fun observeAllWithRelations(): Flow<List<IouWithRelations>>

    @Transaction
    @Query("SELECT * FROM ious WHERE id = :id LIMIT 1")
    suspend fun getWithRelationsById(id: Long): IouWithRelations?

    @Transaction
    @Query("SELECT * FROM ious WHERE externalRef = :ref LIMIT 1")
    suspend fun getWithRelationsByRef(ref: String): IouWithRelations?

    @Query("UPDATE ious SET externalRef = :ref WHERE id = :iouId")
    suspend fun setExternalRef(iouId: Long, ref: String)

    @Query("SELECT COUNT(*) FROM iou_payments WHERE nonce = :nonce")
    suspend fun countPaymentsWithNonce(nonce: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertIou(entity: IouEntity): Long

    @Update
    suspend fun updateIou(entity: IouEntity)

    @Query("DELETE FROM ious WHERE id = :id")
    suspend fun deleteIouById(id: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayment(entity: IouPaymentEntity): Long

    @Query("DELETE FROM iou_payments WHERE id = :paymentId")
    suspend fun deletePaymentById(paymentId: Long)

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM iou_payments WHERE iouId = :iouId")
    suspend fun sumPaymentsForIou(iouId: Long): Long

    @Transaction
    @Query("SELECT * FROM ious ORDER BY createdAtMillis DESC, id DESC")
    suspend fun getAllIousWithRelationsSnapshot(): List<IouWithRelations>

    @Query("SELECT * FROM ious ORDER BY id ASC")
    suspend fun getAllIousSnapshot(): List<IouEntity>

    @Query("SELECT * FROM iou_payments ORDER BY id ASC")
    suspend fun getAllPaymentsSnapshot(): List<IouPaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllIous(entities: List<IouEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPayments(entities: List<IouPaymentEntity>)

    @Query("DELETE FROM iou_payments")
    suspend fun deleteAllPayments()

    @Query("DELETE FROM ious")
    suspend fun deleteAll()
}
