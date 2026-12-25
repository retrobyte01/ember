package app.nivra.data.repository

import app.nivra.data.local.dao.CategoryBudgetDao
import app.nivra.data.local.entity.CategoryBudgetEntity
import app.nivra.domain.model.CategoryBudget
import app.nivra.domain.model.CategoryId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetRepository(
    private val dao: CategoryBudgetDao
) {
    fun observeBudgets(): Flow<Map<CategoryId, Long>> =
        dao.observeAll().map { list ->
            list.associate { CategoryId.fromId(it.categoryId) to it.limitPaise }
        }

    suspend fun setCategoryBudget(category: CategoryId, limitPaise: Long) {
        if (limitPaise <= 0L) {
            dao.deleteByCategoryId(category.id)
        } else {
            dao.upsert(CategoryBudgetEntity.fromDomain(CategoryBudget(category, limitPaise)))
        }
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }
}
