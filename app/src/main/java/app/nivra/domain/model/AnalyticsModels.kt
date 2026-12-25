package app.nivra.domain.model

data class CategorySpend(
    val category: CategoryId,
    val amountPaise: Long,
    val percentage: Float,
    val count: Int
)

data class MonthlyAnalytics(
    val totalIncomePaise: Long,
    val totalExpensePaise: Long,
    val netChangePaise: Long,
    val spendingByCategory: List<CategorySpend>,
    val incomeByCategory: List<CategorySpend>,
    val transactionCount: Int
)
