package app.ember.data.repository

import app.ember.data.local.dao.TransactionDao
import app.ember.data.local.entity.TransactionEntity
import app.ember.domain.model.Transaction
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
