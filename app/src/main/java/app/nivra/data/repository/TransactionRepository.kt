package app.nivra.data.repository

import app.nivra.data.local.dao.TransactionDao
import app.nivra.data.local.entity.TransactionEntity
import app.nivra.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepository(private val transactionDao: TransactionDao) {
    fun observeTransactions(): Flow<List<Transaction>> =
        transactionDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Long): Transaction? =
        transactionDao.getById(id)?.toDomain()

    suspend fun addTransaction(tx: Transaction): Long =
        transactionDao.insert(TransactionEntity.fromDomain(tx))

    suspend fun updateTransaction(tx: Transaction) {
        transactionDao.update(TransactionEntity.fromDomain(tx))
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
    }

    suspend fun deleteAll() {
        transactionDao.deleteAll()
    }
}
