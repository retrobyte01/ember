package app.nivra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.nivra.domain.model.CategoryBudget
import app.nivra.domain.model.CategoryId

@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(
    @PrimaryKey
    val categoryId: String,
    val limitPaise: Long
) {
    fun toDomain(): CategoryBudget = CategoryBudget(
        category = CategoryId.fromId(categoryId),
        limitPaise = limitPaise
    )

    companion object {
        fun fromDomain(model: CategoryBudget): CategoryBudgetEntity = CategoryBudgetEntity(
            categoryId = model.category.id,
            limitPaise = model.limitPaise
        )
    }
}
